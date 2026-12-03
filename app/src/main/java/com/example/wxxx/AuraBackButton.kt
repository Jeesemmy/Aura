package com.example.wxxx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wxxx.ui.theme.LocalIsDarkTheme

/**
 * 🌟 [Aura 全局统一高亮返回胶囊组件：AuraBackButton]
 * 严格以 `TreeWeatherBackground.kt`（TimeTreeWeatherSettingsScreen 页面）左上角返回按钮为全 App 唯一满分视觉基准：
 * 1. 纯胶囊形态：CircleShape / 50% 纯圆角；
 * 2. 尺寸规范：视觉高度 36.dp，左右内容内边距 14.dp，外层保留 48.dp 触控判定区；
 * 3. 深色模式（Dark）：高对比度高亮浅色底 (Color(0xFFEDEBF0)) + 极客深色文字与箭头 (Color(0xFF1A1B21)) + 1.dp 描边 (Color.White.copy(alpha = 0.95f))；
 * 4. 浅色模式（Light）：纯白底色无缝相融 (Color.White) + 极客深色文字与箭头 (Color(0xFF1A1B21))，无描边；
 * 5. 排版：左侧箭头 "←" (16.sp, Bold) + 4.dp 间距 + label 文本 (13.5.sp, Medium)；
 * 6. 水波纹约束：.clip(CircleShape) 严格声明在 .clickable(onClick = onClick) 之前，确保点击水波纹限制在胶囊轮廓内部。
 */
val AuraBackButtonShape = CircleShape

@Composable
fun AuraBackButton(
    isDark: Boolean = LocalIsDarkTheme.current,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "返回",
) {
    val view = LocalView.current

    val containerColor = if (isDark) Color(0xFFEDEBF0) else Color.White
    val contentColor = Color(0xFF1A1B21)
    val borderModifier = if (isDark) {
        Modifier.border(1.dp, Color.White.copy(alpha = 0.95f), AuraBackButtonShape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .height(36.dp)
                .clip(AuraBackButtonShape)
                .background(containerColor)
                .then(borderModifier)
                .clickable {
                    AuraHaptics.perform(view)
                    onClick()
                }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "←",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor
                )
            }
        }
    }
}
