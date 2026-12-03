package com.example.wxxx

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * 🌟 [Aura 全局统一触觉震动反馈中心：AuraHaptics]
 * 100% 对齐「实验室 -> 性能监控」无遮罩开关在 vivo OriginOS 等定制系统上的清脆标准触感：
 * - 统一调用 View.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS, FLAG_IGNORE_VIEW_SETTING)
 * - 彻底根除 HapticFeedbackType.TextHandleMove / CLOCK_TICK / KEYBOARD_TAP 在 OriginOS / MIUI 等定制系统上被系统弱震动或静音策略拦截忽略的问题
 * - 提供 View 级别原生调用及 Compose HapticFeedback 接口兼容
 */
object AuraHaptics {
    /**
     * 通过 Android 原生 View 触发 Aura 标准清脆震动反馈（带 FLAG_IGNORE_VIEW_SETTING，OriginOS 必响）
     */
    fun perform(view: View?) {
        if (view == null) return
        try {
            val handled = view.performHapticFeedback(
                HapticFeedbackConstants.LONG_PRESS,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            )
            if (!handled) {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
        } catch (_: Throwable) {
            try {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            } catch (_: Throwable) {}
        }
    }

    /**
     * 兼容 Compose HapticFeedback 接口（统一触发 LongPress 标准触感）
     */
    fun perform(haptic: HapticFeedback?) {
        try {
            haptic?.performHapticFeedback(HapticFeedbackType.LongPress)
        } catch (_: Throwable) {}
    }
}
