package com.example.wxxx

import android.os.Build
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * ✨ [Aura Tab 2：贴纸与倒数日模块]
 * 全屏固定动态天气背景 + 前景双列液态玻璃入口卡片 + 已有小组件 2×2 / 4×2 混排滚动列表
 */
@Composable
fun MemorialTreeScreen(
    onOpenCreateCard: (MemorialCardType, MemorialCardSize) -> Unit,
    onEditCard: (MemorialCard) -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    isPaused: Boolean = false,
    liquidBackdropState: LiquidBackdropState? = null,
    underlayProgressProvider: () -> Float = { 0f },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val density = LocalDensity.current
    val repository = remember { MemorialRepository.getInstance(context) }
    val cards by repository.cards.collectAsState()

    // 🌟 混排拖拽排序状态（四层防乱飞护栏：坐标冻结、38% 核心滞回 + 180ms 冷却、平滑让位、边缘自动滚）
    val workingCards = remember { mutableStateListOf<MemorialCard>().apply { addAll(cards) } }
    var draggingCardId by remember { mutableStateOf<String?>(null) }
    var initialCardTopLeft by remember { mutableStateOf(Offset.Zero) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var hasDraggedPastSlop by remember { mutableStateOf(false) }
    var lastSwapTimeMs by remember { mutableLongStateOf(0L) }
    val cardLayoutBounds = remember { mutableStateMapOf<String, Rect>() }
    var gridCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var viewportTopY by remember { mutableFloatStateOf(0f) }
    var viewportHeightPx by remember { mutableFloatStateOf(0f) }
    val autoScrollSpeed = remember { mutableFloatStateOf(0f) }
    val dragSlopPx = with(density) { 8.dp.toPx() }
    val edgeZonePx = with(density) { 72.dp.toPx() }
    val liftShadowPx = with(density) { 10.dp.toPx() }

    LaunchedEffect(cards) {
        if (draggingCardId == null) {
            workingCards.clear()
            workingCards.addAll(cards)
        }
    }

    // 护栏 2：中心点 38% 滞回核心区 + 180ms 交换冷却锁
    fun trySwapAtCurrentPosition() {
        val activeId = draggingCardId ?: return
        if (!hasDraggedPastSlop) return
        val nowMs = SystemClock.uptimeMillis()
        if (nowMs - lastSwapTimeMs < 180L) return

        val draggedBounds = cardLayoutBounds[activeId] ?: return
        val draggedCenter = initialCardTopLeft + dragOffset + Offset(
            draggedBounds.width * 0.5f,
            draggedBounds.height * 0.5f
        )

        for (targetCard in workingCards) {
            if (targetCard.id == activeId) continue
            val targetBounds = cardLayoutBounds[targetCard.id] ?: continue
            val halfCoreW = targetBounds.width * 0.19f
            val halfCoreH = targetBounds.height * 0.19f
            val targetCenter = targetBounds.center
            if (abs(draggedCenter.x - targetCenter.x) <= halfCoreW &&
                abs(draggedCenter.y - targetCenter.y) <= halfCoreH
            ) {
                val fromIdx = workingCards.indexOfFirst { it.id == activeId }
                val toIdx = workingCards.indexOfFirst { it.id == targetCard.id }
                if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                    val moved = workingCards.removeAt(fromIdx)
                    workingCards.add(toIdx, moved)
                    lastSwapTimeMs = nowMs
                    AuraHaptics.heavy(view)
                }
                break
            }
        }
    }

    // 🌤️ 动态天气状态驱动
    androidx.compose.runtime.LaunchedEffect(Unit) {
        TreeWeatherState.init(context)
    }
    val weatherMode = TreeWeatherState.currentMode

    // 🌟 原地卡片删除状态：当前激活删除态的卡片 ID (长按激活居中浮动红色垃圾桶按钮)
    var deletingCardId by remember { mutableStateOf<String?>(null) }
    var deleteTimerNonce by remember { mutableIntStateOf(0) } // 🌟 3 秒无操作自动淡出计时计数器
    var isFirstTimeAutoGuide by rememberSaveable { mutableStateOf(false) }
    var isBatteryOptIgnored by remember { mutableStateOf(WidgetKeepAliveHelper.isIgnoringBatteryOptimizations(context)) }
    var isExactAlarmGranted by remember { mutableStateOf(WidgetKeepAliveHelper.isExactAlarmGranted(context)) }

    // 🌟 监听生命周期 ON_RESUME：从系统设置页返回时实时感知保活权限授权状态，并消费待触发的新组件防失效引导
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isBatteryOptIgnored = WidgetKeepAliveHelper.isIgnoringBatteryOptimizations(context)
                isExactAlarmGranted = WidgetKeepAliveHelper.isExactAlarmGranted(context)
                if (com.example.wxxx.widget.WidgetBindingStore.hasPendingKeepAliveGuide(context)) {
                    com.example.wxxx.widget.WidgetBindingStore.setPendingKeepAliveGuide(context, false)
                    if (!com.example.wxxx.widget.WidgetBindingStore.isWidgetKeepAliveGuideDismissed(context) &&
                        (!isBatteryOptIgnored || !isExactAlarmGranted)
                    ) {
                        isFirstTimeAutoGuide = true
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 🌟 3 秒无操作自动淡出计时器：3 秒倒计时到期后自动将 deletingCardId 置为 null，平滑淡出垃圾桶
    LaunchedEffect(deletingCardId, deleteTimerNonce) {
        if (deletingCardId != null) {
            delay(3000L)
            deletingCardId = null
        }
    }

    // 🌟 状态自动重置：监听列表滑动或页面切出/注销，自动取消删除态，防止垃圾桶按钮悬空残留
    LaunchedEffect(scrollState.isScrollInProgress) {
        if (scrollState.isScrollInProgress) {
            deletingCardId = null
        }
    }
    LaunchedEffect(cards) {
        if (deletingCardId != null && cards.none { it.id == deletingCardId }) {
            deletingCardId = null
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            deletingCardId = null
        }
    }

    // 护栏 4：拖拽期间边缘自动平滑滚动（withFrameNanos 帧同步归一化，保持指尖贴合）
    LaunchedEffect(draggingCardId) {
        if (draggingCardId == null) {
            autoScrollSpeed.floatValue = 0f
            return@LaunchedEffect
        }
        var lastFrameNanos = 0L
        while (draggingCardId != null) {
            val dt = withFrameNanos { nowNanos ->
                val delta = if (lastFrameNanos == 0L) {
                    0.0083f
                } else {
                    ((nowNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.032f)
                }
                lastFrameNanos = nowNanos
                delta
            }
            val speed = autoScrollSpeed.floatValue
            if (speed != 0f) {
                val consumed = scrollState.scrollBy(speed * (dt * 60f))
                if (consumed != 0f) {
                    dragOffset = Offset(dragOffset.x, dragOffset.y + consumed)
                    trySwapAtCurrentPosition()
                }
            }
        }
    }

    // 🌟 为顶部 96.dp 液态玻璃面板建立独立天气底层采样容器（避免与外层 Scaffold 的 liquidBackdropState 产生递归录制）
    val panelBackdropState = rememberLiquidBackdropState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                viewportTopY = coords.positionInRoot().y
                viewportHeightPx = coords.size.height.toFloat()
            }
            .background(if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA))
    ) {
        // 1. Z 轴最底层：铺满全屏 Edge-to-Edge 的独立动态天气背景 (覆盖状态栏至底栏下方，并实时录制供顶部 96.dp 面板折射采样)
        TreeWeatherBackground(
            weatherMode = weatherMode,
            isDarkTheme = isDarkTheme,
            isPaused = isPaused,
            modifier = Modifier
                .fillMaxSize()
                .captureLiquidBackdrop(panelBackdropState, enabled = !isPaused)
        )

        val scrollEnabled = draggingCardId == null
        val scrollModifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState, enabled = scrollEnabled)

        Column(
            modifier = scrollModifier.graphicsLayer {
                val u = underlayProgressProvider()
                alpha = auraAxisUnderlayAlpha(u)
                translationX = auraAxisUnderlayTranslationX(size.width, u)
            }
        ) {
            // -------------------------------------------------------------
            // 1. 顶部 96.dp 液态玻璃双入口面板（绑定 panelBackdropState 实时采样天气背景）
            // -------------------------------------------------------------
            LiquidGlassEntrySection(
                onOpenCreateCard = onOpenCreateCard,
                liquidBackdropState = panelBackdropState,
                isDarkTheme = isDarkTheme
            )

            // -------------------------------------------------------------
            // 2. 已添加桌面小组件卡片混排列表（紧随双卡下方顺滑滚动，支持长按删除与拖动排序）
            // -------------------------------------------------------------
            if (workingCards.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))

                val rows = remember(workingCards.toList()) { groupCardsForLayout(workingCards) }

                fun finishGridDrag() {
                    val activeId = draggingCardId ?: return
                    if (hasDraggedPastSlop) {
                        repository.reorderCards(workingCards.toList())
                        deletingCardId = null
                    } else {
                        deletingCardId = activeId
                        deleteTimerNonce++
                    }
                    autoScrollSpeed.floatValue = 0f
                    draggingCardId = null
                    hasDraggedPastSlop = false
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .zIndex(if (draggingCardId != null) 5f else 0f)
                        .onGloballyPositioned { gridCoords = it }
                        .pointerInput(Unit) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { startOffset ->
                                    val hitEntry = workingCards.firstNotNullOfOrNull { card ->
                                        cardLayoutBounds[card.id]
                                            ?.takeIf { it.contains(startOffset) }
                                            ?.let { card.id to it }
                                    } ?: return@detectDragGesturesAfterLongPress
                                    val (hitId, hitRect) = hitEntry
                                    AuraHaptics.heavy(view)
                                    draggingCardId = hitId
                                    initialCardTopLeft = hitRect.topLeft
                                    dragOffset = Offset.Zero
                                    hasDraggedPastSlop = false
                                    autoScrollSpeed.floatValue = 0f
                                    deletingCardId = hitId
                                    deleteTimerNonce++
                                },
                                onDrag = { change, dragAmount ->
                                    val activeId = draggingCardId ?: return@detectDragGesturesAfterLongPress
                                    change.consume()
                                    dragOffset += dragAmount
                                    if (!hasDraggedPastSlop && dragOffset.getDistance() > dragSlopPx) {
                                        hasDraggedPastSlop = true
                                        deletingCardId = null
                                    }
                                    trySwapAtCurrentPosition()

                                    val gc = gridCoords
                                    val bounds = cardLayoutBounds[activeId]
                                    if (gc != null && gc.isAttached && bounds != null && viewportHeightPx > 0f) {
                                        val visualTop = gc.positionInRoot().y + initialCardTopLeft.y + dragOffset.y
                                        val visualBottom = visualTop + bounds.height
                                        val topBoundary = viewportTopY + edgeZonePx
                                        val bottomBoundary = viewportTopY + viewportHeightPx - edgeZonePx
                                        val maxSpd = 14f
                                        autoScrollSpeed.floatValue = when {
                                            visualTop < topBoundary -> {
                                                -maxSpd * ((topBoundary - visualTop) / edgeZonePx).coerceIn(0f, 1f)
                                            }
                                            visualBottom > bottomBoundary -> {
                                                maxSpd * ((visualBottom - bottomBoundary) / edgeZonePx).coerceIn(0f, 1f)
                                            }
                                            else -> 0f
                                        }
                                    }
                                },
                                onDragEnd = { finishGridDrag() },
                                onDragCancel = { finishGridDrag() }
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rows.forEachIndexed { rowIndex, rowItem ->
                            when (rowItem) {
                                is MixedCardRow.Single4x2 -> {
                                    val card = rowItem.card
                                    val isRowDragged = draggingCardId == card.id
                                    key(card.id) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .zIndex(if (isRowDragged) 10f else 1f)
                                        ) {
                                            DraggableMemorialCardSlot(
                                                card = card,
                                                gridCoords = gridCoords,
                                                isDeleting = deletingCardId == card.id,
                                                isDragging = isRowDragged,
                                                liftShadowPx = liftShadowPx,
                                                dragTranslationProvider = {
                                                    val currentTopLeft = cardLayoutBounds[card.id]?.topLeft ?: initialCardTopLeft
                                                    (initialCardTopLeft + dragOffset) - currentTopLeft
                                                },
                                                onBoundsUpdated = { bounds -> cardLayoutBounds[card.id] = bounds },
                                                onTap = {
                                                    if (deletingCardId != null) {
                                                        deletingCardId = null
                                                    } else {
                                                        onEditCard(card)
                                                    }
                                                },
                                                onDeleteClick = {
                                                    AuraHaptics.heavy(view)
                                                    deletingCardId = null
                                                    scope.launch { repository.deleteCard(card.id) }
                                                }
                                            )
                                        }
                                    }
                                }

                                // 2×2 双卡并排行：外层采用稳定行索引键 "row_$rowIndex"，内部左右卡槽分别绑定 card.id，
                                // 确保跨行拖拽换位时不会重建 DraggableMemorialCardSlot 而丢失 previousLayoutTopLeft 与 shiftAnim。
                                is MixedCardRow.Pair2x2 -> {
                                    val rowKey = "row_$rowIndex"
                                    val isRowDragged = draggingCardId == rowItem.left.id || draggingCardId == rowItem.right?.id
                                    key(rowKey) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .zIndex(if (isRowDragged) 10f else 1f),
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            val leftCard = rowItem.left
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .zIndex(if (draggingCardId == leftCard.id) 10f else 1f)
                                            ) {
                                                key(leftCard.id) {
                                                    DraggableMemorialCardSlot(
                                                        card = leftCard,
                                                        gridCoords = gridCoords,
                                                        isDeleting = deletingCardId == leftCard.id,
                                                        isDragging = draggingCardId == leftCard.id,
                                                        liftShadowPx = liftShadowPx,
                                                        dragTranslationProvider = {
                                                            val currentTopLeft = cardLayoutBounds[leftCard.id]?.topLeft ?: initialCardTopLeft
                                                            (initialCardTopLeft + dragOffset) - currentTopLeft
                                                        },
                                                        onBoundsUpdated = { bounds -> cardLayoutBounds[leftCard.id] = bounds },
                                                        onTap = {
                                                            if (deletingCardId != null) {
                                                                deletingCardId = null
                                                            } else {
                                                                onEditCard(leftCard)
                                                            }
                                                        },
                                                        onDeleteClick = {
                                                            AuraHaptics.heavy(view)
                                                            deletingCardId = null
                                                            scope.launch { repository.deleteCard(leftCard.id) }
                                                        }
                                                    )
                                                }
                                            }

                                            val rightCard = rowItem.right
                                            if (rightCard != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .zIndex(if (draggingCardId == rightCard.id) 10f else 1f)
                                                ) {
                                                    key(rightCard.id) {
                                                        DraggableMemorialCardSlot(
                                                            card = rightCard,
                                                            gridCoords = gridCoords,
                                                            isDeleting = deletingCardId == rightCard.id,
                                                            isDragging = draggingCardId == rightCard.id,
                                                            liftShadowPx = liftShadowPx,
                                                            dragTranslationProvider = {
                                                                val currentTopLeft = cardLayoutBounds[rightCard.id]?.topLeft ?: initialCardTopLeft
                                                                (initialCardTopLeft + dragOffset) - currentTopLeft
                                                            },
                                                            onBoundsUpdated = { bounds -> cardLayoutBounds[rightCard.id] = bounds },
                                                            onTap = {
                                                                if (deletingCardId != null) {
                                                                    deletingCardId = null
                                                                } else {
                                                                    onEditCard(rightCard)
                                                                }
                                                            },
                                                            onDeleteClick = {
                                                                AuraHaptics.heavy(view)
                                                                deletingCardId = null
                                                                scope.launch { repository.deleteCard(rightCard.id) }
                                                            }
                                                        )
                                                    }
                                                }
                                            } else {
                                                // 占位空框，保持对称
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

        // -------------------------------------------------------------
        // 底部安全留白：112.dp 避开底部悬浮导航栏
        // -------------------------------------------------------------
        Spacer(modifier = Modifier.navigationBarsPadding().height(112.dp))
    }

    // 💡 首次添加小组件后的后台保活自检自动引导弹窗
    if (isFirstTimeAutoGuide) {
        Dialog(
            onDismissRequest = { isFirstTimeAutoGuide = false },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.88f),
                shape = RoundedCornerShape(20.dp),
                color = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA),
                border = BorderStroke(
                    0.8.dp,
                    if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7)
                ),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 顶部 QA 主题翠绿小徽标与副标题「温馨提醒」
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isDarkTheme) Color(0xFF10B578).copy(alpha = 0.18f) else Color(0xFFE8F8F2))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "QA",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B578)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "小组件后台保活自检",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1F2937)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 正文说明
                    Text(
                        text = "长按桌面可从入口添加小组件。必须开启以下后台权限：",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF4B5563),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 🛡️ 小组件后台保活自检卡片
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDarkTheme) Color(0xFF0D0D0F).copy(alpha = 0.6f) else Color(0xFFFAFAFA),
                        border = BorderStroke(
                            0.8.dp,
                            if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            // 1. 后台无限制 (电池优化)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "后台无限制",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = "允许后台耗电，防系统睡眠冻结",
                                        fontSize = 11.sp,
                                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (isBatteryOptIgnored) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isDarkTheme) Color(0xFF10B981).copy(alpha = 0.16f) else Color(0xFFD1FAE5)
                                    ) {
                                        Text(
                                            text = "已开启",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF10B981),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        onClick = {
                                            WidgetKeepAliveHelper.requestIgnoreBatteryOptimizations(context)
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF10B981)
                                    ) {
                                        Text(
                                            text = "去开启",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDarkTheme) Color.Black else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // 分割线
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.6.dp)
                                    .background(if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFE2E8F0))
                            )

                            // 2. 精确闹钟 (API 31+)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "精确闹钟",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = "多图轮换按时切图与零点对表",
                                        fontSize = 11.sp,
                                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (isExactAlarmGranted) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isDarkTheme) Color(0xFF10B981).copy(alpha = 0.16f) else Color(0xFFD1FAE5)
                                    ) {
                                        Text(
                                            text = "已授权",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF10B981),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        onClick = {
                                            WidgetKeepAliveHelper.openExactAlarmSettings(context)
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF10B981)
                                    ) {
                                        Text(
                                            text = "去开启",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDarkTheme) Color.Black else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // 分割线
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.6.dp)
                                    .background(if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFE2E8F0))
                            )

                            // 3. 允许自启动 (防杀后台)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "允许自启动",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = "主流机型防进程被杀与开机自愈",
                                        fontSize = 11.sp,
                                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    onClick = {
                                        WidgetKeepAliveHelper.openAutoStartSettings(context)
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF10B981)
                                ) {
                                    Text(
                                        text = "去设置",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDarkTheme) Color.Black else Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 底部操作按钮：首次自动引导提供「不再提示」与「我知道了」
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 不再提示
                        Surface(
                            onClick = {
                                com.example.wxxx.widget.WidgetBindingStore.setWidgetKeepAliveGuideDismissed(context, true)
                                isFirstTimeAutoGuide = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDarkTheme) Color(0xFF16161A) else Color(0xFFF2F2F5),
                            border = BorderStroke(
                                0.8.dp,
                                if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7)
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = "不再提示",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                )
                            }
                        }

                        // 我知道了
                        Surface(
                            onClick = {
                                isFirstTimeAutoGuide = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF10B981)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = "我知道了",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDarkTheme) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
}

/**
 * ✨ Tab 2 顶部 96.dp 一体式通栏液态玻璃双入口面板（「贴纸」与「倒数日」）
 * 接入 [LiquidBackdropState] 实时背景采样与 RenderEffect 玻璃折射（API 31+），保持圆角、图标与深浅色质感不变。
 */
@Composable
private fun LiquidGlassEntrySection(
    onOpenCreateCard: (MemorialCardType, MemorialCardSize) -> Unit,
    liquidBackdropState: LiquidBackdropState,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var lastEntryClickTime by remember { mutableLongStateOf(0L) }
    var panelWidthPx by remember { mutableFloatStateOf(0f) }
    var panelHeightPx by remember { mutableFloatStateOf(0f) }
    val cardShape = RoundedCornerShape(26.dp)
    val cornerRadiusPx = with(density) { 26.dp.toPx() }
    val blurRadiusPx = with(density) { 14.dp.toPx() }
    val refractionHeightPx = with(density) { 18.dp.toPx() }
    val refractionAmountPx = with(density) { 16.dp.toPx() }
    val dispersionPx = with(density) { 2.5.dp.toPx() }
    val panelRenderEffect = rememberLiquidTrackRenderEffect(
        widthPx = panelWidthPx,
        heightPx = panelHeightPx,
        cornerRadiusPx = cornerRadiusPx,
        blurRadiusPx = blurRadiusPx,
        refractionHeightPx = refractionHeightPx,
        refractionAmountPx = refractionAmountPx,
        dispersionPx = dispersionPx,
        isDarkTheme = isDarkTheme
    )

    val panelBrush = remember(isDarkTheme) {
        if (isDarkTheme) {
            Brush.horizontalGradient(
                listOf(
                    Color(0xFF0E2C24).copy(alpha = 0.72f),
                    Color(0xFF101F2E).copy(alpha = 0.74f),
                    Color(0xFF0C2438).copy(alpha = 0.72f)
                )
            )
        } else {
            Brush.horizontalGradient(
                listOf(
                    Color(0xFFECFDF5).copy(alpha = 0.74f),
                    Color.White.copy(alpha = 0.80f),
                    Color(0xFFE0F2FE).copy(alpha = 0.74f)
                )
            )
        }
    }

    val borderBrush = remember(isDarkTheme) {
        Brush.linearGradient(
            0.00f to Color.White.copy(alpha = if (isDarkTheme) 0.42f else 0.92f),
            0.50f to Color.White.copy(alpha = if (isDarkTheme) 0.18f else 0.48f),
            1.00f to Color.White.copy(alpha = if (isDarkTheme) 0.30f else 0.76f)
        )
    }

    val dividerBrush = remember(isDarkTheme) {
        val midColor = if (isDarkTheme) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.72f)
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.50f to midColor,
            1.00f to Color.Transparent
        )
    }

    val stickerBadgeBrush = remember(isDarkTheme) {
        Brush.linearGradient(
            listOf(
                if (isDarkTheme) Color(0xFF34D399) else Color(0xFF10B981),
                if (isDarkTheme) Color(0xFF059669) else Color(0xFF047857)
            )
        )
    }

    val countdownBadgeBrush = remember(isDarkTheme) {
        Brush.linearGradient(
            listOf(
                if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0EA5E9),
                if (isDarkTheme) Color(0xFF0284C7) else Color(0xFF0369A1)
            )
        )
    }

    val spotShadowColor = Color.Black.copy(alpha = if (isDarkTheme) 0.22f else 0.08f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 16.dp, start = 20.dp, end = 20.dp)
            .height(96.dp)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                liquidBackdropState.barOffsetX = pos.x
                liquidBackdropState.barOffsetY = pos.y
                panelWidthPx = coords.size.width.toFloat()
                panelHeightPx = coords.size.height.toFloat()
            }
            .shadow(
                elevation = if (isDarkTheme) 6.dp else 4.dp,
                shape = cardShape,
                ambientColor = spotShadowColor,
                spotColor = spotShadowColor
            )
            .clip(cardShape)
            .border(width = 1.dp, brush = borderBrush, shape = cardShape)
    ) {
        // 底层实时采样折射图层（从 LiquidBackdropState 读取天气底层并叠加柔和渐变染色）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    shape = cardShape
                    clip = true
                    if (panelRenderEffect != null) {
                        renderEffect = panelRenderEffect
                    }
                }
                .drawBehind {
                    val backdrop = liquidBackdropState.graphicsLayer
                    val relX = liquidBackdropState.barOffsetX - liquidBackdropState.rootOffsetX
                    val relY = liquidBackdropState.barOffsetY - liquidBackdropState.rootOffsetY
                    if (backdrop.size.width > 0 && backdrop.size.height > 0) {
                        translate(left = -relX, top = -relY) {
                            drawLayer(backdrop)
                        }
                    }
                    drawRect(brush = panelBrush, alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.58f else 0.92f)
                }
        )

        // 顶部柔和玻璃反光高光条
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 1.dp)
                .fillMaxWidth(0.58f)
                .height(1.5.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (isDarkTheme) 0.28f else 0.82f))
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassEntrySlot(
                title = "贴纸",
                icon = Icons.Rounded.Style,
                badgeBrush = stickerBadgeBrush,
                isDarkTheme = isDarkTheme,
                onClick = {
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastEntryClickTime < 500L) return@LiquidGlassEntrySlot
                    lastEntryClickTime = now
                    onOpenCreateCard(MemorialCardType.STICKER, MemorialCardSize.SIZE_2X2)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            // 中央竖向光感细线
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(44.dp)
                    .background(dividerBrush)
            )

            LiquidGlassEntrySlot(
                title = "倒数日",
                icon = Icons.Rounded.CalendarToday,
                badgeBrush = countdownBadgeBrush,
                isDarkTheme = isDarkTheme,
                onClick = {
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastEntryClickTime < 500L) return@LiquidGlassEntrySlot
                    lastEntryClickTime = now
                    onOpenCreateCard(MemorialCardType.COUNTDOWN, MemorialCardSize.SIZE_2X2)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

/**
 * 🫧 一体式液态玻璃面板内部交互分槽（120Hz 零分配按压弹性缩放）
 */
@Composable
private fun LiquidGlassEntrySlot(
    title: String,
    icon: ImageVector,
    badgeBrush: Brush,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale = animateFloatAsState(
        targetValue = if (isPressed) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "liquidSlotPressScale"
    )
    val titleColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)

    Column(
        modifier = modifier
            .graphicsLayer {
                val s = pressScale.value
                scaleX = s
                scaleY = s
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(badgeBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = titleColor,
            maxLines = 1
        )
    }
}

/**
 * 🃏 融合「长按删除确认 + 跨行拖动排序」的卡片槽位容器（含护栏 1 坐标冻结与护栏 3 平滑让位动画）
 * 长按原地松手唤醒 3 秒自动淡出红色垃圾桶删除确认钮；拖拽超过阈值则隐藏删除钮并按 38% 核心区跨行重排。
 */
@Composable
private fun DraggableMemorialCardSlot(
    card: MemorialCard,
    gridCoords: LayoutCoordinates?,
    isDeleting: Boolean,
    isDragging: Boolean,
    liftShadowPx: Float,
    dragTranslationProvider: () -> Offset,
    onBoundsUpdated: (Rect) -> Unit,
    onTap: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val shiftAnim = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var previousLayoutTopLeft by remember { mutableStateOf<Offset?>(null) }
    var wasDragging by remember { mutableStateOf(false) }

    LaunchedEffect(isDragging) {
        if (wasDragging && !isDragging) {
            val residual = dragTranslationProvider()
            if (residual.getDistance() > 1f) {
                shiftAnim.snapTo(residual)
                shiftAnim.animateTo(
                    targetValue = Offset.Zero,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
                )
            }
        }
        wasDragging = isDragging
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 10f else 1f)
            .onGloballyPositioned { coords ->
                if (gridCoords != null && gridCoords.isAttached && coords.isAttached) {
                    val bounds = gridCoords.localBoundingBoxOf(coords, clipBounds = false)
                    onBoundsUpdated(bounds)
                    val newTopLeft = bounds.topLeft
                    val prev = previousLayoutTopLeft
                    if (prev != null && !isDragging) {
                        val delta = prev - newTopLeft
                        if (delta.getDistance() > 1f) {
                            scope.launch {
                                shiftAnim.snapTo(shiftAnim.value + delta)
                                shiftAnim.animateTo(
                                    targetValue = Offset.Zero,
                                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
                                )
                            }
                        }
                    }
                    previousLayoutTopLeft = newTopLeft
                }
            }
    ) {
        InteractiveCardWrapper(
            cardId = card.id,
            cardShape = RoundedCornerShape(24.dp),
            isDeleting = isDeleting,
            isDragging = isDragging,
            liftShadowPx = liftShadowPx,
            translationProvider = {
                if (isDragging) dragTranslationProvider() else shiftAnim.value
            },
            onCardClick = onTap,
            onDeleteClick = onDeleteClick
        ) {
            MemorialCardView(card = card)
        }
    }
}

/**
 * 🃏 支持短按编辑与删除态切换的统一手势卡片包装容器（长按拖拽已上移至外层网格容器）
 */
@Composable
private fun InteractiveCardWrapper(
    cardId: String,
    cardShape: RoundedCornerShape,
    isDeleting: Boolean,
    isDragging: Boolean,
    liftShadowPx: Float,
    translationProvider: () -> Offset,
    onCardClick: () -> Unit,
    onDeleteClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val clickScale = remember { Animatable(1f) }
    val dragScale = animateFloatAsState(
        targetValue = if (isDragging) 1.045f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "cardDragScale"
    )
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .zIndex(if (isDragging) 10f else 1f)
            .graphicsLayer {
                val offset = translationProvider()
                translationX = offset.x
                translationY = offset.y
                val combinedScale = clickScale.value * dragScale.value
                scaleX = combinedScale
                scaleY = combinedScale
                if (isDragging) {
                    shadowElevation = liftShadowPx
                    shape = cardShape
                }
            }
            .pointerInput(cardId, isDeleting) {
                detectTapGestures(
                    onTap = {
                        if (!isDeleting) {
                            scope.launch {
                                clickScale.animateTo(0.96f, tween(60))
                                clickScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                            }
                        }
                        onCardClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        content()

        AnimatedVisibility(
            visible = isDeleting && !isDragging,
            enter = fadeIn(animationSpec = tween(160)) +
                    scaleIn(initialScale = 0.8f, animationSpec = tween(180)),
            exit = fadeOut(animationSpec = tween(160)) +
                   scaleOut(targetScale = 0.8f, animationSpec = tween(180))
        ) {
            Surface(
                onClick = onDeleteClick,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = if (isDarkTheme) Color(0xFF242529) else Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF3A3D45) else Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "删除卡片",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/**
 * 📐 混排行布局智能装箱算法 (2×2 自动向后寻位搭档填补空位，4×2 独立整行)
 */
private sealed class MixedCardRow {
    data class Single4x2(val card: MemorialCard) : MixedCardRow()
    data class Pair2x2(val left: MemorialCard, val right: MemorialCard?) : MixedCardRow()
}

private fun groupCardsForLayout(cards: List<MemorialCard>): List<MixedCardRow> {
    val rows = mutableListOf<MixedCardRow>()
    val usedIndices = mutableSetOf<Int>()

    for (i in cards.indices) {
        if (i in usedIndices) continue

        val current = cards[i]
        usedIndices.add(i)

        if (current.size == MemorialCardSize.SIZE_4X2) {
            // 4×2 宽幅卡片：独占整行
            rows.add(MixedCardRow.Single4x2(current))
        } else {
            // 2×2 正方卡片：向后顺序寻找首张未使用的 2×2 卡片同行拼接补位
            var pairedCard: MemorialCard? = null
            for (j in (i + 1) until cards.size) {
                if (j !in usedIndices && cards[j].size == MemorialCardSize.SIZE_2X2) {
                    pairedCard = cards[j]
                    usedIndices.add(j)
                    break
                }
            }
            rows.add(MixedCardRow.Pair2x2(left = current, right = pairedCard))
        }
    }
    return rows
}
