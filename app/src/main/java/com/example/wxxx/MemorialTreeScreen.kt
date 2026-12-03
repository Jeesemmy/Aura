package com.example.wxxx

import android.annotation.SuppressLint
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class CanopySnowCap(
    val xRatio: Float,
    val yRatio: Float,
    val widthDp: Float,
    val heightDp: Float,
    val tiltDeg: Float,
    val alphaScale: Float
)

// 8 簇树冠积雪（4 簇饱满前景雪帽 + 4 簇半掩中景隐雪，依据穹顶曲率倾斜且严格避开挂牌区域 Y < 0.25H）
private val CANOPY_SNOW_CLUSTERS = listOf(
    // --- 中景隐雪（嵌在叶簇交叠凹陷处，透明度稍低，营造层叠纵深） ---
    CanopySnowCap(0.21f, 0.218f, 32f, 7.5f, -16f, 0.82f), // 外侧左翼弧形凹处，顺外缘向左倾斜 -16°
    CanopySnowCap(0.79f, 0.218f, 32f, 7.5f, 16f,  0.82f), // 外侧右翼弧形凹处，顺外缘向右倾斜 +16°
    CanopySnowCap(0.42f, 0.118f, 26f, 6.8f, -7f,  0.78f), // 中央左鞍部隐蔽雪堆，微倾 -7°
    CanopySnowCap(0.58f, 0.118f, 26f, 6.8f, 7f,   0.78f), // 中央右鞍部隐蔽雪堆，微倾 +7°

    // --- 前景雪帽（覆于树冠最外层饱满叶簇顶部，明亮通透） ---
    CanopySnowCap(0.50f, 0.088f, 50f, 11.0f, 0f,   1.00f), // 中央主峰穹顶大雪帽，居中水平 0°
    CanopySnowCap(0.34f, 0.135f, 42f, 9.5f,  -14f, 0.98f), // 左上方树肩雪帽，向左倾斜 -14°
    CanopySnowCap(0.66f, 0.135f, 42f, 9.5f,  14f,  0.98f), // 右上方树肩雪帽，向右倾斜 +14°
    CanopySnowCap(0.50f, 0.168f, 36f, 8.5f,  0f,   0.94f)  // 中央核心前层受雪叶簇，居中水平 0°
)

private class TreeDrawPaths {
    val grassMoundPath = Path()
    val trunkPath = Path()
    val highlightStrokePath = Path()
    val grain1 = Path()
    val grain2 = Path()
    val grain3 = Path()
    val rootCreaseLeft = Path()
    val rootCreaseRight = Path()
    val grassClusterLeft1 = Path()
    val grassClusterLeft2 = Path()
    val grassClusterLeft3 = Path()
    val grassClusterMid1 = Path()
    val grassClusterMid2 = Path()
    val grassClusterMid3 = Path()
    val grassClusterRight1 = Path()
    val grassClusterRight2 = Path()
    val grassClusterRight3 = Path()
    val rootSnowPath1 = Path()
    val rootSnowPath2 = Path()
    val sharedBranchPath = Path()
    val sharedStarPath = Path()
    val sharedSnowCapPath = Path()
    val sharedPetalPath = Path()
    val leftTwigPath = Path()
    val sharedJunctionLeafPath = Path()
    val sharedStemPath = Path()
    val sharedLeftCalyxPath = Path()
    val sharedRightCalyxPath = Path()
    val signSnowPath = Path()
    val grainPath1 = Path()
    val grainPath2 = Path()
    val applePath = Path()
    val appleStemPath = Path()
    val appleLeafPath = Path()
    val blade1 = Path()
    val blade2 = Path()
    val blade3 = Path()
    val sharedFoliageLeafPath = Path()
    val sharedFoliagePetalPath = Path()
}

/**
 * 🌳 [Aura Tab 2：「纪念大树」自定义贴纸与倒数日模块]
 * // 艺术大树与时间树双视图入口（支持 14 层 Canvas 绘制、挂载果实及三态天气联动）
 * 严格遵照：
 * 1. 全系大圆角（22.dp / 24.dp）与毛玻璃半透明容器质感；
 * 2. 上半部分「纪念大树」交互选择器（树干/分支线 + 4挂载卡片带 Q 弹触觉动效）；
 * 3. 中部分割线 + 下半部分「已添加」2×2 与 4×2 混合排布标准桌面微件比例展示；
 * 4. 长按卡片管理（排序/删除）与虚线大圆角空状态引导。
 */
@Composable
fun MemorialTreeScreen(
    onOpenCreateCard: (MemorialCardType, MemorialCardSize) -> Unit,
    onEditCard: (MemorialCard) -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    nestedScrollConnection: NestedScrollConnection? = null,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDarkTheme = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val repository = remember { MemorialRepository.getInstance(context) }
    val cards by repository.cards.collectAsState()

    // 🌤️ 动态天气状态驱动
    androidx.compose.runtime.LaunchedEffect(Unit) {
        TreeWeatherState.init(context)
    }
    val weatherMode = TreeWeatherState.currentMode

    // 🌟 原地卡片删除状态：当前激活删除态的卡片 ID (长按激活居中浮动红色垃圾桶按钮)
    var deletingCardId by remember { mutableStateOf<String?>(null) }
    var deleteTimerNonce by remember { mutableIntStateOf(0) } // 🌟 3 秒无操作自动淡出计时计数器
    var showQaDialog by rememberSaveable { mutableStateOf(false) }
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
                        showQaDialog = true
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

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Z 轴最底层：铺满全屏 Edge-to-Edge 的独立动态天气背景 (覆盖状态栏至底栏下方)
        TreeWeatherBackground(
            weatherMode = weatherMode,
            isDarkTheme = isDarkTheme,
            isPaused = isPaused,
            modifier = Modifier.fillMaxSize()
        )

        val scrollModifier = if (nestedScrollConnection != null) {
            Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
                .verticalScroll(scrollState)
        } else {
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        }

        Column(
            modifier = scrollModifier
        ) {
            // -------------------------------------------------------------
            // 1. 上半部分：「灵感愿望树」动态艺术大树与六果实 (带 120Hz 微风摆动与钟摆物理动效)
            // -------------------------------------------------------------
            ArtisticWishTreeSection(
                onOpenCreateCard = onOpenCreateCard,
                isDarkTheme = isDarkTheme,
                weatherMode = weatherMode,
                isPaused = isPaused
            )

            Spacer(modifier = Modifier.height(14.dp))

        // -------------------------------------------------------------
        // 2. 中部分割线与小标题 (右侧分割线顺延至与下方卡片右边缘 16.dp 对齐)
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "小组件",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.width(6.dp))

            // [ 数量 ? ] 精致轻盈小胶囊 (点击打开温馨提醒弹窗)
            Surface(
                modifier = Modifier
                    .height(21.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        AuraHaptics.perform(haptic)
                        isBatteryOptIgnored = WidgetKeepAliveHelper.isIgnoringBatteryOptimizations(context)
                        isExactAlarmGranted = WidgetKeepAliveHelper.isExactAlarmGranted(context)
                        isFirstTimeAutoGuide = false
                        showQaDialog = true
                    },
                shape = RoundedCornerShape(50),
                color = if (isDarkTheme) Color(0xFF1E293B).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.85f),
                border = BorderStroke(
                    0.6.dp,
                    if (isDarkTheme) Color(0xFF475569).copy(alpha = 0.65f) else Color(0xFFCBD5E1).copy(alpha = 0.65f)
                ),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = 8.dp, end = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 左侧动态计数
                    Text(
                        text = "${cards.size}",
                        fontSize = 11.5.sp,
                        lineHeight = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B),
                        style = LocalTextStyle.current.copy(
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false),
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )

                    // 5dp 呼吸间距 (移除原垂直分割线)
                    Spacer(modifier = Modifier.width(5.dp))

                    // 右侧 15dp 浅翠绿圆形 ? 徽标 (与胶囊上、右、下保持 3dp 同心圆对称间距)
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color(0xFF10B578).copy(alpha = 0.25f) else Color(0xFFD1FAE5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "?",
                            fontSize = 10.5.sp,
                            lineHeight = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = Color(0xFF10B578),
                            style = LocalTextStyle.current.copy(
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false),
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(0.8.dp)
                    .background(if (isDarkTheme) Color.White.copy(alpha = 0.12f) else Color(0xFF334155).copy(alpha = 0.18f))
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // -------------------------------------------------------------
        // 4. 下半部分：「已添加」圆角卡片混排展示区
        // -------------------------------------------------------------
        if (cards.isEmpty()) {
            // 空状态引导：彻底移除底框与描边，使嫩芽图标与提示文案自然融入全屏草坡
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(160.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = "种子",
                        tint = Color(0xFF10B981).copy(alpha = 0.85f),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "点击树枝上的卡片，开始制作吧~",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDarkTheme) Color(0xFFF1F5F9).copy(alpha = 0.82f) else Color(0xFF1E293B).copy(alpha = 0.75f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // 混排卡片展示列表
            val rows = remember(cards) { groupCardsForLayout(cards) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rows.forEach { rowItem ->
                    when (rowItem) {
                        is MixedCardRow.Single4x2 -> {
                            key(rowItem.card.id) {
                                // 4×2 独立整行 (标准桌面小组件 2:1 宽幅)
                                InteractiveCardWrapper(
                                    isDeleting = deletingCardId == rowItem.card.id,
                                    onCardClick = {
                                        if (deletingCardId != null) {
                                            deletingCardId = null
                                        } else {
                                            onEditCard(rowItem.card)
                                        }
                                    },
                                    onLongClick = {
                                        AuraHaptics.perform(haptic)
                                        deletingCardId = rowItem.card.id
                                        deleteTimerNonce++
                                    },
                                    onDeleteClick = {
                                        AuraHaptics.perform(haptic)
                                        val cardIdToDelete = rowItem.card.id
                                        deletingCardId = null
                                        scope.launch { repository.deleteCard(cardIdToDelete) }
                                    }
                                ) {
                                    MemorialCardView(card = rowItem.card)
                                }
                            }
                        }

                        is MixedCardRow.Pair2x2 -> {
                            val rowKey = "${rowItem.left.id}_${rowItem.right?.id ?: "empty"}"
                            key(rowKey) {
                                // 2×2 并排成行 (各占 50% 宽度，保留均匀间隔)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        key(rowItem.left.id) {
                                            InteractiveCardWrapper(
                                                isDeleting = deletingCardId == rowItem.left.id,
                                                onCardClick = {
                                                    if (deletingCardId != null) {
                                                        deletingCardId = null
                                                    } else {
                                                        onEditCard(rowItem.left)
                                                    }
                                                },
                                                onLongClick = {
                                                    AuraHaptics.perform(haptic)
                                                    deletingCardId = rowItem.left.id
                                                    deleteTimerNonce++
                                                },
                                                onDeleteClick = {
                                                    AuraHaptics.perform(haptic)
                                                    val cardIdToDelete = rowItem.left.id
                                                    deletingCardId = null
                                                    scope.launch { repository.deleteCard(cardIdToDelete) }
                                                }
                                            ) {
                                                MemorialCardView(card = rowItem.left)
                                            }
                                        }
                                    }

                                    if (rowItem.right != null) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            key(rowItem.right.id) {
                                                InteractiveCardWrapper(
                                                    isDeleting = deletingCardId == rowItem.right.id,
                                                    onCardClick = {
                                                        if (deletingCardId != null) {
                                                            deletingCardId = null
                                                        } else {
                                                            onEditCard(rowItem.right)
                                                        }
                                                    },
                                                    onLongClick = {
                                                        AuraHaptics.perform(haptic)
                                                        deletingCardId = rowItem.right.id
                                                        deleteTimerNonce++
                                                    },
                                                    onDeleteClick = {
                                                        AuraHaptics.perform(haptic)
                                                        val cardIdToDelete = rowItem.right.id
                                                        deletingCardId = null
                                                        scope.launch { repository.deleteCard(cardIdToDelete) }
                                                    }
                                                ) {
                                                    MemorialCardView(card = rowItem.right)
                                                }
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

        // -------------------------------------------------------------
        // 底部安全留白：1:1 对齐 Tab 4 底部呼吸留白，底栏展开时不遮挡最后一张卡片
        // -------------------------------------------------------------
        Spacer(modifier = Modifier.height(130.dp).navigationBarsPadding())
    }

    // 💡 小组件添加方式「温馨提醒」与后台防失效自检居中浮动弹窗 (点击弹窗外部空白区域即可关闭)
    if (showQaDialog) {
        Dialog(
            onDismissRequest = { showQaDialog = false },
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
                color = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                border = BorderStroke(
                    1.dp,
                    if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.6f) else Color(0xFFE2E8F0)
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
                            text = if (isFirstTimeAutoGuide) "小组件后台保活自检" else "温馨提醒",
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
                        color = if (isDarkTheme) Color(0xFF0F172A).copy(alpha = 0.6f) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            1.dp,
                            if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFE2E8F0)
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
                                            AuraHaptics.perform(haptic)
                                            WidgetKeepAliveHelper.requestIgnoreBatteryOptimizations(context)
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF10B981)
                                    ) {
                                        Text(
                                            text = "去开启",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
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
                                            AuraHaptics.perform(haptic)
                                            WidgetKeepAliveHelper.openExactAlarmSettings(context)
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF10B981)
                                    ) {
                                        Text(
                                            text = "去开启",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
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
                                        AuraHaptics.perform(haptic)
                                        WidgetKeepAliveHelper.openAutoStartSettings(context)
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF10B981)
                                ) {
                                    Text(
                                        text = "去设置",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 底部操作按钮：根据是否为首次自动弹窗展示不同按钮形态
                    if (isFirstTimeAutoGuide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 不再提示
                            Surface(
                                onClick = {
                                    AuraHaptics.perform(haptic)
                                    com.example.wxxx.widget.WidgetBindingStore.setWidgetKeepAliveGuideDismissed(context, true)
                                    showQaDialog = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFF1F5F9),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDarkTheme) Color(0xFF475569).copy(alpha = 0.4f) else Color(0xFFE2E8F0)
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
                                    AuraHaptics.perform(haptic)
                                    showQaDialog = false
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
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            onClick = {
                                AuraHaptics.perform(haptic)
                                showQaDialog = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    color = Color.White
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
 * 🍃 果实挂件元数据定义
 */
private data class FruitData(
    val id: Int,
    val title: String,
    val icon: ImageVector,
    val xRatio: Float,
    val yRatio: Float,
    val stringLengthDp: androidx.compose.ui.unit.Dp,
    val phaseOffset: Float
)

private data class FruitColors(
    val cardBrush: Brush,
    val cardBorder: Color,
    val iconBg: Color,
    val iconTint: Color,
    val textColor: Color,
    val topDewHighlight: Color
)

/**
 * 🍃 微风飘落树叶与花瓣粒子元数据定义
 */
private enum class FoliageType { LEAF, PETAL }

private data class FallingFoliage(
    val id: Long,
    val type: FoliageType,
    val birthTimeMs: Long,
    val startXRatio: Float,
    val startYRatio: Float,
    val endXRatio: Float,
    val groundOffsetDp: Float,
    val fallDurationMs: Long,
    val swayAmpDp: Float,
    val swayPhase: Float,
    val maxRotationDeg: Float,
    val sizeDp: Float,
    val colorIndex: Int
)

/**
 * 🎨 水彩点彩绿叶笔触元数据
 */
private data class WatercolorDab(
    val xRatio: Float,
    val yRatio: Float,
    val radiusXdp: Float,
    val radiusYdp: Float,
    val angleDeg: Float,
    val alpha: Float,
    val colorTier: Int // 0: 深森绿阴影 (~30%), 1: 中层鲜翠绿 (~45%), 2: 顶层柠檬黄绿高光 (~25%)
)

/**
 * 🌸 淡粉樱花点彩笔触元数据
 */
private data class BlossomDab(
    val xRatio: Float,
    val yRatio: Float,
    val radiusDp: Float,
    val alpha: Float,
    val colorIndex: Int
)

/**
 * 🍃 外缘飞散点彩笔触元数据
 */
private data class OuterSpeck(
    val xRatio: Float,
    val yRatio: Float,
    val radiusDp: Float,
    val isFlower: Boolean
)

/**
 * ✨ 白色四芒星光点元数据
 */
private data class StarSpark(
    val xRatio: Float,
    val yRatio: Float,
    val sizeDp: Float,
    val phaseOffset: Float
)

/**
 * 🎋 穿插深褐内枝元数据
 */
private data class InnerBranch(
    val startXRatio: Float,
    val startYRatio: Float,
    val ctrlXRatio: Float,
    val ctrlYRatio: Float,
    val endXRatio: Float,
    val endYRatio: Float,
    val strokeWidthDp: Float
)

private data class WatercolorTreeData(
    val underlayDabs: List<WatercolorDab>,
    val dabs: List<WatercolorDab>,
    val overlayDabs: List<WatercolorDab>,
    val blossoms: List<BlossomDab>,
    val specks: List<OuterSpeck>,
    val sparks: List<StarSpark>
)

/**
 * 🎨 生成手绘水彩点彩大树数据结构（基于固定种子 Random(20261116)）
 * 构建立体蓬松「云朵穹顶」树冠（纵向厚度占 46% 以上，从 Y ≈ 0.08H 延伸至 Y ≈ 0.54H）
 * 并采用“树枝后方衬底 + 树枝前方叠叶”的夹心立体加密方案填实中上腹地，消除白底镂空
 */
private fun generateWatercolorTreeData(): WatercolorTreeData {
    val rng = java.util.Random(20261116L)

    // -----------------------------------------------------------------
    // 1. 内枝后方衬底叶丛 (约 72 笔中大号水彩笔触，消除中上核心大面积露白)
    // -----------------------------------------------------------------
    val underlayDabs = ArrayList<WatercolorDab>(72)
    val underlayClusters = listOf(
        Triple(0.45f, 0.23f, Pair(0.10f, 0.08f)),
        Triple(0.55f, 0.25f, Pair(0.10f, 0.08f)),
        Triple(0.50f, 0.30f, Pair(0.12f, 0.08f))
    )
    for ((idx, cluster) in underlayClusters.withIndex()) {
        val cx = cluster.first
        val cy = cluster.second
        val rx = cluster.third.first
        val ry = cluster.third.second
        val count = if (idx == 2) 22 else 25
        for (i in 0 until count) {
            val u = rng.nextFloat() + rng.nextFloat()
            val r = if (u > 1f) 2f - u else u
            val theta = rng.nextFloat() * 2f * Math.PI.toFloat()
            val x = (cx + r * rx * cos(theta)).coerceIn(0.34f, 0.66f)
            val y = (cy + r * ry * sin(theta)).coerceIn(0.16f, 0.36f)

            // 中大号水彩笔触 (10.dp ~ 17.dp)
            val radiusXdp = 10.0f + rng.nextFloat() * 7.0f
            val radiusYdp = 7.0f + rng.nextFloat() * 5.0f
            val angleDeg = -40f + rng.nextFloat() * 80f
            // 半透明度 0.78f ~ 0.92f，填实白底缝隙（仅保留 3%~5% 极微呼吸孔）
            val alpha = 0.78f + rng.nextFloat() * 0.14f

            // 色彩以温润的中层鲜翠绿为主 (~75%)，搭配少量深森绿 (~25%) 作为景深阴影
            val colorTier = if (rng.nextFloat() < 0.25f) 0 else 1
            underlayDabs.add(WatercolorDab(x, y, radiusXdp, radiusYdp, angleDeg, alpha, colorTier))
        }
    }
    // 阴影先画，鲜绿在上
    underlayDabs.sortBy { it.colorTier }

    // -----------------------------------------------------------------
    // 2. 穹顶主体：10 个有机错落的水彩树冠子叶团簇 (400 笔立体体积点彩)
    // -----------------------------------------------------------------
    val dabs = ArrayList<WatercolorDab>(400)
    val lobes = listOf(
        // 1. 顶部中央主峰 (向上隆起穹顶，最高点到达 Y ≈ 0.08H)
        Triple(0.50f, 0.17f, Pair(0.18f, 0.090f)),
        // 2. 中上左副峰
        Triple(0.35f, 0.22f, Pair(0.16f, 0.095f)),
        // 3. 中上右副峰
        Triple(0.65f, 0.22f, Pair(0.16f, 0.095f)),
        // 4. 中层饱满左侧翼
        Triple(0.22f, 0.30f, Pair(0.15f, 0.100f)),
        // 5. 中层饱满右侧翼
        Triple(0.78f, 0.30f, Pair(0.15f, 0.100f)),
        // 6. 中层中央核心叶冠
        Triple(0.50f, 0.30f, Pair(0.20f, 0.105f)),
        // 7. 下层自然下垂左叶簇
        Triple(0.27f, 0.40f, Pair(0.15f, 0.100f)),
        // 8. 下层自然下垂右叶簇
        Triple(0.73f, 0.40f, Pair(0.15f, 0.100f)),
        // 9. 下层近主干左侧丰满簇 (延伸至 Y ≈ 0.54H)
        Triple(0.38f, 0.46f, Pair(0.13f, 0.085f)),
        // 10. 下层近主干右侧丰满簇 (延伸至 Y ≈ 0.54H)
        Triple(0.62f, 0.46f, Pair(0.13f, 0.085f))
    )

    for (lobe in lobes) {
        val cx = lobe.first
        val cy = lobe.second
        val rx = lobe.third.first
        val ry = lobe.third.second
        for (i in 0 until 40) {
            val u = rng.nextFloat() + rng.nextFloat()
            val r = if (u > 1f) 2f - u else u
            val theta = rng.nextFloat() * 2f * Math.PI.toFloat()
            val x = cx + r * rx * cos(theta)
            // 确保最高点安全留白在 Y >= 0.075H 处，绝对避开状态栏与挖孔
            val rawY = cy + r * ry * sin(theta)
            val y = rawY.coerceAtLeast(0.075f)

            // 点彩笔触尺寸：长轴 5.5dp ~ 17dp，短轴 3.5dp ~ 10dp (错落交织)
            val radiusXdp = 5.5f + rng.nextFloat() * 11.5f
            val radiusYdp = 3.5f + rng.nextFloat() * 6.5f
            val angleDeg = -45f + rng.nextFloat() * 90f
            val alpha = 0.60f + rng.nextFloat() * 0.30f

            // 强化 3D 蓬松体积光影：
            // 子团簇上半部受光面 (deltaY < -0.20) 集中染柠檬黄绿高光 (Tier 2)
            // 子团簇下半部背光面 (deltaY > +0.20) 集中染深森绿阴影 (Tier 0)
            // 中间过渡区为鲜翡翠绿 (Tier 1)
            val deltaYNorm = (y - cy) / ry
            val tierRoll = rng.nextFloat()
            val colorTier = when {
                deltaYNorm < -0.22f || (deltaYNorm < 0.10f && tierRoll < 0.30f) || y < 0.14f -> 2 // 高光
                deltaYNorm > 0.22f || (deltaYNorm > -0.10f && tierRoll < 0.35f) -> 0 // 阴影
                else -> 1 // 中层鲜绿
            }
            dabs.add(WatercolorDab(x, y, radiusXdp, radiusYdp, angleDeg, alpha, colorTier))
        }
    }

    // 按光影深度排序渲染：阴影层在下，鲜绿中层，柠檬黄绿高光在最上层
    dabs.sortBy { it.colorTier }

    // 2 艘帆船装饰配置挂载于左侧远景湖面，右侧湖面留白展现倒影
    // -----------------------------------------------------------------
    // 3. 内枝前方交错嫩叶 (约 45 笔小号向阳嫩绿高光，营造“枝在叶中长”立体感)
    // -----------------------------------------------------------------
    val overlayDabs = ArrayList<WatercolorDab>(45)
    val overlayCenters = listOf(
        Pair(0.44f, 0.22f), Pair(0.56f, 0.24f),
        Pair(0.48f, 0.28f), Pair(0.52f, 0.32f),
        Pair(0.40f, 0.27f), Pair(0.60f, 0.29f)
    )
    for (center in overlayCenters) {
        val count = 7 + rng.nextInt(2)
        for (i in 0 until count) {
            if (overlayDabs.size >= 45) break
            val ox = (center.first + (rng.nextFloat() - 0.5f) * 0.08f).coerceIn(0.35f, 0.65f)
            val oy = (center.second + (rng.nextFloat() - 0.5f) * 0.07f).coerceIn(0.17f, 0.35f)

            // 小号向阳嫩绿高光点触 (6.dp ~ 12.dp)
            val radiusXdp = 6.0f + rng.nextFloat() * 6.0f
            val radiusYdp = 4.0f + rng.nextFloat() * 4.0f
            val angleDeg = -45f + rng.nextFloat() * 90f
            val alpha = 0.72f + rng.nextFloat() * 0.22f

            // 主要为 Tier 2 (向阳高光柠檬黄绿)，部分 Tier 1 (鲜翡翠绿)
            val colorTier = if (rng.nextFloat() < 0.70f) 2 else 1
            overlayDabs.add(WatercolorDab(ox, oy, radiusXdp, radiusYdp, angleDeg, alpha, colorTier))
        }
    }

    // // 64 片微风动态树叶配置：10 种温暖秋阳与绿意色阶，120Hz 微风摇曳轨迹，与光影随风呼吸
    // 🌸 64 处淡粉与桃粉樱花水彩点彩 (茂密树冠 + 核心腹地自然穿插)
    val blossoms = ArrayList<BlossomDab>(64)
    val blossomCenters = listOf(
        Pair(0.50f, 0.12f), Pair(0.42f, 0.17f), Pair(0.58f, 0.17f),
        Pair(0.30f, 0.22f), Pair(0.70f, 0.22f), Pair(0.20f, 0.30f),
        Pair(0.80f, 0.30f), Pair(0.36f, 0.32f), Pair(0.64f, 0.32f),
        Pair(0.48f, 0.26f), Pair(0.25f, 0.40f), Pair(0.75f, 0.40f),
        Pair(0.38f, 0.45f), Pair(0.62f, 0.45f),
        // 核心腹地穿插樱花点彩 (12~15 笔)
        Pair(0.45f, 0.22f), Pair(0.55f, 0.24f),
        Pair(0.50f, 0.28f), Pair(0.42f, 0.30f)
    )
    for (center in blossomCenters) {
        val count = 3 + rng.nextInt(2)
        for (k in 0 until count) {
            val bx = center.first + (rng.nextFloat() - 0.5f) * 0.05f
            val by = (center.second + (rng.nextFloat() - 0.5f) * 0.045f).coerceAtLeast(0.08f)
            val rad = 3.5f + rng.nextFloat() * 4.2f
            val alpha = 0.65f + rng.nextFloat() * 0.28f
            val cIdx = rng.nextInt(3)
            blossoms.add(BlossomDab(bx, by, rad, alpha, cIdx))
        }
    }

    // 🍃 26 颗外缘飞散点彩 (绿叶/花瓣微粒飘逸逸出树冠穹顶)
    val specks = ArrayList<OuterSpeck>(26)
    for (k in 0 until 26) {
        val angle = rng.nextFloat() * 2f * Math.PI.toFloat()
        val dist = 1.05f + rng.nextFloat() * 0.22f
        val sx = (0.50f + dist * 0.40f * cos(angle)).coerceIn(0.06f, 0.94f)
        val sy = (0.30f + dist * 0.22f * sin(angle)).coerceIn(0.06f, 0.56f)
        val rad = 2.0f + rng.nextFloat() * 3.0f
        val isFlower = rng.nextBoolean()
        specks.add(OuterSpeck(sx, sy, rad, isFlower))
    }

    // ✨ 10 颗白色四芒星光点 (✦) (包含核心腹地 2 颗星芒闪烁)
    val sparks = listOf(
        StarSpark(0.50f, 0.10f, 10.0f, 0.0f),
        StarSpark(0.34f, 0.18f, 8.5f, 1.2f),
        StarSpark(0.66f, 0.18f, 8.5f, 2.5f),
        StarSpark(0.22f, 0.26f, 8.0f, 3.8f),
        StarSpark(0.78f, 0.26f, 8.0f, 4.7f),
        StarSpark(0.48f, 0.28f, 9.5f, 0.8f),
        StarSpark(0.36f, 0.42f, 8.0f, 2.1f),
        StarSpark(0.64f, 0.42f, 8.0f, 3.4f),
        // 核心腹地 2 颗星芒
        StarSpark(0.45f, 0.24f, 8.5f, 1.5f),
        StarSpark(0.55f, 0.27f, 9.0f, 4.2f)
    )

    return WatercolorTreeData(underlayDabs, dabs, overlayDabs, blossoms, specks, sparks)
}

/**
 * 🌳「灵感愿望树」上半部分全新艺术重绘：「水彩点彩手绘风」蓬松云朵穹顶大树
 * 包含：
 * 1. 提升画布高度至 430.dp，使下半部分列表自然下移，完整呈现修长挺拔的树干全身比例；
 * 2. 10 个错落立体子叶团簇构建蓬松云朵穹顶（纵向厚度覆盖 Y ≈ 0.08H 至 0.54H，占比超 46%）；
 * 3. 400 笔水彩点彩与 3D 蓬松体积光影（向阳柠檬黄绿、中层翡翠绿、背光深森绿）；
 * 4. 树干从底部草坡 (Y ≈ 0.93H) 挺拔生长至树冠腹地 (Y ≈ 0.44H)，于 Y ≈ 0.48H 伸出 6 根粗壮分叉主枝支撑左右与上方叶团；
 * 5. 6 颗果实垂挂在树冠下沿左右分列，为中央木纹树干让出充裕视野，视觉中心醒目清爽；
 * 6. 50 处淡粉桃粉樱花水彩、8 颗呼吸闪烁四芒星（✦）与 120Hz 微风钟摆物理摆动。
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ArtisticWishTreeSection(
    onOpenCreateCard: (MemorialCardType, MemorialCardSize) -> Unit,
    isDarkTheme: Boolean,
    weatherMode: TreeWeatherMode = TreeWeatherState.currentMode,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val view = LocalView.current

    val infiniteTransition = rememberInfiniteTransition(label = "WillowBreeze")
    val breezePhaseAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "BreezePhase"
    )
    val breezePhase = if (isPaused) 0f else breezePhaseAnim

    // 成熟果实点击 Q 弹缩放
    val scaleFruit1 = remember { Animatable(1f) }
    val scaleFruit2 = remember { Animatable(1f) }
    var lastFruitClickTime by remember { mutableLongStateOf(0L) }

    // 🍃 动态微风飘落与落地树叶及花瓣粒子状态管理 (35% 概率采样，同屏上限 5 片，落地停留 5000ms 后平滑淡出)
    val fallingFoliageList = remember { mutableStateListOf<FallingFoliage>() }
    var nextFoliageId by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isPaused) {
        if (isPaused) return@LaunchedEffect
        var lastSampleTime = SystemClock.uptimeMillis()
        while (isActive) {
            val nowMs = SystemClock.uptimeMillis()
            // 每 2100ms（半微风周期）采样一次：35% 概率触发飘落，严格受总上限 5 片约束
            if (nowMs - lastSampleTime >= 2100L) {
                lastSampleTime = nowMs
                if (Random.nextFloat() < 0.35f && fallingFoliageList.size < 5) {
                    val count = if (Random.nextFloat() < 0.25f && fallingFoliageList.size <= 3) 2 else 1
                    repeat(count) {
                        val type = if (Random.nextBoolean()) FoliageType.LEAF else FoliageType.PETAL
                        val fallDuration = Random.nextLong(2400L, 3001L)
                        fallingFoliageList.add(
                            FallingFoliage(
                                id = ++nextFoliageId,
                                type = type,
                                birthTimeMs = nowMs,
                                startXRatio = Random.nextFloat() * 0.44f + 0.28f, // 0.28f .. 0.72f (树冠中下层)
                                startYRatio = Random.nextFloat() * 0.16f + 0.34f, // 0.34f .. 0.50f
                                endXRatio = Random.nextFloat() * 0.34f + 0.33f,   // 0.33f .. 0.67f (树干底部草丛，避开 0.22W 木牌)
                                groundOffsetDp = Random.nextFloat() * 8f - 4f,     // groundY ± 4.dp
                                fallDurationMs = fallDuration,
                                swayAmpDp = Random.nextFloat() * 6f + 7f,         // 7dp .. 13dp
                                swayPhase = Random.nextFloat() * (2 * Math.PI.toFloat()),
                                maxRotationDeg = (Random.nextFloat() * 2f - 1f) * 160f,
                                sizeDp = Random.nextFloat() * 2f + 5.5f,          // 5.5dp .. 7.5dp
                                colorIndex = Random.nextInt(2)
                            )
                        )
                    }
                }
            }
            // 清理超过总生命周期 (fallDurationMs + 5000L 停留 + 700L 淡出) 的粒子
            fallingFoliageList.removeAll { foliage ->
                nowMs - foliage.birthTimeMs >= foliage.fallDurationMs + 5700L
            }
            delay(100L)
        }
    }

    // 2 颗成熟功能果实锚点（#1 贴纸 10%、#2 倒数日 26%），垂挂于左侧主枝桠与树冠下沿
    val fruits = remember {
        listOf(
            FruitData(1, "贴纸", Icons.Rounded.Style, 0.10f, 0.46f, 22.dp, 0.0f),
            FruitData(2, "倒数日", Icons.Rounded.CalendarToday, 0.26f, 0.49f, 18.dp, 0.55f)
        )
    }

    // 水彩点彩树叶、花簇与星芒固定数据集
    val treeData = remember { generateWatercolorTreeData() }

    // 6 根粗壮深褐分叉主枝（牢固支撑树冠骨架，连接粗壮树干与左右/上方叶团）
    val innerBranches = remember {
        listOf(
            // 1. 左下粗壮支撑主枝 (托起左下与侧翼叶团)
            InnerBranch(0.46f, 0.48f, 0.36f, 0.44f, 0.26f, 0.40f, 3.4f),
            // 2. 左上粗壮分叉主枝 (延伸托起中上左副峰)
            InnerBranch(0.48f, 0.46f, 0.40f, 0.34f, 0.34f, 0.24f, 3.0f),
            // 3. 中左向上穿插主枝 (直通顶部中央主峰)
            InnerBranch(0.49f, 0.43f, 0.46f, 0.30f, 0.48f, 0.19f, 2.8f),
            // 4. 中右向上穿插主枝 (直通顶部中央主峰)
            InnerBranch(0.51f, 0.43f, 0.54f, 0.30f, 0.52f, 0.19f, 2.8f),
            // 5. 右上粗壮分叉主枝 (延伸托起中上右副峰)
            InnerBranch(0.52f, 0.46f, 0.60f, 0.34f, 0.66f, 0.24f, 3.0f),
            // 6. 右下粗壮支撑主枝 (托起右下与侧翼叶团)
            InnerBranch(0.54f, 0.48f, 0.64f, 0.44f, 0.74f, 0.40f, 3.4f)
        )
    }

    // 4 片随风旋转飘落的水彩落叶与花瓣
    val driftingPetals = remember {
        listOf(
            Triple(0.18f, 0.42f, 0.2f),
            Triple(0.34f, 0.58f, 1.8f),
            Triple(0.66f, 0.55f, 3.4f),
            Triple(0.84f, 0.44f, 5.0f)
        )
    }

    val cardWidth = 46.dp
    val cardHeight = 66.dp
    val cardWidthPx = with(density) { cardWidth.toPx() }
    val stringLengthsPx = remember(density) {
        fruits.map { with(density) { it.stringLengthDp.toPx() } }
    }
    val swayAmpX = with(density) { 2.2.dp.toPx() }
    val swayAmpY = with(density) { 0.9.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 4.dp)
            .height(430.dp)
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val midX = widthPx / 2f
        val trunkBottomY = heightPx - with(density) { 10.dp.toPx() }

        // 🌟 宽屏比例保护：限制大树主体水平跨度上限为 460.dp，保持手机端 (<= 460.dp) 像素完全一致
        val treeSpanWidth = widthPx.coerceAtMost(with(density) { 460.dp.toPx() })
        val treeLeft = midX - treeSpanWidth * 0.5f

        // 🌟 预分配可复用 Path 几何对象，杜绝 120Hz DrawScope 内逐帧分配
        val treePaths = remember { TreeDrawPaths() }

        // 🌟 缓存渐变 Brush 对象，避免 120Hz 逐帧重建着色器
        val glowBrush = remember(isDarkTheme, midX, heightPx, density) {
            val center = Offset(midX, heightPx * 0.28f)
            val radius = with(density) { 200.dp.toPx() }
            if (isDarkTheme) {
                Brush.radialGradient(
                    listOf(
                        Color(0xFF34D399).copy(alpha = 0.24f),
                        Color(0xFF38BDF8).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                )
            } else {
                Brush.radialGradient(
                    listOf(
                        Color(0xFFFFF9C4).copy(alpha = 0.30f),
                        Color(0xFFA5D6A7).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                )
            }
        }

        val grassBrush = remember(isDarkTheme, trunkBottomY, density) {
            val y1 = trunkBottomY - with(density) { 24.dp.toPx() }
            val y2 = trunkBottomY + with(density) { 8.dp.toPx() }
            if (isDarkTheme) {
                Brush.verticalGradient(
                    listOf(Color(0xFF10B981).copy(alpha = 0.32f), Color.Transparent),
                    startY = y1,
                    endY = y2
                )
            } else {
                Brush.verticalGradient(
                    listOf(Color(0xFF81C784).copy(alpha = 0.45f), Color.Transparent),
                    startY = y1,
                    endY = y2
                )
            }
        }

        val trunkBrush = remember(isDarkTheme, heightPx, trunkBottomY, density) {
            val y1 = heightPx * 0.40f
            val y2 = trunkBottomY + with(density) { 2.dp.toPx() }
            if (isDarkTheme) {
                Brush.verticalGradient(
                    listOf(Color(0xFF6D4C41), Color(0xFF4E342E), Color(0xFF3E2723)),
                    startY = y1,
                    endY = y2
                )
            } else {
                Brush.verticalGradient(
                    listOf(Color(0xFF8D6E63), Color(0xFF6D4C41), Color(0xFF4E342E)),
                    startY = y1,
                    endY = y2
                )
            }
        }

        val snowCapBrushes = remember(isDarkTheme, heightPx, density) {
            CANOPY_SNOW_CLUSTERS.map { cap ->
                val capY = heightPx * cap.yRatio
                val capH = with(density) { cap.heightDp.dp.toPx() }
                val topColor = if (isDarkTheme) {
                    Color(0xFFE2E8F0).copy(alpha = 0.88f * cap.alphaScale)
                } else {
                    Color(0xFFFFFFFF).copy(alpha = 0.92f * cap.alphaScale)
                }
                val bottomColor = if (isDarkTheme) {
                    Color(0xFF93C5FD).copy(alpha = 0.25f * cap.alphaScale)
                } else {
                    Color(0xFFE0F7FA).copy(alpha = 0.50f * cap.alphaScale)
                }
                Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor),
                    startY = capY - capH * 1.05f,
                    endY = capY
                )
            }
        }

        // 🌟 缓存地面横向草叶笔触与杂点，杜绝 120Hz 逐帧重复分配临时集合
        val grassStrokes = remember(midX, trunkBottomY, density) {
            listOf(
                Pair(Offset(midX - with(density) { 55.dp.toPx() }, trunkBottomY - with(density) { 2.dp.toPx() }), with(density) { 34.dp.toPx() }),
                Pair(Offset(midX - with(density) { 20.dp.toPx() }, trunkBottomY - with(density) { 10.dp.toPx() }), with(density) { 42.dp.toPx() }),
                Pair(Offset(midX + with(density) { 22.dp.toPx() }, trunkBottomY - with(density) { 7.dp.toPx() }), with(density) { 38.dp.toPx() }),
                Pair(Offset(midX + with(density) { 48.dp.toPx() }, trunkBottomY - with(density) { 2.dp.toPx() }), with(density) { 30.dp.toPx() })
            )
        }

        val flecks = remember(midX, trunkBottomY, density) {
            listOf(
                Offset(midX - with(density) { 32.dp.toPx() }, trunkBottomY - with(density) { 14.dp.toPx() }),
                Offset(midX + with(density) { 28.dp.toPx() }, trunkBottomY - with(density) { 12.dp.toPx() }),
                Offset(midX - with(density) { 10.dp.toPx() }, trunkBottomY - with(density) { 18.dp.toPx() }),
                Offset(midX + with(density) { 10.dp.toPx() }, trunkBottomY - with(density) { 16.dp.toPx() })
            )
        }

        // 🌟 缓存木牌与苹果绘制参数与 Brush
        val signCenterX = treeLeft + treeSpanWidth * 0.22f
        val signBaseY = heightPx * 0.93f
        val postWidth = with(density) { 4.5.dp.toPx() }
        val boardWidth = with(density) { 36.dp.toPx() }
        val boardHeight = with(density) { 25.dp.toPx() }
        val boardCorner = with(density) { 6.dp.toPx() }
        val boardBottomY = signBaseY - with(density) { 10.dp.toPx() }
        val boardTopY = boardBottomY - boardHeight
        val boardLeft = signCenterX - boardWidth / 2f
        val boardCenterY = (boardTopY + boardBottomY) / 2f

        val postBrush = remember(isDarkTheme, signCenterX, postWidth) {
            if (isDarkTheme) {
                Brush.horizontalGradient(
                    listOf(Color(0xFF5D4037), Color(0xFF3E2723), Color(0xFF2E1C14)),
                    startX = signCenterX - postWidth / 2f,
                    endX = signCenterX + postWidth / 2f
                )
            } else {
                Brush.horizontalGradient(
                    listOf(Color(0xFF8D6E63), Color(0xFF6D4C41), Color(0xFF5D4037)),
                    startX = signCenterX - postWidth / 2f,
                    endX = signCenterX + postWidth / 2f
                )
            }
        }

        val boardBrush = remember(isDarkTheme, boardTopY, boardBottomY) {
            if (isDarkTheme) {
                Brush.verticalGradient(
                    listOf(Color(0xFF4E342E), Color(0xFF3E2723)),
                    startY = boardTopY,
                    endY = boardBottomY
                )
            } else {
                Brush.verticalGradient(
                    listOf(Color(0xFFD7CCC8), Color(0xFFC7B8B1), Color(0xFFBCAAA4)),
                    startY = boardTopY,
                    endY = boardBottomY
                )
            }
        }

        val acx = signCenterX
        val acy = boardCenterY + with(density) { 0.8.dp.toPx() }
        val ar = with(density) { 6.8.dp.toPx() }

        val appleBrush = remember(acy, ar) {
            Brush.verticalGradient(
                listOf(Color(0xFFEF5350), Color(0xFFE53935), Color(0xFFD32F2F)),
                startY = acy - ar,
                endY = acy + ar
            )
        }

        val stemGradientColors = remember(isDarkTheme) {
            if (isDarkTheme) {
                listOf(Color(0xFF8D6E63), Color(0xFF10B981), Color(0xFF34D399))
            } else {
                listOf(Color(0xFF5D4037), Color(0xFF689F38), Color(0xFF7CB342))
            }
        }

        // =========================================================================
        // 1. Canvas 绘制「水彩点彩手绘风」动漫大树
        // =========================================================================
        Canvas(modifier = Modifier.fillMaxSize()) {
            // -------------------------------------------------------------
            // (1) 氛围晨光 / 月华光晕 (底层柔光，大半径柔和径向渐变，跟随穹顶上移)
            // -------------------------------------------------------------
            drawCircle(brush = glowBrush, radius = 200.dp.toPx(), center = Offset(midX, heightPx * 0.28f))

            // -------------------------------------------------------------
            // (2) 树下柔和水彩绿意草坡与地面笔触
            // -------------------------------------------------------------
            val grassMoundPath = treePaths.grassMoundPath.apply {
                reset()
                moveTo(midX - widthPx * 0.42f, trunkBottomY + 8.dp.toPx())
                quadraticTo(
                    midX, trunkBottomY - 24.dp.toPx(),
                    midX + widthPx * 0.42f, trunkBottomY + 8.dp.toPx()
                )
                close()
            }
            drawPath(grassMoundPath, brush = grassBrush)

            // 水彩横向草叶笔触 (加深近景层次，复用缓存集合)
            val grassStrokeColor = if (isDarkTheme) Color(0xFF059669).copy(alpha = 0.50f) else Color(0xFF689F38).copy(alpha = 0.55f)
            val strokeWidthPx = with(density) { 3.dp.toPx() }
            grassStrokes.forEach { (pos, len) ->
                drawLine(
                    color = grassStrokeColor,
                    start = Offset(pos.x - len / 2f, pos.y),
                    end = Offset(pos.x + len / 2f, pos.y),
                    strokeWidth = strokeWidthPx,
                    cap = StrokeCap.Round
                )
            }

            // 散落近景草点与小叶斑 (复用缓存集合)
            val fleckColor = if (isDarkTheme) Color(0xFF34D399).copy(alpha = 0.60f) else Color(0xFF8BC34A).copy(alpha = 0.65f)
            val fleckRadiusPx = with(density) { 2.dp.toPx() }
            flecks.forEach { pos ->
                drawCircle(color = fleckColor, radius = fleckRadiusPx, center = pos)
            }

            // -------------------------------------------------------------
            // (3) 挺拔立体暖木树干（自然树根弧度外撇 + 树底柔和投影 + 树皮木纹）
            // -------------------------------------------------------------
            // a. 树底椭圆柔和树荫投影 (低饱和度自然柔影，扎实树底接地感)
            val rootShadowW = with(density) { 62.dp.toPx() }
            val rootShadowH = with(density) { 11.dp.toPx() }
            val rootShadowColor = if (isDarkTheme) Color(0xFF064E3B).copy(alpha = 0.28f) else Color(0xFF558B2F).copy(alpha = 0.14f)
            drawOval(
                color = rootShadowColor,
                topLeft = Offset(midX - rootShadowW / 2f, trunkBottomY - rootShadowH * 0.45f),
                size = Size(rootShadowW, rootShadowH)
            )

            val trunkHalfBase = 14.dp.toPx()
            val trunkForkY = heightPx * 0.48f
            val trunkForkHalf = 7.5.dp.toPx()
            val rootFlareHeight = 16.dp.toPx()
            val rootFlareExtend = 7.5.dp.toPx()
            val rootRightX = midX + trunkHalfBase + rootFlareExtend
            val rootLeftX = midX - trunkHalfBase - rootFlareExtend

            // b. 自然外撇树根与立体树干路径 (告别生硬水平直线切口，圆润弧线收尾嵌入地面)
            val trunkPath = treePaths.trunkPath.apply {
                reset()
                // 从右侧外撇树根底部末端开始
                moveTo(rootRightX, trunkBottomY + 1.dp.toPx())
                // 右侧树根弧度向上收窄平滑过渡至正常树干
                quadraticTo(
                    midX + trunkHalfBase + 2.dp.toPx(), trunkBottomY - 7.dp.toPx(),
                    midX + trunkHalfBase, trunkBottomY - rootFlareHeight
                )
                cubicTo(
                    midX + trunkHalfBase * 0.70f, heightPx * 0.72f,
                    midX + trunkForkHalf * 1.35f, heightPx * 0.58f,
                    midX + trunkForkHalf + 4.dp.toPx(), trunkForkY
                )
                lineTo(midX + treeSpanWidth * 0.12f, heightPx * 0.42f)
                lineTo(midX + treeSpanWidth * 0.09f, heightPx * 0.41f)
                quadraticTo(
                    midX, trunkForkY - 2.dp.toPx(),
                    midX - treeSpanWidth * 0.09f, heightPx * 0.41f
                )
                lineTo(midX - treeSpanWidth * 0.12f, heightPx * 0.42f)
                lineTo(midX - trunkForkHalf - 4.dp.toPx(), trunkForkY)
                cubicTo(
                    midX - trunkForkHalf * 1.35f, heightPx * 0.58f,
                    midX - trunkHalfBase * 0.70f, heightPx * 0.72f,
                    midX - trunkHalfBase, trunkBottomY - rootFlareHeight
                )
                // 左侧树根弧度向下外撇延伸至左侧树根末端
                quadraticTo(
                    midX - trunkHalfBase - 2.dp.toPx(), trunkBottomY - 7.dp.toPx(),
                    rootLeftX, trunkBottomY + 1.dp.toPx()
                )
                // 底部圆润微弧收尾嵌入泥土地面
                cubicTo(
                    midX - 7.dp.toPx(), trunkBottomY - 1.5.dp.toPx(),
                    midX + 7.dp.toPx(), trunkBottomY - 1.5.dp.toPx(),
                    rootRightX, trunkBottomY + 1.dp.toPx()
                )
                close()
            }
            drawPath(trunkPath, brush = trunkBrush)

            // c. 树干向阳微光描边（左侧暖光高光，顺着外撇树根延展）
            val highlightStrokePath = treePaths.highlightStrokePath.apply {
                reset()
                moveTo(rootLeftX + 2.5.dp.toPx(), trunkBottomY)
                quadraticTo(
                    midX - trunkHalfBase - 0.5.dp.toPx(), trunkBottomY - 7.dp.toPx(),
                    midX - trunkHalfBase + 1.5.dp.toPx(), trunkBottomY - rootFlareHeight
                )
                cubicTo(
                    midX - trunkHalfBase * 0.70f + 1.2.dp.toPx(), heightPx * 0.72f,
                    midX - trunkForkHalf * 1.35f + 1.0.dp.toPx(), heightPx * 0.58f,
                    midX - trunkForkHalf - 3.dp.toPx(), trunkForkY
                )
            }
            val highlightColor = if (isDarkTheme) Color(0xFF8D6E63).copy(alpha = 0.55f) else Color(0xFFFFECB3).copy(alpha = 0.65f)
            drawPath(highlightStrokePath, color = highlightColor, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))

            // d. 树干手绘木纹肌理细线与树根分叉折痕线 (Wood Grain & Root Creases)
            val grainColor = if (isDarkTheme) Color(0xFF2E1C14).copy(alpha = 0.45f) else Color(0xFF3E2723).copy(alpha = 0.35f)
            val grain1 = treePaths.grain1.apply {
                reset()
                moveTo(midX - 4.5.dp.toPx(), trunkBottomY - 2.dp.toPx())
                cubicTo(
                    midX - 3.dp.toPx(), heightPx * 0.72f,
                    midX - 1.5.dp.toPx(), heightPx * 0.58f,
                    midX - 5.dp.toPx(), trunkForkY + 4.dp.toPx()
                )
            }
            val grain2 = treePaths.grain2.apply {
                reset()
                moveTo(midX + 5.5.dp.toPx(), trunkBottomY - 3.dp.toPx())
                cubicTo(
                    midX + 3.5.dp.toPx(), heightPx * 0.70f,
                    midX + 2.dp.toPx(), heightPx * 0.56f,
                    midX + 6.dp.toPx(), trunkForkY + 2.dp.toPx()
                )
            }
            val grain3 = treePaths.grain3.apply {
                reset()
                moveTo(midX, trunkBottomY - 12.dp.toPx())
                cubicTo(
                    midX + 0.5.dp.toPx(), heightPx * 0.74f,
                    midX - 0.5.dp.toPx(), heightPx * 0.62f,
                    midX + 1.dp.toPx(), trunkForkY + 14.dp.toPx()
                )
            }
            // 树根分叉根脚折痕线
            val rootCreaseLeft = treePaths.rootCreaseLeft.apply {
                reset()
                moveTo(rootLeftX + 5.dp.toPx(), trunkBottomY + 0.5.dp.toPx())
                quadraticTo(
                    midX - 11.dp.toPx(), trunkBottomY - 5.dp.toPx(),
                    midX - 8.5.dp.toPx(), trunkBottomY - 11.dp.toPx()
                )
            }
            val rootCreaseRight = treePaths.rootCreaseRight.apply {
                reset()
                moveTo(rootRightX - 5.dp.toPx(), trunkBottomY + 0.5.dp.toPx())
                quadraticTo(
                    midX + 11.dp.toPx(), trunkBottomY - 5.dp.toPx(),
                    midX + 9.dp.toPx(), trunkBottomY - 10.dp.toPx()
                )
            }
            drawPath(grain1, color = grainColor, style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grain2, color = grainColor, style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grain3, color = grainColor, style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round))
            drawPath(rootCreaseLeft, color = grainColor, style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round))
            drawPath(rootCreaseRight, color = grainColor, style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round))

            // -------------------------------------------------------------
            // (3.5) 前景嫩绿小草簇（自然遮挡树根与地面接缝，扎根层次感）
            // 3 簇圆润小草芽：左侧根脚前、中心偏右接缝处、右侧根脚旁 (静止不随风摇晃)
            // -------------------------------------------------------------
            val fgGrassColor1 = if (isDarkTheme) Color(0xFF10B981) else Color(0xFF689F38)
            val fgGrassColor2 = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF7CB342)
            val fgGrassColor3 = if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF8BC34A)

            // 簇 1：左侧根脚前（略向左侧微弯，高度 7~11dp）
            val grassClusterLeft1 = treePaths.grassClusterLeft1.apply {
                reset()
                moveTo(midX - 16.dp.toPx(), trunkBottomY + 0.5.dp.toPx())
                quadraticTo(midX - 20.dp.toPx(), trunkBottomY - 6.dp.toPx(), midX - 22.dp.toPx(), trunkBottomY - 11.dp.toPx())
            }
            val grassClusterLeft2 = treePaths.grassClusterLeft2.apply {
                reset()
                moveTo(midX - 14.dp.toPx(), trunkBottomY + 0.5.dp.toPx())
                quadraticTo(midX - 16.5.dp.toPx(), trunkBottomY - 4.5.dp.toPx(), midX - 17.5.dp.toPx(), trunkBottomY - 8.dp.toPx())
            }
            val grassClusterLeft3 = treePaths.grassClusterLeft3.apply {
                reset()
                moveTo(midX - 17.5.dp.toPx(), trunkBottomY + 1.dp.toPx())
                quadraticTo(midX - 21.dp.toPx(), trunkBottomY - 2.5.dp.toPx(), midX - 23.5.dp.toPx(), trunkBottomY - 5.5.dp.toPx())
            }
            drawPath(grassClusterLeft1, color = fgGrassColor1, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grassClusterLeft2, color = fgGrassColor2, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grassClusterLeft3, color = fgGrassColor3, style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round))

            // 簇 2：树根正前方偏右（遮挡根部中心接缝，高度 7~12.5dp，带 1~2 个嫩绿露珠草点）
            val grassClusterMid1 = treePaths.grassClusterMid1.apply {
                reset()
                moveTo(midX + 3.dp.toPx(), trunkBottomY + 1.dp.toPx())
                quadraticTo(midX + 4.5.dp.toPx(), trunkBottomY - 6.dp.toPx(), midX + 6.dp.toPx(), trunkBottomY - 12.5.dp.toPx())
            }
            val grassClusterMid2 = treePaths.grassClusterMid2.apply {
                reset()
                moveTo(midX + 1.dp.toPx(), trunkBottomY + 1.dp.toPx())
                quadraticTo(midX - 1.5.dp.toPx(), trunkBottomY - 5.dp.toPx(), midX - 3.dp.toPx(), trunkBottomY - 9.5.dp.toPx())
            }
            val grassClusterMid3 = treePaths.grassClusterMid3.apply {
                reset()
                moveTo(midX + 5.dp.toPx(), trunkBottomY + 1.dp.toPx())
                quadraticTo(midX + 7.5.dp.toPx(), trunkBottomY - 3.5.dp.toPx(), midX + 9.5.dp.toPx(), trunkBottomY - 7.dp.toPx())
            }
            drawPath(grassClusterMid1, color = fgGrassColor2, style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grassClusterMid2, color = fgGrassColor1, style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grassClusterMid3, color = fgGrassColor3, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))

            // 露珠草点 (呼应草地自然光影)
            drawCircle(color = fgGrassColor3, radius = 1.5.dp.toPx(), center = Offset(midX + 7.dp.toPx(), trunkBottomY - 14.dp.toPx()))
            drawCircle(color = fgGrassColor2, radius = 1.2.dp.toPx(), center = Offset(midX - 4.dp.toPx(), trunkBottomY - 11.dp.toPx()))

            // 簇 3：右侧根脚旁（微向右倾，高度 6~10.5dp，与左侧木牌形成视觉平衡）
            val grassClusterRight1 = treePaths.grassClusterRight1.apply {
                reset()
                moveTo(midX + 17.dp.toPx(), trunkBottomY + 0.5.dp.toPx())
                quadraticTo(midX + 21.dp.toPx(), trunkBottomY - 5.5.dp.toPx(), midX + 23.5.dp.toPx(), trunkBottomY - 10.5.dp.toPx())
            }
            val grassClusterRight2 = treePaths.grassClusterRight2.apply {
                reset()
                moveTo(midX + 15.dp.toPx(), trunkBottomY + 0.5.dp.toPx())
                quadraticTo(midX + 17.5.dp.toPx(), trunkBottomY - 4.dp.toPx(), midX + 18.5.dp.toPx(), trunkBottomY - 7.5.dp.toPx())
            }
            val grassClusterRight3 = treePaths.grassClusterRight3.apply {
                reset()
                moveTo(midX + 19.dp.toPx(), trunkBottomY + 1.dp.toPx())
                quadraticTo(midX + 23.dp.toPx(), trunkBottomY - 2.5.dp.toPx(), midX + 25.5.dp.toPx(), trunkBottomY - 6.dp.toPx())
            }
            drawPath(grassClusterRight1, color = fgGrassColor1, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grassClusterRight2, color = fgGrassColor2, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
            drawPath(grassClusterRight3, color = fgGrassColor3, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))

            // (3.6) 树根草丛处蓬松积雪堆（带淡冰蓝底边投影，轮廓立体分明）
            // 树根与右侧草坡的 86 簇柔光积雪点缀，增强雪天层次感
            if (weatherMode == TreeWeatherMode.SNOWY) {
                val rootShadowColor = if (isDarkTheme) Color(0xFF334155) else Color(0xFFCBD5E1).copy(alpha = 0.75f)
                val rootSnowBodyColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFFFFFFFF)
                val shadowOffsetY = with(density) { 1.4.dp.toPx() }

                fun buildRootSnowPath1(yOff: Float) = treePaths.rootSnowPath1.apply {
                    reset()
                    val base = trunkBottomY + 2.dp.toPx() + yOff
                    moveTo(midX - 26.dp.toPx(), base)
                    cubicTo(
                        midX - 21.dp.toPx(), base - 6.5.dp.toPx(),
                        midX - 13.dp.toPx(), base - 6.0.dp.toPx(),
                        midX - 8.dp.toPx(), base
                    )
                    close()
                }

                fun buildRootSnowPath2(yOff: Float) = treePaths.rootSnowPath2.apply {
                    reset()
                    val base = trunkBottomY + 2.dp.toPx() + yOff
                    moveTo(midX + 7.dp.toPx(), base)
                    cubicTo(
                        midX + 13.dp.toPx(), base - 7.0.dp.toPx(),
                        midX + 23.dp.toPx(), base - 6.0.dp.toPx(),
                        midX + 28.dp.toPx(), base
                    )
                    close()
                }

                // 1. 底边淡冰蓝立体阴影
                drawPath(buildRootSnowPath1(shadowOffsetY), color = rootShadowColor)
                drawPath(buildRootSnowPath2(shadowOffsetY), color = rootShadowColor)

                // 2. 饱满纯白雪堆本体
                drawPath(buildRootSnowPath1(0f), color = rootSnowBodyColor)
                drawPath(buildRootSnowPath2(0f), color = rootSnowBodyColor)
            }

            // -------------------------------------------------------------
            // (4) 树冠中上核心腹地：内枝后方衬底叶丛（约 72 笔中大号水彩笔触打底，消除白底镂空）
            // -------------------------------------------------------------
            treeData.underlayDabs.forEach { dab ->
                val microSway = sin(breezePhase + dab.xRatio * 4f) * 1.2.dp.toPx()
                val dx = treeLeft + treeSpanWidth * dab.xRatio + microSway
                val dy = heightPx * dab.yRatio

                val dabColor = when (dab.colorTier) {
                    0 -> { // 深森绿景深阴影 (~25%)
                        if (isDarkTheme) Color(0xFF047857) else Color(0xFF2E7D32)
                    }
                    else -> { // 温润中层鲜翠绿 (~75%)
                        if (isDarkTheme) {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF059669) else Color(0xFF10B981)
                        } else {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF43A047) else Color(0xFF66BB6A)
                        }
                    }
                }.copy(alpha = dab.alpha)

                rotate(degrees = dab.angleDeg, pivot = Offset(dx, dy)) {
                    drawOval(
                        color = dabColor,
                        topLeft = Offset(dx - dab.radiusXdp.dp.toPx(), dy - dab.radiusYdp.dp.toPx()),
                        size = Size(dab.radiusXdp.dp.toPx() * 2f, dab.radiusYdp.dp.toPx() * 2f)
                    )
                }
            }

            // -------------------------------------------------------------
            // (5) 6 根粗壮深褐分叉主枝 (延伸托起左右与上方叶团，极具力量感)
            // -------------------------------------------------------------
            val branchWoodColor = if (isDarkTheme) Color(0xFF5D4037) else Color(0xFF4E342E)
            innerBranches.forEach { branch ->
                val branchPath = treePaths.sharedBranchPath.apply {
                    reset()
                    moveTo(treeLeft + treeSpanWidth * branch.startXRatio, heightPx * branch.startYRatio)
                    quadraticTo(
                        treeLeft + treeSpanWidth * branch.ctrlXRatio, heightPx * branch.ctrlYRatio,
                        treeLeft + treeSpanWidth * branch.endXRatio, heightPx * branch.endYRatio
                    )
                }
                drawPath(
                    path = branchPath,
                    color = branchWoodColor,
                    style = Stroke(width = branch.strokeWidthDp.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // -------------------------------------------------------------
            // (6) 400 笔水彩点彩绿叶笔触 (三层体积光影：背光深森绿 -> 中层鲜翡翠 -> 向阳柠檬黄绿)
            // -------------------------------------------------------------
            treeData.dabs.forEach { dab ->
                val microSway = sin(breezePhase + dab.xRatio * 4f) * 1.5.dp.toPx()
                val dx = treeLeft + treeSpanWidth * dab.xRatio + microSway
                val dy = heightPx * dab.yRatio

                val dabColor = when (dab.colorTier) {
                    0 -> { // Tier 0: 深森绿阴影 (~30%)
                        if (isDarkTheme) {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF064E3B) else Color(0xFF047857)
                        } else {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF1B5E20) else Color(0xFF2E7D32)
                        }
                    }
                    1 -> { // Tier 1: 中层鲜翡翠绿 (~45%)
                        if (isDarkTheme) {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF10B981) else Color(0xFF059669)
                        } else {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF43A047) else Color(0xFF66BB6A)
                        }
                    }
                    else -> { // Tier 2: 顶层柠檬黄绿阳光高光 (~25%)
                        if (isDarkTheme) {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF34D399) else Color(0xFF6EE7B7)
                        } else {
                            when (dab.angleDeg.toInt() % 3) {
                                0 -> Color(0xFFAEEA00)
                                1 -> Color(0xFFC6FF00)
                                else -> Color(0xFFAED581)
                            }
                        }
                    }
                }.copy(alpha = dab.alpha)

                rotate(degrees = dab.angleDeg, pivot = Offset(dx, dy)) {
                    drawOval(
                        color = dabColor,
                        topLeft = Offset(dx - dab.radiusXdp.dp.toPx(), dy - dab.radiusYdp.dp.toPx()),
                        size = Size(dab.radiusXdp.dp.toPx() * 2f, dab.radiusYdp.dp.toPx() * 2f)
                    )
                }
            }

            // -------------------------------------------------------------
            // (7) 树冠中上核心腹地：内枝前方交错嫩叶（约 45 笔小号向阳嫩绿高光，营造“枝在叶中长”立体感）
            // -------------------------------------------------------------
            treeData.overlayDabs.forEach { dab ->
                val microSway = sin(breezePhase + dab.xRatio * 4f) * 1.5.dp.toPx()
                val dx = treeLeft + treeSpanWidth * dab.xRatio + microSway
                val dy = heightPx * dab.yRatio

                val dabColor = when (dab.colorTier) {
                    2 -> { // 向阳嫩绿阳光高光
                        if (isDarkTheme) {
                            if ((dab.angleDeg.toInt() % 2) == 0) Color(0xFF34D399) else Color(0xFFA3E635)
                        } else {
                            when (dab.angleDeg.toInt() % 3) {
                                0 -> Color(0xFF9CCC65)
                                1 -> Color(0xFFAED581)
                                else -> Color(0xFFC6FF00)
                            }
                        }
                    }
                    else -> { // 中层鲜绿
                        if (isDarkTheme) Color(0xFF10B981) else Color(0xFF43A047)
                    }
                }.copy(alpha = dab.alpha)

                rotate(degrees = dab.angleDeg, pivot = Offset(dx, dy)) {
                    drawOval(
                        color = dabColor,
                        topLeft = Offset(dx - dab.radiusXdp.dp.toPx(), dy - dab.radiusYdp.dp.toPx()),
                        size = Size(dab.radiusXdp.dp.toPx() * 2f, dab.radiusYdp.dp.toPx() * 2f)
                    )
                }
            }

            // -------------------------------------------------------------
            // (8) 64 处淡粉与桃粉樱花水彩点彩 (包含核心腹地 12~15 笔樱花自然穿插分枝)
            // -------------------------------------------------------------
            treeData.blossoms.forEach { blossom ->
                val bSway = sin(breezePhase + blossom.xRatio * 3f) * 1.2.dp.toPx()
                val bx = treeLeft + treeSpanWidth * blossom.xRatio + bSway
                val by = heightPx * blossom.yRatio

                val blossomColor = if (isDarkTheme) {
                    when (blossom.colorIndex) {
                        0 -> Color(0xFFF472B6)
                        1 -> Color(0xFFFBCFE8)
                        else -> Color(0xFFFDA4AF)
                    }
                } else {
                    when (blossom.colorIndex) {
                        0 -> Color(0xFFF48FB1)
                        1 -> Color(0xFFF8BBD0)
                        else -> Color(0xFFFCE4EC)
                    }
                }.copy(alpha = blossom.alpha)

                drawCircle(
                    color = blossomColor,
                    radius = blossom.radiusDp.dp.toPx(),
                    center = Offset(bx, by)
                )
            }

            // -------------------------------------------------------------
            // (9) 26 颗外缘飞散点彩 (绿叶/花瓣微粒飘逸逸出树冠穹顶)
            // -------------------------------------------------------------
            treeData.specks.forEach { speck ->
                val sSway = sin(breezePhase + speck.xRatio * 5f) * 2.0.dp.toPx()
                val sx = treeLeft + treeSpanWidth * speck.xRatio + sSway
                val sy = heightPx * speck.yRatio

                val speckColor = if (speck.isFlower) {
                    if (isDarkTheme) Color(0xFFF472B6) else Color(0xFFF48FB1)
                } else {
                    if (isDarkTheme) Color(0xFF34D399) else Color(0xFFAEEA00)
                }.copy(alpha = 0.75f)

                drawCircle(
                    color = speckColor,
                    radius = speck.radiusDp.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }

            // -------------------------------------------------------------
            // (10) 10 颗白色四芒星光点 (✦) (高低错落点缀于穹顶与核心主枝间)
            // -------------------------------------------------------------
            treeData.sparks.forEach { spark ->
                val pulse = 0.65f + 0.35f * sin(breezePhase * 2f + spark.phaseOffset)
                val sx = treeLeft + treeSpanWidth * spark.xRatio
                val sy = heightPx * spark.yRatio
                val r = spark.sizeDp.dp.toPx() * pulse

                val starPath = treePaths.sharedStarPath.apply {
                    reset()
                    moveTo(sx, sy - r)
                    quadraticTo(sx, sy, sx + r, sy)
                    quadraticTo(sx, sy, sx, sy + r)
                    quadraticTo(sx, sy, sx - r, sy)
                    quadraticTo(sx, sy, sx, sy - r)
                    close()
                }
                val starAlpha = (0.40f + 0.55f * pulse).coerceIn(0f, 1f)
                drawPath(starPath, color = Color.White.copy(alpha = starAlpha))
                drawCircle(color = Color.White.copy(alpha = 0.90f), radius = 1.2.dp.toPx(), center = Offset(sx, sy))
            }

            // -------------------------------------------------------------
            // (10.5) 树冠落雪重塑（雪天专属：弧形包叶雪帽 + 柔光半透明融叶渐变 + 顺应穹顶倾角与多层纵深）
            // -------------------------------------------------------------
            if (weatherMode == TreeWeatherMode.SNOWY) {
                CANOPY_SNOW_CLUSTERS.forEachIndexed { index, cap ->
                    val capSway = sin(breezePhase + cap.xRatio * 4f) * 1.2.dp.toPx()
                    val capX = treeLeft + treeSpanWidth * cap.xRatio + capSway
                    val capY = heightPx * cap.yRatio
                    val capW = with(density) { cap.widthDp.dp.toPx() }
                    val capH = with(density) { cap.heightDp.dp.toPx() }

                    val left = capX - capW / 2f
                    val right = capX + capW / 2f
                    val base = capY

                    // 构造弧形包叶雪帽 Path：
                    // 顶部为三段圆润饱满的起伏雪包；
                    // 底部为顺应圆润叶片弧度向上微凹的柔和曲线（Leaf-Hugging Curved Arch），彻底消除平直截断感与黑边
                    val snowCapPath = treePaths.sharedSnowCapPath.apply {
                        reset()
                        moveTo(left, base)
                        // 弧 1: 左侧圆润拱包
                        cubicTo(
                            left + capW * 0.08f, base - capH * 0.78f,
                            capX - capW * 0.22f, base - capH * 0.82f,
                            capX - capW * 0.08f, base - capH * 0.48f
                        )
                        // 弧 2: 中央饱满主穹隆
                        cubicTo(
                            capX - capW * 0.02f, base - capH * 1.05f,
                            capX + capW * 0.16f, base - capH * 1.02f,
                            capX + capW * 0.24f, base - capH * 0.52f
                        )
                        // 弧 3: 右侧圆润垂包
                        cubicTo(
                            capX + capW * 0.32f, base - capH * 0.75f,
                            right - capW * 0.08f, base - capH * 0.65f,
                            right, base
                        )
                        // 底部顺应叶片穹顶向上微凹弧线（与叶片无缝包裹，两端轻柔收尖嵌入叶隙）
                        cubicTo(
                            capX + capW * 0.22f, base - capH * 0.24f,
                            capX - capW * 0.22f, base - capH * 0.24f,
                            left, base
                        )
                        close()
                    }

                    val snowBrush = snowCapBrushes[index]

                    // 顺应穹顶曲率旋转绘制，并随微风与树枝同步摆动
                    rotate(degrees = cap.tiltDeg, pivot = Offset(capX, capY)) {
                        drawPath(snowCapPath, brush = snowBrush)
                    }
                }
            }

            // -------------------------------------------------------------
            // (11) 4 片空中旋转飘落的水彩落叶与花瓣
            // -------------------------------------------------------------
            driftingPetals.forEachIndexed { idx, (baseXRatio, baseYRatio, phase) ->
                val driftX = treeLeft + treeSpanWidth * baseXRatio + sin(breezePhase + phase) * 10.dp.toPx()
                val driftY = heightPx * baseYRatio + cos(breezePhase + phase) * 6.dp.toPx()
                val leafAngle = sin(breezePhase + phase) * 24f

                rotate(degrees = leafAngle, pivot = Offset(driftX, driftY)) {
                    val petPath = treePaths.sharedPetalPath.apply {
                        reset()
                        moveTo(driftX, driftY - 3.5.dp.toPx())
                        quadraticTo(driftX + 2.0.dp.toPx(), driftY, driftX, driftY + 3.5.dp.toPx())
                        quadraticTo(driftX - 2.0.dp.toPx(), driftY, driftX, driftY - 3.5.dp.toPx())
                        close()
                    }
                    val petalColor = if (idx % 2 == 0) {
                        if (isDarkTheme) Color(0xFF34D399).copy(alpha = 0.70f) else Color(0xFFAED581).copy(alpha = 0.80f)
                    } else {
                        if (isDarkTheme) Color(0xFFF472B6).copy(alpha = 0.70f) else Color(0xFFF8BBD0).copy(alpha = 0.85f)
                    }
                    drawPath(petPath, color = petalColor)
                }
            }

            // -------------------------------------------------------------
            // (12) 水彩植物果柄与枝叶衔接（彻底替换旧版生硬直线与悬空圆点）
            // 包含：
            // a. 最左/最右侧边缘外伸木质小枝梢；
            // b. 向上探入树冠叶丛的隐蔽接口与包裹小叶簇；
            // c. 渐变微弧二次贝塞尔果柄藤丝（暖木棕 -> 嫩茎绿）；
            // d. 果实卡片顶部对称微倾的「双叶嫩芽果蒂结」。
            // -------------------------------------------------------------
            val twigWoodColor = if (isDarkTheme) Color(0xFF6D4C41) else Color(0xFF4E342E)
            val junctionLeafColor = if (isDarkTheme) Color(0xFF10B981).copy(alpha = 0.85f) else Color(0xFF689F38).copy(alpha = 0.88f)
            val junctionNodeColor = if (isDarkTheme) Color(0xFF047857) else Color(0xFF558B2F)
            val calyxColor = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF689F38)
            val calyxLeafColor = if (isDarkTheme) Color(0xFF10B981).copy(alpha = 0.90f) else Color(0xFF7CB342).copy(alpha = 0.92f)
            val upOffset = with(density) { 14.dp.toPx() }

            // 计算果柄锚点与目标卡片顶部中心 (严格基于连续周期简谐波)
            val anchor1TipX = treeLeft + treeSpanWidth * fruits[0].xRatio + sin(breezePhase + fruits[0].phaseOffset) * swayAmpX
            val anchor1TipY = heightPx * fruits[0].yRatio + cos(breezePhase + fruits[0].phaseOffset) * swayAmpY
            val anchor1X = anchor1TipX
            val anchor1Y = anchor1TipY - upOffset

            val leftTwigPath = treePaths.leftTwigPath.apply {
                reset()
                moveTo(treeLeft + treeSpanWidth * 0.20f, heightPx * 0.39f)
                quadraticTo(
                    treeLeft + treeSpanWidth * 0.14f, heightPx * 0.40f,
                    anchor1X, anchor1Y
                )
            }
            drawPath(leftTwigPath, color = twigWoodColor, style = Stroke(width = with(density) { 2.4.dp.toPx() }, cap = StrokeCap.Round))

            val leftTwigMidX = treeLeft + treeSpanWidth * 0.16f
            val leftTwigMidY = heightPx * 0.40f
            drawCircle(color = junctionLeafColor, radius = with(density) { 2.6.dp.toPx() }, center = Offset(leftTwigMidX, leftTwigMidY))

            // (12.2) 绘制悬挂植物果柄、根部接口遮盖小叶及顶部双叶果蒂 (仅 #1 贴纸 与 #2 倒数日)
            fruits.forEachIndexed { i, fruit ->
                val tipX = treeLeft + treeSpanWidth * fruit.xRatio + sin(breezePhase + fruit.phaseOffset) * swayAmpX
                val tipY = heightPx * fruit.yRatio + cos(breezePhase + fruit.phaseOffset) * swayAmpY
                val stringLenPx = stringLengthsPx[i]
                val targetX = tipX
                val targetY = tipY + stringLenPx
                val anchorX = tipX
                val anchorY = tipY - upOffset

                // a. 根部接口隐蔽叶簇 (2~3 片小巧半透明水彩小叶，将果柄自然包裹进树叶中)
                for (k in 0..2) {
                    val leafAngle = -45f + k * 35f
                    val rad = (leafAngle * (kotlin.math.PI / 180.0)).toFloat()
                    val jLen = with(density) { (5.0f + (k % 2) * 1.5f).dp.toPx() }
                    val jWid = with(density) { 2.2.dp.toPx() }
                    val tipLx = anchorX + cos(rad) * jLen
                    val tipLy = anchorY + sin(rad) * jLen
                    val nx = -sin(rad) * jWid
                    val ny = cos(rad) * jWid
                    val jPath = treePaths.sharedJunctionLeafPath.apply {
                        reset()
                        moveTo(anchorX, anchorY)
                        quadraticTo(anchorX + cos(rad) * jLen * 0.5f + nx, anchorY + sin(rad) * jLen * 0.5f + ny, tipLx, tipLy)
                        quadraticTo(anchorX + cos(rad) * jLen * 0.5f - nx, anchorY + sin(rad) * jLen * 0.5f - ny, anchorX, anchorY)
                        close()
                    }
                    drawPath(jPath, color = junctionLeafColor)
                }
                drawCircle(color = junctionNodeColor, radius = with(density) { 2.2.dp.toPx() }, center = Offset(anchorX, anchorY))

                // b. 微弧植物果柄 (二次贝塞尔柔韧微弯，颜色由暖木棕平滑过渡到嫩茎绿)
                val midXCoord = (anchorX + targetX) / 2f
                val midYCoord = (anchorY + targetY) / 2f
                val swayCurve = sin(breezePhase + fruit.phaseOffset + 0.6f) * with(density) { 3.2.dp.toPx() }
                val ctrlX = midXCoord + swayCurve
                val ctrlY = midYCoord

                val stemPath = treePaths.sharedStemPath.apply {
                    reset()
                    moveTo(anchorX, anchorY)
                    quadraticTo(ctrlX, ctrlY, targetX, targetY)
                }

                val stemBrush = Brush.verticalGradient(
                    colors = stemGradientColors,
                    startY = anchorY,
                    endY = targetY
                )
                drawPath(stemPath, brush = stemBrush, style = Stroke(width = with(density) { 1.6.dp.toPx() }, cap = StrokeCap.Round))

                // c. 果实顶部的「双叶嫩芽果蒂结」 (两片对称微倾迷你水彩绿叶 + 中心圆蒂，紧扣卡片顶部)
                val cLen = with(density) { 4.8.dp.toPx() }
                val cWid = with(density) { 2.2.dp.toPx() }

                // 左侧微倾果蒂小叶 (托住卡片上沿左侧)
                val leftCalyxLeaf = treePaths.sharedLeftCalyxPath.apply {
                    reset()
                    moveTo(targetX, targetY)
                    quadraticTo(
                        targetX - cLen * 0.6f - cWid, targetY - cWid * 0.8f,
                        targetX - cLen, targetY - 1.2.dp.toPx()
                    )
                    quadraticTo(
                        targetX - cLen * 0.5f, targetY + cWid * 0.6f,
                        targetX, targetY
                    )
                    close()
                }
                drawPath(leftCalyxLeaf, color = calyxLeafColor)

                // 右侧微倾果蒂小叶 (托住卡片上沿右侧)
                val rightCalyxLeaf = treePaths.sharedRightCalyxPath.apply {
                    reset()
                    moveTo(targetX, targetY)
                    quadraticTo(
                        targetX + cLen * 0.6f + cWid, targetY - cWid * 0.8f,
                        targetX + cLen, targetY - 1.2.dp.toPx()
                    )
                    quadraticTo(
                        targetX + cLen * 0.5f, targetY + cWid * 0.6f,
                        targetX, targetY
                    )
                    close()
                }
                drawPath(rightCalyxLeaf, color = calyxLeafColor)

                // 中心精致小圆果蒂
                drawCircle(color = calyxColor, radius = with(density) { 2.2.dp.toPx() }, center = Offset(targetX, targetY))
            }

            // -------------------------------------------------------------
            // (13) 树下左前方草坡：微型「红苹果木质路牌」点缀小摆件
            // // 苹果木牌【双层柔光覆雪与边缘高光叠加层】（仅在 WeatherMode.SNOWY 时渐显渲染）
            // 位于左下草坡 (X ≈ 0.22W, Y ≈ 0.93H)，小巧玲珑，带 2.5° 俏皮微倾手绘感
            // -------------------------------------------------------------
            // 整体带 2.5° 俏皮手绘微倾角度扎入草坡
            rotate(degrees = -2.5f, pivot = Offset(signCenterX, signBaseY)) {
                // a. 立柱主体 (深扎入草坡地面，后方固定木牌)
                drawRoundRect(
                    brush = postBrush,
                    topLeft = Offset(signCenterX - postWidth / 2f, boardTopY + 4.dp.toPx()),
                    size = Size(postWidth, signBaseY - (boardTopY + 4.dp.toPx())),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                )

                // 立柱右侧受阴线
                val postShadowColor = if (isDarkTheme) Color(0xFF1B110D).copy(alpha = 0.45f) else Color(0xFF3E2723).copy(alpha = 0.35f)
                drawLine(
                    color = postShadowColor,
                    start = Offset(signCenterX + postWidth / 2f - 0.6.dp.toPx(), boardBottomY),
                    end = Offset(signCenterX + postWidth / 2f - 0.6.dp.toPx(), signBaseY),
                    strokeWidth = 1.0.dp.toPx()
                )

                // b. 木质牌匾软投影
                drawRoundRect(
                    color = Color.Black.copy(alpha = if (isDarkTheme) 0.30f else 0.12f),
                    topLeft = Offset(boardLeft, boardTopY + 1.8.dp.toPx()),
                    size = Size(boardWidth, boardHeight),
                    cornerRadius = CornerRadius(boardCorner, boardCorner)
                )

                // c. 木质牌匾本体 (双主题温润质感)
                drawRoundRect(
                    brush = boardBrush,
                    topLeft = Offset(boardLeft, boardTopY),
                    size = Size(boardWidth, boardHeight),
                    cornerRadius = CornerRadius(boardCorner, boardCorner)
                )

                // d. 牌匾细木边框
                val boardBorderColor = if (isDarkTheme) Color(0xFF8D6E63) else Color(0xFF6D4C41)
                drawRoundRect(
                    color = boardBorderColor,
                    topLeft = Offset(boardLeft, boardTopY),
                    size = Size(boardWidth, boardHeight),
                    cornerRadius = CornerRadius(boardCorner, boardCorner),
                    style = Stroke(width = 1.2.dp.toPx())
                )

                // e. 牌面顶部边缘阳光微光高光线
                val topHighlightColor = if (isDarkTheme) {
                    Color(0xFFBCAAA4).copy(alpha = 0.30f)
                } else {
                    Color.White.copy(alpha = 0.55f)
                }
                drawLine(
                    color = topHighlightColor,
                    start = Offset(boardLeft + boardCorner, boardTopY + 1.0.dp.toPx()),
                    end = Offset(boardLeft + boardWidth - boardCorner, boardTopY + 1.0.dp.toPx()),
                    strokeWidth = 1.0.dp.toPx()
                )

                if (weatherMode == TreeWeatherMode.SNOWY) {
                    // 木牌顶部外扩微垂圆润厚雪帽（雪天专属：双层立体光影，与小屋积雪画风统一）
                    val signSnowShadowColor = if (isDarkTheme) Color(0xFF475569) else Color(0xFFCBD5E1)
                    val signSnowBodyColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFFFFFFFF)

                    val extendX = with(density) { 1.8.dp.toPx() }
                    val snowLeft = boardLeft - extendX
                    val snowRight = boardLeft + boardWidth + extendX
                    val archPeakY = boardTopY - with(density) { 4.5.dp.toPx() }
                    val shadowDrop = with(density) { 1.5.dp.toPx() }

                    // 构造外扩圆润、下沿带温柔波浪垂坠弧的厚雪帽 Path（视觉厚度约 5~7dp）
                    fun createSignSnowPath(yOffset: Float): Path {
                        val baseDroop = boardTopY + with(density) { 2.4.dp.toPx() } + yOffset
                        return treePaths.signSnowPath.apply {
                            reset()
                            // 从左外侧圆角包边起点出发
                            moveTo(snowLeft, boardTopY + with(density) { 0.8.dp.toPx() } + yOffset)
                            // 顶部自然微拱弧线 (凸向天空)
                            cubicTo(
                                boardLeft + boardWidth * 0.22f, archPeakY - with(density) { 0.5.dp.toPx() } + yOffset,
                                boardLeft + boardWidth * 0.78f, archPeakY - with(density) { 0.8.dp.toPx() } + yOffset,
                                snowRight, boardTopY + with(density) { 0.8.dp.toPx() } + yOffset
                            )
                            // 右侧外探圆角包裹
                            cubicTo(
                                snowRight + with(density) { 0.8.dp.toPx() }, boardTopY + with(density) { 2.0.dp.toPx() } + yOffset,
                                snowRight - with(density) { 1.0.dp.toPx() }, baseDroop,
                                boardLeft + boardWidth * 0.82f, baseDroop - with(density) { 0.4.dp.toPx() }
                            )
                            // 下沿垂坠波浪 1 (右侧垂弧)
                            cubicTo(
                                boardLeft + boardWidth * 0.72f, baseDroop + with(density) { 1.2.dp.toPx() },
                                boardLeft + boardWidth * 0.58f, baseDroop + with(density) { 1.0.dp.toPx() },
                                boardLeft + boardWidth * 0.48f, baseDroop - with(density) { 0.6.dp.toPx() }
                            )
                            // 下沿垂坠波浪 2 (左侧垂弧，更丰满圆润)
                            cubicTo(
                                boardLeft + boardWidth * 0.38f, baseDroop + with(density) { 1.4.dp.toPx() },
                                boardLeft + boardWidth * 0.18f, baseDroop + with(density) { 1.2.dp.toPx() },
                                boardLeft + with(density) { 2.0.dp.toPx() }, baseDroop - with(density) { 0.4.dp.toPx() }
                            )
                            // 左侧外探圆角闭合
                            cubicTo(
                                snowLeft - with(density) { 0.5.dp.toPx() }, baseDroop - with(density) { 0.2.dp.toPx() },
                                snowLeft - with(density) { 0.8.dp.toPx() }, boardTopY + with(density) { 1.6.dp.toPx() } + yOffset,
                                snowLeft, boardTopY + with(density) { 0.8.dp.toPx() } + yOffset
                            )
                            close()
                        }
                    }

                    // 1. 底层冷冰蓝阴影 (沿与木牌交界处下探 1.5dp)
                    val shadowPath = createSignSnowPath(shadowDrop)
                    drawPath(shadowPath, color = signSnowShadowColor)

                    // 2. 上层饱满纯白厚雪帽本体
                    val bodyPath = createSignSnowPath(0f)
                    drawPath(bodyPath, color = signSnowBodyColor)
                }

                // f. 牌面手绘浅木纹微痕
                val boardGrainColor = if (isDarkTheme) Color(0xFF2E1C14).copy(alpha = 0.30f) else Color(0xFFA1887F).copy(alpha = 0.28f)
                val grainPath1 = treePaths.grainPath1.apply {
                    reset()
                    moveTo(boardLeft + 5.dp.toPx(), boardTopY + boardHeight * 0.30f)
                    quadraticTo(
                        signCenterX, boardTopY + boardHeight * 0.27f,
                        boardLeft + boardWidth - 6.dp.toPx(), boardTopY + boardHeight * 0.32f
                    )
                }
                val grainPath2 = treePaths.grainPath2.apply {
                    reset()
                    moveTo(boardLeft + 6.dp.toPx(), boardTopY + boardHeight * 0.72f)
                    quadraticTo(
                        signCenterX, boardTopY + boardHeight * 0.75f,
                        boardLeft + boardWidth - 5.dp.toPx(), boardTopY + boardHeight * 0.70f
                    )
                }
                drawPath(grainPath1, color = boardGrainColor, style = Stroke(width = 0.8.dp.toPx()))
                drawPath(grainPath2, color = boardGrainColor, style = Stroke(width = 0.8.dp.toPx()))

                // g. 牌面立柱固定木铆钉
                val nailColor = if (isDarkTheme) Color(0xFF271A14) else Color(0xFF4E342E)
                drawCircle(color = nailColor, radius = 0.9.dp.toPx(), center = Offset(signCenterX, boardTopY + 2.8.dp.toPx()))
                drawCircle(color = nailColor, radius = 0.9.dp.toPx(), center = Offset(signCenterX, boardBottomY - 2.8.dp.toPx()))

                // h. 牌面中心唯一图案：手绘质感红苹果 (纯矢量绘制，饱满微凹轮廓 + 亮红水彩渐变 + 弧点高光 + 嫩茎与翠叶)
                // 苹果主体饱满微凹心形轮廓
                val applePath = treePaths.applePath.apply {
                    reset()
                    moveTo(acx, acy - ar * 0.65f)
                    // 左上心形弧顶
                    cubicTo(
                        acx - ar * 0.55f, acy - ar * 1.15f,
                        acx - ar * 1.05f, acy - ar * 0.55f,
                        acx - ar * 1.0f, acy
                    )
                    // 左下收口至底部微凹
                    cubicTo(
                        acx - ar * 0.95f, acy + ar * 0.60f,
                        acx - ar * 0.55f, acy + ar * 0.95f,
                        acx, acy + ar * 0.75f
                    )
                    // 右下对称
                    cubicTo(
                        acx + ar * 0.55f, acy + ar * 0.95f,
                        acx + ar * 0.95f, acy + ar * 0.60f,
                        acx + ar * 1.0f, acy
                    )
                    // 右上心形弧顶归结到顶部凹陷
                    cubicTo(
                        acx + ar * 1.05f, acy - ar * 0.55f,
                        acx + ar * 0.55f, acy - ar * 1.15f,
                        acx, acy - ar * 0.65f
                    )
                    close()
                }

                drawPath(applePath, brush = appleBrush)

                // 苹果左上方白色柔光立体高光弧点
                rotate(degrees = -30f, pivot = Offset(acx - ar * 0.45f, acy - ar * 0.45f)) {
                    drawOval(
                        color = Color.White.copy(alpha = 0.72f),
                        topLeft = Offset(acx - ar * 0.62f, acy - ar * 0.55f),
                        size = Size(ar * 0.42f, ar * 0.22f)
                    )
                }
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = 0.7.dp.toPx(),
                    center = Offset(acx - ar * 0.28f, acy - ar * 0.60f)
                )

                // 苹果顶部深褐色果柄
                val appleStemPath = treePaths.appleStemPath.apply {
                    reset()
                    moveTo(acx, acy - ar * 0.62f)
                    quadraticTo(
                        acx + ar * 0.10f, acy - ar * 0.95f,
                        acx + ar * 0.22f, acy - ar * 1.25f
                    )
                }
                drawPath(
                    appleStemPath,
                    color = Color(0xFF4E342E),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // 苹果斜伸出的迷你翠绿小叶片 (#66BB6A)
                val appleLeafPath = treePaths.appleLeafPath.apply {
                    reset()
                    val lx = acx + ar * 0.12f
                    val ly = acy - ar * 0.88f
                    val tipLx = acx + ar * 0.78f
                    val tipLy = acy - ar * 1.18f
                    moveTo(lx, ly)
                    quadraticTo(acx + ar * 0.35f, acy - ar * 1.30f, tipLx, tipLy)
                    quadraticTo(acx + ar * 0.55f, acy - ar * 0.85f, lx, ly)
                    close()
                }
                drawPath(appleLeafPath, color = Color(0xFF66BB6A))
            }

            // i. 立柱根部扎入草坡的嫩绿草叶短刷痕 (自然融入草坡)
            val bladeColor = if (isDarkTheme) Color(0xFF34D399).copy(alpha = 0.85f) else Color(0xFF689F38).copy(alpha = 0.90f)
            val blade1 = treePaths.blade1.apply {
                reset()
                moveTo(signCenterX - 3.dp.toPx(), signBaseY + 1.dp.toPx())
                quadraticTo(signCenterX - 6.dp.toPx(), signBaseY - 3.dp.toPx(), signCenterX - 7.dp.toPx(), signBaseY - 5.dp.toPx())
            }
            val blade2 = treePaths.blade2.apply {
                reset()
                moveTo(signCenterX + 1.dp.toPx(), signBaseY + 1.5.dp.toPx())
                quadraticTo(signCenterX + 3.dp.toPx(), signBaseY - 3.5.dp.toPx(), signCenterX + 5.5.dp.toPx(), signBaseY - 6.dp.toPx())
            }
            val blade3 = treePaths.blade3.apply {
                reset()
                moveTo(signCenterX - 0.5.dp.toPx(), signBaseY + 2.dp.toPx())
                quadraticTo(signCenterX, signBaseY - 2.dp.toPx(), signCenterX - 1.dp.toPx(), signBaseY - 4.dp.toPx())
            }
            drawPath(blade1, color = bladeColor, style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round))
            drawPath(blade2, color = bladeColor, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))
            drawPath(blade3, color = bladeColor, style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))

            // -------------------------------------------------------------
            // (14) 动态微风飘落与落地停留树叶/花瓣 (伴随微风以 35% 概率飘落，落地停留 5 秒后平滑淡出)
            // -------------------------------------------------------------
            val nowMs = SystemClock.uptimeMillis()
            fallingFoliageList.forEach { foliage ->
                val elapsed = (nowMs - foliage.birthTimeMs).coerceAtLeast(0L)
                val fallDuration = foliage.fallDurationMs
                val groundStayDuration = 5000L
                val fadeDuration = 700L

                val groundBaseY = trunkBottomY - with(density) { 6.dp.toPx() }
                val targetGroundY = groundBaseY + with(density) { foliage.groundOffsetDp.dp.toPx() }
                val targetGroundX = treeLeft + treeSpanWidth * foliage.endXRatio
                val restRotation = (foliage.swayPhase * 180f / Math.PI.toFloat()) % 20f - 10f // 落地平躺 ±10°

                val posX: Float
                val posY: Float
                val rot: Float
                val alpha: Float

                if (elapsed < fallDuration) {
                    // 阶段 1：飘落阶段 (0 .. fallDuration) - 减速下落 + 水平随风摆荡 + 缓慢翻转
                    val progress = (elapsed.toFloat() / fallDuration).coerceIn(0f, 1f)
                    val easeY = sin(progress * (Math.PI.toFloat() / 2f)) // 减速平滑下落
                    val startX = treeLeft + treeSpanWidth * foliage.startXRatio
                    val startY = foliage.startYRatio * heightPx
                    val baseX = startX + (targetGroundX - startX) * progress
                    val swayX = sin(breezePhase * 2f + foliage.swayPhase) * with(density) { foliage.swayAmpDp.dp.toPx() } * (1f - progress * 0.75f)

                    posX = baseX + swayX
                    posY = startY + (targetGroundY - startY) * easeY
                    rot = foliage.maxRotationDeg * (1f - progress) + restRotation * progress
                    alpha = 1f
                } else if (elapsed < fallDuration + groundStayDuration) {
                    // 阶段 2：落地停留阶段 (fallDuration .. fallDuration + 5000ms) - 静止停留在草丛处
                    posX = targetGroundX
                    posY = targetGroundY
                    rot = restRotation
                    alpha = 1f
                } else if (elapsed < fallDuration + groundStayDuration + fadeDuration) {
                    // 阶段 3：平滑淡出阶段 (700ms 内平滑降至 0f)
                    val fadeElapsed = elapsed - (fallDuration + groundStayDuration)
                    posX = targetGroundX
                    posY = targetGroundY
                    rot = restRotation
                    alpha = (1f - fadeElapsed.toFloat() / fadeDuration).coerceIn(0f, 1f)
                } else {
                    posX = targetGroundX
                    posY = targetGroundY
                    rot = restRotation
                    alpha = 0f
                }

                if (alpha > 0f) {
                    val sizePx = with(density) { foliage.sizeDp.dp.toPx() }
                    rotate(degrees = rot, pivot = Offset(posX, posY)) {
                        when (foliage.type) {
                            FoliageType.LEAF -> {
                                val halfL = sizePx * 0.75f
                                val halfW = sizePx * 0.35f
                                val leafColor = if (foliage.colorIndex == 0) {
                                    if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF8BC34A)
                                } else {
                                    if (isDarkTheme) Color(0xFF22C55E) else Color(0xFF66BB6A)
                                }
                                val leafPath = treePaths.sharedFoliageLeafPath.apply {
                                    reset()
                                    moveTo(posX - halfL, posY)
                                    quadraticTo(posX, posY - halfW, posX + halfL, posY)
                                    quadraticTo(posX, posY + halfW, posX - halfL, posY)
                                    close()
                                }
                                drawPath(leafPath, color = leafColor.copy(alpha = alpha))
                                // 浅色纤细叶脉高光
                                drawLine(
                                    color = Color.White.copy(alpha = (if (isDarkTheme) 0.35f else 0.45f) * alpha),
                                    start = Offset(posX - halfL * 0.65f, posY),
                                    end = Offset(posX + halfL * 0.65f, posY),
                                    strokeWidth = with(density) { 0.75.dp.toPx() },
                                    cap = StrokeCap.Round
                                )
                            }
                            FoliageType.PETAL -> {
                                val pLen = sizePx * 0.65f
                                val pWid = sizePx * 0.45f
                                val petalColor = if (foliage.colorIndex == 0) {
                                    if (isDarkTheme) Color(0xFFF472B6) else Color(0xFFF48FB1)
                                } else {
                                    if (isDarkTheme) Color(0xFFEC4899) else Color(0xFFF8BBD0)
                                }
                                val petalPath = treePaths.sharedFoliagePetalPath.apply {
                                    reset()
                                    moveTo(posX, posY - pLen)
                                    cubicTo(posX + pWid, posY - pLen * 0.6f, posX + pWid * 0.85f, posY + pLen * 0.5f, posX, posY + pLen)
                                    cubicTo(posX - pWid * 0.85f, posY + pLen * 0.5f, posX - pWid, posY - pLen * 0.6f, posX, posY - pLen)
                                    close()
                                }
                                drawPath(petalPath, color = petalColor.copy(alpha = alpha))
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 2. 悬挂艺术果实 (宽 46.dp × 高 66.dp，#1「贴纸」与 #2「倒数日」)
        // =========================================================================
        fruits.forEachIndexed { i, fruit ->
            val tipX = treeLeft + treeSpanWidth * fruit.xRatio + sin(breezePhase + fruit.phaseOffset) * swayAmpX
            val tipY = heightPx * fruit.yRatio + cos(breezePhase + fruit.phaseOffset) * swayAmpY
            val stringLenPx = stringLengthsPx[i]
            val cardLeft = tipX - cardWidthPx / 2f
            val cardTop = tipY + stringLenPx
            val pendulumAngle = sin(breezePhase + fruit.phaseOffset) * 3.6f

            val colors = when (fruit.id) {
                1 -> { // 贴纸 (翠绿嫩叶半透明毛玻璃渐变 + 顶部晨露高光描边)
                    if (isDarkTheme) {
                        FruitColors(
                            cardBrush = Brush.verticalGradient(
                                listOf(Color(0xFF064E3B).copy(alpha = 0.70f), Color(0xFF022C22).copy(alpha = 0.80f))
                            ),
                            cardBorder = Color(0xFF34D399).copy(alpha = 0.55f),
                            iconBg = Color(0xFF10B981).copy(alpha = 0.25f),
                            iconTint = Color(0xFF34D399),
                            textColor = Color(0xFFECFDF5),
                            topDewHighlight = Color(0xFF34D399).copy(alpha = 0.75f)
                        )
                    } else {
                        FruitColors(
                            cardBrush = Brush.verticalGradient(
                                listOf(Color(0xFFECFDF5).copy(alpha = 0.95f), Color(0xFFD1FAE5).copy(alpha = 0.88f))
                            ),
                            cardBorder = Color(0xFF10B981).copy(alpha = 0.55f),
                            iconBg = Color(0xFF10B981).copy(alpha = 0.18f),
                            iconTint = Color(0xFF059669),
                            textColor = Color(0xFF065F46),
                            topDewHighlight = Color.White.copy(alpha = 0.90f)
                        )
                    }
                }
                else -> { // 倒数日 (晴空湖蓝半透明毛玻璃渐变 + 顶部晨露高光描边)
                    if (isDarkTheme) {
                        FruitColors(
                            cardBrush = Brush.verticalGradient(
                                listOf(Color(0xFF0C4A6E).copy(alpha = 0.70f), Color(0xFF082F49).copy(alpha = 0.80f))
                            ),
                            cardBorder = Color(0xFF38BDF8).copy(alpha = 0.55f),
                            iconBg = Color(0xFF0284C7).copy(alpha = 0.25f),
                            iconTint = Color(0xFF38BDF8),
                            textColor = Color(0xFFF0F9FF),
                            topDewHighlight = Color(0xFF38BDF8).copy(alpha = 0.75f)
                        )
                    } else {
                        FruitColors(
                            cardBrush = Brush.verticalGradient(
                                listOf(Color(0xFFF0F9FF).copy(alpha = 0.95f), Color(0xFFE0F2FE).copy(alpha = 0.88f))
                            ),
                            cardBorder = Color(0xFF0284C7).copy(alpha = 0.55f),
                            iconBg = Color(0xFF0284C7).copy(alpha = 0.18f),
                            iconTint = Color(0xFF0284C7),
                            textColor = Color(0xFF0369A1),
                            topDewHighlight = Color.White.copy(alpha = 0.90f)
                        )
                    }
                }
            }

            val (totalRotation, cardScale) = when (fruit.id) {
                1 -> Pair(pendulumAngle, scaleFruit1.value)
                else -> Pair(pendulumAngle, scaleFruit2.value)
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(cardLeft.roundToInt(), cardTop.roundToInt()) }
                    .size(cardWidth, cardHeight)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        rotationZ = totalRotation
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .shadow(
                        elevation = if (isDarkTheme) 4.dp else 2.5.dp,
                        shape = RoundedCornerShape(18.dp),
                        spotColor = Color.Black.copy(alpha = 0.08f)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            val now = SystemClock.elapsedRealtime()
                            if (now - lastFruitClickTime < 500L) return@clickable
                            lastFruitClickTime = now
                            AuraHaptics.perform(view)

                            when (fruit.id) {
                                1 -> {
                                    scope.launch {
                                        scaleFruit1.animateTo(0.92f, tween(65))
                                        scaleFruit1.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                                    }
                                    onOpenCreateCard(MemorialCardType.STICKER, MemorialCardSize.SIZE_2X2)
                                }
                                else -> {
                                    scope.launch {
                                        scaleFruit2.animateTo(0.92f, tween(65))
                                        scaleFruit2.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                                    }
                                    onOpenCreateCard(MemorialCardType.COUNTDOWN, MemorialCardSize.SIZE_2X2)
                                }
                            }
                        }
                    )
            ) {
                FruitPendantCard(
                    title = fruit.title,
                    icon = fruit.icon,
                    iconTint = colors.iconTint,
                    iconBg = colors.iconBg,
                    cardBrush = colors.cardBrush,
                    cardBorder = colors.cardBorder,
                    textColor = colors.textColor,
                    topDewHighlight = colors.topDewHighlight
                )
            }
        }
    }
}

/**
 * 🏷️ 艺术大树果实卡片 (大圆角 18.dp 竖向胶囊质感 + 顶部晨露微光高光)
 */
@Composable
private fun FruitPendantCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    cardBrush: Brush,
    cardBorder: Color,
    textColor: Color,
    topDewHighlight: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBrush)
            .border(
                width = 1.dp,
                color = cardBorder,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        // 顶部晨露高光微条 (Top morning dew highlight)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 1.dp)
                .fillMaxWidth(0.65f)
                .height(1.8.dp)
                .clip(CircleShape)
                .background(topDewHighlight)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                letterSpacing = 0.3.sp
            )
        }
    }
}

/**
 * 🃏 支持点击与长按的卡片包装容器（带居中浮动红色垃圾桶删除按钮）
 *
 * 交互架构与触感反馈说明：
 * 1. 响应点击轻量弹性回弹与长按触觉震动反馈 (AuraHaptics.perform)，提供清晰扎实的操作确认感；
 * 2. 居中唤起悬浮删除态，联动 3 秒无操作定时淡出与列表滑动自动复位机制；
 * 3. 混排空状态维持无边框纯透明设计，与全屏 Edge-to-Edge 动态天气背景自然融合，绝不遮挡天气画布。
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun InteractiveCardWrapper(
    isDeleting: Boolean,
    onCardClick: () -> Unit,
    onLongClick: () -> Unit,
    onDeleteClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (!isDeleting) {
                        scope.launch {
                            scale.animateTo(0.96f, tween(60))
                            scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                        }
                    }
                    onCardClick()
                },
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()

        AnimatedVisibility(
            visible = isDeleting,
            enter = fadeIn(animationSpec = tween(160)) +
                    scaleIn(initialScale = 0.8f, animationSpec = tween(180)),
            exit = fadeOut(animationSpec = tween(160)) +
                   scaleOut(targetScale = 0.8f, animationSpec = tween(180))
        ) {
            Surface(
                onClick = onDeleteClick,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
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
