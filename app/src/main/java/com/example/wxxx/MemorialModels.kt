package com.example.wxxx

import android.os.Build
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * 🌿 [Aura 纪念大树：卡片类型]
 */
enum class MemorialCardType {
    STICKER,    // 自定义贴纸
    COUNTDOWN   // 倒数日 / 纪念日
}

/**
 * 📐 [Aura 纪念大树：卡片尺寸规格]
 */
enum class MemorialCardSize {
    SIZE_2X2,   // 2×2 (50% 宽度，1:1 正方形)
    SIZE_4X2    // 4×2 (100% 宽度，标准桌面小组件 2:1 宽幅卡片)
}

/**
 * 🖼️ [Aura 贴纸卡片：圆角相框风格]
 */
enum class StickerFrameStyle {
    BORDERLESS,     // 无边框纯图
    POLAROID,       // 拍立得留白 (底部可写短句或日期)
    FROSTED_GLASS   // Aura 毛玻璃悬浮相框
}

/**
 * ⏳ [Aura 倒数日：正反倒数模式]
 */
enum class CountdownMode {
    DAYS_REMAINING, // 手动固定：还有 X 天
    DAYS_PASSED     // 手动固定：已经 X 天
}

/**
 * ✂️ [图片裁剪参数数据模型]
 */
data class ImageCropSpec(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
)

/**
 * 📦 [Aura 纪念卡片数据实体]
 */
data class MemorialCard(
    val id: String = UUID.randomUUID().toString(),
    val type: MemorialCardType,
    val size: MemorialCardSize = MemorialCardSize.SIZE_2X2,
    val createdAt: Long = System.currentTimeMillis(),

    // --- 贴纸专属配置 ---
    val imagePath: String? = null,              // 本地私有存储绝对路径 (context.filesDir/aura_cards/...)
    val frameStyle: StickerFrameStyle = StickerFrameStyle.BORDERLESS,
    val polaroidCaption: String = "",           // 拍立得留白区文字
    val stickerImagePaths: List<String> = emptyList(),  // 轮换图片私有路径列表
    val isRotationEnabled: Boolean = false,             // 是否开启多图自动轮换
    val rotationIntervalMinutes: Int = 5,               // 轮换间隔 (统一换算为分钟存储，默认 5 分钟)
    val rotationAnchorMillis: Long = 0L,                // 轮换起始时间戳 (保存或更新图集时记录)
    val stickerCropMap: Map<String, ImageCropSpec> = emptyMap(), // 贴纸逐图独立取景裁剪参数映射表

    // --- 倒数日专属配置 ---
    val eventName: String = "",                 // 事件名称 (如 "在一起"、"考研倒计时")
    val targetDateMillis: Long = System.currentTimeMillis(),
    val autoMode: Boolean = true,               // 是否开启智能正倒数判断
    val manualMode: CountdownMode = CountdownMode.DAYS_REMAINING,
    val repeatWeekly: Boolean = false,          // 每周重复
    val repeatMonthly: Boolean = false,         // 每月重复
    val repeatAnnually: Boolean = false,        // 每年重复
    val gradientIndex: Int = 1,                 // 预设主题渐变色索引（默认晴空蓝）
    val bgImagePath: String? = null,            // 自定义背景私有路径
    val imageCropScale: Float = 1f,             // 背景图裁剪缩放倍率 (1.0f..3.0f)
    val imageCropOffsetX: Float = 0f,           // 水平归一化偏移量 (-1f..1f)
    val imageCropOffsetY: Float = 0f,           // 垂直归一化偏移量 (-1f..1f)
    val textColorHex: String = "#FFFFFF"        // 前景文案十六进制颜色 (默认纯白)
)

/**
 * 🎨 安全解析卡片前景文案颜色 (Compose Color)，异常或空串时回退纯白
 */
fun parseAuraTextColor(hex: String?): Color {
    val sanitized = hex?.trim()?.takeIf { it.isNotEmpty() } ?: "#FFFFFF"
    return runCatching {
        Color(android.graphics.Color.parseColor(sanitized))
    }.getOrDefault(Color.White)
}

/**
 * 🎨 安全解析卡片前景文案颜色 (Android Color Int)，异常或空串时回退纯白
 */
fun parseAuraTextColorInt(hex: String?): Int {
    val sanitized = hex?.trim()?.takeIf { it.isNotEmpty() } ?: "#FFFFFF"
    return runCatching {
        android.graphics.Color.parseColor(sanitized)
    }.getOrDefault(android.graphics.Color.WHITE)
}

/**
 * 📊 [倒数日计算结果]
 */
data class CountdownResult(
    val days: Long,
    val isFuture: Boolean,
    val prefixText: String,     // 「还有」 或 「已经」
    val fullDisplay: String,    // 「还有 12 天」
    val formattedTargetDate: String
)

/**
 * 🧮 倒数日与每年重复日期运算引擎
 */
fun calculateCountdown(card: MemorialCard): CountdownResult {
    val calToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val calTarget = Calendar.getInstance().apply {
        timeInMillis = card.targetDateMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val effectiveTarget = when {
        card.repeatWeekly -> {
            val weeklyCal = Calendar.getInstance().apply {
                timeInMillis = card.targetDateMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            while (weeklyCal.before(calToday)) {
                weeklyCal.add(Calendar.DAY_OF_YEAR, 7)
            }
            weeklyCal
        }
        card.repeatMonthly -> {
            val monthlyCal = Calendar.getInstance().apply {
                timeInMillis = card.targetDateMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val originalDay = calTarget.get(Calendar.DAY_OF_MONTH)
            while (monthlyCal.before(calToday)) {
                monthlyCal.add(Calendar.MONTH, 1)
                val maxDay = monthlyCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                monthlyCal.set(Calendar.DAY_OF_MONTH, kotlin.math.min(originalDay, maxDay))
            }
            monthlyCal
        }
        card.repeatAnnually -> {
            val annualCal = Calendar.getInstance().apply {
                set(Calendar.MONTH, calTarget.get(Calendar.MONTH))
                val originalDay = calTarget.get(Calendar.DAY_OF_MONTH)
                val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, kotlin.math.min(originalDay, maxDay))
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            // 如果今年该纪念日已过，自动顺延至下一年度
            if (annualCal.before(calToday)) {
                annualCal.add(Calendar.YEAR, 1)
                val maxDay = annualCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                annualCal.set(Calendar.DAY_OF_MONTH, kotlin.math.min(calTarget.get(Calendar.DAY_OF_MONTH), maxDay))
            }
            annualCal
        }
        else -> calTarget
    }

    // 🌟 纯自然日差值计算：使用 ChronoUnit.DAYS 纯自然日维度计算以规避夏令时（DST）偏移，低版本回退日历差值配合 Math.round 兜底
    val diffDays: Long = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val today = java.time.LocalDate.now()
        val target = java.time.Instant.ofEpochMilli(effectiveTarget.timeInMillis)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()
        java.time.temporal.ChronoUnit.DAYS.between(today, target)
    } else {
        val diffMillis = effectiveTarget.timeInMillis - calToday.timeInMillis
        Math.round(diffMillis.toDouble() / (1000.0 * 60 * 60 * 24))
    }
    val isFuture = diffDays >= 0
    val absDays = kotlin.math.abs(diffDays)

    val prefix = when {
        card.autoMode -> if (isFuture) "还有" else "已过"
        card.manualMode == CountdownMode.DAYS_REMAINING -> "还有"
        else -> "已过"
    }

    val sdf = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault())
    val formattedDate = sdf.format(Date(effectiveTarget.timeInMillis))

    return CountdownResult(
        days = absDays,
        isFuture = isFuture,
        prefixText = prefix,
        fullDisplay = "$prefix $absDays 天",
        formattedTargetDate = formattedDate
    )
}

/**
 * 🎨 倒数日预设柔和主题渐变色板
 */
data class AuraGradientPreset(
    val name: String,
    val brush: Brush,
    val primaryColor: Color
)

val auraCountdownGradients = listOf(
    AuraGradientPreset(
        name = "奶油米白",
        brush = Brush.linearGradient(listOf(Color(0xFFFCF9F2), Color(0xFFF6F1E5))),
        primaryColor = Color(0xFFF6F1E5)
    ),
    AuraGradientPreset(
        name = "冰川湛蓝",
        brush = Brush.linearGradient(listOf(Color(0xFF0369A1), Color(0xFF38BDF8))),
        primaryColor = Color(0xFF38BDF8)
    ),
    AuraGradientPreset(
        name = "暮光微醺",
        brush = Brush.linearGradient(listOf(Color(0xFFBE123C), Color(0xFFFB7185))),
        primaryColor = Color(0xFFFB7185)
    ),
    AuraGradientPreset(
        name = "薰衣草雾",
        brush = Brush.linearGradient(listOf(Color(0xFF6D28D9), Color(0xFFA78BFA))),
        primaryColor = Color(0xFFA78BFA)
    ),
    AuraGradientPreset(
        name = "暖阳琥珀",
        brush = Brush.linearGradient(listOf(Color(0xFFB45309), Color(0xFFFBBF24))),
        primaryColor = Color(0xFFFBBF24)
    ),
    AuraGradientPreset(
        name = "黑曜星河",
        brush = Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A))),
        primaryColor = Color(0xFF94A3B8)
    )
)
