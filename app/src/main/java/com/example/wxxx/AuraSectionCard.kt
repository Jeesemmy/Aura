package com.example.wxxx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 🌟 [Aura 全局统一分组卡片容器规范与组件：AuraSectionCard]
 * 严格以 `TreeWeatherBackground.kt`（时间树设置）为全 App 唯一满分模板基准。
 * 1. 形状与圆角：RoundedCornerShape(22.dp)
 * 2. 填充底色：浅色模式 Color.White，深色模式 Color(0xFF1E293B)
 * 3. 外沿描边：宽度 1.dp，浅色模式 Color(0xFFE2E8F0)，深色模式 Color(0xFF334155).copy(alpha = 0.6f)
 * 4. 阴影规格：纯净扁平高级质感（无厚重外发光或阴影）
 * 5. 内部分隔线：厚度 0.5.dp，浅色模式 Color(0xFFF1F5F9)，深色模式 Color(0xFF334155)
 */
val AuraCardCornerRadius: Dp = 22.dp
val AuraCardShape: RoundedCornerShape = RoundedCornerShape(AuraCardCornerRadius)

fun auraCardBackgroundColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF1E293B) else Color.White

fun auraCardBorderColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF334155).copy(alpha = 0.6f) else Color(0xFFE2E8F0)

fun auraCardDividerColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF334155) else Color(0xFFF1F5F9)

/**
 * 🌟 Modifier 扩展：快速赋予任何容器 100% 对齐的 Aura 标准卡片外框（圆角、底色、描边）
 */
fun Modifier.auraSectionCard(isDark: Boolean): Modifier = this
    .clip(AuraCardShape)
    .background(auraCardBackgroundColor(isDark))
    .border(
        width = 1.dp,
        color = auraCardBorderColor(isDark),
        shape = AuraCardShape
    )

/**
 * 🌟 Aura 全局标准分组卡片容器组件
 */
@Composable
fun AuraSectionCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .auraSectionCard(isDark)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/**
 * 🌟 Aura 卡片内标准 0.5.dp 细分隔线
 */
@Composable
fun AuraCardDivider(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    startPadding: Dp = 16.dp,
    endPadding: Dp = 16.dp
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startPadding, end = endPadding),
        thickness = 0.5.dp,
        color = auraCardDividerColor(isDark)
    )
}
