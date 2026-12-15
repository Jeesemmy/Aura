package com.example.wxxx

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.wxxx.ui.theme.LocalIsDarkTheme

/**
 * 🌟 [Aura 全局统一翠绿无边框胶囊开关组件：AuraToggleSwitch]
 * 以纯 Compose Box 重构，彻底根除 Material 3 Switch 自带的 40.dp stateLayer/水波纹半透明遮罩圈残留：
 * 1. 开启轨（Checked Track）：Aura 标志性翠绿 `Color(0xFF10B981)`
 * 2. 开启滑块（Checked Thumb）：高对比纯白 `Color.White`
 * 3. 关闭轨（Unchecked Track）：浅色模式 `Color(0xFFE2E8F0)` / 深色模式 `Color(0xFF334155)`
 * 4. 关闭滑块（Unchecked Thumb）：浅色模式 `Color.White` / 深色模式 `Color(0xFF94A3B8)`
 * 5. 外观规格：
 *    - 胶囊外轨：宽 51.dp × 高 31.dp，CircleShape 全圆角，无边框纯粹胶囊
 *    - 圆形滑块：直径 27.dp，上下左右精准 2.dp 边距居中，位移平滑弹动（2.dp <-> 22.dp）
 * 6. 交互特性：
 *    - 当 `onCheckedChange != null` 且 `enabled == true` 时响应点击切换，无任何外圈遮罩（indication = null）；
 *    - 当 `onCheckedChange == null` 时仅作为纯视觉展示，不拦截或重复触发外层行卡片点击；
 *    - 当 `enabled == false` 时，平滑降低整体透明度（`alpha = 0.45f`）并禁用交互。
 */
@Composable
fun AuraToggleSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedTrackColor: Color = Color(0xFF10B981),
) {
    val isDarkTheme = LocalIsDarkTheme.current

    val trackColor by animateColorAsState(
        targetValue = when {
            checked -> checkedTrackColor
            isDarkTheme -> Color(0xFF334155)
            else -> Color(0xFFE2E8F0)
        },
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "AuraToggleSwitchTrackColor"
    )

    val thumbColor by animateColorAsState(
        targetValue = if (checked || !isDarkTheme) Color.White else Color(0xFF94A3B8),
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "AuraToggleSwitchThumbColor"
    )

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "AuraToggleSwitchThumbOffset"
    )

    val clickableModifier = if (onCheckedChange != null && enabled) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { onCheckedChange(!checked) }
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(width = 51.dp, height = 31.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .background(trackColor)
            .then(clickableModifier),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}
