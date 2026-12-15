package com.example.wxxx.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.example.wxxx.AuraHaptics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wxxx.AppThemeMode
import com.example.wxxx.KEY_APP_THEME_MODE
import com.example.wxxx.MainActivity
import com.example.wxxx.MemorialCard
import com.example.wxxx.MemorialCardSize
import com.example.wxxx.MemorialCardView
import com.example.wxxx.MemorialRepository
import com.example.wxxx.dataStore
import com.example.wxxx.ui.theme.AuraTheme
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * 🎛️ [Aura 桌面组件中心：WidgetCenterActivity]
 *
 * 全屏沉浸式组件选择中心，支持：
 * 1. 场景 A：从系统桌面组件抽屉「添加组件」配置进入，认领当前 appWidgetId；
 * 2. 场景 B：从 App 内 Tab 2 纪念大树「添加到桌面」入口进入，发起快捷钉选；
 * 3. 多选排队安放：支持顺序勾选多个卡片，桌面视角自动跟随逐个创建放置；
 * 4. 实时数据与 MemorialRepository 联动。
 */
class WidgetCenterActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyPreferredHighRefreshRate()

        // 默认设置为 CANCELLED，防止用户未选卡片直接按返回键时桌面残留空白组件
        setResult(Activity.RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        // 识别当前被拖出或配置的组件规格 (2×2 或 4×2 独立入口)
        val widgetInfo = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)
        } else null
        val providerClassName = widgetInfo?.provider?.className
        val isWideWidget = providerClassName?.contains("AuraWideWidgetProvider") == true ||
            intent?.getBooleanExtra("EXTRA_IS_WIDE_WIDGET", false) == true

        setContent {
            val context = LocalContext.current
            val themeModeInt by remember(context) {
                context.dataStore.data
                    .catch { if (it is java.io.IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw it }
                    .map { it[KEY_APP_THEME_MODE] ?: AppThemeMode.MODE_LIGHT.value }
                    .distinctUntilChanged()
            }.collectAsState(initial = AppThemeMode.MODE_LIGHT.value)
            val currentThemeMode = remember(themeModeInt) { AppThemeMode.fromValue(themeModeInt) }

            AuraTheme(themeMode = currentThemeMode) {
                WidgetCenterScreen(
                    appWidgetId = appWidgetId,
                    isWideWidget = isWideWidget,
                    onBack = {
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    },
                    onSubmit = { selectedCardId, cards ->
                        submitWidgetPinning(
                            activity = this,
                            appWidgetId = appWidgetId,
                            isWideWidget = isWideWidget,
                            selectedCardId = selectedCardId,
                            cards = cards
                        )
                    }
                )
            }
        }
    }

    private fun submitWidgetPinning(
        activity: Activity,
        appWidgetId: Int,
        isWideWidget: Boolean,
        selectedCardId: String,
        cards: List<MemorialCard>
    ) {
        val appWidgetManager = AppWidgetManager.getInstance(activity)

        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            // 1. 将 appWidgetId 与 selectedCardId 写入 WidgetBindingStore
            WidgetBindingStore.bindWidget(activity, appWidgetId, selectedCardId)

            // 2. 调度后台独立协程异步完成该组件首帧画面渲染 (杜绝阻塞 Activity 退出动画与 UI 主线程)
            val appContext = activity.applicationContext
            AuraWidgetProvider.updateAppWidget(appContext, appWidgetManager, appWidgetId)

            // 规格友好提示
            val selectedCard = cards.find { it.id == selectedCardId }
            if (isWideWidget || selectedCard?.size == MemorialCardSize.SIZE_4X2) {
                Toast.makeText(activity, "已添加 4×2 桌面组件", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(activity, "已添加 2×2 桌面组件", Toast.LENGTH_SHORT).show()
            }

            // 3. 严格通过 EXTRA_APPWIDGET_ID 调用 setResult(Activity.RESULT_OK, resultValue)，随后立即 finish()
            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            activity.setResult(Activity.RESULT_OK, resultValue)

            // 4. 若未被标记永久不再提示且关键保活权限缺失，预约返回 App 时展示首次保活引导
            if (!WidgetBindingStore.isWidgetKeepAliveGuideDismissed(activity) &&
                (!com.example.wxxx.WidgetKeepAliveHelper.isIgnoringBatteryOptimizations(activity) ||
                 !com.example.wxxx.WidgetKeepAliveHelper.isExactAlarmGranted(activity))
            ) {
                WidgetBindingStore.setPendingKeepAliveGuide(activity, true)
            }
        }
        activity.finish()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyPreferredHighRefreshRate()
        }
    }

    private fun applyPreferredHighRefreshRate() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        }
        val currentMode = activeDisplay?.mode
        val modes = activeDisplay?.supportedModes ?: emptyArray()
        val matchedModes = if (currentMode != null) {
            modes.filter {
                (it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight) ||
                    (it.physicalWidth == currentMode.physicalHeight && it.physicalHeight == currentMode.physicalWidth)
            }
        } else {
            emptyList()
        }
        val maxMode = (matchedModes.ifEmpty { modes.toList() }).maxByOrNull { it.refreshRate }
        maxMode?.let {
            val params = window.attributes
            if (params.preferredDisplayModeId != it.modeId) {
                params.preferredDisplayModeId = it.modeId
                window.attributes = params
            }
        }
    }
}

/**
 * 📱 桌面组件中心主界面
 */
@Composable
private fun WidgetCenterScreen(
    appWidgetId: Int,
    isWideWidget: Boolean,
    onBack: () -> Unit,
    onSubmit: (String, List<MemorialCard>) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val repository = remember { MemorialRepository.getInstance(context) }
    val allCards by repository.cards.collectAsState()

    // 🌟 按规格自动筛选对应卡片：
    // 拖出 4×2 入口时，仅展示 4×2 规格卡片；拖出 2×2 入口时，仅展示 2×2 规格卡片
    val filteredCards = remember(allCards, isWideWidget, appWidgetId) {
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            if (isWideWidget) {
                allCards.filter { it.size == MemorialCardSize.SIZE_4X2 }
            } else {
                allCards.filter { it.size == MemorialCardSize.SIZE_2X2 }
            }
        } else {
            allCards
        }
    }

    // 纯单选状态：单一可空卡片 ID
    var selectedCardId by remember { mutableStateOf<String?>(null) }

    // 当卡片列表刷新或筛选规格变化时，若 selectedCardId 不在当前可见列表中，自动重置为 null
    LaunchedEffect(filteredCards) {
        if (selectedCardId != null && filteredCards.none { it.id == selectedCardId }) {
            selectedCardId = null
        }
    }

    // 🌟 接入 3｜桌面组件中心独立页面预测性侧滑返回控制器
    // 支持跟手水平位移与微缩视差预览，取消回弹复位；松手确认后回调 onBack()（setResult(CANCELED) 并平滑 finish）
    val scope = rememberCoroutineScope()
    val backProgress = remember { Animatable(0f) }
    var isDismissing by remember { mutableStateOf(false) }

    PredictiveBackHandler(enabled = !isDismissing) { backFlow ->
        try {
            backFlow.collect { backEvent ->
                if (!isDismissing) {
                    backProgress.snapTo(backEvent.progress.coerceIn(0f, 1f))
                }
            }
            if (!isDismissing) {
                isDismissing = true
                backProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 160)
                )
                onBack()
            }
        } catch (e: CancellationException) {
            if (!isDismissing) {
                scope.launch {
                    backProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.92f, stiffness = 420f)
                    )
                }
            }
            throw e
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = backProgress.value.coerceIn(0f, 1f)
                if (p > 0f) {
                    val scale = 1f - 0.06f * p
                    scaleX = scale
                    scaleY = scale
                    translationX = size.width * 0.14f * p
                    alpha = (1f - 0.25f * p).coerceIn(0f, 1f)
                }
            }
            .background(if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. 顶部导航栏 (无返回图标，左边距对齐 16.dp，双规格主标题精准展示)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID -> "组件中心"
                        isWideWidget -> "组件中心 (4×2)"
                        else -> "组件中心 (2×2)"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                )
            }

            // 2. 主体卡片列表或空状态
            if (filteredCards.isEmpty()) {
                // 空状态引导 (极简纯净：绿色图标 + 主文案 + 去时间树创建按钮)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = "暂无小组件",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "暂无已制作的小组件",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                val intent = Intent(context, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    putExtra("EXTRA_OPEN_MEMORIAL_TAB", true)
                                }
                                context.startActivity(intent)
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "去时间树创建",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                val rows = remember(filteredCards) { groupCardsForLayout(filteredCards) }

                // 已制作卡片预览自适应双列滚动列表 (1:1 严格对齐 Tab 2 间距与流式双列排布)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = rows,
                        key = { row ->
                            when (row) {
                                is MixedCardRow.Single4x2 -> row.card.id
                                is MixedCardRow.Pair2x2 -> "${row.left.id}_${row.right?.id ?: "empty"}"
                            }
                        },
                        contentType = { row ->
                            when (row) {
                                is MixedCardRow.Single4x2 -> "single_4x2"
                                is MixedCardRow.Pair2x2 -> "pair_2x2"
                            }
                        }
                    ) { rowItem ->
                        when (rowItem) {
                            is MixedCardRow.Single4x2 -> {
                                val card = rowItem.card
                                val isSelected = selectedCardId == card.id

                                SelectableCardItem(
                                    card = card,
                                    isSelected = isSelected,
                                    onToggleSelect = {
                                        AuraHaptics.tap(view)
                                        selectedCardId = if (selectedCardId == card.id) null else card.id
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            is MixedCardRow.Pair2x2 -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    val leftCard = rowItem.left
                                    val isLeftSelected = selectedCardId == leftCard.id

                                    Box(modifier = Modifier.weight(1f)) {
                                        SelectableCardItem(
                                            card = leftCard,
                                            isSelected = isLeftSelected,
                                            onToggleSelect = {
                                                AuraHaptics.tap(view)
                                                selectedCardId = if (selectedCardId == leftCard.id) null else leftCard.id
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    if (rowItem.right != null) {
                                        val rightCard = rowItem.right
                                        val isRightSelected = selectedCardId == rightCard.id

                                        Box(modifier = Modifier.weight(1f)) {
                                            SelectableCardItem(
                                                card = rightCard,
                                                isSelected = isRightSelected,
                                                onToggleSelect = {
                                                    AuraHaptics.tap(view)
                                                    selectedCardId = if (selectedCardId == rightCard.id) null else rightCard.id
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    } else {
                                        // 奇数/落单的 2×2 卡片：保持标准半宽大小居左，右侧占位 Spacer
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. 底部吸底操作按钮 (单选联动)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = if (isDarkTheme) Color(0xFF0D0D0F).copy(alpha = 0.95f) else Color(0xFFFAFAFA).copy(alpha = 0.95f),
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                val isSelected = selectedCardId != null
                Button(
                    onClick = {
                        val cardId = selectedCardId ?: return@Button
                        AuraHaptics.tap(view)
                        onSubmit(cardId, filteredCards)
                    },
                    enabled = isSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981),
                        disabledContainerColor = if (isDarkTheme) Color(0xFF16161A) else Color(0xFFF2F2F5)
                    )
                ) {
                    Text(
                        text = if (isSelected) "添加至桌面" else "请选择小组件",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

/**
 * 🃏 桌面组件中心单张卡片选中交互容器 (保留 2.5dp 选中边框与右上角白色 ✓ 角标)
 */
@Composable
private fun SelectableCardItem(
    card: MemorialCard,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(if (isSelected) Color(0xFF10B981).copy(alpha = 0.08f) else Color.Transparent)
            .border(
                width = if (isSelected) 2.5.dp else 0.dp,
                color = if (isSelected) Color(0xFF10B981) else Color.Transparent,
                shape = RoundedCornerShape(26.dp)
            )
            .clickable { onToggleSelect() }
            .padding(if (isSelected) 3.dp else 0.dp)
    ) {
        MemorialCardView(card = card, isPreview = true)

        // 浮在卡片右上角的选中白色 ✓ 角标 (未选中时保持画面干净、不显示空圆圈)
        if (isSelected) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(24.dp),
                shape = CircleShape,
                color = Color(0xFF10B981),
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 2.dp
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * 📐 混排行布局自适应装箱算法 (1:1 严格对齐 Tab 2 纪念卡片双列流式规则)
 */
private sealed class MixedCardRow {
    data class Single4x2(val card: MemorialCard) : MixedCardRow()
    data class Pair2x2(val left: MemorialCard, val right: MemorialCard?) : MixedCardRow()
}

private fun groupCardsForLayout(cards: List<MemorialCard>): List<MixedCardRow> {
    val rows = mutableListOf<MixedCardRow>()
    var i = 0
    while (i < cards.size) {
        val current = cards[i]
        if (current.size == MemorialCardSize.SIZE_4X2) {
            rows.add(MixedCardRow.Single4x2(current))
            i++
        } else {
            val next = cards.getOrNull(i + 1)
            if (next != null && next.size == MemorialCardSize.SIZE_2X2) {
                rows.add(MixedCardRow.Pair2x2(left = current, right = next))
                i += 2
            } else {
                rows.add(MixedCardRow.Pair2x2(left = current, right = null))
                i++
            }
        }
    }
    return rows
}
