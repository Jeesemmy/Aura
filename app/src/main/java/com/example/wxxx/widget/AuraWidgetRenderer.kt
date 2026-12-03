package com.example.wxxx.widget

import android.annotation.SuppressLint
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.ExifInterface
import android.text.TextPaint
import android.text.TextUtils
import com.example.wxxx.ImageCropSpec
import com.example.wxxx.MemorialCard
import com.example.wxxx.MemorialCardSize
import com.example.wxxx.MemorialCardType
import com.example.wxxx.StickerFrameStyle
import com.example.wxxx.calculateCountdown
import com.example.wxxx.parseAuraTextColorInt
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 🎨 [Aura 桌面小组件离屏高精 1:1 画布渲染引擎]
 *
 * 核心设计：
 * 1. 动态网格像素计算：自适应 2×2 (1:1) 与 4×2 (2:1) 真实像素，防 RemoteViews 1MB Binder 事务超限；
 * 2. 零拉伸原图解码与裁剪坐标映射：严格复刻 MemorialCardViews.kt 中的 Cover 缩放与偏移矩阵；
 * 3. 倒数日卡片 1:1 视觉排版：主题渐变/自定义背景图 + 可读性深色蒙层 + 事件名胶囊 + 目标日期 + 天数；
 * 4. 贴纸卡片 1:1 视觉排版：时间片轮换算法 + 无边框纯图 / 拍立得留白 / 边框毛玻璃 三款相框；
 * 5. 未配置或卡片已删除时的优雅兜底态。
 */
object AuraWidgetRenderer {

    /**
     * 🎨 为指定的桌面小组件渲染一张高精 Bitmap
     *
     * 画布像素与降采样安全策略：
     * 1. 动态自适应网格比例：2×2 锁定 1080×1080px (1:1 正方形)，4×2 锁定 1200×600px (2:1 宽幅)，保证视网膜级清晰度；
     * 2. 规避 IPC 限制：渲染后由 FileProvider 本地私有文件向 Launcher 传输，杜绝 RemoteViews 1MB Binder 事务超限崩盘；
     * 3. 内存与像素保护：解码原图与相框材质时精准依据目标像素进行 inSampleSize 降采样，防止 Native 堆内存峰值溢出。
     */
    fun renderWidgetBitmap(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        card: MemorialCard?
    ): Bitmap {
        val (widthPx, heightPx, isWide) = determineWidgetCanvasSize(context, appWidgetManager, appWidgetId, card)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 🌟 依据网格真实宽度定义 density：2×2 对应 ~180dp (1080/180 = 6.0)，4×2 对应 ~360dp (1200/360 ≈ 3.333)
        val density = if (isWide) widthPx.toFloat() / 360f else widthPx.toFloat() / 180f

        if (card == null) {
            drawFallbackPlaceholder(context, canvas, widthPx, heightPx, density)
        } else {
            when (card.type) {
                MemorialCardType.COUNTDOWN -> {
                    drawCountdownCard(canvas, widthPx, heightPx, density, card, isWide)
                }
                MemorialCardType.STICKER -> {
                    drawStickerCard(canvas, widthPx, heightPx, density, card)
                }
            }
        }

        return bitmap
    }

    /**
     * 📐 确定原生高分无损画布尺寸与宽幅判断：
     * 严格对齐 MemorialCardViews.kt 的卡片目标比例，实现桌面端与应用内 1:1 像素级构图一致：
     * - 2×2 卡片锁定 1.0f 黄金正方形比例 (输出 1080 × 1080 px)
     * - 4×2 卡片锁定 2.0f 宽幅比例 (输出 1200 × 600 px)
     */
    private fun determineWidgetCanvasSize(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        card: MemorialCard?
    ): Triple<Int, Int, Boolean> {
        val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
        val isPortrait = context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        val trueWidthDp = if (isPortrait) {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
        } else {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH)
        }
        val trueHeightDp = if (isPortrait) {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
        } else {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
        }

        val hasValidOptions = trueWidthDp > 0 && trueHeightDp > 0
        val isWide = if (card != null) {
            if (hasValidOptions && (trueWidthDp.toFloat() / trueHeightDp.toFloat()) > 1.35f) true
            else card.size == MemorialCardSize.SIZE_4X2
        } else {
            hasValidOptions && (trueWidthDp.toFloat() / trueHeightDp.toFloat()) > 1.35f
        }

        return if (isWide) {
            // 4×2 严格采用与 MemorialCardViews.kt 完全一致的 2.0f (2:1) 宽幅比例 (1200 × 600 px)
            Triple(1200, 600, true)
        } else {
            // 2×2 严格采用与 MemorialCardViews.kt 完全一致的 1.0f (1:1) 正方形比例 (1080 × 1080 px)
            Triple(1080, 1080, false)
        }
    }

    // =========================================================================================
    // ⏳ 倒数日卡片绘制 (对齐 MemorialCardViews.kt 中的 CountdownCardContent)
    // =========================================================================================
    private fun drawCountdownCard(
        canvas: Canvas,
        width: Int,
        height: Int,
        density: Float,
        card: MemorialCard,
        isWide: Boolean
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val cardRect = RectF(0f, 0f, w, h)

        // 1. 背景绘制 (自定义背景照片 或 预设主题渐变色)
        val customBgFile = card.bgImagePath?.let { File(it) }?.takeIf { it.exists() }
        if (customBgFile != null) {
            val bgBitmap = decodeSampledBitmapFromFile(customBgFile.absolutePath)
            if (bgBitmap != null) {
                val cropSpec = ImageCropSpec(
                    scale = card.imageCropScale,
                    offsetX = card.imageCropOffsetX,
                    offsetY = card.imageCropOffsetY
                )
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                drawCroppedBitmap(canvas, bgBitmap, cardRect, cropSpec, paint)
                bgBitmap.recycle()
                // 🌟 2×2 & 4×2: 彻底移除黑色遮罩与暗层，直接呈现 100% 原始亮度与色彩的高清原图 (纯白文字依靠细腻阴影托底)
            } else {
                drawCountdownPresetGradient(canvas, cardRect, card.gradientIndex)
            }
        } else {
            drawCountdownPresetGradient(canvas, cardRect, card.gradientIndex)
        }

        // 2. 计算倒数日时间
        val countdown = calculateCountdown(card)

        if (isWide) {
            // 4×2 宽幅桌面小组件排版
            drawCountdownWideLayout(canvas, w, h, density, card, countdown)
        } else {
            // 2×2 紧凑正方形小组件排版
            drawCountdownSquareLayout(canvas, w, h, density, card, countdown)
        }
    }

    /**
     * 倒数日：2×2 极简大数字排版（1:1 复刻系统内置「倒计时」黄金构图与字重）
     * 整体垂直居中：[标题 + 8dp 紧凑间距 + 94sp 粗黑体超大数字 + 13.5sp 天]
     */
    @SuppressLint("NewApi")
    private fun drawCountdownSquareLayout(
        canvas: Canvas,
        w: Float,
        h: Float,
        density: Float,
        card: MemorialCard,
        countdown: com.example.wxxx.CountdownResult
    ) {
        val textColorInt = parseAuraTextColorInt(card.textColorHex)
        val titleColorInt = if (card.bgImagePath.isNullOrBlank() && card.gradientIndex == 0) {
            0xFF334155.toInt()
        } else {
            Color.WHITE
        }

        // 1. 标题 Paint (18sp Bold，单行省略，左右安全边距 14dp，奶油米白无图背景自动切换深炭灰)
        val rawTitle = card.eventName.ifBlank { "倒数日" }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleColorInt
            textSize = 18f * density
            typeface = Typeface.create(Typeface.SANS_SERIF, 750, false)
            textAlign = Paint.Align.CENTER
        }
        val maxTitleWidth = w - (28f * density)
        val titleText = TextUtils.ellipsize(rawTitle, TextPaint(titlePaint), maxTitleWidth, TextUtils.TruncateAt.END).toString()

        // 2. 超大主数字 Paint (96sp Bold sans-serif，加粗，双位数紧凑字距，单数字 letterSpacing 保持 0f，纯净扁平无阴影)
        val daysText = if (countdown.days == 0L) "今" else "${countdown.days}"
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorInt
            textSize = 96f * density
            typeface = Typeface.create(Typeface.SANS_SERIF, 750, false)
            letterSpacing = if (daysText.length > 1) -0.045f else 0f
            textAlign = Paint.Align.LEFT
        }

        // 3. 单位 "天" Paint (15sp Bold，自定义文案颜色无阴影)
        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorInt
            textSize = 15f * density
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val unitText = "天"
        val isPast = !countdown.isFuture && countdown.days > 0L
        val pastText = if (isPast) "已过" else ""

        // 🌟 2x2 倒数日数字安全宽度自适应缩放（防止 4 位数及以上大数字贴边裁切）：
        // 设定数字与单位整行最大可用安全宽度 maxAllowedRowWidth = w * 0.80f (左右各保留 10% 呼吸留白)
        // 1~2 位数实测宽度远小于该阈值，严格 100% 保持原有 96sp 视觉字重与位置不变；
        // 4 位数及以上超出安全宽度时，按比例等比缩小字号，并在缩字后重新精确测量 baseline 保证垂直绝对居中。
        val unitAdvance = unitPaint.measureText(unitText)
        val numUnitGap = 4f * density
        val pastAdvance = if (isPast) unitPaint.measureText(pastText) + numUnitGap else 0f
        val maxAllowedNumWidth = ((if (isPast) w * 0.84f else w * 0.80f) - pastAdvance - numUnitGap - unitAdvance).coerceAtLeast(w * 0.30f)

        val refNumBounds = Rect()
        numPaint.getTextBounds("0", 0, 1, refNumBounds)
        val refNumGlyphHeight = refNumBounds.height().toFloat()

        val textWidth = numPaint.measureText(daysText)
        if (textWidth > maxAllowedNumWidth) {
            numPaint.textSize = numPaint.textSize * (maxAllowedNumWidth / textWidth)
            val remeasuredWidth = numPaint.measureText(daysText)
            if (remeasuredWidth > maxAllowedNumWidth) {
                numPaint.textSize = numPaint.textSize * (maxAllowedNumWidth / remeasuredWidth)
            }
        }

        // 4. 精确测量字形高度与垂直计算（以初始 96sp 基准数字高度锁定主标题位置，缩字后数字在基准高度框内垂直居中）
        val titleBounds = Rect()
        titlePaint.getTextBounds(titleText, 0, titleText.length, titleBounds)
        val titleHeight = titleBounds.height().toFloat()

        val numBounds = Rect()
        numPaint.getTextBounds(daysText, 0, daysText.length, numBounds)

        val gapPx = 26f * density
        val groupHeight = titleHeight + gapPx + refNumGlyphHeight
        val groupTop = (h - groupHeight) / 2f - (7f * density)

        // 标题基线：让标题字形顶部精确位于 groupTop
        val titleBaseline = groupTop - titleBounds.top + (4f * density)

        // 数字基线：在恒定基准数字高度框内垂直居中（未缩字时自动退化为 groupTop + titleHeight + gapPx - numBounds.top）
        val numGlyphTop = groupTop + titleHeight + gapPx
        val numBaseline = numGlyphTop + (refNumGlyphHeight - numBounds.top - numBounds.bottom) / 2f

        // 5. 水平排列：[已过(可选) + 主数字 + 4dp 间距 + 天] 作为一个整体水平居中
        // 非过期 1~2 位数保留 +7dp 视觉重心微调补偿（与既有版本 100% 一致）；过期或 3 位数及以上长数字严格居中消除贴边裁切
        val numAdvance = numPaint.measureText(daysText)
        val totalNumBlockWidth = pastAdvance + numAdvance + numUnitGap + unitAdvance
        val visualOffset = if (!isPast && daysText.length <= 2) 7f * density else 0f
        val pastStartX = (w - totalNumBlockWidth) / 2f + visualOffset
        val numStartX = pastStartX + pastAdvance
        val unitStartX = numStartX + numAdvance + numUnitGap

        // 6. 依次绘制
        // A. 居中标题
        canvas.drawText(titleText, w / 2f, titleBaseline, titlePaint)

        // B. 过期前缀 "已过"
        if (isPast) {
            canvas.drawText(pastText, pastStartX, numBaseline, unitPaint)
        }

        // C. 核心大数字
        canvas.drawText(daysText, numStartX, numBaseline, numPaint)

        // D. 紧贴右下角、基线严格齐平的 "天"
        canvas.drawText(unitText, unitStartX, numBaseline, unitPaint)
    }

    /**
     * 倒数日：4×2 宽幅排版 (1:1 对齐应用内黄金构图与字号比例)
     */
    @SuppressLint("NewApi")
    private fun drawCountdownWideLayout(
        canvas: Canvas,
        w: Float,
        h: Float,
        density: Float,
        card: MemorialCard,
        countdown: com.example.wxxx.CountdownResult
    ) {
        // =========================================================================
        // ========== 【4×2 倒数日手动微调参数区】 ==================================
        // 方便随时手动微调 4×2 宽幅桌面小组件的各项视觉参数
        // =========================================================================

        // --- 1. 全局布局与边距 ---
        val horizontalPaddingDp = 22f          // 卡片左右两侧外边距 (dp)

        // --- 2. 左侧信息区参数 (标题 + 日期胶囊) ---
        val leftVerticalOffsetDp = 0f          // 左侧信息整体垂直微调偏移 (dp，负数上移，正数下移)
        val titleSizeSp = 22f                  // 左侧标题字号 (sp)
        val titleWeight = 750       // 左侧标题字重 (Typeface.BOLD)
        val titleCapsuleGapDp = 9f             // 标题与下方日期胶囊的垂直间距 (dp)
        val capsulePadHDp = 9f                 // 日期胶囊水平内边距 (dp)
        val capsulePadVDp = 7f                 // 日期胶囊垂直内边距 (dp)
        val capsuleCornerRadiusDp = 12f        // 日期胶囊圆角半径 (dp)
        val capsuleBgAlpha = 65                // 日期胶囊暗色背景不透明度 (0~255，对应约 25% 黑色)
        val capsuleTextSizeSp = 13.5f          // 日期胶囊内部文本字号 (sp)
        val capsuleIconSizeDp = 14f            // 日期胶囊内部日历图标尺寸 (dp)
        val capsuleIconGapDp = 4.5f            // 日期胶囊内部图标与文字间距 (dp)

        // --- 3. 右侧倒数数字区参数 (超大主数字 + 单位"天") ---
        val rightVerticalOffsetDp = 0f         // 右侧信息整体垂直微调偏移 (dp，负数上移，正数下移)
        val numSizeSp = 72f                    // 超大主数字字号 (sp，推荐 68sp～72sp)
        val multiDigitLetterSpacing = -0.04f   // 多位数 (10及以上) 紧凑字距补偿 (单数字为 0f)
        val numUnitGapDp = 4.5f                // 主数字与单位 "天" 的水平间距 (dp)
        val unitSizeSp = 15f                   // 单位 "天" 字号 (sp)
        val unitWeight = Typeface.BOLD         // 单位 "天" 字重 (Typeface.BOLD)

        // =========================================================================
        // 【核心布局计算与绘制】
        // =========================================================================

        val textColorInt = parseAuraTextColorInt(card.textColorHex)
        val daysText = if (countdown.days == 0L) "今" else "${countdown.days}"
        val unitText = "天"

        // 1. 初始化右侧 Paint (纯净扁平无阴影)
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorInt
            textSize = numSizeSp * density
            typeface = Typeface.create(Typeface.SANS_SERIF, 750, false)
            letterSpacing = if (daysText.length > 1) multiDigitLetterSpacing else 0f
            textAlign = Paint.Align.RIGHT
        }

        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorInt
            textSize = unitSizeSp * density
            typeface = Typeface.create(Typeface.DEFAULT, unitWeight)
            textAlign = Paint.Align.LEFT
        }

        // 🌟 4×2 倒数日右侧大数字防越界兜底：右侧数字最大可用宽度设为卡片总宽的 42% (减去单位与间距)
        // 1~3 位数 (如 728 天) 仅占 25%~30%，保持原 72sp 绝无任何缩放；4~5 位数超长天数等比微缩，防止挤压左侧
        val isPast = !countdown.isFuture && countdown.days > 0L
        val pastText = if (isPast) "已过" else ""
        val rightMargin = horizontalPaddingDp * density
        val unitAdvance = unitPaint.measureText(unitText)
        val numUnitGapPx = numUnitGapDp * density
        val pastAdvance = if (isPast) unitPaint.measureText(pastText) + numUnitGapPx else 0f
        val maxAllowedRightNumWidth = if (isPast) {
            (w * 0.48f - numUnitGapPx - pastAdvance - unitAdvance).coerceAtLeast(w * 0.18f)
        } else {
            (w * 0.42f - numUnitGapPx - unitAdvance).coerceAtLeast(w * 0.25f)
        }
        val textWidth = numPaint.measureText(daysText)
        if (textWidth > maxAllowedRightNumWidth) {
            numPaint.textSize = numPaint.textSize * (maxAllowedRightNumWidth / textWidth)
            val remeasured = numPaint.measureText(daysText)
            if (remeasured > maxAllowedRightNumWidth) {
                numPaint.textSize = numPaint.textSize * (maxAllowedRightNumWidth / remeasured)
            }
        }

        // 2. 右侧垂直居中计算 ([超大主数字 + "天"] 在卡片高度内自身垂直居中)
        val numBounds = Rect()
        numPaint.getTextBounds(daysText, 0, daysText.length, numBounds)
        val numHeight = numBounds.height().toFloat()

        val rightTop = (h - numHeight) / 2f + (rightVerticalOffsetDp * density)
        val numBaseline = rightTop - numBounds.top

        // 3. 右侧水平排版定位：
        // 右边距为 horizontalPaddingDp * density
        // 单位 "天" 靠最右侧，主数字紧随其左
        val numRightX = w - rightMargin - unitAdvance - numUnitGapPx
        val numAdvance = numPaint.measureText(daysText)
        val numStartX = numRightX - numAdvance
        val pastStartX = numStartX - pastAdvance

        // 绘制右侧元素
        // A. 过期前缀 "已过" (基线严格对齐 numBaseline，100% 纯白无阴影)
        if (isPast) {
            canvas.drawText(pastText, pastStartX, numBaseline, unitPaint)
        }

        // B. 超大主数字 (右对齐于 numRightX)
        canvas.drawText(daysText, numRightX, numBaseline, numPaint)

        // C. 单位 "天" (从 numRightX + numUnitGapPx 起始向右绘制，基线严格对齐 numBaseline，100% 纯白无阴影)
        canvas.drawText(unitText, numRightX + numUnitGapPx, numBaseline, unitPaint)

        // 4. 初始化左侧 Paint (标题在奶油米白无图背景自动切换深炭灰，其余与胶囊日期保持纯白)
        val leftMargin = horizontalPaddingDp * density
        val titleColorInt = if (card.bgImagePath.isNullOrBlank() && card.gradientIndex == 0) {
            0xFF334155.toInt()
        } else {
            Color.WHITE
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleColorInt
            textSize = titleSizeSp * density
            typeface = Typeface.create(Typeface.SANS_SERIF, titleWeight, false)
            textAlign = Paint.Align.LEFT
        }

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = capsuleTextSizeSp * density
            typeface = Typeface.create(Typeface.SANS_SERIF, 500, false)
            textAlign = Paint.Align.LEFT
        }

        // 5. 左侧标题与日期胶囊测量
        val rawTitle = card.eventName.ifBlank { "倒数日" }
        val rightBlockLeftX = if (isPast) pastStartX else numStartX
        val maxTitleW = (rightBlockLeftX - leftMargin - 16f * density).coerceAtLeast(w * 0.45f)
        val eventTitle = TextUtils.ellipsize(rawTitle, TextPaint(titlePaint), maxTitleW, TextUtils.TruncateAt.END).toString()

        val titleBounds = Rect()
        titlePaint.getTextBounds(eventTitle, 0, eventTitle.length, titleBounds)
        val titleHeight = titleBounds.height().toFloat()

        val dateText = countdown.formattedTargetDate
        val dateTextW = datePaint.measureText(dateText)
        val iconSizePx = capsuleIconSizeDp * density
        val iconGapPx = capsuleIconGapDp * density
        val padHPx = capsulePadHDp * density
        val padVPx = capsulePadVDp * density
        val capsuleWPx = padHPx + iconSizePx + iconGapPx + dateTextW + padHPx
        val capsuleHPx = padVPx * 2f + max(iconSizePx, datePaint.textSize)

        val titleCapsuleGapPx = titleCapsuleGapDp * density
        val leftBlockHeight = titleHeight + titleCapsuleGapPx + capsuleHPx
        val leftTop = (h - leftBlockHeight) / 2f + (leftVerticalOffsetDp * density)

        // 6. 绘制左侧元素
        // A. 标题
        val titleBaseline = leftTop - titleBounds.top
        canvas.drawText(eventTitle, leftMargin, titleBaseline, titlePaint)

        // B. 日期胶囊底色与圆角
        val capsuleTop = leftTop + titleHeight + titleCapsuleGapPx
        val capsuleRect = RectF(leftMargin, capsuleTop, leftMargin + capsuleWPx, capsuleTop + capsuleHPx)
        val capsuleRadius = capsuleCornerRadiusDp * density

        val capsuleBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(capsuleBgAlpha, 0, 0, 0)
        }
        canvas.drawRoundRect(capsuleRect, capsuleRadius, capsuleRadius, capsuleBgPaint)

        // C. 胶囊内部日历图标
        val iconLeft = capsuleRect.left + padHPx
        val iconTop = capsuleRect.centerY() - iconSizePx / 2f
        drawCalendarIcon(canvas, iconLeft, iconTop, iconSizePx, Color.WHITE)

        // D. 胶囊内部日期文字
        val dateMetrics = datePaint.fontMetrics
        val dateBaseline = capsuleRect.centerY() - (dateMetrics.ascent + dateMetrics.descent) / 2f
        val dateTextX = iconLeft + iconSizePx + iconGapPx
        canvas.drawText(dateText, dateTextX, dateBaseline, datePaint)
    }

    /**
     * 📅 绘制 11dp 微型日历图标
     */
    private fun drawCalendarIcon(
        canvas: Canvas,
        left: Float,
        top: Float,
        size: Float,
        color: Int
    ) {
        val strokeW = 1.15f * (size / 11f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
        }
        val rectTop = top + size * 0.16f
        val rect = RectF(left + strokeW / 2f, rectTop, left + size - strokeW / 2f, top + size - strokeW / 2f)
        canvas.drawRoundRect(rect, size * 0.18f, size * 0.18f, paint)

        val headerY = rectTop + (top + size - rectTop) * 0.32f
        canvas.drawLine(rect.left, headerY, rect.right, headerY, paint)

        val ear1X = left + size * 0.30f
        val ear2X = left + size * 0.70f
        canvas.drawLine(ear1X, top, ear1X, rectTop + strokeW, paint)
        canvas.drawLine(ear2X, top, ear2X, rectTop + strokeW, paint)
    }

    /**
     * 倒数日：主题渐变背景色
     */
    private fun drawCountdownPresetGradient(canvas: Canvas, rect: RectF, index: Int) {
        val colors = when (index) {
            0 -> intArrayOf(0xFFFCF9F2.toInt(), 0xFFF6F1E5.toInt()) // 奶油米白
            1 -> intArrayOf(0xFF0369A1.toInt(), 0xFF38BDF8.toInt()) // 冰川湛蓝
            2 -> intArrayOf(0xFFBE123C.toInt(), 0xFFFB7185.toInt()) // 暮光微醺
            3 -> intArrayOf(0xFF6D28D9.toInt(), 0xFFA78BFA.toInt()) // 薰衣草雾
            4 -> intArrayOf(0xFFB45309.toInt(), 0xFFFBBF24.toInt()) // 暖阳琥珀
            5 -> intArrayOf(0xFF1E293B.toInt(), 0xFF0F172A.toInt()) // 黑曜星河
            else -> intArrayOf(0xFF0369A1.toInt(), 0xFF38BDF8.toInt())
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, colors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(rect, paint)
    }

    // =========================================================================================
    // 🖼️ 贴纸卡片绘制 (对齐 MemorialCardViews.kt 中的 StickerCardContent)
    // =========================================================================================
    private fun drawStickerCard(
        canvas: Canvas,
        width: Int,
        height: Int,
        density: Float,
        card: MemorialCard
    ) {
        val w = width.toFloat()
        val h = height.toFloat()

        // 1. 多图轮换推算当前展示照片路径
        val validPaths = card.stickerImagePaths.filter { File(it).exists() }
        val activePath = if (card.isRotationEnabled && validPaths.size >= 2) {
            val intervalMillis = card.rotationIntervalMinutes.coerceAtLeast(1) * 60_000L
            val elapsed = (System.currentTimeMillis() - card.rotationAnchorMillis).coerceAtLeast(0L)
            val idx = ((elapsed / intervalMillis) % validPaths.size).toInt()
            validPaths.getOrNull(idx) ?: card.imagePath ?: validPaths.firstOrNull()
        } else {
            card.imagePath ?: validPaths.firstOrNull()
        }
        val cropSpec = activePath?.let { card.stickerCropMap[it] } ?: ImageCropSpec()
        val imageFile = activePath?.let { File(it) }?.takeIf { it.exists() }

        when (card.frameStyle) {
            StickerFrameStyle.BORDERLESS -> {
                drawBorderlessSticker(canvas, w, h, imageFile, cropSpec)
            }
            StickerFrameStyle.POLAROID -> {
                drawPolaroidSticker(canvas, w, h, density, imageFile, cropSpec, card.polaroidCaption)
            }
            StickerFrameStyle.FROSTED_GLASS -> {
                drawFrostedGlassSticker(canvas, w, h, density, imageFile, cropSpec)
            }
        }
    }

    /**
     * 贴纸风格 1：无边框原图 (全幅铺满矩形画布，外轮廓由系统原生背景裁切)
     */
    private fun drawBorderlessSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        file: File?,
        cropSpec: ImageCropSpec
    ) {
        val cardRect = RectF(0f, 0f, w, h)

        val bitmap = file?.let { decodeSampledBitmapFromFile(it.absolutePath) }
        if (bitmap != null) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            drawCroppedBitmap(canvas, bitmap, cardRect, cropSpec, paint)
            bitmap.recycle()
        } else {
            drawDefaultWatercolorArtwork(canvas, w, h)
        }
    }

    /**
     * 贴纸风格 2：拍立得留白
     */
    private fun drawPolaroidSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        density: Float,
        file: File?,
        cropSpec: ImageCropSpec,
        caption: String
    ) {
        val cardRect = RectF(0f, 0f, w, h)

        // 底层相纸底色 (FCFCFA 奶白相纸)
        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FCFCFA")
        }
        canvas.drawRect(cardRect, paperPaint)

        // 上半部照片视口 (四周留白 10.dp，底部为留白栏留出空间)
        val pad = 10f * density
        val bottomBarHeight = 28f * density
        val photoRect = RectF(pad, pad, w - pad, h - pad - bottomBarHeight)
        val photoRadius = 12f * density
        val photoClipPath = Path().apply { addRoundRect(photoRect, photoRadius, photoRadius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(photoClipPath)

        val bitmap = file?.let { decodeSampledBitmapFromFile(it.absolutePath) }
        if (bitmap != null) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            drawCroppedBitmap(canvas, bitmap, photoRect, cropSpec, paint)
            bitmap.recycle()
        } else {
            drawDefaultWatercolorArtwork(canvas, photoRect.width(), photoRect.height(), photoRect)
        }

        // 视口压痕边线
        val innerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.6f * density
            color = Color.argb(20, 0, 0, 0)
        }
        canvas.drawRoundRect(photoRect, photoRadius, photoRadius, innerStrokePaint)
        canvas.restore()

        // 下半部留白栏寄语
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 12f * density
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val displayText = caption.ifBlank { "拍立得底部寄语" }
        val fontMetrics = textPaint.fontMetrics
        val textCenterY = (h - pad - bottomBarHeight / 2f)
        val textBaseline = textCenterY - (fontMetrics.ascent + fontMetrics.descent) / 2f
        canvas.drawText(displayText, w / 2f, textBaseline, textPaint)
    }

    /**
     * 贴纸风格 3：边框毛玻璃
     */
    private fun drawFrostedGlassSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        density: Float,
        file: File?,
        cropSpec: ImageCropSpec
    ) {
        val cardRect = RectF(0f, 0f, w, h)

        // 1. 底层磨砂玻璃质感渐变
        val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(Color.parseColor("#EFF4FA"), Color.parseColor("#DCE5F2")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(cardRect, glassPaint)

        // 2. 45° 双层斜向镜面反光带
        val reflectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w * 0.6f, h * 0.6f,
                intArrayOf(Color.argb(140, 255, 255, 255), Color.argb(40, 255, 255, 255), Color.TRANSPARENT),
                floatArrayOf(0f, 0.4f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(cardRect, reflectPaint)

        // 3. 内部照片视口 (四周留出 9.dp 玻璃边缘)
        val pad = 9f * density
        val photoRect = RectF(pad, pad, w - pad, h - pad)
        val photoRadius = 14f * density
        val photoClipPath = Path().apply { addRoundRect(photoRect, photoRadius, photoRadius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(photoClipPath)

        val bitmap = file?.let { decodeSampledBitmapFromFile(it.absolutePath) }
        if (bitmap != null) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            drawCroppedBitmap(canvas, bitmap, photoRect, cropSpec, paint)
            bitmap.recycle()
        } else {
            drawDefaultWatercolorArtwork(canvas, photoRect.width(), photoRect.height(), photoRect)
        }

        // 倒角内沿高光框
        val innerChamferPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f * density
            shader = LinearGradient(
                photoRect.left, photoRect.top, photoRect.right, photoRect.bottom,
                intArrayOf(Color.argb(200, 255, 255, 255), Color.argb(30, 0, 0, 0)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(photoRect, photoRadius, photoRadius, innerChamferPaint)
        canvas.restore()
    }

    // =========================================================================================
    // 🎨 日系原生手绘水彩插画兜底 (对齐 MemorialCardViews.kt 中的 DefaultStickerDemoArtwork)
    // =========================================================================================
    private fun drawDefaultWatercolorArtwork(
        canvas: Canvas,
        w: Float,
        h: Float,
        offsetRect: RectF? = null
    ) {
        val left = offsetRect?.left ?: 0f
        val top = offsetRect?.top ?: 0f
        val minDim = min(w, h)

        canvas.save()
        if (offsetRect != null) {
            canvas.translate(left, top)
        }

        // 1. 天空渐变
        val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h * 0.85f,
                intArrayOf(Color.parseColor("#BAE6FD"), Color.parseColor("#D1FAE5"), Color.parseColor("#F0FDF4")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, skyPaint)

        // 2. 暖阳
        val sunCenter = floatArrayOf(w * 0.74f, h * 0.28f)
        val sunRadius = minDim * 0.14f
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                sunCenter[0], sunCenter[1] - sunRadius, sunCenter[0], sunCenter[1] + sunRadius,
                intArrayOf(Color.parseColor("#FEF08A"), Color.parseColor("#FDE047")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(sunCenter[0], sunCenter[1], sunRadius, sunPaint)

        // 3. 远山
        val mountainPath = Path().apply {
            moveTo(0f, h * 0.66f)
            cubicTo(w * 0.18f, h * 0.52f, w * 0.28f, h * 0.46f, w * 0.42f, h * 0.50f)
            cubicTo(w * 0.56f, h * 0.54f, w * 0.70f, h * 0.44f, w, h * 0.56f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val mountainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(107, 165, 180, 252) // 0xFFA5B4FC alpha 0.42f
        }
        canvas.drawPath(mountainPath, mountainPaint)

        // 4. 中景青峦
        val midHillsPath = Path().apply {
            moveTo(0f, h * 0.64f)
            cubicTo(w * 0.25f, h * 0.60f, w * 0.45f, h * 0.68f, w * 0.68f, h * 0.58f)
            cubicTo(w * 0.82f, h * 0.52f, w * 0.92f, h * 0.62f, w, h * 0.66f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val midHillsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h * 0.52f, 0f, h,
                intArrayOf(Color.argb(191, 110, 231, 183), Color.argb(217, 52, 211, 153)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(midHillsPath, midHillsPaint)

        // 5. 近景草坡
        val fgPath = Path().apply {
            moveTo(0f, h * 0.76f)
            cubicTo(w * 0.32f, h * 0.72f, w * 0.65f, h * 0.82f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h * 0.72f, 0f, h,
                intArrayOf(Color.parseColor("#10B981"), Color.parseColor("#059669")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(fgPath, fgPaint)

        canvas.restore()
    }

    // =========================================================================================
    // 🛡️ 兜底态 / 未配置卡片引导卡 (点击唤起 WidgetCenterActivity)
    // =========================================================================================
    private fun drawFallbackPlaceholder(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        density: Float
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val cardRect = RectF(0f, 0f, w, h)

        val isNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        // 双模式自适应背景底色（深色模式 #1E293B，浅色模式纯白）
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isNight) Color.parseColor("#1E293B") else Color.parseColor("#FFFFFF")
        }
        canvas.drawRect(cardRect, bgPaint)

        // 居中文案
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isNight) Color.parseColor("#F1F5F9") else Color.parseColor("#0F172A")
            textSize = 18f * density
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#10B981")
            textSize = 12f * density
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }

        val centerY = h / 2f
        canvas.drawText("Aura 桌面小组件", w / 2f, centerY - 6f * density, titlePaint)
        canvas.drawText("轻触选择已制作的卡片", w / 2f, centerY + 20f * density, subtitlePaint)
    }

    // =========================================================================================
    // 📐 核心工具：零拉伸等比真 CenterCrop + Scale + Normalized Pan 矩阵映射
    // =========================================================================================
    private fun drawCroppedBitmap(
        canvas: Canvas,
        bitmap: Bitmap,
        viewport: RectF,
        cropSpec: ImageCropSpec,
        paint: Paint
    ) {
        val vpWidth = viewport.width()
        val vpHeight = viewport.height()
        val imgWidth = bitmap.width.toFloat()
        val imgHeight = bitmap.height.toFloat()
        if (vpWidth <= 0f || vpHeight <= 0f || imgWidth <= 0f || imgHeight <= 0f) return

        canvas.save()
        canvas.clipRect(viewport)

        val targetRatio = vpWidth / vpHeight
        val imgRatio = imgWidth / imgHeight

        val scale = cropSpec.scale.coerceAtLeast(1.0f)
        val srcRect = if (kotlin.math.abs(imgRatio - targetRatio) < 0.02f && scale <= 1.001f &&
            kotlin.math.abs(cropSpec.offsetX) < 0.001f && kotlin.math.abs(cropSpec.offsetY) < 0.001f
        ) {
            // 🌟 若背景图本身已对齐目标卡片比例且无额外手势缩放位移，完整映射整张成品图，杜绝任何多余微裁切
            Rect(0, 0, bitmap.width, bitmap.height)
        } else if (imgRatio > targetRatio) {
            // 宽图：裁左右
            val baseCropW = imgHeight * targetRatio
            val cropW = (baseCropW / scale).coerceIn(1f, imgWidth)
            val cropH = (imgHeight / scale).coerceIn(1f, imgHeight)
            val maxShiftX = (imgWidth - cropW) / 2f
            val shiftX = -cropSpec.offsetX.coerceIn(-1f, 1f) * maxShiftX
            val left = ((imgWidth - cropW) / 2f + shiftX).coerceIn(0f, imgWidth - cropW)
            val maxShiftY = (imgHeight - cropH) / 2f
            val shiftY = -cropSpec.offsetY.coerceIn(-1f, 1f) * maxShiftY
            val top = ((imgHeight - cropH) / 2f + shiftY).coerceIn(0f, imgHeight - cropH)
            val right = (left + cropW).coerceAtMost(imgWidth)
            val bottom = (top + cropH).coerceAtMost(imgHeight)
            Rect(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
        } else {
            // 高图：裁上下
            val baseCropH = imgWidth / targetRatio
            val cropW = (imgWidth / scale).coerceIn(1f, imgWidth)
            val cropH = (baseCropH / scale).coerceIn(1f, imgHeight)
            val maxShiftX = (imgWidth - cropW) / 2f
            val shiftX = -cropSpec.offsetX.coerceIn(-1f, 1f) * maxShiftX
            val left = ((imgWidth - cropW) / 2f + shiftX).coerceIn(0f, imgWidth - cropW)
            val maxShiftY = (imgHeight - cropH) / 2f
            val shiftY = -cropSpec.offsetY.coerceIn(-1f, 1f) * maxShiftY
            val top = ((imgHeight - cropH) / 2f + shiftY).coerceIn(0f, imgHeight - cropH)
            val right = (left + cropW).coerceAtMost(imgWidth)
            val bottom = (top + cropH).coerceAtMost(imgHeight)
            Rect(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
        }

        canvas.drawBitmap(bitmap, srcRect, viewport, paint)
        canvas.restore()
    }

    /**
     * 针对本地文件读取并正确校正 ExifInterface 旋转角
     * 依据桌面微件画布目标规格 (1080px ~ 1200px) 做安全降采样，大幅削减解码内存与耗时
     */
    private fun decodeSampledBitmapFromFile(path: String, maxDimension: Int = 1200): Bitmap? {
        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, options)
            if (options.outWidth <= 0 || options.outHeight <= 0) return null

            val exif = ExifInterface(path)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val isRotated = orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
                    orientation == ExifInterface.ORIENTATION_ROTATE_270 ||
                    orientation == ExifInterface.ORIENTATION_TRANSPOSE ||
                    orientation == ExifInterface.ORIENTATION_TRANSVERSE

            val rawW = if (isRotated) options.outHeight else options.outWidth
            val rawH = if (isRotated) options.outWidth else options.outHeight

            // 🌟 依据小组件物理画布规格 (1080px ~ 1200px) 按 2 的幂次安全采样，大幅削减解码内存与耗时
            var inSampleSize = 1
            val maxRaw = max(rawW, rawH)
            while (maxRaw / inSampleSize > maxDimension) {
                inSampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeFile(path, decodeOptions) ?: return null

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.postRotate(90f)
                    matrix.postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.postRotate(270f)
                    matrix.postScale(-1f, 1f)
                }
            }

            return if (!matrix.isIdentity) {
                val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                if (rotated != decoded) decoded.recycle()
                rotated
            } else {
                decoded
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
