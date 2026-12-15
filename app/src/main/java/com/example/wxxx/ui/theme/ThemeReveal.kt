package com.example.wxxx.ui.theme

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.wxxx.AppThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * 🌟 [Aura 21.0 全局深浅色水波纹揭示控制器 (ThemeRevealController)]
 *
 * 核心机制：
 * 1. 拦截深浅色实质性变化（resolveIsDark），若明暗未变仅更新选中态不触发揭示；
 * 2. 主题变更前利用 GraphicsLayer 将旧主题全屏画面同步录制为 ImageBitmap 快照；
 * 3. 立即更新全局主题状态，并通过离屏合成层 (Offscreen) 以点击坐标为圆心执行 BlendMode.Clear 圆形擦除；
 * 4. 在揭示扩散至 statusBarThreshold 时精准翻转状态栏图标深浅色，杜绝白字白底隐身滞后；
 * 5. 支持连续点击与中途打断接管，动画结束或打断时立即清空快照引用释放内存。
 */
@Stable
class ThemeRevealController(
    initialThemeMode: AppThemeMode,
    private val scope: CoroutineScope,
    private val onPersist: (AppThemeMode) -> Unit
) {
    var activeThemeMode by mutableStateOf(initialThemeMode)
    var isCapturingSnapshot by mutableStateOf(false)
    var isRevealing by mutableStateOf(false)
    var snapshotBitmap by mutableStateOf<ImageBitmap?>(null)
    var tapOffset by mutableStateOf(Offset.Zero)
    var maxRadius by mutableFloatStateOf(0f)
    var featherPx by mutableFloatStateOf(0f)
    var statusBarThreshold by mutableFloatStateOf(0.5f)
    var statusBarHeightPx by mutableFloatStateOf(0f)
    var navBarThreshold by mutableFloatStateOf(0.5f)
    var oldResolvedDark by mutableStateOf(false)
    var newResolvedDark by mutableStateOf(false)

    val animatable = Animatable(0f)

    var graphicsLayer: GraphicsLayer? = null
    var containerSize: IntSize = IntSize.Zero
    var onUpdateSystemBars: ((isDarkStatus: Boolean, isDarkNav: Boolean) -> Unit)? = null

    private var revealJob: Job? = null

    fun changeTheme(
        targetMode: AppThemeMode,
        tapOffset: Offset,
        isSystemDark: Boolean
    ) {
        val currentDark = resolveIsDark(activeThemeMode, isSystemDark)
        val targetDark = resolveIsDark(targetMode, isSystemDark)

        // 1. 若深浅明暗实质状态未改变（如系统为浅色，从浅色切换至跟随系统），仅更新选中态，不触发水波纹揭示
        if (currentDark == targetDark) {
            revealJob?.cancel()
            revealJob = null
            isCapturingSnapshot = false
            isRevealing = false
            snapshotBitmap = null
            activeThemeMode = targetMode
            onPersist(targetMode)
            return
        }

        // 2. 深浅明暗发生变化：打断前序动画（若有），立即基于当前屏幕状态截屏并启动全新水波纹扩散
        revealJob?.cancel()
        revealJob = scope.launch {
            try {
                val layer = graphicsLayer
                val size = containerSize
                if (layer == null || size.width <= 0 || size.height <= 0) {
                    // 容器尺寸未就绪时的兜底直切
                    isCapturingSnapshot = false
                    activeThemeMode = targetMode
                    onPersist(targetMode)
                    onUpdateSystemBars?.invoke(targetDark, targetDark)
                    return@launch
                }

                // 🌟 先激活内部截图准备标记，挂起等待一帧完成最新界面录制，再执行 toImageBitmap()
                isCapturingSnapshot = true
                withFrameNanos { }

                // 录制当前屏幕快照（若正在动画中打断，则抓取当前的混合态）
                val snapshot = layer.toImageBitmap()

                // 计算点击圆心坐标（若坐标无效则回退至屏幕正中心）
                val safeTapOffset = if (tapOffset.isSpecified && tapOffset != Offset.Zero) {
                    tapOffset
                } else {
                    Offset(size.width / 2f, size.height / 2f)
                }

                val w = size.width.toFloat()
                val h = size.height.toFloat()
                val x = safeTapOffset.x
                val y = safeTapOffset.y

                // 动态计算点击圆心到屏幕四个顶角的最大欧氏距离 (hypot)
                val d1 = hypot(x.toDouble(), y.toDouble()).toFloat()
                val d2 = hypot((w - x).toDouble(), y.toDouble()).toFloat()
                val d3 = hypot(x.toDouble(), (h - y).toDouble()).toFloat()
                val d4 = hypot((w - x).toDouble(), (h - y).toDouble()).toFloat()
                val maxCornerDistance = maxOf(d1, d2, d3, d4).coerceAtLeast(1f)
                // 确保动画结束 (progress == 1f) 时全屏四角均已完全处于 innerRadius 内部并立即释放快照内存
                val calculatedMaxRadius = maxCornerDistance + (if (featherPx > 0f) featherPx else 60f)

                // 计算状态栏与导航栏扫过时机归一化阈值（引入实际状态栏物理高度与羽化宽度补偿，放宽下限至 0.04f）
                val targetDist = (y - statusBarHeightPx - featherPx * 0.5f).coerceAtLeast(0f)
                val calculatedStatusBarThreshold = (targetDist / calculatedMaxRadius).coerceIn(0.04f, 0.75f)
                val calculatedNavBarThreshold = ((h - y) / calculatedMaxRadius).coerceIn(0.15f, 0.75f)

                this@ThemeRevealController.tapOffset = safeTapOffset
                this@ThemeRevealController.maxRadius = calculatedMaxRadius
                this@ThemeRevealController.statusBarThreshold = calculatedStatusBarThreshold
                this@ThemeRevealController.navBarThreshold = calculatedNavBarThreshold
                this@ThemeRevealController.oldResolvedDark = currentDark
                this@ThemeRevealController.newResolvedDark = targetDark
                this@ThemeRevealController.snapshotBitmap = snapshot
                this@ThemeRevealController.isRevealing = true
                this@ThemeRevealController.isCapturingSnapshot = false

                // 初始阶段保持旧状态栏图标属性
                onUpdateSystemBars?.invoke(currentDark, currentDark)

                // 立即同帧更新全局主题（底层重组为新主题）
                activeThemeMode = targetMode
                onPersist(targetMode)

                // 重置进度
                animatable.snapTo(0f)

                var statusBarFlipped = false
                var navBarFlipped = false

                // 640ms 柔和缓入缓出曲线平滑扩散揭示
                animatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 640,
                        easing = CubicBezierEasing(0.37f, 0.0f, 0.22f, 1.0f)
                    )
                ) {
                    // 当光圈边缘物理扫过状态栏时翻转状态栏图标
                    if (value >= calculatedStatusBarThreshold && !statusBarFlipped) {
                        statusBarFlipped = true
                        onUpdateSystemBars?.invoke(targetDark, if (navBarFlipped) targetDark else currentDark)
                    }
                    // 当光圈边缘物理扫过底部导航栏时翻转导航栏图标
                    if (value >= calculatedNavBarThreshold && !navBarFlipped) {
                        navBarFlipped = true
                        onUpdateSystemBars?.invoke(if (statusBarFlipped) targetDark else currentDark, targetDark)
                    }
                }

                // 动画完成确保目标状态栏完全对齐
                onUpdateSystemBars?.invoke(targetDark, targetDark)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                // 异常兜底保护
                isCapturingSnapshot = false
                activeThemeMode = targetMode
                onPersist(targetMode)
                onUpdateSystemBars?.invoke(targetDark, targetDark)
            } finally {
                // 确保被取消的旧协程在退出时绝对不会把新启动动画的 snapshotBitmap 置为 null 或提前关闭 isRevealing
                if (revealJob == coroutineContext[Job]) {
                    isCapturingSnapshot = false
                    snapshotBitmap = null
                    isRevealing = false
                }
            }
        }
    }

    companion object {
        fun resolveIsDark(themeMode: AppThemeMode, isSystemDark: Boolean): Boolean {
            return when (themeMode) {
                AppThemeMode.MODE_LIGHT -> false
                AppThemeMode.MODE_DARK -> true
                AppThemeMode.MODE_SYSTEM -> isSystemDark
            }
        }
    }
}

val LocalThemeRevealController = compositionLocalOf<ThemeRevealController?> { null }

/**
 * 🌟 [Aura 21.0 全局根层水波纹揭示容器]
 * 包裹全屏页面内容，在底层新主题 UI 之上渲染离屏擦除快照图层。
 */
@Composable
fun ThemeRevealContainer(
    initialThemeMode: AppThemeMode,
    onPersistTheme: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val controller = remember {
        ThemeRevealController(
            initialThemeMode = initialThemeMode,
            scope = scope,
            onPersist = onPersistTheme
        )
    }

    val density = LocalDensity.current
    controller.graphicsLayer = graphicsLayer
    controller.containerSize = containerSize
    controller.featherPx = with(density) { 22.dp.toPx() }
    val statusBarTop = WindowInsets.statusBars.getTop(density).toFloat()
    controller.statusBarHeightPx = if (statusBarTop > 0f) statusBarTop else with(density) { 24.dp.toPx() }

    // 监听外部持久化主题或系统变化同步
    LaunchedEffect(initialThemeMode) {
        if (!controller.isRevealing) {
            controller.activeThemeMode = initialThemeMode
        }
    }

    val context = LocalContext.current
    val window = (context as? Activity)?.window
    controller.onUpdateSystemBars = { isDarkStatus, isDarkNav ->
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.isAppearanceLightStatusBars = !isDarkStatus
            insetsController.isAppearanceLightNavigationBars = !isDarkNav
            window.decorView.setBackgroundColor(
                if (isDarkStatus) android.graphics.Color.parseColor("#0D0D0F")
                else android.graphics.Color.parseColor("#FAFAFA")
            )
        }
    }

    CompositionLocalProvider(
        LocalThemeRevealController provides controller
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onSizeChanged { containerSize = it }
                .drawWithContent {
                    // 仅在主题水波纹截图捕获及揭示动画期间启用 graphicsLayer.record，日常状态直接 drawContent() 零额外合成开销
                    if (controller.isRevealing || controller.isCapturingSnapshot) {
                        graphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(graphicsLayer)
                    } else {
                        drawContent()
                    }
                }
        ) {
            // 1. 底层 UI 内容树（由当前活跃主题模式驱动）
            AuraTheme(themeMode = controller.activeThemeMode) {
                content()
            }

            // 2. 顶层揭示覆盖层（仅在水波纹扩散期间绘制，无任何手势拦截）
            if (controller.isRevealing && controller.snapshotBitmap != null) {
                ThemeRevealOverlay(controller = controller)
            }
        }
    }
}

/**
 * 🌟 水波纹全屏快照擦除绘制层
 */
@Composable
private fun ThemeRevealOverlay(
    controller: ThemeRevealController,
    modifier: Modifier = Modifier
) {
    val bitmap = controller.snapshotBitmap ?: return
    val tapOffset = controller.tapOffset
    val maxRadius = controller.maxRadius.coerceAtLeast(1f)
    val density = LocalDensity.current
    val featherPx = remember(density) { with(density) { 22.dp.toPx() } }
    val baseOuterRadius = maxRadius + featherPx * 0.5f
    val baseInnerRatio = ((maxRadius - featherPx * 0.5f).coerceAtLeast(0f) / baseOuterRadius).coerceIn(0f, 1f)
    val radialBrush = remember(tapOffset, baseOuterRadius, baseInnerRatio) {
        Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color.Black,
                baseInnerRatio to Color.Black,
                1.0f to Color.Transparent
            ),
            center = tapOffset,
            radius = baseOuterRadius
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
    ) {
        // 1. 铺满绘制旧画面快照
        drawImage(
            image = bitmap,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
        )
        // 2. 以点击点为圆心，复用预缓存径向渐变并按缩放比例平滑擦除露出底层新主题（零帧内对象分配）
        val progress = controller.animatable.value.coerceAtLeast(0f)
        if (progress > 0f) {
            withTransform({
                scale(scaleX = progress, scaleY = progress, pivot = tapOffset)
            }) {
                drawCircle(
                    brush = radialBrush,
                    radius = baseOuterRadius,
                    center = tapOffset,
                    blendMode = BlendMode.Clear
                )
            }
        }
    }
}
