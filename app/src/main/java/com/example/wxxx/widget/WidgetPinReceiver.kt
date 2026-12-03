package com.example.wxxx.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.launch

/**
 * 📌 [Aura 桌面小组件多选顺序钉选回调接收器]
 * 继承 BroadcastReceiver，当用户通过 requestPinAppWidget 确认安放卡片时，
 * 读取系统回传的 AppWidgetManager.EXTRA_APPWIDGET_ID，
 * 从 WidgetBindingStore.dequeueNextPinCardId 取出队首 cardId 完成绑定，
 * 并通过 goAsync() 调度后台协程异步渲染组件，杜绝主线程阻塞与 ANR。
 * 若队列仍有待安放卡片（isPinQueueNotEmpty），继续触发下一个 requestPinAppWidget，实现系统钉选弹窗的无缝接力链式安放。
 */
class WidgetPinReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        AuraWidgetProvider.widgetScope.launch {
            try {
                val nextCardId = WidgetBindingStore.dequeueNextPinCardId(appContext)
                if (!nextCardId.isNullOrBlank()) {
                    WidgetBindingStore.bindWidget(appContext, appWidgetId, nextCardId)
                    val appWidgetManager = AppWidgetManager.getInstance(appContext)
                    AuraWidgetProvider.updateAppWidgetInternal(appContext, appWidgetManager, appWidgetId)

                    // 若队列仍有待安放卡片，继续触发下一个 requestPinAppWidget，实现系统钉选弹窗的无缝接力链式安放！
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                        WidgetBindingStore.hasPendingPinCards(appContext) &&
                        appWidgetManager.isRequestPinAppWidgetSupported
                    ) {
                        val provider = ComponentName(appContext, AuraWidgetProvider::class.java)
                        val callbackIntent = Intent(appContext, WidgetPinReceiver::class.java).apply {
                            `package` = appContext.packageName
                        }
                        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                        } else {
                            PendingIntent.FLAG_UPDATE_CURRENT
                        }
                        val successCallback = PendingIntent.getBroadcast(
                            appContext,
                            System.currentTimeMillis().toInt(),
                            callbackIntent,
                            flags
                        )
                        appWidgetManager.requestPinAppWidget(provider, null, successCallback)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
