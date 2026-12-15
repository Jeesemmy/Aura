package com.example.wxxx

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.isActive
import kotlin.math.cos
import kotlin.math.sin

/**
 * 🌤️ 时间树全屏独立动态天气模式定义与持久化中枢
 */
enum class TreeWeatherMode {
    SUNNY,
    RAINY,
    SNOWY;

    companion object {
        private const val PREFS_NAME = "aura_prefs"
        private const val KEY_WEATHER_MODE = "tree_weather_mode"

        fun getSavedMode(context: Context): TreeWeatherMode {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val name = prefs.getString(KEY_WEATHER_MODE, SUNNY.name)
            return try {
                valueOf(name ?: SUNNY.name)
            } catch (e: Exception) {
                SUNNY
            }
        }

        fun saveMode(context: Context, mode: TreeWeatherMode) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_WEATHER_MODE, mode.name).apply()
        }
    }
}

/**
 * 🌟 天气模式响应式状态管理器（Compose 响应式驱动，单例实时通知）
 */
object TreeWeatherState {
    var currentMode by mutableStateOf(TreeWeatherMode.SUNNY)
        private set

    private var initialized = false

    fun init(context: Context) {
        if (!initialized) {
            currentMode = TreeWeatherMode.getSavedMode(context)
            initialized = true
        }
    }

    fun updateMode(context: Context, mode: TreeWeatherMode) {
        currentMode = mode
        TreeWeatherMode.saveMode(context, mode)
    }
}

private data class StarData(
    val xRatio: Float,
    val yRatio: Float,
    val radiusDp: Float,
    val freq: Float,
    val phase: Float,
    val isCross: Boolean
)

private data class RainDropData(
    val baseXRatio: Float,
    val speed: Float,
    val lenDp: Float,
    val strokeWidthDp: Float,
    val phaseOffset: Float,
    val layer: Int // 0=远景, 1=中景, 2=近景
)

private data class RippleData(
    val xRatio: Float,
    val yRatio: Float,
    val speed: Float,
    val phase: Float
)

private data class CloudData(
    val yRatio: Float,
    val scale: Float,
    val speed: Float,
    val offsetRatio: Float
)

private data class SnowFlakeData(
    val baseXRatio: Float,
    val speed: Float,
    val radiusDp: Float,
    val alphaMin: Float,
    val alphaMax: Float,
    val phaseOffset: Float,
    val swayAmpDp: Float,
    val swayFreq: Float,
    val rotSpeed: Float,
    val layer: Int // 0=远景, 1=中景, 2=前景
)

private class DistantLandscapePaths {
    var cachedWidth = -1f
    var cachedHeight = -1f
    var cachedStatusBarTopPx = -1f
    var cachedWeatherMode: TreeWeatherMode? = null
    var cachedIsDarkTheme: Boolean? = null
    private var cachedRoadColor: Color = Color.Unspecified

    val farSlopePath = Path()
    val nearSlopePath = Path()
    val roadPath = Path()
    var roadBrush: Brush = SolidColor(Color.Transparent)
    val subRoofPath = Path()
    val subSnowPath = Path()
    val mainRoofPath = Path()
    val fasciaPath = Path()
    val mainSnowPath = Path()

    var subWinGlowBrush: Brush? = null
    var winGlowBrush: Brush? = null

    fun updateIfNeeded(
        widthPx: Float,
        heightPx: Float,
        statusBarTopPx: Float,
        weatherMode: TreeWeatherMode,
        isDarkTheme: Boolean,
        isWindowLit: Boolean,
        windowGlowColor: Color,
        roadColor: Color,
        density: androidx.compose.ui.unit.Density
    ) {
        if (cachedWidth == widthPx &&
            cachedHeight == heightPx &&
            cachedStatusBarTopPx == statusBarTopPx &&
            cachedWeatherMode == weatherMode &&
            cachedIsDarkTheme == isDarkTheme &&
            cachedRoadColor == roadColor
        ) {
            return
        }
        cachedWidth = widthPx
        cachedHeight = heightPx
        cachedStatusBarTopPx = statusBarTopPx
        cachedWeatherMode = weatherMode
        cachedIsDarkTheme = isDarkTheme
        cachedRoadColor = roadColor

        with(density) {
            val treeBaseY = if (statusBarTopPx > 0f) {
                statusBarTopPx + 424.dp.toPx()
            } else {
                heightPx * 0.54f
            }

            // a. 远层缓坡 (Far Slope) - 延伸闭合至画布最底部
            farSlopePath.reset()
            farSlopePath.moveTo(0f, heightPx * 0.448f)
            farSlopePath.cubicTo(
                widthPx * 0.14f, heightPx * 0.432f,
                widthPx * 0.26f, heightPx * 0.412f,
                widthPx * 0.38f, heightPx * 0.412f
            )
            farSlopePath.cubicTo(
                widthPx * 0.54f, heightPx * 0.412f,
                widthPx * 0.74f, heightPx * 0.442f,
                widthPx, heightPx * 0.434f
            )
            farSlopePath.lineTo(widthPx, heightPx)
            farSlopePath.lineTo(0f, heightPx)
            farSlopePath.close()

            // b. 近层缓坡 (Near Slope) - 延伸覆盖至全屏画布最底部，作为全屏连续草坡基底
            nearSlopePath.reset()
            nearSlopePath.moveTo(0f, heightPx * 0.472f)
            nearSlopePath.cubicTo(
                widthPx * 0.16f, heightPx * 0.468f,
                widthPx * 0.32f, heightPx * 0.460f,
                widthPx * 0.48f, heightPx * 0.455f
            )
            nearSlopePath.cubicTo(
                widthPx * 0.62f, heightPx * 0.450f,
                widthPx * 0.74f, heightPx * 0.442f,
                widthPx * 0.82f, heightPx * 0.444f
            )
            nearSlopePath.cubicTo(
                widthPx * 0.90f, heightPx * 0.446f,
                widthPx * 0.96f, heightPx * 0.458f,
                widthPx, heightPx * 0.466f
            )
            nearSlopePath.lineTo(widthPx, heightPx)
            nearSlopePath.lineTo(0f, heightPx)
            nearSlopePath.close()

            // c. 两段连续平滑 S 型透视乡间小路 + 前景 Alpha 渐隐
            val startX = widthPx * 0.715f
            val startY = heightPx * 0.446f
            val startHalfW = 1.6.dp.toPx()

            val midX = widthPx * 0.475f
            val midY = (treeBaseY + 8.dp.toPx()).coerceAtLeast(heightPx * 0.55f)
            val midHalfW = 8.0.dp.toPx()

            val endX = widthPx * 0.635f
            val endY = (heightPx * 0.84f).coerceAtLeast(midY + heightPx * 0.16f)
            val endHalfW = 22.dp.toPx()

            val segSpanY = endY - midY
            roadPath.reset()
            roadPath.moveTo(startX - startHalfW, startY)
            roadPath.cubicTo(
                widthPx * 0.665f - 3.dp.toPx(), heightPx * 0.470f,
                widthPx * 0.520f - 6.dp.toPx(), midY - heightPx * 0.045f,
                midX - midHalfW, midY
            )
            roadPath.cubicTo(
                widthPx * 0.415f - 10.dp.toPx(), midY + segSpanY * 0.36f,
                widthPx * 0.525f - 18.dp.toPx(), midY + segSpanY * 0.74f,
                endX - endHalfW, endY
            )
            roadPath.lineTo(endX + endHalfW, endY)
            roadPath.cubicTo(
                widthPx * 0.525f + 18.dp.toPx(), midY + segSpanY * 0.74f,
                widthPx * 0.415f + 10.dp.toPx(), midY + segSpanY * 0.36f,
                midX + midHalfW, midY
            )
            roadPath.cubicTo(
                widthPx * 0.520f + 6.dp.toPx(), midY - heightPx * 0.045f,
                widthPx * 0.665f + 3.dp.toPx(), heightPx * 0.470f,
                startX + startHalfW, startY
            )
            roadPath.close()

            roadBrush = Brush.verticalGradient(
                0.0f to roadColor,
                0.48f to roadColor,
                0.78f to roadColor.copy(alpha = 0.36f),
                1.0f to roadColor.copy(alpha = 0.0f),
                startY = midY,
                endY = endY
            )

            // d. 右侧乡间小屋群 (Cottage Group)
            val groundY = heightPx * 0.445f
            val mainWallLeft = widthPx * 0.702f
            val mainWallW = 34.dp.toPx()
            val mainWallH = 22.dp.toPx()
            val mainWallTop = groundY - mainWallH

            val subWallW = 19.dp.toPx()
            val subWallH = 15.dp.toPx()
            val subWallLeft = mainWallLeft - 14.dp.toPx()
            val subWallTop = groundY - subWallH

            val subRoofPeakX = subWallLeft + subWallW * 0.48f
            val subRoofPeakY = subWallTop - 8.dp.toPx()

            subRoofPath.reset()
            subRoofPath.moveTo(subRoofPeakX, subRoofPeakY)
            subRoofPath.lineTo(subWallLeft + subWallW + 2.dp.toPx(), subWallTop + 1.2.dp.toPx())
            subRoofPath.lineTo(subWallLeft - 2.5.dp.toPx(), subWallTop + 1.2.dp.toPx())
            subRoofPath.close()

            if (weatherMode == TreeWeatherMode.SNOWY) {
                subSnowPath.reset()
                subSnowPath.moveTo(subRoofPeakX, subRoofPeakY - 1.8.dp.toPx())
                subSnowPath.lineTo(subWallLeft + subWallW + 2.5.dp.toPx(), subWallTop + 0.2.dp.toPx())
                subSnowPath.quadraticTo(
                    subRoofPeakX, subRoofPeakY + 3.0.dp.toPx(),
                    subWallLeft - 3.0.dp.toPx(), subWallTop + 0.2.dp.toPx()
                )
                subSnowPath.close()
            }

            val ridgeX = mainWallLeft + mainWallW * 0.48f
            val ridgeY = mainWallTop - 12.5.dp.toPx()
            val leftEaveX = mainWallLeft - 3.8.dp.toPx()
            val leftEaveY = mainWallTop + 2.dp.toPx()
            val rightEaveX = mainWallLeft + mainWallW + 3.8.dp.toPx()
            val rightEaveY = mainWallTop + 2.dp.toPx()

            mainRoofPath.reset()
            mainRoofPath.moveTo(ridgeX, ridgeY)
            mainRoofPath.lineTo(rightEaveX, rightEaveY)
            mainRoofPath.lineTo(leftEaveX, leftEaveY)
            mainRoofPath.close()

            fasciaPath.reset()
            fasciaPath.moveTo(leftEaveX, leftEaveY)
            fasciaPath.lineTo(ridgeX, ridgeY - 0.8.dp.toPx())
            fasciaPath.lineTo(rightEaveX, rightEaveY)
            fasciaPath.lineTo(rightEaveX, rightEaveY + 1.8.dp.toPx())
            fasciaPath.lineTo(ridgeX, ridgeY + 0.8.dp.toPx())
            fasciaPath.lineTo(leftEaveX, leftEaveY + 1.8.dp.toPx())
            fasciaPath.close()

            if (weatherMode == TreeWeatherMode.SNOWY) {
                mainSnowPath.reset()
                mainSnowPath.moveTo(ridgeX, ridgeY - 2.2.dp.toPx())
                mainSnowPath.lineTo(rightEaveX + 1.5.dp.toPx(), rightEaveY + 0.5.dp.toPx())
                mainSnowPath.cubicTo(
                    ridgeX + mainWallW * 0.25f, rightEaveY - 2.5.dp.toPx(),
                    ridgeX - mainWallW * 0.15f, ridgeY + 3.5.dp.toPx(),
                    leftEaveX - 1.5.dp.toPx(), leftEaveY + 0.5.dp.toPx()
                )
                mainSnowPath.close()
            }

            if (isWindowLit) {
                val subWinX = subWallLeft + 5.5.dp.toPx()
                val subWinY = subWallTop + 3.5.dp.toPx()
                val subWinSize = 4.2.dp.toPx()
                subWinGlowBrush = Brush.radialGradient(
                    colors = listOf(windowGlowColor, Color.Transparent),
                    center = Offset(subWinX + subWinSize / 2f, subWinY + subWinSize / 2f),
                    radius = 9.dp.toPx()
                )

                val winW = 8.8.dp.toPx()
                val winH = 8.8.dp.toPx()
                val winLeft = mainWallLeft + mainWallW - 14.dp.toPx()
                val winTop = mainWallTop + 5.5.dp.toPx()
                winGlowBrush = Brush.radialGradient(
                    colors = listOf(windowGlowColor, Color.Transparent),
                    center = Offset(winLeft + winW / 2f, winTop + winH / 2f),
                    radius = 16.dp.toPx()
                )
            } else {
                subWinGlowBrush = null
                winGlowBrush = null
            }
        }
    }
}

/**
 * 🌌 [Tab 2 独立全屏动态天气背景组件]
 * 1. 铺满全屏 Edge-to-Edge，覆盖状态栏与底部导航栏；
 * 2. 支持 晴天 (SUNNY)、雨天 (RAINY) 与 雪天 (SNOWY)；
 * 3. 完整适配 白天（浅色模式）与 晚上（深色模式）共 6 套动态场景。
 */
@Composable
fun TreeWeatherBackground(
    weatherMode: TreeWeatherMode,
    isDarkTheme: Boolean,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isLifecycleResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 帧率无关时间累加器（受 isPaused 与生命周期双重门控：切离 Tab 2、被二级页遮挡或退至后台时彻底挂起，零空转耗电）
    var weatherAnimTimeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPaused, isLifecycleResumed) {
        if (!isPaused && isLifecycleResumed) {
            var lastNanos = 0L
            while (isActive) {
                withFrameNanos { frameTimeNanos ->
                    if (lastNanos != 0L) {
                        val dt = ((frameTimeNanos - lastNanos) * 1e-9f).coerceIn(0f, 0.05f)
                        weatherAnimTimeSec += dt
                    }
                    lastNanos = frameTimeNanos
                }
            }
        }
    }

    // 🌟 预分配可复用 Path 与集合缓冲，杜绝 120Hz DrawScope 内逐帧分配
    val landscapePaths = remember { DistantLandscapePaths() }
    val reusableMoonPath = remember { Path() }
    val reusableMaskPath = remember { Path() }
    val reusableCrescentPath = remember { Path() }
    val reusableMainBoltPath = remember { Path() }
    val reusableBranchBoltPath1 = remember { Path() }
    val reusableBranchBoltPath2 = remember { Path() }
    val reusableBoltPoints = remember { ArrayList<Offset>(12) }
    val reusableBranchPaths = remember { ArrayList<Path>(2) }
    val reusableSnowflakePath = remember { Path() }

    // 🌟 预分配 3 景深层雨丝标准渐变 Brush，彻底消除 120Hz DrawScope 内逐帧 6,240 次 Native Shader 重建
    val rainBrushes = remember(density, isDarkTheme) {
        val sin12 = 0.2079f
        val cos12 = 0.9781f
        List(3) { layer ->
            val layerAlpha = when (layer) {
                0 -> if (isDarkTheme) 0.18f else 0.20f
                1 -> if (isDarkTheme) 0.32f else 0.35f
                else -> if (isDarkTheme) 0.48f else 0.52f
            }
            val stdLenPx = with(density) {
                when (layer) {
                    0 -> 14f.dp.toPx()
                    1 -> 21f.dp.toPx()
                    else -> 28.5f.dp.toPx()
                }
            }
            val endOffset = Offset(stdLenPx * sin12, stdLenPx * cos12)
            if (isDarkTheme) {
                Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF93C5FD).copy(alpha = layerAlpha * 0.6f),
                        Color(0xFFF0F9FF).copy(alpha = layerAlpha)
                    ),
                    start = Offset.Zero,
                    end = endOffset
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF94A3B8).copy(alpha = layerAlpha * 0.55f),
                        Color(0xFFFFFFFF).copy(alpha = layerAlpha)
                    ),
                    start = Offset.Zero,
                    end = endOffset
                )
            }
        }
    }

    // 静态固定生成的星星数据集 (22 颗，深色晴夜专用)
    val stars = remember {
        listOf(
            StarData(0.08f, 0.05f, 1.4f, 1.2f, 0.5f, false),
            StarData(0.18f, 0.09f, 2.0f, 0.8f, 1.8f, true),
            StarData(0.31f, 0.04f, 1.2f, 1.6f, 3.2f, false),
            StarData(0.42f, 0.11f, 1.8f, 1.0f, 0.2f, false),
            StarData(0.55f, 0.06f, 1.5f, 1.4f, 4.1f, false),
            StarData(0.68f, 0.13f, 2.2f, 0.7f, 2.5f, true),
            StarData(0.79f, 0.07f, 1.3f, 1.3f, 5.0f, false),
            StarData(0.91f, 0.12f, 1.9f, 0.9f, 1.1f, false),
            StarData(0.12f, 0.19f, 1.3f, 1.5f, 2.9f, false),
            StarData(0.25f, 0.23f, 2.1f, 0.8f, 0.7f, true),
            StarData(0.38f, 0.17f, 1.4f, 1.1f, 3.8f, false),
            StarData(0.50f, 0.22f, 1.2f, 1.7f, 1.4f, false),
            StarData(0.62f, 0.18f, 1.8f, 1.0f, 4.6f, false),
            StarData(0.74f, 0.25f, 1.5f, 1.3f, 2.1f, false),
            StarData(0.88f, 0.20f, 2.0f, 0.8f, 5.8f, true),
            StarData(0.06f, 0.32f, 1.2f, 1.4f, 3.4f, false),
            StarData(0.20f, 0.36f, 1.6f, 0.9f, 0.9f, false),
            StarData(0.34f, 0.30f, 1.3f, 1.2f, 4.3f, false),
            StarData(0.66f, 0.33f, 1.5f, 1.1f, 1.7f, false),
            StarData(0.82f, 0.38f, 1.4f, 1.5f, 3.1f, false),
            StarData(0.94f, 0.29f, 1.7f, 1.0f, 0.4f, false),
            StarData(0.48f, 0.35f, 1.3f, 1.3f, 2.7f, false)
        )
    }

    // 静态固定生成的雨滴数据集 (52 根：远景 18 根、中景 18 根、近景 16 根)
    val rainDrops = remember {
        val list = mutableListOf<RainDropData>()
        val rand = kotlin.random.Random(1024)
        // Layer 0: 远景 18 根 (较短、较细、较慢)
        for (i in 0 until 18) {
            list.add(
                RainDropData(
                    baseXRatio = rand.nextFloat(),
                    speed = 0.85f + rand.nextFloat() * 0.30f,
                    lenDp = 12f + rand.nextFloat() * 4f,
                    strokeWidthDp = 0.8f,
                    phaseOffset = rand.nextFloat(),
                    layer = 0
                )
            )
        }
        // Layer 1: 中景 18 根 (适中)
        for (i in 0 until 18) {
            list.add(
                RainDropData(
                    baseXRatio = rand.nextFloat(),
                    speed = 1.20f + rand.nextFloat() * 0.35f,
                    lenDp = 18f + rand.nextFloat() * 6f,
                    strokeWidthDp = 1.1f,
                    phaseOffset = rand.nextFloat(),
                    layer = 1
                )
            )
        }
        // Layer 2: 近景 16 根 (较长、较粗、较快)
        for (i in 0 until 16) {
            list.add(
                RainDropData(
                    baseXRatio = rand.nextFloat(),
                    speed = 1.60f + rand.nextFloat() * 0.45f,
                    lenDp = 25f + rand.nextFloat() * 7f,
                    strokeWidthDp = 1.4f,
                    phaseOffset = rand.nextFloat(),
                    layer = 2
                )
            )
        }
        list
    }

    // 静态固定生成的地面涟漪数据集 (5 处位于树干根部地面 0.48H..0.53H 区域)
    val ripples = remember {
        listOf(
            RippleData(xRatio = 0.22f, yRatio = 0.495f, speed = 0.95f, phase = 0.12f),
            RippleData(xRatio = 0.38f, yRatio = 0.520f, speed = 1.10f, phase = 0.45f),
            RippleData(xRatio = 0.54f, yRatio = 0.488f, speed = 0.85f, phase = 0.78f),
            RippleData(xRatio = 0.68f, yRatio = 0.515f, speed = 1.05f, phase = 0.28f),
            RippleData(xRatio = 0.82f, yRatio = 0.505f, speed = 0.90f, phase = 0.62f)
        )
    }

    // 静态固定生成的流云数据集 (3 朵)
    val clouds = remember {
        listOf(
            CloudData(yRatio = 0.08f, scale = 1.0f, speed = 0.012f, offsetRatio = 0.10f),
            CloudData(yRatio = 0.16f, scale = 0.82f, speed = 0.008f, offsetRatio = 0.60f),
            CloudData(yRatio = 0.23f, scale = 1.15f, speed = 0.015f, offsetRatio = 0.35f)
        )
    }

    // 静态固定生成的雪花数据集 (共 50 颗：远景 22 颗、中景 20 颗、前景 8 颗精致 6 瓣雪花晶体)
    val snowFlakes = remember {
        val list = mutableListOf<SnowFlakeData>()
        val rand = kotlin.random.Random(20261121)
        // Layer 0: 远景 22 颗 (细小半透明柔白圆点 1.5.dp ~ 2.2.dp，alpha 0.30f ~ 0.50f，缓慢垂直飘落)
        for (i in 0 until 22) {
            list.add(
                SnowFlakeData(
                    baseXRatio = rand.nextFloat(),
                    speed = 0.55f + rand.nextFloat() * 0.20f,
                    radiusDp = 1.5f + rand.nextFloat() * 0.7f,
                    alphaMin = 0.30f,
                    alphaMax = 0.50f,
                    phaseOffset = rand.nextFloat(),
                    swayAmpDp = 0f,
                    swayFreq = 0f,
                    rotSpeed = 0f,
                    layer = 0
                )
            )
        }
        // Layer 1: 中景 20 颗 (中等雪点 2.5.dp ~ 3.5.dp，alpha 0.65f ~ 0.85f，随时间做柔和正弦水平摆动飘落)
        for (i in 0 until 20) {
            list.add(
                SnowFlakeData(
                    baseXRatio = rand.nextFloat(),
                    speed = 0.80f + rand.nextFloat() * 0.25f,
                    radiusDp = 2.5f + rand.nextFloat() * 1.0f,
                    alphaMin = 0.65f,
                    alphaMax = 0.85f,
                    phaseOffset = rand.nextFloat(),
                    swayAmpDp = 8f + rand.nextFloat() * 8f,
                    swayFreq = 1.0f + rand.nextFloat() * 0.8f,
                    rotSpeed = 0f,
                    layer = 1
                )
            )
        }
        // Layer 2: 前景 8 颗 (稍大的 6 瓣精致雪花晶体 4.5.dp ~ 6.0.dp，缓慢自转并随微风斜向轻舞)
        for (i in 0 until 8) {
            list.add(
                SnowFlakeData(
                    baseXRatio = rand.nextFloat(),
                    speed = 1.05f + rand.nextFloat() * 0.30f,
                    radiusDp = 4.5f + rand.nextFloat() * 1.5f,
                    alphaMin = 0.80f,
                    alphaMax = 0.95f,
                    phaseOffset = rand.nextFloat(),
                    swayAmpDp = 14f + rand.nextFloat() * 10f,
                    swayFreq = 0.8f + rand.nextFloat() * 0.6f,
                    rotSpeed = (if (rand.nextBoolean()) 1f else -1f) * (30f + rand.nextFloat() * 50f),
                    layer = 2
                )
            )
        }
        list
    }

    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()

    Box(modifier = modifier.fillMaxSize()) {
        // 1. 底层天空渐变与动态天象（通过 drawWithCache 缓存全部 Brush，120Hz 绘制帧内零临时对象分配）
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val widthPx = size.width
                    val heightPx = size.height
                    val lightningOuterMainStroke = Stroke(
                        width = 5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val lightningOuterBranchStroke = Stroke(
                        width = 2.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val lightningInnerMainStroke = Stroke(
                        width = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val lightningInnerBranchStroke = Stroke(
                        width = 1.0.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )

                    val skyBrush = when (weatherMode) {
                        TreeWeatherMode.SUNNY -> if (isDarkTheme) {
                            Brush.verticalGradient(
                                listOf(Color(0xFF0B132B), Color(0xFF14213D), Color(0xFF111827))
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(Color(0xFFDCEEFF), Color(0xFFEEF7FF), Color(0xFFF8FBFF))
                            )
                        }
                        TreeWeatherMode.RAINY -> if (isDarkTheme) {
                            Brush.verticalGradient(
                                listOf(Color(0xFF090D16), Color(0xFF131B2E), Color(0xFF0F172A))
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(Color(0xFFCBD5E1), Color(0xFFE2E8F0), Color(0xFFF1F5F9))
                            )
                        }
                        TreeWeatherMode.SNOWY -> if (isDarkTheme) {
                            Brush.verticalGradient(
                                listOf(Color(0xFF0B1522), Color(0xFF132234))
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(Color(0xFFDCE8F2), Color(0xFFF4F8FB))
                            )
                        }
                    }

                    val celestialCenter = Offset(widthPx * 0.82f, heightPx * 0.12f)
                    val outerHaloBaseRadius = 120.dp.toPx()
                    val coronaBaseRadius = 45.dp.toPx()
                    val coreRadius = 22.dp.toPx()
                    val flare1Center = Offset(celestialCenter.x - 38.dp.toPx(), celestialCenter.y + 26.dp.toPx())
                    val flare1Radius = 8.dp.toPx()
                    val flare2Center = Offset(celestialCenter.x - 70.dp.toPx(), celestialCenter.y + 48.dp.toPx())
                    val flare2Radius = 13.dp.toPx()

                    val sunOuterHaloBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFE082).copy(alpha = 0.24f),
                            Color(0xFFFFECB3).copy(alpha = 0.14f),
                            Color(0xFFFFF8E1).copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset.Zero,
                        radius = outerHaloBaseRadius
                    )
                    val sunCoronaBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFF59D).copy(alpha = 0.55f),
                            Color(0xFFFDE68A).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset.Zero,
                        radius = coronaBaseRadius
                    )
                    val sunCoreBrush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFFFFFFFF),
                            0.55f to Color(0xFFFFF3B0),
                            0.88f to Color(0xFFFCD34D).copy(alpha = 0.85f),
                            1.0f to Color(0xFFFCD34D).copy(alpha = 0.0f)
                        ),
                        center = celestialCenter,
                        radius = coreRadius
                    )
                    val sunRayLengths = FloatArray(9) { i -> (85f + (i % 3) * 10f).dp.toPx() }
                    val sunRayStrokes = FloatArray(9) { i -> (20f + (i % 3) * 4f).dp.toPx() }
                    val sunRayBrushes = Array(9) { i ->
                        val rayAlpha = 0.09f + (i % 2) * 0.03f
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFE082).copy(alpha = rayAlpha),
                                Color(0xFFFFF3B0).copy(alpha = rayAlpha * 0.5f),
                                Color.Transparent
                            ),
                            start = Offset.Zero,
                            end = Offset(sunRayLengths[i], 0f)
                        )
                    }
                    val flare1Brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF).copy(alpha = 0.10f), Color.Transparent),
                        center = flare1Center,
                        radius = flare1Radius
                    )
                    val flare2Brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFBEB).copy(alpha = 0.06f), Color.Transparent),
                        center = flare2Center,
                        radius = flare2Radius
                    )

                    val sunnyNightMoonGlowRadius = 70.dp.toPx()
                    val sunnyNightMoonGlowBrush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFEF3C7).copy(alpha = 0.18f),
                            Color(0xFFFEF3C7).copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = celestialCenter,
                        radius = sunnyNightMoonGlowRadius
                    )

                    val snowyNightMoonGlowRadius = 65.dp.toPx()
                    val snowyNightMoonGlowBrush = Brush.radialGradient(
                        listOf(
                            Color(0xFFE0F2FE).copy(alpha = 0.14f),
                            Color(0xFFE0F2FE).copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = celestialCenter,
                        radius = snowyNightMoonGlowRadius
                    )
                    val snowyDayOuterRadius = 90.dp.toPx()
                    val snowyDayOuterBrush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color(0xFFE0F2FE).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = celestialCenter,
                        radius = snowyDayOuterRadius
                    )
                    val snowyDayCoreRadius = 28.dp.toPx()
                    val snowyDayCoreBrush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.40f),
                            Color.Transparent
                        ),
                        center = celestialCenter,
                        radius = snowyDayCoreRadius
                    )

                    val skyGlowRadius = widthPx * 0.55f
                    val lightningSkyGlowBrush = Brush.radialGradient(
                        colors = if (isDarkTheme) {
                            listOf(
                                Color(0xFF93C5FD),
                                Color(0xFF93C5FD).copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        } else {
                            listOf(
                                Color(0xFFE0F2FE),
                                Color(0xFFE0F2FE).copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        },
                        center = Offset.Zero,
                        radius = skyGlowRadius.coerceAtLeast(1f)
                    )

                    onDrawBehind {
                        val t = weatherAnimTimeSec
                        val sunPulse = 0.95f + 0.10f * (0.5f - 0.5f * cos((t * (Math.PI / 5.0)).toFloat()))
                        val sunRayAngle = (t * 7.5f) % 360f

                        drawRect(brush = skyBrush)

                        when (weatherMode) {
                            TreeWeatherMode.SUNNY -> {
                                if (!isDarkTheme) {
                                    // a. 外层大气柔光散射晕
                                    translate(left = celestialCenter.x, top = celestialCenter.y) {
                                        scale(scale = sunPulse, pivot = Offset.Zero) {
                                            drawCircle(
                                                brush = sunOuterHaloBrush,
                                                radius = outerHaloBaseRadius,
                                                center = Offset.Zero
                                            )
                                        }
                                    }

                                    // b. 柔和丁达尔阳光射线
                                    for (i in 0 until 9) {
                                        rotate(degrees = sunRayAngle + i * 40f, pivot = celestialCenter) {
                                            translate(left = celestialCenter.x, top = celestialCenter.y) {
                                                drawLine(
                                                    brush = sunRayBrushes[i],
                                                    start = Offset.Zero,
                                                    end = Offset(sunRayLengths[i], 0f),
                                                    strokeWidth = sunRayStrokes[i],
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    }

                                    // c. 中层暖阳日冕
                                    translate(left = celestialCenter.x, top = celestialCenter.y) {
                                        scale(scale = sunPulse, pivot = Offset.Zero) {
                                            drawCircle(
                                                brush = sunCoronaBrush,
                                                radius = coronaBaseRadius,
                                                center = Offset.Zero
                                            )
                                        }
                                    }

                                    // d. 高亮日核
                                    drawCircle(
                                        brush = sunCoreBrush,
                                        radius = coreRadius,
                                        center = celestialCenter
                                    )

                                    // e. 镜头小炫光
                                    drawCircle(
                                        brush = flare1Brush,
                                        radius = flare1Radius,
                                        center = flare1Center
                                    )
                                    drawCircle(
                                        brush = flare2Brush,
                                        radius = flare2Radius,
                                        center = flare2Center
                                    )

                                    // f. 3 朵半透明白色流云在树冠后方缓慢水平飘移
                                    val totalW = widthPx + 180.dp.toPx()
                                    clouds.forEach { cloud ->
                                        val cloudProgress = (t * cloud.speed + cloud.offsetRatio) % 1.0f
                                        val cx = cloudProgress * totalW - 90.dp.toPx()
                                        val cy = heightPx * cloud.yRatio
                                        val s = cloud.scale
                                        val cloudAlpha = 0.46f

                                        drawOval(
                                            color = Color.White.copy(alpha = cloudAlpha),
                                            topLeft = Offset(cx - 36.dp.toPx() * s, cy - 10.dp.toPx() * s),
                                            size = Size(72.dp.toPx() * s, 22.dp.toPx() * s)
                                        )
                                        drawCircle(
                                            color = Color.White.copy(alpha = cloudAlpha),
                                            radius = 16.dp.toPx() * s,
                                            center = Offset(cx, cy - 6.dp.toPx() * s)
                                        )
                                        drawCircle(
                                            color = Color.White.copy(alpha = cloudAlpha),
                                            radius = 13.dp.toPx() * s,
                                            center = Offset(cx - 18.dp.toPx() * s, cy - 1.dp.toPx() * s)
                                        )
                                        drawCircle(
                                            color = Color.White.copy(alpha = cloudAlpha),
                                            radius = 14.dp.toPx() * s,
                                            center = Offset(cx + 20.dp.toPx() * s, cy - 2.dp.toPx() * s)
                                        )
                                    }
                                } else {
                                    // a. 浅金月晕
                                    drawCircle(
                                        brush = sunnyNightMoonGlowBrush,
                                        radius = sunnyNightMoonGlowRadius,
                                        center = celestialCenter
                                    )

                                    // b. 柔和月牙
                                    val moonR = 17.dp.toPx()
                                    reusableMoonPath.reset()
                                    reusableMoonPath.addOval(Rect(center = celestialCenter, radius = moonR))
                                    reusableMaskPath.reset()
                                    reusableMaskPath.addOval(
                                        Rect(
                                            center = Offset(celestialCenter.x + 7.5.dp.toPx(), celestialCenter.y - 4.dp.toPx()),
                                            radius = 15.dp.toPx()
                                        )
                                    )
                                    reusableCrescentPath.reset()
                                    reusableCrescentPath.op(reusableMoonPath, reusableMaskPath, PathOperation.Difference)
                                    drawPath(reusableCrescentPath, color = Color(0xFFFFFBEB))

                                    // c. 22 颗大小错落星辰明暗闪烁
                                    stars.forEach { star ->
                                        val sx = widthPx * star.xRatio
                                        val sy = heightPx * star.yRatio
                                        val starAlpha = 0.20f + 0.70f * (0.5f + 0.5f * sin((t * star.freq + star.phase).toDouble()).toFloat())
                                        val rPx = star.radiusDp.dp.toPx()

                                        drawCircle(
                                            color = Color(0xFFF8FAFC).copy(alpha = starAlpha),
                                            radius = rPx,
                                            center = Offset(sx, sy)
                                        )
                                        if (star.isCross) {
                                            val crossLen = rPx * 2.2f
                                            drawLine(
                                                color = Color.White.copy(alpha = starAlpha * 0.6f),
                                                start = Offset(sx - crossLen, sy),
                                                end = Offset(sx + crossLen, sy),
                                                strokeWidth = 0.8.dp.toPx()
                                            )
                                            drawLine(
                                                color = Color.White.copy(alpha = starAlpha * 0.6f),
                                                start = Offset(sx, sy - crossLen),
                                                end = Offset(sx, sy + crossLen),
                                                strokeWidth = 0.8.dp.toPx()
                                            )
                                        }
                                    }
                                }
                            }
                            TreeWeatherMode.RAINY -> {
                                val cyclePeriod = 7.5f
                                val strikeIndex = (t / cyclePeriod).toInt()
                                val localTime = t % cyclePeriod

                                val lightningIntensity = when {
                                    localTime in 0.60f..0.63f -> (localTime - 0.60f) / 0.03f
                                    localTime in 0.63f..0.74f -> 1.0f - (localTime - 0.63f) / 0.11f * 0.85f
                                    localTime in 0.74f..0.81f -> 0.15f - (localTime - 0.74f) / 0.07f * 0.05f
                                    localTime in 0.81f..0.85f -> 0.10f + (localTime - 0.81f) / 0.04f * 0.58f
                                    localTime in 0.85f..0.96f -> 0.68f - (localTime - 0.85f) / 0.11f * 0.46f
                                    localTime in 0.96f..1.12f -> 0.22f * (1.0f - (localTime - 0.96f) / 0.16f)
                                    else -> 0f
                                }.coerceIn(0f, 1f)

                                if (lightningIntensity > 0.005f) {
                                    val rng = kotlin.random.Random(strikeIndex * 7919L + 42L)
                                    val isLeft = (strikeIndex % 2 == 0)
                                    val startX = if (isLeft) {
                                        widthPx * (0.24f + (rng.nextFloat() - 0.5f) * 0.08f)
                                    } else {
                                        widthPx * (0.78f + (rng.nextFloat() - 0.5f) * 0.08f)
                                    }
                                    val startY = heightPx * 0.04f
                                    val endY = heightPx * (0.30f + rng.nextFloat() * 0.06f)
                                    val endX = startX + (if (isLeft) 1f else -1f) * widthPx * (0.04f + rng.nextFloat() * 0.06f)

                                    val glowAlpha = (if (isDarkTheme) 0.18f else 0.22f) * lightningIntensity
                                    translate(left = startX, top = startY) {
                                        drawCircle(
                                            brush = lightningSkyGlowBrush,
                                            center = Offset.Zero,
                                            radius = skyGlowRadius,
                                            alpha = glowAlpha
                                        )
                                    }

                                    val numSegments = 8
                                    reusableBoltPoints.clear()
                                    reusableBoltPoints.add(Offset(startX, startY))
                                    val dy = (endY - startY) / numSegments

                                    var branchStartPoint1: Offset? = null
                                    var branchStartPoint2: Offset? = null

                                    for (step in 1..numSegments) {
                                        val progress = step.toFloat() / numSegments
                                        val targetY = startY + progress * (endY - startY)
                                        val driftX = startX + progress * (endX - startX)
                                        val jitterX = (rng.nextFloat() - 0.5f) * 24.dp.toPx()
                                        val segX = (driftX + jitterX).coerceIn(0.06f * widthPx, 0.94f * widthPx)
                                        val pt = Offset(segX, targetY)
                                        reusableBoltPoints.add(pt)

                                        if (step == 4) branchStartPoint1 = pt
                                        if (step == 6) branchStartPoint2 = pt
                                    }

                                    val mainPath = reusableMainBoltPath.apply {
                                        reset()
                                        moveTo(reusableBoltPoints[0].x, reusableBoltPoints[0].y)
                                        for (i in 1 until reusableBoltPoints.size) {
                                            lineTo(reusableBoltPoints[i].x, reusableBoltPoints[i].y)
                                        }
                                    }

                                    reusableBranchPaths.clear()
                                    branchStartPoint1?.let { bStart ->
                                        val bPath1 = reusableBranchBoltPath1.apply {
                                            reset()
                                            moveTo(bStart.x, bStart.y)
                                            var bx = bStart.x
                                            var by = bStart.y
                                            for (bStep in 1..3) {
                                                val bdy = dy * 0.7f
                                                val bdx = (if (isLeft) 1f else -1f) * (10.dp + 12.dp * rng.nextFloat()).toPx()
                                                bx += bdx + (rng.nextFloat() - 0.5f) * 8.dp.toPx()
                                                by += bdy
                                                lineTo(bx, by)
                                            }
                                        }
                                        reusableBranchPaths.add(bPath1)
                                    }
                                    branchStartPoint2?.let { bStart2 ->
                                        val bPath2 = reusableBranchBoltPath2.apply {
                                            reset()
                                            moveTo(bStart2.x, bStart2.y)
                                            var bx2 = bStart2.x
                                            var by2 = bStart2.y
                                            for (bStep in 1..2) {
                                                val bdy2 = dy * 0.6f
                                                val bdx2 = (if (isLeft) -1f else 1f) * (8.dp + 8.dp * rng.nextFloat()).toPx()
                                                bx2 += bdx2
                                                by2 += bdy2
                                                lineTo(bx2, by2)
                                            }
                                        }
                                        reusableBranchPaths.add(bPath2)
                                    }

                                    val outerCoronaColor = if (isDarkTheme) {
                                        Color(0xFF60A5FA).copy(alpha = 0.55f * lightningIntensity)
                                    } else {
                                        Color(0xFF38BDF8).copy(alpha = 0.45f * lightningIntensity)
                                    }
                                    drawPath(
                                        path = mainPath,
                                        color = outerCoronaColor,
                                        style = lightningOuterMainStroke
                                    )
                                    reusableBranchPaths.forEach { bPath ->
                                        drawPath(
                                            path = bPath,
                                            color = outerCoronaColor.copy(alpha = outerCoronaColor.alpha * 0.85f),
                                            style = lightningOuterBranchStroke
                                        )
                                    }

                                    val innerCoreColor = Color.White.copy(alpha = 0.92f * lightningIntensity)
                                    drawPath(
                                        path = mainPath,
                                        color = innerCoreColor,
                                        style = lightningInnerMainStroke
                                    )
                                    reusableBranchPaths.forEach { bPath ->
                                        drawPath(
                                            path = bPath,
                                            color = innerCoreColor.copy(alpha = 0.82f * lightningIntensity),
                                            style = lightningInnerBranchStroke
                                        )
                                    }
                                }
                            }
                            TreeWeatherMode.SNOWY -> {
                                if (isDarkTheme) {
                                    drawCircle(
                                        brush = snowyNightMoonGlowBrush,
                                        radius = snowyNightMoonGlowRadius,
                                        center = celestialCenter
                                    )
                                    val moonR = 16.dp.toPx()
                                    reusableMoonPath.reset()
                                    reusableMoonPath.addOval(Rect(center = celestialCenter, radius = moonR))
                                    reusableMaskPath.reset()
                                    reusableMaskPath.addOval(
                                        Rect(
                                            center = Offset(celestialCenter.x + 7.dp.toPx(), celestialCenter.y - 3.5.dp.toPx()),
                                            radius = 14.dp.toPx()
                                        )
                                    )
                                    reusableCrescentPath.reset()
                                    reusableCrescentPath.op(reusableMoonPath, reusableMaskPath, PathOperation.Difference)
                                    drawPath(reusableCrescentPath, color = Color(0xFFF0F9FF))
                                } else {
                                    drawCircle(
                                        brush = snowyDayOuterBrush,
                                        radius = snowyDayOuterRadius,
                                        center = celestialCenter
                                    )
                                    drawCircle(
                                        brush = snowyDayCoreBrush,
                                        radius = snowyDayCoreRadius,
                                        center = celestialCenter
                                    )
                                }
                            }
                        }
                    }
                }
        )

        // 静态地貌图层（含远景缓坡、暖光小屋，复用预分配 landscapePaths 避免逐帧重建 Path）
        Canvas(modifier = Modifier.fillMaxSize()) {
            val animPhase = (weatherAnimTimeSec / 6.0f) * (2f * Math.PI.toFloat()) % (2f * Math.PI.toFloat())
            drawDistantLandscape(
                widthPx = size.width,
                heightPx = size.height,
                weatherMode = weatherMode,
                isDarkTheme = isDarkTheme,
                phase = animPhase,
                statusBarTopPx = statusBarTopPx,
                paths = landscapePaths
            )
        }

        // 3. 雨天动态雨幕与地面涟漪（置于远景之上、前景大树与挂牌之后，形成纵深立体感）
        if (weatherMode == TreeWeatherMode.RAINY) {
            val rainRippleStroke = remember(density) {
                Stroke(width = with(density) { 1.0.dp.toPx() })
            }
            val rainDropLensPx = remember(density, rainDrops) {
                FloatArray(rainDrops.size) { idx -> with(density) { rainDrops[idx].lenDp.dp.toPx() } }
            }
            val rainDropStrokesPx = remember(density, rainDrops) {
                FloatArray(rainDrops.size) { idx -> with(density) { rainDrops[idx].strokeWidthDp.dp.toPx() } }
            }
            val rainMargin40Px = remember(density) { with(density) { 40.dp.toPx() } }
            val rainMargin80Px = remember(density) { with(density) { 80.dp.toPx() } }
            val rainSplashRadiusPx = remember(density) { with(density) { 1.2.dp.toPx() } }
            val rippleBaseRadiusPx = remember(density) { with(density) { 2.dp.toPx() } }
            val rippleSpanRadiusPx = remember(density) { with(density) { 9.dp.toPx() } }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val widthPx = size.width
                val heightPx = size.height
                val t = weatherAnimTimeSec

                // b. 3 景深层 12° 微斜细雨幕 (sin(12°) ≈ 0.2079, cos(12°) ≈ 0.9781)
                // 下落范围：从屏幕上方越界处 (-0.10H) 全屏贯通下落至屏幕最底端 (1.10H)
                val sin12 = 0.2079f
                val cos12 = 0.9781f
                val tan12 = 0.2126f

                val startYOffset = -0.10f * heightPx
                val fallRange = 1.20f * heightPx // 全屏雨滴氛围贯通至最底端

                for (i in rainDrops.indices) {
                    val drop = rainDrops[i]
                    val dropProg = (t * drop.speed * 0.75f + drop.phaseOffset) % 1.0f
                    val headY = startYOffset + dropProg * fallRange
                    val vertDist = headY - startYOffset
                    val rawX = drop.baseXRatio * widthPx + vertDist * tan12
                    val headX = (rawX % (widthPx + rainMargin80Px)) - rainMargin40Px

                    val lenPx = rainDropLensPx[i]
                    val tailX = headX - lenPx * sin12
                    val tailY = headY - lenPx * cos12

                    val endOffset = Offset(lenPx * sin12, lenPx * cos12)
                    translate(left = tailX, top = tailY) {
                        drawLine(
                            brush = rainBrushes[drop.layer],
                            start = Offset.Zero,
                            end = endOffset,
                            strokeWidth = rainDropStrokesPx[i],
                            cap = StrokeCap.Round
                        )
                    }
                }

                // c. 时间树底部草地附近微缩雨滴扩散涟漪与落水花点 (5 处，0.48H..0.53H)
                val rippleBaseColor = if (isDarkTheme) Color(0xFF93C5FD) else Color(0xFF64748B)
                for (i in ripples.indices) {
                    val rip = ripples[i]
                    val ripProg = (t * rip.speed * 0.85f + rip.phase) % 1.0f
                    val rx = widthPx * rip.xRatio
                    val ry = heightPx * rip.yRatio
                    val rRadius = rippleBaseRadiusPx + rippleSpanRadiusPx * ripProg
                    val rW = rRadius * 2f
                    val rH = rW * 0.35f
                    val rAlpha = (1f - ripProg) * (if (isDarkTheme) 0.30f else 0.35f)

                    drawOval(
                        color = rippleBaseColor.copy(alpha = rAlpha),
                        topLeft = Offset(rx - rW / 2f, ry - rH / 2f),
                        size = Size(rW, rH),
                        style = rainRippleStroke
                    )

                    // 落点中心初始微小水花点 (在 ripProg 前 25% 出现并迅速淡出)
                    if (ripProg < 0.25f) {
                        val splashAlpha = (1f - ripProg / 0.25f) * (if (isDarkTheme) 0.35f else 0.40f)
                        drawCircle(
                            color = if (isDarkTheme) Color(0xFFE0F2FE).copy(alpha = splashAlpha) else Color.White.copy(alpha = splashAlpha),
                            radius = rainSplashRadiusPx,
                            center = Offset(rx, ry)
                        )
                    }
                }
            }
        }

        // 4. 雪天动态三层景深飘雪 (置于远景之上、前景大树与挂牌之后，形成纵深立体感)
        if (weatherMode == TreeWeatherMode.SNOWY) {
            val snowRadiiPx = remember(density, snowFlakes) {
                FloatArray(snowFlakes.size) { idx -> with(density) { snowFlakes[idx].radiusDp.dp.toPx() } }
            }
            val snowSwayAmpsPx = remember(density, snowFlakes) {
                FloatArray(snowFlakes.size) { idx -> with(density) { snowFlakes[idx].swayAmpDp.dp.toPx() } }
            }
            val snowDriftPx = remember(density) { with(density) { 32.dp.toPx() } }
            val snowMargin40Px = remember(density) { with(density) { 40.dp.toPx() } }
            val snowMargin20Px = remember(density) { with(density) { 20.dp.toPx() } }
            val snowCrystalStrokes = remember(density, snowFlakes) {
                Array(snowFlakes.size) { idx ->
                    val rPx = with(density) { snowFlakes[idx].radiusDp.dp.toPx() }
                    Stroke(
                        width = (rPx * 0.18f).coerceAtLeast(1.0f),
                        cap = StrokeCap.Round
                    )
                }
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val widthPx = size.width
                val heightPx = size.height
                val t = weatherAnimTimeSec

                val startYOffset = -0.10f * heightPx
                val fallRange = 1.20f * heightPx
                val snowBaseColor = if (isDarkTheme) Color(0xFFF0F9FF) else Color.White

                for (idx in snowFlakes.indices) {
                    val flake = snowFlakes[idx]
                    val flakeProg = (t * flake.speed * 0.16f + flake.phaseOffset) % 1.0f
                    val headY = startYOffset + flakeProg * fallRange
                    val swayX = if (flake.swayAmpDp > 0f) {
                        sin((t * flake.swayFreq + flake.phaseOffset * 6.28f).toDouble()).toFloat() * snowSwayAmpsPx[idx]
                    } else {
                        0f
                    }
                    val driftX = flakeProg * snowDriftPx
                    val rawX = flake.baseXRatio * widthPx + swayX + driftX
                    val headX = (rawX % (widthPx + snowMargin40Px)) - snowMargin20Px

                    val rPx = snowRadiiPx[idx]
                    val alpha = flake.alphaMin + (flake.alphaMax - flake.alphaMin) * (0.5f + 0.5f * sin((t * 2.2f + flake.phaseOffset * 6.28f).toDouble()).toFloat())

                    when (flake.layer) {
                        0 -> {
                            // 远景层 (22 颗)：细小半透明柔白圆点，缓慢垂直飘落
                            drawCircle(
                                color = snowBaseColor.copy(alpha = alpha.coerceIn(0.25f, 0.50f)),
                                radius = rPx,
                                center = Offset(headX, headY)
                            )
                        }
                        1 -> {
                            // 中景层 (20 颗)：中等雪点，随时间做柔和正弦水平摆动飘落
                            drawCircle(
                                color = snowBaseColor.copy(alpha = alpha.coerceIn(0.60f, 0.85f)),
                                radius = rPx,
                                center = Offset(headX, headY)
                            )
                        }
                        2 -> {
                            // 前景层 (8 颗)：稍大的 6 瓣精致雪花晶体，缓慢自转并随微风斜向轻舞
                            val rotDeg = (t * flake.rotSpeed + flake.phaseOffset * 360f) % 360f
                            drawSnowCrystal(
                                center = Offset(headX, headY),
                                radius = rPx,
                                rotationDeg = rotDeg,
                                color = snowBaseColor.copy(alpha = alpha.coerceIn(0.75f, 0.95f)),
                                path = reusableSnowflakePath,
                                stroke = snowCrystalStrokes[idx]
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 🏡 远景地景层矢量绘制（双层贝塞尔缓坡 + 右侧坡顶乡间小屋群 + 蜿蜒 S 形小路）
 * 草坡全屏贯通延展至最底端，与晴/雨天及浅/深色 4 套主题色板无缝联动
 */
private fun DrawScope.drawDistantLandscape(
    widthPx: Float,
    heightPx: Float,
    weatherMode: TreeWeatherMode,
    isDarkTheme: Boolean,
    phase: Float, // 远景整体微风摇摆相位（随三态天气切换速度 + 柔和微风起伏）
    statusBarTopPx: Float,
    paths: DistantLandscapePaths
) {
    // 色彩映射：6 套场景严格对齐规范
    val farSlopeColor: Color
    val nearSlopeColor: Color
    val roadColor: Color
    val roofColor: Color
    val roofTrimColor: Color
    val wallColor: Color
    val subWallColor: Color
    val subRoofColor: Color
    val chimneyColor: Color
    val doorColor: Color
    val doorKnobColor: Color
    val windowFrameColor: Color
    val windowColor: Color
    val windowGlowColor: Color
    val windowMuntinColor: Color
    val shrubColor1: Color
    val shrubColor2: Color
    val isWindowLit: Boolean

    when (weatherMode) {
        TreeWeatherMode.SUNNY -> {
            if (!isDarkTheme) {
                // 1. 晴天 + 白天 (Sunny Light)
                farSlopeColor = Color(0xFFE2F1E5)
                nearSlopeColor = Color(0xFFCFE8D5)
                roadColor = Color(0xFFF3E8D3)
                roofColor = Color(0xFFE69A83)
                roofTrimColor = Color(0xFFD4836C)
                wallColor = Color(0xFFFFFDF9)
                subWallColor = Color(0xFFF7F3EC)
                subRoofColor = Color(0xFFDB9079)
                chimneyColor = Color(0xFFC78370)
                doorColor = Color(0xFFC4A482)
                doorKnobColor = Color(0xFF8D7358)
                windowFrameColor = Color(0xFFE5DDD5)
                windowColor = Color(0xFFE0E7EC)
                windowGlowColor = Color.Transparent
                windowMuntinColor = Color(0xFFB5C4CE)
                shrubColor1 = Color(0xFFA3D9A5)
                shrubColor2 = Color(0xFF86C789)
                isWindowLit = false
            } else {
                // 2. 晴天 + 晚上 (Sunny Dark)
                farSlopeColor = Color(0xFF152523)
                nearSlopeColor = Color(0xFF1C312D)
                roadColor = Color(0xFF383531)
                roofColor = Color(0xFF754A41)
                roofTrimColor = Color(0xFF5E3932)
                wallColor = Color(0xFF2C3A47)
                subWallColor = Color(0xFF23303D)
                subRoofColor = Color(0xFF633D35)
                chimneyColor = Color(0xFF5A3932)
                doorColor = Color(0xFF242220)
                doorKnobColor = Color(0xFF785210)
                windowFrameColor = Color(0xFF3A4B59)
                windowColor = Color(0xFFFBBF24)
                windowGlowColor = Color(0xFFF59E0B).copy(alpha = 0.28f)
                windowMuntinColor = Color(0xFF785210)
                shrubColor1 = Color(0xFF132A22)
                shrubColor2 = Color(0xFF183329)
                isWindowLit = true
            }
        }
        TreeWeatherMode.RAINY -> {
            if (!isDarkTheme) {
                // 3. 雨天 + 白天 (Rainy Light)
                farSlopeColor = Color(0xFFC9DCE0)
                nearSlopeColor = Color(0xFFB5CCD1)
                roadColor = Color(0xFFD6D9D6)
                roofColor = Color(0xFF9A8382)
                roofTrimColor = Color(0xFF856F6E)
                wallColor = Color(0xFFE2E8F0)
                subWallColor = Color(0xFFD3DCE5)
                subRoofColor = Color(0xFF8D7776)
                chimneyColor = Color(0xFF82706F)
                doorColor = Color(0xFF948A85)
                doorKnobColor = Color(0xFF615854)
                windowFrameColor = Color(0xFFCBD5E1)
                windowColor = Color(0xFFFCD34D)
                windowGlowColor = Color(0xFFF59E0B).copy(alpha = 0.22f)
                windowMuntinColor = Color(0xFF8D7320)
                shrubColor1 = Color(0xFF8FA4A8)
                shrubColor2 = Color(0xFF789094)
                isWindowLit = true
            } else {
                // 4. 雨天 + 晚上 (Rainy Dark)
                farSlopeColor = Color(0xFF111E24)
                nearSlopeColor = Color(0xFF16272E)
                roadColor = Color(0xFF253036)
                roofColor = Color(0xFF473A3D)
                roofTrimColor = Color(0xFF3A2D30)
                wallColor = Color(0xFF23303B)
                subWallColor = Color(0xFF1C2731)
                subRoofColor = Color(0xFF3B2E31)
                chimneyColor = Color(0xFF362B2E)
                doorColor = Color(0xFF1B2329)
                doorKnobColor = Color(0xFF4A3E38)
                windowFrameColor = Color(0xFF2E3D4A)
                windowColor = Color(0xFFF59E0B)
                windowGlowColor = Color(0xFFD97706).copy(alpha = 0.28f)
                windowMuntinColor = Color(0xFF6B4505)
                shrubColor1 = Color(0xFF0F1E24)
                shrubColor2 = Color(0xFF14242A)
                isWindowLit = true
            }
        }
        TreeWeatherMode.SNOWY -> {
            if (!isDarkTheme) {
                // 5. 雪天 + 白天 (Snowy Light: 冰川银蓝与柔润雪原)
                farSlopeColor = Color(0xFFDCE8F0)
                nearSlopeColor = Color(0xFFEAF2F8)
                roadColor = Color(0xFFDCE3EC)
                roofColor = Color(0xFF8B6B61)
                roofTrimColor = Color(0xFF74554B)
                wallColor = Color(0xFFF5EFE6)
                subWallColor = Color(0xFFE8E0D5)
                subRoofColor = Color(0xFF7A5C53)
                chimneyColor = Color(0xFF9E7C73)
                doorColor = Color(0xFF967E6B)
                doorKnobColor = Color(0xFF785210)
                windowFrameColor = Color(0xFFCBD5E1)
                windowColor = Color(0xFFFBBF24)
                windowGlowColor = Color(0xFFF59E0B).copy(alpha = 0.30f)
                windowMuntinColor = Color(0xFF8D7320)
                shrubColor1 = Color(0xFF8BA5A0)
                shrubColor2 = Color(0xFF76918C)
                isWindowLit = true
            } else {
                // 6. 雪天 + 晚上 (Snowy Dark: 静谧冬夜深蓝与月光冷蓝灰)
                farSlopeColor = Color(0xFF162436)
                nearSlopeColor = Color(0xFF1D2F45)
                roadColor = Color(0xFF2B3B4E)
                roofColor = Color(0xFF384353)
                roofTrimColor = Color(0xFF2B3442)
                wallColor = Color(0xFF1E2837)
                subWallColor = Color(0xFF18212D)
                subRoofColor = Color(0xFF2F3947)
                chimneyColor = Color(0xFF333E4D)
                doorColor = Color(0xFF19222E)
                doorKnobColor = Color(0xFF785210)
                windowFrameColor = Color(0xFF2D3C4E)
                windowColor = Color(0xFFFBBF24)
                windowGlowColor = Color(0xFFF59E0B).copy(alpha = 0.35f)
                windowMuntinColor = Color(0xFF785210)
                shrubColor1 = Color(0xFF112230)
                shrubColor2 = Color(0xFF152A3C)
                isWindowLit = true
            }
        }
    }

    val snowCapColor = if (isDarkTheme) Color(0xFFCBD5E1) else Color.White

    // a. 远层缓坡 (Far Slope) - 延伸闭合至画布最底部
    paths.updateIfNeeded(
        widthPx = widthPx,
        heightPx = heightPx,
        statusBarTopPx = statusBarTopPx,
        weatherMode = weatherMode,
        isDarkTheme = isDarkTheme,
        isWindowLit = isWindowLit,
        windowGlowColor = windowGlowColor,
        roadColor = roadColor,
        density = this
    )

    drawPath(path = paths.farSlopePath, color = farSlopeColor)

    // b. 近层缓坡 (Near Slope) - 延伸覆盖至全屏画布最底部，作为全屏连续草坡基底
    drawPath(path = paths.nearSlopePath, color = nearSlopeColor)

    // c. 两段连续平滑 S 型乡间小路 (S-shaped Country Road) + 前景 Alpha 渐隐
    drawPath(path = paths.roadPath, brush = paths.roadBrush)

    // d. 右侧乡间小屋群 (Cottage Group)
    val groundY = heightPx * 0.445f
    val mainWallLeft = widthPx * 0.702f
    val mainWallW = 34.dp.toPx()
    val mainWallH = 22.dp.toPx()
    val mainWallTop = groundY - mainWallH

    // 1) 侧后方错落副屋 (Sub Cottage)
    val subWallW = 19.dp.toPx()
    val subWallH = 15.dp.toPx()
    val subWallLeft = mainWallLeft - 14.dp.toPx()
    val subWallTop = groundY - subWallH

    // 副屋墙体
    drawRoundRect(
        color = subWallColor,
        topLeft = Offset(subWallLeft, subWallTop),
        size = Size(subWallW, subWallH),
        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
    )
    // 副屋小人字坡顶
    drawPath(paths.subRoofPath, color = subRoofColor)

    // 副屋小人字坡顶圆润厚实积雪帽 (雪天专属)
    if (weatherMode == TreeWeatherMode.SNOWY) {
        drawPath(paths.subSnowPath, color = snowCapColor)
    }

    // 副屋小阁楼窗
    val subWinX = subWallLeft + 5.5.dp.toPx()
    val subWinY = subWallTop + 3.5.dp.toPx()
    val subWinSize = 4.2.dp.toPx()
    if (isWindowLit) {
        paths.subWinGlowBrush?.let { glowBrush ->
            drawCircle(
                brush = glowBrush,
                radius = 9.dp.toPx(),
                center = Offset(subWinX + subWinSize / 2f, subWinY + subWinSize / 2f)
            )
        }
    }
    drawRoundRect(
        color = windowColor,
        topLeft = Offset(subWinX, subWinY),
        size = Size(subWinSize, subWinSize),
        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
    )

    // 2) 主体小屋小烟囱与晴天升腾白烟
    val chimneyW = 4.6.dp.toPx()
    val chimneyH = 8.5.dp.toPx()
    val chimneyLeft = mainWallLeft + mainWallW - 9.dp.toPx()
    val chimneyTop = mainWallTop - 14.dp.toPx()

    drawRoundRect(
        color = chimneyColor,
        topLeft = Offset(chimneyLeft, chimneyTop),
        size = Size(chimneyW, chimneyH),
        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
    )
    drawRoundRect(
        color = roofColor,
        topLeft = Offset(chimneyLeft - 0.8.dp.toPx(), chimneyTop - 1.5.dp.toPx()),
        size = Size(chimneyW + 1.6.dp.toPx(), 2.dp.toPx()),
        cornerRadius = CornerRadius(0.8.dp.toPx(), 0.8.dp.toPx())
    )

    // 晴天白天与雪天升腾白烟泡 (微循环动画)
    if ((weatherMode == TreeWeatherMode.SUNNY && !isDarkTheme) || weatherMode == TreeWeatherMode.SNOWY) {
        val smokeBaseX = chimneyLeft + chimneyW / 2f
        val smokeBaseY = chimneyTop - 1.5.dp.toPx()
        for (i in 0 until 3) {
            val p = (phase + i * 0.33f) % 1.0f
            val puffX = smokeBaseX + p * 7.dp.toPx() + sin((p * Math.PI * 2).toDouble()).toFloat() * 1.5.dp.toPx()
            val puffY = smokeBaseY - p * 18.dp.toPx()
            val puffRadius = (2.2f + p * 3.5f).dp.toPx()
            val puffAlpha = (1f - p) * (if (weatherMode == TreeWeatherMode.SNOWY && isDarkTheme) 0.26f else 0.36f)
            drawCircle(
                color = Color.White.copy(alpha = puffAlpha),
                radius = puffRadius,
                center = Offset(puffX, puffY)
            )
        }
    }

    // 3) 主体小屋墙体 (Main Cottage Wall)
    drawRoundRect(
        color = wallColor,
        topLeft = Offset(mainWallLeft, mainWallTop),
        size = Size(mainWallW, mainWallH),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )

    // 4) 主体人字形坡屋顶带挑檐
    drawPath(paths.mainRoofPath, color = roofColor)

    // 屋檐厚度修边
    drawPath(paths.fasciaPath, color = roofTrimColor)

    // 主屋坡屋顶圆润厚实白色积雪帽与烟囱顶盖积雪 (雪天专属)
    if (weatherMode == TreeWeatherMode.SNOWY) {
        drawPath(paths.mainSnowPath, color = snowCapColor)

        // 烟囱顶盖积雪小雪块
        drawRoundRect(
            color = snowCapColor,
            topLeft = Offset(chimneyLeft - 1.2.dp.toPx(), chimneyTop - 3.0.dp.toPx()),
            size = Size(chimneyW + 2.4.dp.toPx(), 2.5.dp.toPx()),
            cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())
        )
    }

    // 5) 主体小屋圆角小木门
    val doorW = 7.5.dp.toPx()
    val doorH = 12.5.dp.toPx()
    val doorLeft = mainWallLeft + 4.5.dp.toPx()
    val doorTop = groundY - doorH
    drawRoundRect(
        color = doorColor,
        topLeft = Offset(doorLeft, doorTop),
        size = Size(doorW, doorH),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
    // 门把手小金点
    drawCircle(
        color = doorKnobColor,
        radius = 0.8.dp.toPx(),
        center = Offset(doorLeft + doorW - 1.6.dp.toPx(), doorTop + doorH * 0.54f)
    )

    // 6) 主体小屋圆角主窗（带十字窗格）
    val winW = 8.8.dp.toPx()
    val winH = 8.8.dp.toPx()
    val winLeft = mainWallLeft + mainWallW - 14.dp.toPx()
    val winTop = mainWallTop + 5.5.dp.toPx()

    // 窗户外晕（夜间/雨天点亮温暖透光）
    if (isWindowLit) {
        paths.winGlowBrush?.let { glowBrush ->
            drawCircle(
                brush = glowBrush,
                radius = 16.dp.toPx(),
                center = Offset(winLeft + winW / 2f, winTop + winH / 2f)
            )
        }
    }
    // 窗框
    drawRoundRect(
        color = windowFrameColor,
        topLeft = Offset(winLeft - 0.8.dp.toPx(), winTop - 0.8.dp.toPx()),
        size = Size(winW + 1.6.dp.toPx(), winH + 1.6.dp.toPx()),
        cornerRadius = CornerRadius(1.6.dp.toPx(), 1.6.dp.toPx())
    )
    // 窗格玻璃
    drawRoundRect(
        color = windowColor,
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())
    )
    // 十字窗棂
    drawLine(
        color = windowMuntinColor,
        start = Offset(winLeft + winW / 2f, winTop),
        end = Offset(winLeft + winW / 2f, winTop + winH),
        strokeWidth = 0.8.dp.toPx()
    )
    drawLine(
        color = windowMuntinColor,
        start = Offset(winLeft, winTop + winH / 2f),
        end = Offset(winLeft + winW, winTop + winH / 2f),
        strokeWidth = 0.8.dp.toPx()
    )

    // e. 屋旁错落圆润小灌木 (3 簇)
    // 灌木 1: 副屋左侧
    drawOval(
        color = shrubColor1,
        topLeft = Offset(subWallLeft - 7.dp.toPx(), groundY - 6.5.dp.toPx()),
        size = Size(10.dp.toPx(), 8.dp.toPx())
    )
    // 灌木 2: 主屋右侧紧邻
    drawOval(
        color = shrubColor1,
        topLeft = Offset(mainWallLeft + mainWallW + 2.dp.toPx(), groundY - 7.dp.toPx()),
        size = Size(9.5.dp.toPx(), 8.dp.toPx())
    )
    // 灌木 3: 主屋右侧稍远低伏
    drawOval(
        color = shrubColor2,
        topLeft = Offset(mainWallLeft + mainWallW + 8.5.dp.toPx(), groundY - 5.5.dp.toPx()),
        size = Size(8.dp.toPx(), 6.5.dp.toPx())
    )

    // 屋旁灌木点缀少许雪顶 (雪天专属)
    if (weatherMode == TreeWeatherMode.SNOWY) {
        // 灌木 1 雪顶
        drawOval(
            color = snowCapColor,
            topLeft = Offset(subWallLeft - 6.2.dp.toPx(), groundY - 7.2.dp.toPx()),
            size = Size(8.4.dp.toPx(), 3.5.dp.toPx())
        )
        // 灌木 2 雪顶
        drawOval(
            color = snowCapColor,
            topLeft = Offset(mainWallLeft + mainWallW + 2.8.dp.toPx(), groundY - 7.8.dp.toPx()),
            size = Size(8.0.dp.toPx(), 3.6.dp.toPx())
        )
        // 灌木 3 雪顶
        drawOval(
            color = snowCapColor,
            topLeft = Offset(mainWallLeft + mainWallW + 9.0.dp.toPx(), groundY - 6.2.dp.toPx()),
            size = Size(7.0.dp.toPx(), 3.2.dp.toPx())
        )
    }
}

/**
 * 【时间树背景特效设置 - 二级设置页面】
 * 1. 顶部全宽叠层居中顶栏（「时间树」+ 返回按钮）。
 * 2. 22.dp 圆角大卡片，内含「晴天效果」、「雨天效果」、「雪天效果」与「无效果」四项。
 * 3. 严格互斥单选并即时持久化到 DataStore，与 Tab 2（TimeTreeScreen）共享同一状态流。
 * 4. 视觉规范与系统设置子页面保持一致。
 */
@Composable
fun TimeTreeWeatherSettingsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current

    LaunchedEffect(Unit) {
        TreeWeatherState.init(context)
    }

    val currentMode = TreeWeatherState.currentMode
    val bgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 6.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 顶部居中标题栏
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 40.dp)
                    .padding(top = 10.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "天气效果",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 下方 Aura 全局统一标准 22.dp 分组大卡片
            AuraSectionCard(isDark = isDarkTheme) {
                // 第 1 项：晴天效果
                WeatherOptionItem(
                    iconRes = R.drawable.ic_nav_sun,
                    title = "晴天效果",
                    subtitle = if (isDarkTheme) "星月夜空 · 静谧微风" else "日光微风 · 晴朗天光",
                    isChecked = currentMode == TreeWeatherMode.SUNNY,
                    isDarkTheme = isDarkTheme,
                    onClick = {
                        if (currentMode != TreeWeatherMode.SUNNY) {
                            AuraHaptics.tap(view)
                            TreeWeatherState.updateMode(context, TreeWeatherMode.SUNNY)
                        }
                    }
                )

                // 0.6.dp 通栏细线分隔
                AuraCardDivider(isDark = isDarkTheme)

                // 第 2 项：雨天效果
                WeatherOptionItem(
                    iconRes = R.drawable.ic_nav_cloud_rain,
                    title = "雨天效果",
                    subtitle = if (isDarkTheme) "夜雨微澜 · 静谧雨幕" else "细雨绵绵 · 烟雨天光",
                    isChecked = currentMode == TreeWeatherMode.RAINY,
                    isDarkTheme = isDarkTheme,
                    onClick = {
                        if (currentMode != TreeWeatherMode.RAINY) {
                            AuraHaptics.tap(view)
                            TreeWeatherState.updateMode(context, TreeWeatherMode.RAINY)
                        }
                    }
                )

                // 0.6.dp 通栏细线分隔
                AuraCardDivider(isDark = isDarkTheme)

                // 第 3 项：雪天效果
                WeatherOptionItem(
                    iconRes = R.drawable.ic_nav_snowflake,
                    title = "雪天效果",
                    subtitle = "瑞雪纷飞 · 静谧冬光",
                    isChecked = currentMode == TreeWeatherMode.SNOWY,
                    isDarkTheme = isDarkTheme,
                    onClick = {
                        if (currentMode != TreeWeatherMode.SNOWY) {
                            AuraHaptics.tap(view)
                            TreeWeatherState.updateMode(context, TreeWeatherMode.SNOWY)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun WeatherOptionItem(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit
) {
    val titleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (!isChecked) {
                    onClick()
                }
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 无背景纯线性图标（26.dp 对齐盒 + 24.dp 图标 + 主文字色）
        Box(
            modifier = Modifier.size(26.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = titleColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // 标题与状态副标题
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight(450),
                color = titleColor
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF8E8E95)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Aura 全局统一翠绿胶囊开关 (遵循 AuraToggleSwitch 规范：设为 null，由外层整行统一响应交互，杜绝重复触发)
        AuraToggleSwitch(
            checked = isChecked,
            onCheckedChange = null
        )
    }
}

/**
 * ❄️ 纯矢量 6 瓣精致雪花晶体绘制 (带主枝、V 形分支与中心微光核)
 */
private fun DrawScope.drawSnowCrystal(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
    path: Path,
    stroke: Stroke
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val subBranchLen = radius * 0.36f
        path.reset()
        for (i in 0 until 6) {
            val angleRad = Math.toRadians((i * 60.0)).toFloat()
            val cosA = cos(angleRad)
            val sinA = sin(angleRad)
            val armEnd = Offset(center.x + cosA * radius, center.y + sinA * radius)
            // 主枝
            path.moveTo(center.x, center.y)
            path.lineTo(armEnd.x, armEnd.y)

            // 枝桠 (小分支 V 形)
            val forkMid = Offset(center.x + cosA * (radius * 0.58f), center.y + sinA * (radius * 0.58f))
            val forkAngle1 = angleRad + Math.toRadians(35.0).toFloat()
            val forkAngle2 = angleRad - Math.toRadians(35.0).toFloat()
            val forkEnd1 = Offset(forkMid.x + cos(forkAngle1) * subBranchLen, forkMid.y + sin(forkAngle1) * subBranchLen)
            val forkEnd2 = Offset(forkMid.x + cos(forkAngle2) * subBranchLen, forkMid.y + sin(forkAngle2) * subBranchLen)
            path.moveTo(forkMid.x, forkMid.y)
            path.lineTo(forkEnd1.x, forkEnd1.y)
            path.moveTo(forkMid.x, forkMid.y)
            path.lineTo(forkEnd2.x, forkEnd2.y)
        }
        drawPath(
            path = path,
            color = color,
            style = stroke
        )
        // 中心微光小核
        drawCircle(
            color = color,
            radius = radius * 0.22f,
            center = center
        )
    }
}
