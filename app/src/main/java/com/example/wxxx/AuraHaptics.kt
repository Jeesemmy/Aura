package com.example.wxxx

import android.os.Build
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * 🌟 [Aura 全局统一触觉震动反馈中心：AuraHaptics]
 * 三档标准化触觉分级与全局防抖管理（零逐帧对象分配，尊重系统触觉反馈设置，不使用 FLAG_IGNORE_VIEW_SETTING）：
 * - [tick]（35ms 防抖）：基于 HapticFeedbackConstants.CLOCK_TICK，用于滚轮刻度、滑块跨档、能量满充共鸣等超清脆微刻度。
 * - [tap]（50ms 防抖）：基于 HapticFeedbackConstants.CONTEXT_CLICK / KEYBOARD_TAP，用于轻盈确认、开关切换、保存/提交成功等。
 * - [heavy]（80ms 防抖）：基于 HapticFeedbackConstants.LONG_PRESS / REJECT（API 30+），用于长按拾取、跨格换位与失败/错误警示。
 * - [navTap]：专供底部悬浮导航栏 4 个 Tab 与首页「+」悬浮胶囊复用，严格受实验室 NAV_BAR_HAPTIC_KEY 控制。
 */
object AuraHaptics {
    private const val DEBOUNCE_TICK_MS = 35L
    private const val DEBOUNCE_TAP_MS = 50L
    private const val DEBOUNCE_HEAVY_MS = 80L

    @Volatile
    private var lastTickAtMs: Long = 0L

    @Volatile
    private var lastTapAtMs: Long = 0L

    @Volatile
    private var lastHeavyAtMs: Long = 0L

    /**
     * 超清脆微刻度（35ms 全局防抖）
     */
    fun tick(view: View?) {
        if (view == null) return
        val now = SystemClock.uptimeMillis()
        if (now - lastTickAtMs < DEBOUNCE_TICK_MS) return
        lastTickAtMs = now
        try {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        } catch (_: Throwable) {}
    }

    /**
     * 轻盈确认微震（50ms 全局防抖）
     */
    fun tap(view: View?) {
        if (view == null) return
        val now = SystemClock.uptimeMillis()
        if (now - lastTapAtMs < DEBOUNCE_TAP_MS) return
        lastTapAtMs = now
        try {
            val handled = view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            if (!handled) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        } catch (_: Throwable) {
            try {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            } catch (_: Throwable) {}
        }
    }

    /**
     * 强感知长按与失败警示（80ms 全局防抖）
     */
    fun heavy(view: View?) {
        if (view == null) return
        val now = SystemClock.uptimeMillis()
        if (now - lastHeavyAtMs < DEBOUNCE_HEAVY_MS) return
        lastHeavyAtMs = now
        try {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        } catch (_: Throwable) {}
    }

    /**
     * 失败/错误强警示（API 30+ 优先使用 REJECT，低版本回退 LONG_PRESS，共享 heavy 80ms 防抖）
     */
    fun reject(view: View?) {
        if (view == null) return
        val now = SystemClock.uptimeMillis()
        if (now - lastHeavyAtMs < DEBOUNCE_HEAVY_MS) return
        lastHeavyAtMs = now
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val handled = view.performHapticFeedback(HapticFeedbackConstants.REJECT)
                if (!handled) {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
        } catch (_: Throwable) {
            try {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            } catch (_: Throwable) {}
        }
    }

    /**
     * 导航栏与首页「+」胶囊专用轻触反馈（严格受实验室开关控制）
     */
    fun navTap(view: View?, enabled: Boolean) {
        if (!enabled) return
        tap(view)
    }
}
