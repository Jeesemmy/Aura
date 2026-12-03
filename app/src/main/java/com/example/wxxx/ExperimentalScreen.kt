package com.example.wxxx

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

fun navBarAutoHideFlow(context: Context): Flow<Boolean> =
    context.experimentalDataStore.data.map { prefs -> prefs[NAV_BAR_AUTO_HIDE_KEY] ?: true }

suspend fun setNavBarAutoHide(context: Context, enabled: Boolean) {
    context.experimentalDataStore.edit { prefs ->
        prefs[NAV_BAR_AUTO_HIDE_KEY] = enabled
    }
}

/**
 * 🧪 [二级全屏面板：实验性功能中心 - AuraExperimentalSubScreen]
 * 包含“实时占用”等实验性特性入口卡片及专属开关控制
 */
@Composable
fun AuraExperimentalSubScreen(
    onNavigateToPerformance: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current

    val prefsState by context.experimentalDataStore.data.collectAsState(initial = null)
    val isPerformanceEnabled = prefsState?.get(PERFORMANCE_MONITOR_KEY) ?: false

    // 优先从 DataStore 响应式读取；若尚未写入过（值为 null），自动回退读取旧版 SharedPreferences 默认值，无缝兼容老用户配置
    val isNavHapticEnabled = prefsState?.get(NAV_BAR_HAPTIC_KEY) ?: remember {
        context.getSharedPreferences(AURA_PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NAV_BAR_HAPTIC_ENABLED, false)
    }

    val isNavAutoHideEnabled = prefsState?.get(NAV_BAR_AUTO_HIDE_KEY) ?: true

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部返回与标题栏 (Box 布局确保「实验性功能」标题绝对物理居中)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            // 1. 返回键：严格锚定在左侧
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            // 2. 页面标题：严格锚定在物理中心，不受左侧返回键宽度影响
            Text(
                text = "实验室功能",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 分组标题
        Text(
            text = "性能监控",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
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
                        tint = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1C1C1E),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 标题与辅助说明
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "性能",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1C1C1E)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isPerformanceEnabled) "点击进入" else "开启后可进入",
                        fontSize = 12.5.sp,
                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 右侧 Aura 翠绿无边框胶囊开关
                AuraToggleSwitch(
                    checked = isPerformanceEnabled,
                    onCheckedChange = { targetState ->
                        AuraHaptics.perform(view)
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
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )

        // 3. 导航栏振动卡片 (仅右侧开关响应切换，卡片主体不响应点击)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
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
                        tint = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1C1C1E),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 标题与辅助说明
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "导航栏振动",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1C1C1E)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isNavHapticEnabled) "已开启触觉反馈" else "已关闭触觉反馈",
                        fontSize = 12.5.sp,
                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 右侧 Aura 翠绿无边框胶囊开关（唯一切换入口）
                AuraToggleSwitch(
                    checked = isNavHapticEnabled,
                    onCheckedChange = { newValue ->
                        AuraHaptics.perform(view)
                        scope.launch {
                            context.experimentalDataStore.edit { prefs ->
                                prefs[NAV_BAR_HAPTIC_KEY] = newValue
                            }
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. 导航栏隐藏效果卡片 (默认开启，关闭后底部导航栏常驻显示)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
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
                        tint = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // 标题与动态辅助说明
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "导航栏隐藏",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1C1C1E)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isNavAutoHideEnabled) "划动页面时自动收起导航栏" else "已关闭视觉反馈",
                        fontSize = 12.5.sp,
                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 右侧 Aura 翠绿无边框胶囊开关
                AuraToggleSwitch(
                    checked = isNavAutoHideEnabled,
                    onCheckedChange = { newValue ->
                        AuraHaptics.perform(view)
                        scope.launch {
                            setNavBarAutoHide(context, newValue)
                        }
                    }
                )
            }
        }
    }
}
