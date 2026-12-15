package com.example.wxxx

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * SharedPreferences 配置文件名及 Key 常量定义 (保留兼容历史版本数据读取)
 */
const val AURA_PREFS_NAME = "aura_settings"
const val KEY_NAV_BAR_HAPTIC_ENABLED = "nav_bar_haptic_enabled"

/**
 * 实验性功能 DataStore 专用持久化实例与 PreferenceKeys
 * 「性能监测」与「导航栏振动」均已统一采用 experimentalDataStore 响应式存储规范，单向数据流驱动全局状态
 */
val Context.experimentalDataStore: DataStore<Preferences> by preferencesDataStore(name = "aura_experimental_settings")
val PERFORMANCE_MONITOR_KEY = booleanPreferencesKey("performance_monitor_enabled")
val NAV_BAR_HAPTIC_KEY = booleanPreferencesKey(KEY_NAV_BAR_HAPTIC_ENABLED)
val NAV_BAR_AUTO_HIDE_KEY = booleanPreferencesKey("nav_bar_auto_hide")
val AMBIENT_EFFECT_ENABLED_KEY = booleanPreferencesKey("ambient_effect_enabled")

/**
 * 实验室开关同步内存状态快照：避免二级子页重建首帧因 DataStore 异步加载回退默认值导致开关动画跳变
 */
object ExperimentalPrefsCache {
    var isHydrated by mutableStateOf(false)
    var isPerformanceEnabled by mutableStateOf(false)
    var isNavHapticEnabled by mutableStateOf(false)
    var isNavAutoHideEnabled by mutableStateOf(false)
    @Volatile
    var isAmbientEffectEnabled: Boolean = false

    fun hydrateFrom(context: Context, prefs: Preferences) {
        isPerformanceEnabled = prefs[PERFORMANCE_MONITOR_KEY] ?: false
        isNavHapticEnabled = prefs[NAV_BAR_HAPTIC_KEY] ?: context.getSharedPreferences(
            AURA_PREFS_NAME, Context.MODE_PRIVATE
        ).getBoolean(KEY_NAV_BAR_HAPTIC_ENABLED, false)
        isNavAutoHideEnabled = prefs[NAV_BAR_AUTO_HIDE_KEY] ?: false
        isAmbientEffectEnabled = prefs[AMBIENT_EFFECT_ENABLED_KEY] ?: false
        isHydrated = true
    }
}

fun navBarAutoHideFlow(context: Context): Flow<Boolean> =
    context.experimentalDataStore.data.map { prefs -> prefs[NAV_BAR_AUTO_HIDE_KEY] ?: false }

suspend fun setNavBarAutoHide(context: Context, enabled: Boolean) {
    ExperimentalPrefsCache.isNavAutoHideEnabled = enabled
    ExperimentalPrefsCache.isHydrated = true
    context.experimentalDataStore.edit { prefs ->
        prefs[NAV_BAR_AUTO_HIDE_KEY] = enabled
    }
}

fun ambientEffectFlow(context: Context): Flow<Boolean> =
    context.experimentalDataStore.data.map { prefs -> prefs[AMBIENT_EFFECT_ENABLED_KEY] ?: false }

suspend fun setAmbientEffectEnabled(context: Context, enabled: Boolean) {
    ExperimentalPrefsCache.isAmbientEffectEnabled = enabled
    ExperimentalPrefsCache.isHydrated = true
    if (!enabled) {
        clearAuraPlaygroundCache()
    }
    context.experimentalDataStore.edit { prefs ->
        prefs[AMBIENT_EFFECT_ENABLED_KEY] = enabled
    }
}

/**
 * 🧪 [二级全屏面板：实验性功能中心 - ExperimentalScreen]
 * 包含“底栏隐藏”、“导航栏自动隐藏”、“首页标签视觉”、“全屏平滑圆角”与“实时占用”等实验性特性控制；
 * 各开关统一通过 AuraHaptics.tap(view) 触发触觉反馈，并与 MainActivity 持久化键保持实时联动。
 */
@Composable
fun AuraExperimentalSubScreen(
    onNavigateToPerformance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current

    val prefsState by context.experimentalDataStore.data.collectAsState(initial = null)
    LaunchedEffect(prefsState) {
        prefsState?.let { prefs ->
            ExperimentalPrefsCache.hydrateFrom(context, prefs)
        }
    }
    val isPerformanceEnabled = prefsState?.get(PERFORMANCE_MONITOR_KEY)
        ?: if (ExperimentalPrefsCache.isHydrated) ExperimentalPrefsCache.isPerformanceEnabled else false

    // 优先从 DataStore 响应式读取；若尚未写入过（值为 null），自动回退读取旧版 SharedPreferences 默认值，无缝兼容老用户配置
    val isNavHapticEnabled = prefsState?.get(NAV_BAR_HAPTIC_KEY)
        ?: if (ExperimentalPrefsCache.isHydrated) {
            ExperimentalPrefsCache.isNavHapticEnabled
        } else {
            remember {
                context.getSharedPreferences(AURA_PREFS_NAME, Context.MODE_PRIVATE)
                    .getBoolean(KEY_NAV_BAR_HAPTIC_ENABLED, false)
            }
        }

    val isNavAutoHideEnabled = prefsState?.get(NAV_BAR_AUTO_HIDE_KEY)
        ?: if (ExperimentalPrefsCache.isHydrated) ExperimentalPrefsCache.isNavAutoHideEnabled else false

    val isAmbientEffectEnabled = prefsState?.get(AMBIENT_EFFECT_ENABLED_KEY)
        ?: if (ExperimentalPrefsCache.isHydrated) ExperimentalPrefsCache.isAmbientEffectEnabled else false

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA))
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部标题栏 (Box 布局确保「实验性功能」标题绝对物理居中)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            // 页面标题：严格锚定在物理中心
            Text(
                text = "实验室功能",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 分组标题
        Text(
            text = "性能监控",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF8E8E95),
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )

        // 2. 实时占用入口大卡片 (统一采用 AuraSectionCard 规范)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
                .clickable(enabled = isPerformanceEnabled) {
                    onNavigateToPerformance()
                }
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧图标
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "性能",
                        tint = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 标题与辅助说明
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "性能",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(450),
                        color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isPerformanceEnabled) "点击进入" else "开启后可进入",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8E95)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 右侧 Aura 翠绿无边框胶囊开关
                AuraToggleSwitch(
                    checked = isPerformanceEnabled,
                    onCheckedChange = { targetState ->
                        AuraHaptics.tap(view)
                        ExperimentalPrefsCache.isPerformanceEnabled = targetState
                        ExperimentalPrefsCache.isHydrated = true
                        scope.launch {
                            context.experimentalDataStore.edit { prefs ->
                                prefs[PERFORMANCE_MONITOR_KEY] = targetState
                            }
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 分组标题：交互体验
        Text(
            text = "交互体验",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF8E8E95),
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )

        // 3. 交互体验合并卡片：导航栏振动 + 通栏分割线 + 导航栏隐藏
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
        ) {
            // 上半区：导航栏振动 (仅右侧开关响应切换，卡片主体不响应点击)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧图标
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_audio_lines),
                        contentDescription = "导航栏振动",
                        tint = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 标题与辅助说明
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "导航栏振动",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(450),
                        color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isNavHapticEnabled) "已开启触觉反馈" else "已关闭触觉反馈",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8E95)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 右侧 Aura 翠绿无边框胶囊开关（唯一切换入口）
                AuraToggleSwitch(
                    checked = isNavHapticEnabled,
                    onCheckedChange = { newValue ->
                        AuraHaptics.tap(view)
                        ExperimentalPrefsCache.isNavHapticEnabled = newValue
                        ExperimentalPrefsCache.isHydrated = true
                        scope.launch {
                            context.experimentalDataStore.edit { prefs ->
                                prefs[NAV_BAR_HAPTIC_KEY] = newValue
                            }
                        }
                    }
                )
            }
            }

            AuraCardDivider(isDark = isDarkTheme)

            // 下半区：导航栏隐藏效果 (默认开启，关闭后底部导航栏常驻显示)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧图标
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lab_spline),
                        contentDescription = "导航栏隐藏",
                        tint = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // 标题与动态辅助说明
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "导航栏隐藏",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(450),
                        color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isNavAutoHideEnabled) "划动页面时自动收起导航栏" else "已关闭自动隐藏",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8E95)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 右侧 Aura 翠绿无边框胶囊开关
                AuraToggleSwitch(
                    checked = isNavAutoHideEnabled,
                    onCheckedChange = { newValue ->
                        AuraHaptics.tap(view)
                        scope.launch {
                            setNavBarAutoHide(context, newValue)
                        }
                    }
                )
            }
            }

            AuraCardDivider(isDark = isDarkTheme)

            // 第三项：氛围特效（控制设置页物理果冻粒子游乐场）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val iconTint = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                    val density = LocalDensity.current
                    val giftStrokeStyle = remember(density) {
                        val scalePx = with(density) { 26.dp.toPx() } / 24f
                        Stroke(
                            width = 2f * scalePx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    }
                    val bodyPath = remember { Path() }
                    val bowPath = remember { Path() }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(26.dp)) {
                            val scale = size.width / 24f

                            // 1. 盒盖（Lid）
                            drawRoundRect(
                                color = iconTint,
                                topLeft = Offset(3f * scale, 8f * scale),
                                size = Size(18f * scale, 4f * scale),
                                cornerRadius = CornerRadius(1f * scale, 1f * scale),
                                style = giftStrokeStyle
                            )

                            // 2. 盒身（Box Body）
                            bodyPath.reset()
                            bodyPath.apply {
                                moveTo(19f * scale, 12f * scale)
                                lineTo(19f * scale, 19f * scale)
                                arcTo(
                                    rect = Rect(15f * scale, 17f * scale, 19f * scale, 21f * scale),
                                    startAngleDegrees = 0f,
                                    sweepAngleDegrees = 90f,
                                    forceMoveTo = false
                                )
                                lineTo(7f * scale, 21f * scale)
                                arcTo(
                                    rect = Rect(5f * scale, 17f * scale, 9f * scale, 21f * scale),
                                    startAngleDegrees = 90f,
                                    sweepAngleDegrees = 90f,
                                    forceMoveTo = false
                                )
                                lineTo(5f * scale, 12f * scale)
                            }
                            drawPath(
                                path = bodyPath,
                                color = iconTint,
                                style = giftStrokeStyle
                            )

                            // 3. 竖向丝带（Center Ribbon）
                            drawLine(
                                color = iconTint,
                                start = Offset(12f * scale, 8f * scale),
                                end = Offset(12f * scale, 21f * scale),
                                strokeWidth = 2f * scale,
                                cap = StrokeCap.Round
                            )

                            // 4. 顶部蝴蝶结（Bow Loops）
                            bowPath.reset()
                            bowPath.apply {
                                // 左侧环
                                moveTo(12f * scale, 8f * scale)
                                lineTo(7.5f * scale, 8f * scale)
                                arcTo(
                                    rect = Rect(5f * scale, 3f * scale, 10f * scale, 8f * scale),
                                    startAngleDegrees = 90f,
                                    sweepAngleDegrees = 180f,
                                    forceMoveTo = false
                                )
                                cubicTo(
                                    10.2f * scale, 3f * scale,
                                    12f * scale, 5.2f * scale,
                                    12f * scale, 8f * scale
                                )

                                // 右侧环
                                moveTo(12f * scale, 8f * scale)
                                lineTo(16.5f * scale, 8f * scale)
                                arcTo(
                                    rect = Rect(14f * scale, 3f * scale, 19f * scale, 8f * scale),
                                    startAngleDegrees = 90f,
                                    sweepAngleDegrees = -180f,
                                    forceMoveTo = false
                                )
                                cubicTo(
                                    13.8f * scale, 3f * scale,
                                    12f * scale, 5.2f * scale,
                                    12f * scale, 8f * scale
                                )
                            }
                            drawPath(
                                path = bowPath,
                                color = iconTint,
                                style = giftStrokeStyle
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "氛围特效",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(460),
                            color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isAmbientEffectEnabled) "已开启" else "已关闭",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF8E8E95)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    AuraToggleSwitch(
                        checked = isAmbientEffectEnabled,
                        onCheckedChange = { newValue ->
                            AuraHaptics.tap(view)
                            scope.launch {
                                setAmbientEffectEnabled(context, newValue)
                            }
                        }
                    )
                }
            }
        }
    }
}
