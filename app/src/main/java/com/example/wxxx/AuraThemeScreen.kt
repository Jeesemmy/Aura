package com.example.wxxx

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import com.example.wxxx.ui.theme.LocalThemeRevealController

/**
 * 🌟 [Aura 21.0 新特性：应用主题枚举模式]
 */
enum class AppThemeMode(val value: Int, val label: String, val description: String) {
    MODE_LIGHT(0, "浅色", "清爽明亮的日间视觉"),
    MODE_DARK(1, "深色", "深邃舒适的沉浸暗色体验"),
    MODE_SYSTEM(2, "跟随系统", "根据系统当前外观自适应切换");

    companion object {
        fun fromValue(value: Int): AppThemeMode = entries.firstOrNull { it.value == value } ?: MODE_LIGHT
    }
}

/**
 * 🎨 [Aura 21.0 二级全屏设置页面：应用主题与深色模式]
 */
@Composable
fun AuraThemeScreen(
    currentThemeMode: AppThemeMode,
    onThemeSelected: (AppThemeMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val isSystemDark = isSystemInDarkTheme()
    val revealController = LocalThemeRevealController.current

    // 🌟 本地即时响应乐观状态：用户点击选项时单选框圆钮瞬时点亮，后台异步执行存盘，彻底消除点按钝感
    var optimisticThemeMode by remember(currentThemeMode) { mutableStateOf(currentThemeMode) }

    LaunchedEffect(currentThemeMode) {
        optimisticThemeMode = currentThemeMode
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部返回栏与居中标题
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            // 返回键：锚定在左侧
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "应用主题",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 分组标题
        Text(
            text = "外观模式",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )

        // 2. 核心大卡片：包含三种主题选项 (统一采用 AuraSectionCard 规范)
        AuraSectionCard(isDark = isDarkTheme) {
            ThemeOptionRow(
                title = "浅色（默认）",
                subtitle = AppThemeMode.MODE_LIGHT.description,
                selected = optimisticThemeMode == AppThemeMode.MODE_LIGHT,
                isDarkTheme = isDarkTheme,
                onClick = { tapOffset ->
                    if (optimisticThemeMode == AppThemeMode.MODE_LIGHT) return@ThemeOptionRow
                    AuraHaptics.perform(view)
                    optimisticThemeMode = AppThemeMode.MODE_LIGHT
                    if (revealController != null) {
                        revealController.changeTheme(
                            targetMode = AppThemeMode.MODE_LIGHT,
                            tapOffset = tapOffset,
                            isSystemDark = isSystemDark
                        )
                    } else {
                        onThemeSelected(AppThemeMode.MODE_LIGHT)
                    }
                }
            )

            AuraCardDivider(isDark = isDarkTheme, startPadding = 18.dp, endPadding = 18.dp)

            ThemeOptionRow(
                title = "深色",
                subtitle = AppThemeMode.MODE_DARK.description,
                selected = optimisticThemeMode == AppThemeMode.MODE_DARK,
                isDarkTheme = isDarkTheme,
                onClick = { tapOffset ->
                    if (optimisticThemeMode == AppThemeMode.MODE_DARK) return@ThemeOptionRow
                    AuraHaptics.perform(view)
                    optimisticThemeMode = AppThemeMode.MODE_DARK
                    if (revealController != null) {
                        revealController.changeTheme(
                            targetMode = AppThemeMode.MODE_DARK,
                            tapOffset = tapOffset,
                            isSystemDark = isSystemDark
                        )
                    } else {
                        onThemeSelected(AppThemeMode.MODE_DARK)
                    }
                }
            )

            AuraCardDivider(isDark = isDarkTheme, startPadding = 18.dp, endPadding = 18.dp)

            ThemeOptionRow(
                title = "跟随系统",
                subtitle = AppThemeMode.MODE_SYSTEM.description,
                selected = optimisticThemeMode == AppThemeMode.MODE_SYSTEM,
                isDarkTheme = isDarkTheme,
                onClick = { tapOffset ->
                    if (optimisticThemeMode == AppThemeMode.MODE_SYSTEM) return@ThemeOptionRow
                    AuraHaptics.perform(view)
                    optimisticThemeMode = AppThemeMode.MODE_SYSTEM
                    if (revealController != null) {
                        revealController.changeTheme(
                            targetMode = AppThemeMode.MODE_SYSTEM,
                            tapOffset = tapOffset,
                            isSystemDark = isSystemDark
                        )
                    } else {
                        onThemeSelected(AppThemeMode.MODE_SYSTEM)
                    }
                }
            )
        }
    }
}

/**
 * 🌟 单个主题选项行
 */
@Composable
private fun ThemeOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    isDarkTheme: Boolean,
    onClick: (Offset) -> Unit
) {
    var rowCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var lastPressOffset by remember { mutableStateOf<Offset?>(null) }
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                lastPressOffset = interaction.pressPosition
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .onGloballyPositioned { rowCoordinates = it }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    val coords = rowCoordinates
                    val local = lastPressOffset ?: Offset(
                        (coords?.size?.width ?: 0) / 2f,
                        (coords?.size?.height ?: 0) / 2f
                    )
                    val rootOffset = if (coords != null && coords.isAttached) {
                        coords.positionInRoot() + local
                    } else {
                        local
                    }
                    onClick(rootOffset)
                }
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }

        // 🌟 极简单选指示器（右侧 22.dp 固定占位；选中态居中显示 10.dp 品牌翠绿小圆点，未选中态完全留白）
        val indicatorDotScale by animateFloatAsState(
            targetValue = if (selected) 1f else 0f,
            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
            label = "theme_indicator_dot_scale"
        )

        Box(
            modifier = Modifier.size(22.dp),
            contentAlignment = Alignment.Center
        ) {
            if (indicatorDotScale > 0f) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .graphicsLayer {
                            scaleX = indicatorDotScale
                            scaleY = indicatorDotScale
                            alpha = indicatorDotScale
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                )
            }
        }
    }
}
