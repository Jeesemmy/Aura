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
 * 统一 Soft Minimalist UI 同色细描边规范（卡片填充色与页面背景色 100% 一致）：
 * 1. 形状与圆角：RoundedCornerShape(24.dp)
 * 2. 填充底色：浅色模式 Color(0xFFFAFAFA)，深色模式 Color(0xFF0D0D0F)
 * 3. 外沿描边：宽度 0.8.dp，浅色模式 Color(0xFFE5E5EA)，深色模式 Color(0xFF26262B)
 * 4. 阴影规格：纯净扁平高级质感（0.dp 零阴影）
 * 5. 内部分隔线：厚度 0.6.dp，浅色模式 Color(0xFFECECEF)，深色模式 Color(0xFF222227)，默认通栏贴边
 */
val AuraCardCornerRadius: Dp = 24.dp
val AuraCardShape: RoundedCornerShape = RoundedCornerShape(AuraCardCornerRadius)

fun auraCardBackgroundColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)

fun auraCardBorderColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF28282E) else Color(0xFFE2E2E7)

fun auraCardDividerColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF28282E) else Color(0xFFE2E2E7)

/**
 * 🌟 Modifier 扩展：快速赋予任何容器 100% 对齐的 Aura 标准卡片外框（圆角、底色、描边）
 */
fun Modifier.auraSectionCard(isDark: Boolean): Modifier = this
    .clip(AuraCardShape)
    .background(auraCardBackgroundColor(isDark))
    .border(
        width = 0.8.dp,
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
 * 🌟 Aura 卡片内标准 0.75.dp 通栏极细分隔线
 */
@Composable
fun AuraCardDivider(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    startPadding: Dp = 0.dp,
    endPadding: Dp = 0.dp
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startPadding, end = endPadding),
        thickness = 0.75.dp,
        color = auraCardDividerColor(isDark)
    )
}
