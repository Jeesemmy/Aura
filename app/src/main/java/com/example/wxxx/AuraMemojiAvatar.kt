package com.example.wxxx

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.datastore.preferences.core.intPreferencesKey

val PROFILE_DEFAULT_AVATAR_STYLE_KEY = intPreferencesKey("profile_default_avatar_style")

/**
 * 纯代码绘制的 Apple Memoji 风格微立体卡通默认头像（120Hz 零帧内分配）：
 * - styleIndex == 0: 柔雾樱粉 · 元气少女（柔雾樱粉马卡龙底 + 奶白小圆领 + 中长微卷披肩发 + 法式八字刘海 + 珍珠耳钉与双珠发夹）
 * - styleIndex == 1: 清爽学院少年风（晴空蔚蓝底 + 白领薄荷卫衣 + 弯月笑眼 + 暖桃腮红）
 * - styleIndex == 2: 潮流酷感帽衫风（暖杏琥珀底 + 纯黑高领卫衣 + 反戴深靛蓝棒球帽 + 挑眉自信笑）
 */
@Composable
fun AuraDefaultMemojiAvatar(
    styleIndex: Int = 2,
    modifier: Modifier = Modifier
) {
    val safeStyle = styleIndex.coerceIn(0, 2)
    Spacer(
        modifier = modifier.drawWithCache {
            val side = size.minDimension.coerceAtLeast(1f)
            val cache = MemojiAvatarDrawCache(
                styleIndex = safeStyle,
                sizePx = side,
                offsetX = (size.width - side) * 0.5f,
                offsetY = (size.height - side) * 0.5f
            )
            onDrawBehind {
                drawIntoCanvas { canvas ->
                    cache.draw(canvas.nativeCanvas)
                }
            }
        }
    )
}

/**
 * 将指定预设 Memoji 头像离屏渲染为指定尺寸（默认 512×512）透明圆角外的实色圆形 Bitmap，供云端同步上传。
 */
fun renderMemojiAvatarToBitmap(styleIndex: Int, sizePx: Int = 512): Bitmap {
    val safeSize = sizePx.coerceAtLeast(64)
    val safeStyle = styleIndex.coerceIn(0, 2)
    val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cache = MemojiAvatarDrawCache(
        styleIndex = safeStyle,
        sizePx = safeSize.toFloat(),
        offsetX = 0f,
        offsetY = 0f
    )
    cache.draw(canvas)
    return bitmap
}

/**
 * 预分配并缓存所有 Shader、Paint、Path 与 RectF，确保 Compose 120Hz 渲染阶段零对象分配，
 * 并保证离屏 Bitmap 与界面矢量呈现像素级一致。
 */
private class MemojiAvatarDrawCache(
    private val styleIndex: Int,
    private val sizePx: Float,
    private val offsetX: Float,
    private val offsetY: Float
) {
    private fun x(nx: Float): Float = offsetX + nx * sizePx
    private fun y(ny: Float): Float = offsetY + ny * sizePx
    private fun d(nd: Float): Float = nd * sizePx

    private val cx = x(0.5f)
    private val cy = y(0.5f)
    private val radius = d(0.5f)

    private val clipPath = Path().apply {
        addCircle(cx, cy, radius, Path.Direction.CW)
    }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val (colors, stops) = when (styleIndex) {
            1 -> intArrayOf(0xFFBAE6FD.toInt(), 0xFF7DD3FC.toInt(), 0xFF38BDF8.toInt()) to floatArrayOf(0f, 0.55f, 1f)
            2 -> intArrayOf(0xFFFDE68A.toInt(), 0xFFFCD34D.toInt(), 0xFFF59E0B.toInt()) to floatArrayOf(0f, 0.55f, 1f)
            else -> intArrayOf(0xFFFFE4EE.toInt(), 0xFFFFACC7.toInt(), 0xFFF472B6.toInt()) to floatArrayOf(0f, 0.55f, 1f)
        }
        shader = RadialGradient(
            x(0.45f), y(0.36f), radius * 1.1f,
            colors, stops, Shader.TileMode.CLAMP
        )
    }

    private val bgRimRect = RectF(
        x(0.035f), y(0.035f), x(0.965f), y(0.965f)
    )
    private val bgRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.018f)
        color = 0x47FFFFFF
        strokeCap = Paint.Cap.ROUND
    }

    private val bgFloorGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            x(0.5f), y(0.84f), d(0.36f),
            intArrayOf(0x30FFFFFF, 0x00FFFFFF),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    // 服饰肩膀与领口
    private val shoulderPath = Path().apply {
        if (styleIndex == 2) {
            // 高领卫衣轮廓
            moveTo(x(0.14f), y(1.02f))
            cubicTo(x(0.18f), y(0.76f), x(0.30f), y(0.72f), x(0.38f), y(0.71f))
            lineTo(x(0.41f), y(0.64f))
            quadTo(x(0.50f), y(0.66f), x(0.59f), y(0.64f))
            lineTo(x(0.62f), y(0.71f))
            cubicTo(x(0.70f), y(0.72f), x(0.82f), y(0.76f), x(0.86f), y(1.02f))
            close()
        } else if (styleIndex == 1) {
            moveTo(x(0.13f), y(1.02f))
            cubicTo(x(0.17f), y(0.75f), x(0.32f), y(0.70f), x(0.50f), y(0.70f))
            cubicTo(x(0.68f), y(0.70f), x(0.83f), y(0.75f), x(0.87f), y(1.02f))
            close()
        } else {
            // 柔润少女肩线
            moveTo(x(0.15f), y(1.02f))
            cubicTo(x(0.19f), y(0.76f), x(0.33f), y(0.71f), x(0.50f), y(0.71f))
            cubicTo(x(0.67f), y(0.71f), x(0.81f), y(0.76f), x(0.85f), y(1.02f))
            close()
        }
    }
    private val shoulderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val (topColor, bottomColor) = when (styleIndex) {
            1 -> 0xFF10B981.toInt() to 0xFF047857.toInt()
            2 -> 0xFF27272A.toInt() to 0xFF18181B.toInt()
            else -> 0xFFFDFCFB.toInt() to 0xFFEAE4EC.toInt()
        }
        shader = LinearGradient(
            x(0.5f), y(0.68f), x(0.5f), y(1.0f),
            topColor, bottomColor, Shader.TileMode.CLAMP
        )
    }

    private val collarPath = Path().apply {
        when (styleIndex) {
            1 -> {
                // 学院白领内搭
                moveTo(x(0.38f), y(0.71f))
                quadTo(x(0.50f), y(0.82f), x(0.62f), y(0.71f))
                lineTo(x(0.57f), y(0.70f))
                quadTo(x(0.50f), y(0.77f), x(0.43f), y(0.70f))
                close()
            }
            2 -> {
                // 高领折线高光
                moveTo(x(0.40f), y(0.675f))
                quadTo(x(0.50f), y(0.705f), x(0.60f), y(0.675f))
            }
            else -> {
                // 温柔奶白小圆领滚边
                moveTo(x(0.39f), y(0.710f))
                quadTo(x(0.50f), y(0.790f), x(0.61f), y(0.710f))
            }
        }
    }
    private val collarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        when (styleIndex) {
            1 -> {
                style = Paint.Style.FILL
                color = 0xFFF8FAFC.toInt()
            }
            2 -> {
                style = Paint.Style.STROKE
                strokeWidth = d(0.014f)
                strokeCap = Paint.Cap.ROUND
                color = 0xFF3F3F46.toInt()
            }
            else -> {
                style = Paint.Style.STROKE
                strokeWidth = d(0.018f)
                strokeCap = Paint.Cap.ROUND
                color = 0xFFD8CFE0.toInt()
            }
        }
    }

    // 颈部与下巴投影
    private val neckRect = RectF(x(0.425f), y(0.58f), x(0.575f), y(0.745f))
    private val neckPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val (topCol, botCol) = when (styleIndex) {
            1 -> 0xFFD99A77.toInt() to 0xFFF7C9AC.toInt()
            2 -> 0xFFC7835B.toInt() to 0xFFEDB68C.toInt()
            else -> 0xFFD69672.toInt() to 0xFFF5C19E.toInt()
        }
        shader = LinearGradient(
            x(0.5f), y(0.59f), x(0.5f), y(0.74f),
            topCol, botCol, Shader.TileMode.CLAMP
        )
    }

    // 双耳
    private val leftEarRect = RectF(x(0.245f), y(0.425f), x(0.320f), y(0.530f))
    private val rightEarRect = RectF(x(0.680f), y(0.425f), x(0.755f), y(0.530f))
    private val earPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = when (styleIndex) {
            1 -> 0xFFF2BC9B.toInt()
            2 -> 0xFFE3AA80.toInt()
            else -> 0xFFECB692.toInt()
        }
    }
    private val leftInnerEarRect = RectF(x(0.265f), y(0.448f), x(0.302f), y(0.506f))
    private val rightInnerEarRect = RectF(x(0.698f), y(0.448f), x(0.735f), y(0.506f))
    private val innerEarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = when (styleIndex) {
            1 -> 0xFFDC9E7B.toInt()
            2 -> 0xFFC98B62.toInt()
            else -> 0xFFD69672.toInt()
        }
    }

    // 极简奶白珍珠耳钉与发夹共用画笔（styleIndex == 0）
    private val pearlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFBF7.toInt()
    }
    private val pearlRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.006f)
        color = 0xFFE2D9E5.toInt()
    }
    private val leftEarPearlX = x(0.285f)
    private val rightEarPearlX = x(0.715f)
    private val earPearlY = y(0.526f)
    private val earPearlRadius = d(0.017f)

    // 立体脸型（柔和苹果脸廓）
    private val facePath = Path().apply {
        moveTo(x(0.295f), y(0.405f))
        cubicTo(x(0.295f), y(0.225f), x(0.705f), y(0.225f), x(0.705f), y(0.405f))
        cubicTo(x(0.708f), y(0.560f), x(0.635f), y(0.672f), x(0.500f), y(0.675f))
        cubicTo(x(0.365f), y(0.672f), x(0.292f), y(0.560f), x(0.295f), y(0.405f))
        close()
    }
    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val colors = when (styleIndex) {
            1 -> intArrayOf(0xFFFFF2E6.toInt(), 0xFFFAD0B4.toInt(), 0xFFE6AD8B.toInt())
            2 -> intArrayOf(0xFFFDE3CA.toInt(), 0xFFEEB98F.toInt(), 0xFFD49267.toInt())
            else -> intArrayOf(0xFFFFEAD5.toInt(), 0xFFF7C6A3.toInt(), 0xFFE2A47E.toInt())
        }
        shader = RadialGradient(
            x(0.44f), y(0.38f), d(0.30f),
            colors, floatArrayOf(0f, 0.68f, 1f), Shader.TileMode.CLAMP
        )
    }

    // 发际柔影（额头下投影）
    private val browShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x168B4513
    }
    private val browShadowPath = Path().apply {
        moveTo(x(0.305f), y(0.355f))
        quadTo(x(0.50f), y(0.325f), x(0.695f), y(0.355f))
        quadTo(x(0.50f), y(0.385f), x(0.305f), y(0.355f))
        close()
    }

    // 头发 / 帽子路径
    private val backHairPath = Path().apply {
        when (styleIndex) {
            1 -> {
                // 清爽侧分微卷背发轮廓
                moveTo(x(0.28f), y(0.44f))
                cubicTo(x(0.25f), y(0.26f), x(0.36f), y(0.18f), x(0.51f), y(0.185f))
                cubicTo(x(0.67f), y(0.185f), x(0.75f), y(0.28f), x(0.72f), y(0.44f))
                close()
            }
            2 -> {
                // 反戴棒球帽时露出两侧鬓角碎发
                moveTo(x(0.288f), y(0.43f))
                cubicTo(x(0.282f), y(0.35f), x(0.33f), y(0.31f), x(0.40f), y(0.33f))
                lineTo(x(0.35f), y(0.37f))
                close()
            }
            else -> {
                // 中长微卷披肩发背层（深栗棕暖黑）
                moveTo(x(0.240f), y(0.840f))
                cubicTo(x(0.185f), y(0.650f), x(0.205f), y(0.320f), x(0.320f), y(0.210f))
                cubicTo(x(0.415f), y(0.155f), x(0.585f), y(0.155f), x(0.680f), y(0.210f))
                cubicTo(x(0.795f), y(0.320f), x(0.815f), y(0.650f), x(0.760f), y(0.840f))
                cubicTo(x(0.732f), y(0.885f), x(0.682f), y(0.868f), x(0.678f), y(0.785f))
                lineTo(x(0.322f), y(0.785f))
                cubicTo(x(0.318f), y(0.868f), x(0.268f), y(0.885f), x(0.240f), y(0.840f))
                close()
            }
        }
    }

    // 垂落至双肩前侧的微卷发束（styleIndex == 0）
    private val leftShoulderHairPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.260f), y(0.455f))
            cubicTo(x(0.222f), y(0.600f), x(0.218f), y(0.760f), x(0.258f), y(0.862f))
            cubicTo(x(0.282f), y(0.905f), x(0.335f), y(0.885f), x(0.328f), y(0.810f))
            cubicTo(x(0.318f), y(0.715f), x(0.315f), y(0.595f), x(0.305f), y(0.485f))
            close()
        }
    }
    private val rightShoulderHairPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.740f), y(0.455f))
            cubicTo(x(0.778f), y(0.600f), x(0.782f), y(0.760f), x(0.742f), y(0.862f))
            cubicTo(x(0.718f), y(0.905f), x(0.665f), y(0.885f), x(0.672f), y(0.810f))
            cubicTo(x(0.682f), y(0.715f), x(0.685f), y(0.595f), x(0.695f), y(0.485f))
            close()
        }
    }

    private val frontHairPath = Path().apply {
        when (styleIndex) {
            1 -> {
                // 侧分微卷暖棕刘海
                moveTo(x(0.282f), y(0.432f))
                cubicTo(x(0.275f), y(0.265f), x(0.370f), y(0.190f), x(0.525f), y(0.190f))
                cubicTo(x(0.665f), y(0.195f), x(0.732f), y(0.285f), x(0.712f), y(0.430f))
                cubicTo(x(0.690f), y(0.365f), x(0.635f), y(0.325f), x(0.555f), y(0.338f))
                cubicTo(x(0.515f), y(0.345f), x(0.488f), y(0.312f), x(0.460f), y(0.328f))
                cubicTo(x(0.395f), y(0.362f), x(0.325f), y(0.360f), x(0.282f), y(0.432f))
                close()
            }
            2 -> {
                // 露出的前额碎发（配反戴棒球帽）
                moveTo(x(0.325f), y(0.362f))
                cubicTo(x(0.370f), y(0.315f), x(0.435f), y(0.322f), x(0.480f), y(0.352f))
                cubicTo(x(0.525f), y(0.318f), x(0.595f), y(0.318f), x(0.655f), y(0.358f))
                cubicTo(x(0.610f), y(0.290f), x(0.400f), y(0.285f), x(0.325f), y(0.362f))
                close()
            }
            else -> {
                // 轻盈对称法式八字侧分微卷刘海
                moveTo(x(0.262f), y(0.488f))
                cubicTo(x(0.252f), y(0.285f), x(0.345f), y(0.178f), x(0.500f), y(0.178f))
                cubicTo(x(0.655f), y(0.178f), x(0.748f), y(0.285f), x(0.738f), y(0.488f))
                cubicTo(x(0.710f), y(0.435f), x(0.688f), y(0.365f), x(0.625f), y(0.330f))
                cubicTo(x(0.570f), y(0.300f), x(0.525f), y(0.285f), x(0.500f), y(0.318f))
                cubicTo(x(0.475f), y(0.285f), x(0.430f), y(0.300f), x(0.375f), y(0.330f))
                cubicTo(x(0.312f), y(0.365f), x(0.290f), y(0.435f), x(0.262f), y(0.488f))
                close()
            }
        }
    }

    private val hairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val (topCol, botCol) = when (styleIndex) {
            1 -> 0xFF8C563E.toInt() to 0xFF4F2D1F.toInt()
            2 -> 0xFF27272A.toInt() to 0xFF18181B.toInt()
            else -> 0xFF3D2B24.toInt() to 0xFF2B1E1A.toInt()
        }
        shader = LinearGradient(
            x(0.38f), y(0.18f), x(0.58f), y(0.42f),
            topCol, botCol, Shader.TileMode.CLAMP
        )
    }

    private val hairHighlightPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.355f), y(0.240f))
            quadTo(x(0.435f), y(0.205f), x(0.495f), y(0.228f))
        } else {
            moveTo(x(0.37f), y(0.245f))
            quadTo(x(0.50f), y(0.208f), x(0.62f), y(0.248f))
        }
    }
    private val hairHighlightSecondaryPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.535f), y(0.220f))
            quadTo(x(0.615f), y(0.228f), x(0.675f), y(0.295f))
        }
    }
    private val hairHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.014f)
        strokeCap = Paint.Cap.ROUND
        color = 0x2EFFFFFF
    }
    // 右侧刘海发际双珠小发夹（styleIndex == 0）
    private val hairpinBead1X = x(0.622f)
    private val hairpinBead1Y = y(0.300f)
    private val hairpinBead2X = x(0.652f)
    private val hairpinBead2Y = y(0.320f)
    private val hairpinRadius = d(0.016f)

    // 潮流风反戴深靛蓝棒球帽（styleIndex == 2）
    private val capBrimPath = Path().apply {
        // 侧后伸出的反戴帽檐
        moveTo(x(0.66f), y(0.305f))
        cubicTo(x(0.79f), y(0.292f), x(0.84f), y(0.335f), x(0.77f), y(0.365f))
        cubicTo(x(0.72f), y(0.380f), x(0.68f), y(0.365f), x(0.66f), y(0.340f))
        close()
    }
    private val capBrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            x(0.66f), y(0.30f), x(0.82f), y(0.36f),
            0xFF1E1B4B.toInt(), 0xFF312E81.toInt(), Shader.TileMode.CLAMP
        )
    }
    private val capCrownPath = Path().apply {
        moveTo(x(0.280f), y(0.342f))
        cubicTo(x(0.278f), y(0.195f), x(0.385f), y(0.165f), x(0.500f), y(0.165f))
        cubicTo(x(0.618f), y(0.165f), x(0.722f), y(0.198f), x(0.718f), y(0.342f))
        cubicTo(x(0.640f), y(0.312f), x(0.585f), y(0.302f), x(0.565f), y(0.316f))
        cubicTo(x(0.545f), y(0.285f), x(0.455f), y(0.285f), x(0.435f), y(0.316f))
        cubicTo(x(0.415f), y(0.302f), x(0.360f), y(0.312f), x(0.280f), y(0.342f))
        close()
    }
    private val capCrownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            x(0.44f), y(0.22f), d(0.26f),
            intArrayOf(0xFF4338CA.toInt(), 0xFF312E81.toInt(), 0xFF1E1B4B.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    private val capButtonRect = RectF(x(0.482f), y(0.156f), x(0.518f), y(0.174f))
    private val capSeamLeft = Path().apply {
        moveTo(x(0.495f), y(0.174f))
        quadTo(x(0.405f), y(0.225f), x(0.365f), y(0.315f))
    }
    private val capSeamRight = Path().apply {
        moveTo(x(0.505f), y(0.174f))
        quadTo(x(0.595f), y(0.225f), x(0.635f), y(0.315f))
    }
    private val capSeamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.008f)
        color = 0x38A5B4FC
    }
    private val capStrapPath = Path().apply {
        moveTo(x(0.438f), y(0.308f))
        lineTo(x(0.562f), y(0.308f))
    }
    private val capStrapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.020f)
        strokeCap = Paint.Cap.ROUND
        color = 0xFF1E1B4B.toInt()
    }
    private val capBrimHighlight = Path().apply {
        moveTo(x(0.69f), y(0.312f))
        quadTo(x(0.78f), y(0.312f), x(0.79f), y(0.340f))
    }

    // 眉毛
    private val leftBrowPath = Path().apply {
        when (styleIndex) {
            2 -> {
                moveTo(x(0.368f), y(0.398f))
                quadTo(x(0.415f), y(0.372f), x(0.458f), y(0.388f))
            }
            1 -> {
                moveTo(x(0.368f), y(0.395f))
                quadTo(x(0.415f), y(0.380f), x(0.456f), y(0.393f))
            }
            else -> {
                // 纤细柔和柳叶弯眉
                moveTo(x(0.368f), y(0.394f))
                quadTo(x(0.414f), y(0.374f), x(0.456f), y(0.390f))
            }
        }
    }
    private val rightBrowPath = Path().apply {
        when (styleIndex) {
            2 -> {
                // 俏皮挑眉
                moveTo(x(0.542f), y(0.385f))
                quadTo(x(0.588f), y(0.352f), x(0.634f), y(0.380f))
            }
            1 -> {
                moveTo(x(0.544f), y(0.393f))
                quadTo(x(0.585f), y(0.380f), x(0.632f), y(0.395f))
            }
            else -> {
                // 纤细柔和柳叶弯眉
                moveTo(x(0.544f), y(0.390f))
                quadTo(x(0.586f), y(0.374f), x(0.632f), y(0.394f))
            }
        }
    }
    private val browPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = if (styleIndex == 0) d(0.015f) else d(0.020f)
        strokeCap = Paint.Cap.ROUND
        color = when (styleIndex) {
            1 -> 0xFF5D3726.toInt()
            2 -> 0xFF27272A.toInt()
            else -> 0xFF4A322B.toInt()
        }
    }

    // 眼睛与微翘小睫毛
    private val leftEyeRect = if (styleIndex == 0) {
        RectF(
            x(0.412f) - d(0.035f), y(0.445f) - d(0.039f),
            x(0.412f) + d(0.035f), y(0.445f) + d(0.039f)
        )
    } else {
        RectF(
            x(0.412f) - d(0.032f), y(0.445f) - d(0.036f),
            x(0.412f) + d(0.032f), y(0.445f) + d(0.036f)
        )
    }
    private val rightEyeRect = if (styleIndex == 0) {
        RectF(
            x(0.588f) - d(0.035f), y(0.445f) - d(0.039f),
            x(0.588f) + d(0.035f), y(0.445f) + d(0.039f)
        )
    } else {
        RectF(
            x(0.588f) - d(0.032f), y(0.445f) - d(0.036f),
            x(0.588f) + d(0.032f), y(0.445f) + d(0.036f)
        )
    }
    private val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1E1B18.toInt()
    }
    private val eyeCatchlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
    }
    private val lashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.011f)
        strokeCap = Paint.Cap.ROUND
        color = 0xFF1E1B18.toInt()
    }
    private val leftLashUpperPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.382f), y(0.430f))
            quadTo(x(0.365f), y(0.422f), x(0.356f), y(0.408f))
        }
    }
    private val leftLashLowerPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.379f), y(0.446f))
            quadTo(x(0.364f), y(0.444f), x(0.355f), y(0.434f))
        }
    }
    private val rightLashUpperPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.618f), y(0.430f))
            quadTo(x(0.635f), y(0.422f), x(0.644f), y(0.408f))
        }
    }
    private val rightLashLowerPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.621f), y(0.446f))
            quadTo(x(0.636f), y(0.444f), x(0.645f), y(0.434f))
        }
    }
    private val laughEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.024f)
        strokeCap = Paint.Cap.ROUND
        color = 0xFF2C1B15.toInt()
    }
    private val leftLaughEyePath = Path().apply {
        moveTo(x(0.375f), y(0.448f))
        quadTo(x(0.414f), y(0.415f), x(0.452f), y(0.448f))
    }
    private val rightLaughEyePath = Path().apply {
        moveTo(x(0.548f), y(0.448f))
        quadTo(x(0.586f), y(0.415f), x(0.625f), y(0.448f))
    }

    // 腮红
    private val leftBlushRect = RectF(x(0.326f), y(0.488f), x(0.402f), y(0.532f))
    private val rightBlushRect = RectF(x(0.598f), y(0.488f), x(0.674f), y(0.532f))
    private val blushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = when (styleIndex) {
            1 -> 0x52FB7185
            2 -> 0x2AF43F5E
            else -> 0x4DFDA4AF
        }
    }

    // 立体鼻梁阴影与鼻尖
    private val nosePath = Path().apply {
        moveTo(x(0.492f), y(0.455f))
        quadTo(x(0.480f), y(0.508f), x(0.500f), y(0.518f))
        quadTo(x(0.518f), y(0.516f), x(0.520f), y(0.506f))
    }
    private val nosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.015f)
        strokeCap = Paint.Cap.ROUND
        color = when (styleIndex) {
            1 -> 0x45B46A46
            2 -> 0x459A5532
            else -> 0x45A8603E
        }
    }

    // 微笑弧线
    private val mouthPath = Path().apply {
        when (styleIndex) {
            1 -> {
                // 阳光露齿元气笑
                moveTo(x(0.435f), y(0.558f))
                quadTo(x(0.500f), y(0.574f), x(0.565f), y(0.558f))
                quadTo(x(0.540f), y(0.610f), x(0.500f), y(0.610f))
                quadTo(x(0.460f), y(0.610f), x(0.435f), y(0.558f))
                close()
            }
            2 -> {
                // 酷感不对称自信微笑
                moveTo(x(0.448f), y(0.574f))
                quadTo(x(0.512f), y(0.602f), x(0.568f), y(0.554f))
            }
            else -> {
                // 珊瑚粉微笑唇（上唇微弧 + 下唇圆润微光）
                moveTo(x(0.446f), y(0.568f))
                quadTo(x(0.478f), y(0.558f), x(0.500f), y(0.566f))
                quadTo(x(0.522f), y(0.558f), x(0.554f), y(0.568f))
                quadTo(x(0.500f), y(0.608f), x(0.446f), y(0.568f))
                close()
            }
        }
    }
    private val lowerLipHighlightPath = Path().apply {
        if (styleIndex == 0) {
            moveTo(x(0.476f), y(0.583f))
            quadTo(x(0.500f), y(0.592f), x(0.524f), y(0.583f))
        }
    }
    private val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        when (styleIndex) {
            1 -> {
                style = Paint.Style.FILL
                color = 0xFFFFFFFF.toInt()
            }
            2 -> {
                style = Paint.Style.STROKE
                strokeWidth = d(0.019f)
                strokeCap = Paint.Cap.ROUND
                color = 0xFF8C3B2B.toInt()
            }
            else -> {
                style = Paint.Style.FILL
                color = 0xFFE16B7A.toInt()
            }
        }
    }
    private val lowerLipHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.009f)
        strokeCap = Paint.Cap.ROUND
        color = 0x66FFFFFF
    }
    private val mouthBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d(0.014f)
        strokeJoin = Paint.Join.ROUND
        color = 0xFFB85242.toInt()
    }

    fun draw(canvas: Canvas) {
        canvas.save()
        canvas.clipPath(clipPath)

        // 1. 100% 不透明径向渐变圆底 + 内高光弧
        canvas.drawCircle(cx, cy, radius, bgPaint)
        canvas.drawCircle(x(0.5f), y(0.84f), d(0.36f), bgFloorGlowPaint)
        canvas.drawArc(bgRimRect, 210f, 120f, false, bgRimPaint)

        // 2. 背层发丝
        canvas.drawPath(backHairPath, hairPaint)

        // 3. 服饰肩颈与领口
        canvas.drawPath(shoulderPath, shoulderPaint)
        if (styleIndex != 2) {
            canvas.drawRoundRect(neckRect, d(0.06f), d(0.06f), neckPaint)
        }
        canvas.drawPath(collarPath, collarPaint)

        // 4. 双耳 + 珍珠耳钉（女款） + 立体脸庞
        canvas.drawOval(leftEarRect, earPaint)
        canvas.drawOval(rightEarRect, earPaint)
        canvas.drawOval(leftInnerEarRect, innerEarPaint)
        canvas.drawOval(rightInnerEarRect, innerEarPaint)
        if (styleIndex == 0) {
            canvas.drawCircle(leftEarPearlX, earPearlY, earPearlRadius, pearlPaint)
            canvas.drawCircle(leftEarPearlX, earPearlY, earPearlRadius, pearlRimPaint)
            canvas.drawCircle(rightEarPearlX, earPearlY, earPearlRadius, pearlPaint)
            canvas.drawCircle(rightEarPearlX, earPearlY, earPearlRadius, pearlRimPaint)
        }
        canvas.drawPath(facePath, facePaint)
        canvas.drawPath(browShadowPath, browShadowPaint)

        // 5. 腮红 + 五官
        canvas.drawOval(leftBlushRect, blushPaint)
        canvas.drawOval(rightBlushRect, blushPaint)
        canvas.drawPath(leftBrowPath, browPaint)
        canvas.drawPath(rightBrowPath, browPaint)

        if (styleIndex == 1) {
            canvas.drawPath(leftLaughEyePath, laughEyePaint)
            canvas.drawPath(rightLaughEyePath, laughEyePaint)
        } else {
            canvas.drawOval(leftEyeRect, eyePaint)
            canvas.drawOval(rightEyeRect, eyePaint)
            if (styleIndex == 0) {
                canvas.drawPath(leftLashUpperPath, lashPaint)
                canvas.drawPath(leftLashLowerPath, lashPaint)
                canvas.drawPath(rightLashUpperPath, lashPaint)
                canvas.drawPath(rightLashLowerPath, lashPaint)
            }
            // 双高光点灵动眼神
            canvas.drawCircle(x(0.402f), y(0.432f), d(0.012f), eyeCatchlightPaint)
            canvas.drawCircle(x(0.422f), y(0.456f), d(0.006f), eyeCatchlightPaint)
            canvas.drawCircle(x(0.578f), y(0.432f), d(0.012f), eyeCatchlightPaint)
            canvas.drawCircle(x(0.598f), y(0.456f), d(0.006f), eyeCatchlightPaint)
        }

        canvas.drawPath(nosePath, nosePaint)
        canvas.drawPath(mouthPath, mouthPaint)
        if (styleIndex == 0) {
            canvas.drawPath(lowerLipHighlightPath, lowerLipHighlightPaint)
        } else if (styleIndex == 1) {
            canvas.drawPath(mouthPath, mouthBorderPaint)
        }

        // 6. 前层碎发 / 垂肩发束 / 反戴棒球帽 / 双珠发夹
        if (styleIndex == 0) {
            canvas.drawPath(leftShoulderHairPath, hairPaint)
            canvas.drawPath(rightShoulderHairPath, hairPaint)
        }
        canvas.drawPath(frontHairPath, hairPaint)
        if (styleIndex != 2) {
            canvas.drawPath(hairHighlightPath, hairHighlightPaint)
            if (styleIndex == 0) {
                canvas.drawPath(hairHighlightSecondaryPath, hairHighlightPaint)
                canvas.drawCircle(hairpinBead1X, hairpinBead1Y, hairpinRadius, pearlPaint)
                canvas.drawCircle(hairpinBead1X, hairpinBead1Y, hairpinRadius, pearlRimPaint)
                canvas.drawCircle(hairpinBead2X, hairpinBead2Y, hairpinRadius, pearlPaint)
                canvas.drawCircle(hairpinBead2X, hairpinBead2Y, hairpinRadius, pearlRimPaint)
            }
        } else {
            canvas.drawPath(capBrimPath, capBrimPaint)
            canvas.drawPath(capBrimHighlight, hairHighlightPaint)
            canvas.drawPath(capCrownPath, capCrownPaint)
            canvas.drawOval(capButtonRect, capBrimPaint)
            canvas.drawPath(capSeamLeft, capSeamPaint)
            canvas.drawPath(capSeamRight, capSeamPaint)
            canvas.drawPath(capStrapPath, capStrapPaint)
        }

        canvas.restore()
    }
}
