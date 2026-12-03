package com.example.wxxx.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import androidx.core.content.FileProvider
import com.example.wxxx.CountdownMode
import com.example.wxxx.ImageCropSpec
import com.example.wxxx.MainActivity
import com.example.wxxx.MemorialCard
import com.example.wxxx.MemorialCardSize
import com.example.wxxx.MemorialCardType
import com.example.wxxx.MemorialRepository
import com.example.wxxx.R
import com.example.wxxx.StickerFrameStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * 🌿 [Aura 桌面小组件主广播接收器 / 控制器]
 * 负责桌面小组件生命周期管理、尺寸变更监听、系统时间与日期变更监听以及全局刷新。
 */
open class AuraWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        widgetScope.launch {
            try {
                for (appWidgetId in appWidgetIds) {
                    updateAppWidgetInternal(appContext, appWidgetManager, appWidgetId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        // 桌面拖拽缩放 2×2 ↔ 4×2 时立即异步触发重绘
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        widgetScope.launch {
            try {
                updateAppWidgetInternal(appContext, appWidgetManager, appWidgetId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            WidgetBindingStore.unbindWidget(context, appWidgetId)
            widgetLocks.remove(appWidgetId)
        }
        cleanWidgetCacheForIds(context, appWidgetIds.toList())
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            "android.intent.action.TIME_SET",
            Intent.ACTION_TIMEZONE_CHANGED,
            ACTION_REFRESH_AURA_WIDGETS -> {
                val pendingResult = goAsync()
                val appContext = context.applicationContext
                widgetScope.launch {
                    try {
                        refreshAllWidgetsInternal(appContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_AURA_WIDGETS = "com.example.wxxx.action.REFRESH_AURA_WIDGETS"
        private const val MIDNIGHT_ALARM_REQUEST_CODE = 1001

        val widgetScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        private val widgetLocks = ConcurrentHashMap<Int, Mutex>()
        private fun getMutexForWidget(appWidgetId: Int): Mutex = widgetLocks.computeIfAbsent(appWidgetId) { Mutex() }

        /**
         * 刷新指定桌面小组件实例 (后台协程异步调度，杜绝阻塞主线程)
         */
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val appContext = context.applicationContext
            widgetScope.launch {
                updateAppWidgetInternal(appContext, appWidgetManager, appWidgetId)
            }
        }

        /**
         * 内部实现：带轻量互斥与原子写盘的组件位图渲染及 RemoteViews 发送
         */
        suspend fun updateAppWidgetInternal(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) = withContext(Dispatchers.IO) {
            val mutex = getMutexForWidget(appWidgetId)
            mutex.withLock {
                try {
                    val views = RemoteViews(context.packageName, R.layout.widget_aura_layout)

                    // 1. 读取该组件绑定的卡片 ID 及对应实体
                    val boundCardId = WidgetBindingStore.getBoundCardId(context, appWidgetId)
                    val card = getCardById(context, boundCardId)

                    // 2. 调用 1:1 离屏高精画布渲染引擎渲染位图
                    val widgetBitmap = AuraWidgetRenderer.renderWidgetBitmap(
                        context = context,
                        appWidgetManager = appWidgetManager,
                        appWidgetId = appWidgetId,
                        card = card
                    )

                    // 🌟 通过 FileProvider 无损传输高分位图至系统桌面进程 (突破 1MB Binder 限制)
                    var fileProviderSuccess = false
                    try {
                        val widgetDir = File(context.cacheDir, "widgets").apply { if (!exists()) mkdirs() }
                        val tempFile = File(widgetDir, "aura_w_${appWidgetId}_${System.currentTimeMillis()}.tmp")
                        val finalFile = File(widgetDir, "aura_w_${appWidgetId}_${System.currentTimeMillis()}.png")

                        // 🛡️ 原子写入：先写入临时文件，再原子重命名为最终文件，防止并发写坏或桌面闪白
                        tempFile.outputStream().use { out ->
                            widgetBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                        tempFile.renameTo(finalFile)

                        // 🛡️ 防 IPC 读图竞态：按最后修改时间倒序排列，保留最新 2 份文件 (含刚生成的 finalFile)，清理更早的历史文件
                        val existingFiles = widgetDir.listFiles { file ->
                            file.name.startsWith("aura_w_${appWidgetId}_") && file.name.endsWith(".png")
                        }?.sortedByDescending { it.lastModified() }
                        if (existingFiles != null && existingFiles.size > 2) {
                            for (i in 2 until existingFiles.size) {
                                try { existingFiles[i].delete() } catch (_: Exception) {}
                            }
                        }
                        // 清理同一 appWidgetId 遗留的临时 .tmp 文件
                        widgetDir.listFiles { file ->
                            file.name.startsWith("aura_w_${appWidgetId}_") && file.name.endsWith(".tmp")
                        }?.forEach { try { it.delete() } catch (_: Exception) {} }

                        val contentUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            finalFile
                        )

                        // 查询系统桌面 Launcher 包名并授予读取权限
                        val launcherPackages = mutableSetOf<String>()
                        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            context.packageManager.queryIntentActivities(
                                homeIntent,
                                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            context.packageManager.queryIntentActivities(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
                        }
                        for (info in resolveInfos) {
                            info.activityInfo?.packageName?.let { launcherPackages.add(it) }
                        }
                        // 补充信任的国内主流与原生 OEM Launcher 包名集合 (防部分机型 queryIntentActivities 过滤或双开分身)
                        val trustedLaunchers = setOf(
                            "com.miui.home",
                            "com.huawei.android.launcher",
                            "com.hihonor.android.launcher",
                            "com.oppo.launcher",
                            "com.oneplus.launcher",
                            "com.google.android.apps.nexuslauncher",
                            "com.sec.android.app.launcher",
                            "com.bbk.launcher2",
                            "com.vivo.upslide",
                            "com.android.launcher3"
                        )
                        launcherPackages.addAll(trustedLaunchers)

                        for (pkg in launcherPackages) {
                            try {
                                context.grantUriPermission(pkg, contentUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            } catch (_: Exception) {}
                        }

                        // 🛡️ 严格捕获权限异常：若系统桌面进程拒绝该 URI 权限，自动降级至 setImageViewBitmap
                        try {
                            views.setImageViewUri(R.id.iv_widget_canvas, contentUri)
                            fileProviderSuccess = true
                        } catch (e: SecurityException) {
                            fileProviderSuccess = false
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    // 🛡️ 异常捕获安全兜底：若 FileProvider 传输失败，回退至 setImageViewBitmap
                    if (!fileProviderSuccess) {
                        views.setImageViewBitmap(R.id.iv_widget_canvas, widgetBitmap)
                    } else {
                        try {
                            widgetBitmap.recycle()
                        } catch (_: Exception) {}
                    }

                    // 3. 绑定点击事件：有效卡片点击跳转直达二级编辑页，未绑定/兜底卡片点击跳转组件中心重新配置
                    if (card != null) {
                        val launchIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            data = Uri.parse("aura://widget/edit/${card.id}?widgetId=$appWidgetId")
                            putExtra("EXTRA_OPEN_MEMORIAL_TAB", true)
                            putExtra("EXTRA_CARD_ID", card.id)
                            putExtra("EXTRA_DIRECT_EDIT_CARD_ID", card.id)
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        }
                        val pendingIntent = PendingIntent.getActivity(
                            context,
                            appWidgetId,
                            launchIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(R.id.iv_widget_canvas, pendingIntent)
                    } else {
                        val configIntent = Intent(context, WidgetCenterActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            data = Uri.parse("aura://widget/configure/$appWidgetId")
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        }
                        val pendingIntent = PendingIntent.getActivity(
                            context,
                            appWidgetId,
                            configIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(R.id.iv_widget_canvas, pendingIntent)
                    }

                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        /**
         * 刷新 Aura 桌面小组件实例：支持特定卡片增量刷新或全量刷新 (同时覆盖 2×2 与 4×2 两个 Provider)
         */
        fun refreshAllWidgets(context: Context, targetCardId: String? = null) {
            val appContext = context.applicationContext
            widgetScope.launch {
                refreshAllWidgetsInternal(appContext, targetCardId)
            }
        }

        /**
         * 内部异步实现：增量/全量刷新桌面组件，并由 appWidgetManager 直接通知桌面，绝不向自身发送广播
         */
        suspend fun refreshAllWidgetsInternal(context: Context, targetCardId: String? = null) = withContext(Dispatchers.IO) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)

                if (!targetCardId.isNullOrBlank()) {
                    // 🎯 增量精准刷新：仅刷新绑定了该 cardId 的小组件实例，零冗余重绘
                    val boundIds = WidgetBindingStore.getWidgetsBoundToCard(context, targetCardId)
                    if (boundIds.isNotEmpty()) {
                        for (appWidgetId in boundIds) {
                            val info = try { appWidgetManager.getAppWidgetInfo(appWidgetId) } catch (_: Exception) { null }
                            if (info == null) {
                                WidgetBindingStore.unbindWidget(context, appWidgetId)
                                cleanWidgetCacheForIds(context, listOf(appWidgetId))
                                continue
                            }
                            updateAppWidgetInternal(context, appWidgetManager, appWidgetId)
                        }
                    }
                } else {
                    // 1. 刷新标准 2×2 小组件 (校验有效性，及时剔除脏 ID)
                    val component2x2 = ComponentName(context, AuraWidgetProvider::class.java)
                    val appWidgetIds2x2 = appWidgetManager.getAppWidgetIds(component2x2)
                    if (appWidgetIds2x2 != null && appWidgetIds2x2.isNotEmpty()) {
                        for (appWidgetId in appWidgetIds2x2) {
                            val info = try { appWidgetManager.getAppWidgetInfo(appWidgetId) } catch (_: Exception) { null }
                            if (info == null) {
                                WidgetBindingStore.unbindWidget(context, appWidgetId)
                                cleanWidgetCacheForIds(context, listOf(appWidgetId))
                                continue
                            }
                            updateAppWidgetInternal(context, appWidgetManager, appWidgetId)
                        }
                    }

                    // 2. 刷新宽幅 4×2 小组件 (校验有效性，及时剔除脏 ID)
                    val component4x2 = ComponentName(context, AuraWideWidgetProvider::class.java)
                    val appWidgetIds4x2 = appWidgetManager.getAppWidgetIds(component4x2)
                    if (appWidgetIds4x2 != null && appWidgetIds4x2.isNotEmpty()) {
                        for (appWidgetId in appWidgetIds4x2) {
                            val info = try { appWidgetManager.getAppWidgetInfo(appWidgetId) } catch (_: Exception) { null }
                            if (info == null) {
                                WidgetBindingStore.unbindWidget(context, appWidgetId)
                                cleanWidgetCacheForIds(context, listOf(appWidgetId))
                                continue
                            }
                            updateAppWidgetInternal(context, appWidgetManager, appWidgetId)
                        }
                    }
                }

                // 3. 预约下一次自动刷新 (支持多图贴纸按时切图与倒数日零点跨日)
                scheduleNextWidgetUpdate(context)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        /**
         * 🔄 返回桌面即时对表：仅异步刷新当前已绑定「开启多图轮换且有效图片 >= 2」的贴纸微件实例
         * 全程在 Dispatchers.IO 执行，不阻塞主线程与退出动画，并顺带校准下一次闹钟时刻。
         */
        fun refreshRotatingWidgets(context: Context) {
            val appContext = context.applicationContext
            widgetScope.launch {
                try {
                    val appWidgetManager = AppWidgetManager.getInstance(appContext)
                    val boundIds = WidgetBindingStore.getAllBoundWidgetIds(appContext)
                    var hasRotatingStickers = false

                    for (appWidgetId in boundIds) {
                        val card = getCardById(appContext, WidgetBindingStore.getBoundCardId(appContext, appWidgetId)) ?: continue
                        if (card.type == MemorialCardType.STICKER && card.isRotationEnabled) {
                            val validPaths = card.stickerImagePaths.filter { File(it).exists() }
                            if (validPaths.size >= 2) {
                                hasRotatingStickers = true
                                val info = try { appWidgetManager.getAppWidgetInfo(appWidgetId) } catch (_: Exception) { null }
                                if (info != null) {
                                    updateAppWidgetInternal(appContext, appWidgetManager, appWidgetId)
                                }
                            }
                        }
                    }

                    if (hasRotatingStickers) {
                        scheduleNextWidgetUpdate(appContext)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        /**
         * ⏰ 预约下一次小组件自动刷新定时任务：
         * 统一调度「倒数日次日零点自动跨日 (+1/-1 天)」与「多图贴纸按设定间隔自动切图」。
         * 若两者皆无，自动注销 Alarm 节省系统待机电量。
         */
        fun scheduleNextWidgetUpdate(context: Context) {
            runCatching {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return@runCatching
                // 🎯 单播精准唤醒：显式指定 AuraWidgetProvider，杜绝 AuraWideWidgetProvider 冗余双发
                val refreshIntent = Intent(context, AuraWidgetProvider::class.java).apply {
                    action = ACTION_REFRESH_AURA_WIDGETS
                    `package` = context.packageName
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    MIDNIGHT_ALARM_REQUEST_CODE,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val boundIds = WidgetBindingStore.getAllBoundWidgetIds(context)
                if (boundIds.isEmpty()) {
                    alarmManager.cancel(pendingIntent)
                    return@runCatching
                }

                val now = System.currentTimeMillis()
                var hasCountdown = false
                var minNextRotationMillis: Long? = null

                for (id in boundIds) {
                    val card = getCardById(context, WidgetBindingStore.getBoundCardId(context, id)) ?: continue
                    if (card.type == MemorialCardType.COUNTDOWN) {
                        hasCountdown = true
                    } else if (card.type == MemorialCardType.STICKER && card.isRotationEnabled) {
                        val validPaths = card.stickerImagePaths.filter { File(it).exists() }
                        if (validPaths.size >= 2) {
                            val intervalMillis = card.rotationIntervalMinutes.coerceAtLeast(1) * 60_000L
                            val elapsed = (now - card.rotationAnchorMillis).coerceAtLeast(0L)
                            // 🌟 +1_000L 跨界缓冲：防时钟抖动提前几毫秒唤醒导致仍然命中旧索引
                            val nextTick = card.rotationAnchorMillis + ((elapsed / intervalMillis) + 1L) * intervalMillis + 1_000L
                            minNextRotationMillis = minOf(minNextRotationMillis ?: Long.MAX_VALUE, nextTick)
                        }
                    }
                }

                val nextMidnightMillis = if (hasCountdown) {
                    Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, 1)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 5)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                } else null

                val candidateTimes = listOfNotNull(nextMidnightMillis, minNextRotationMillis)
                if (candidateTimes.isEmpty()) {
                    alarmManager.cancel(pendingIntent)
                    return@runCatching
                }

                val targetTriggerMillis = candidateTimes.minOrNull() ?: return@runCatching
                val safeTriggerMillis = targetTriggerMillis.coerceAtLeast(now + 5_000L)

                // 🛡️ API 31+ 精确闹钟权限协商与平滑降级
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                safeTriggerMillis,
                                pendingIntent
                            )
                        } else {
                            alarmManager.setAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                safeTriggerMillis,
                                pendingIntent
                            )
                        }
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            safeTriggerMillis,
                            pendingIntent
                        )
                    } else {
                        alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            safeTriggerMillis,
                            pendingIntent
                        )
                    }
                } catch (_: SecurityException) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            safeTriggerMillis,
                            pendingIntent
                        )
                    } else {
                        alarmManager.set(
                            AlarmManager.RTC_WAKEUP,
                            safeTriggerMillis,
                            pendingIntent
                        )
                    }
                }
            }
        }

        /**
         * 清理指定 appWidgetId 集合对应的离屏位图缓存文件
         */
        fun cleanWidgetCacheForIds(context: Context, appWidgetIds: Collection<Int>) {
            if (appWidgetIds.isEmpty()) return
            try {
                val widgetDir = File(context.cacheDir, "widgets")
                if (!widgetDir.exists() || !widgetDir.isDirectory) return
                for (id in appWidgetIds) {
                    widgetDir.listFiles { file -> file.name.startsWith("aura_w_${id}_") }?.forEach {
                        try { it.delete() } catch (_: Exception) {}
                    }
                }
            } catch (_: Exception) {}
        }

        /**
         * 静默清理桌面小组件缓存目录中孤立或过期的渲染文件
         */
        fun sweepOrphanedWidgetCache(context: Context) {
            try {
                val widgetDir = File(context.cacheDir, "widgets")
                if (!widgetDir.exists() || !widgetDir.isDirectory) return
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val valid2x2 = appWidgetManager.getAppWidgetIds(ComponentName(context, AuraWidgetProvider::class.java)) ?: IntArray(0)
                val valid4x2 = appWidgetManager.getAppWidgetIds(ComponentName(context, AuraWideWidgetProvider::class.java)) ?: IntArray(0)
                val activeLauncherWidgetIds = (valid2x2 + valid4x2).toSet()

                val allFiles = widgetDir.listFiles() ?: return
                val filesByWidgetId = mutableMapOf<Int, MutableList<File>>()
                val regex = Regex("""^aura_w_(\d+)_\d+\.png$""")

                for (file in allFiles) {
                    val match = regex.matchEntire(file.name)
                    if (match != null) {
                        val widgetId = match.groupValues[1].toIntOrNull()
                        if (widgetId == null || widgetId !in activeLauncherWidgetIds) {
                            try { file.delete() } catch (_: Exception) {}
                        } else {
                            filesByWidgetId.getOrPut(widgetId) { mutableListOf() }.add(file)
                        }
                    } else if (file.name.startsWith("aura_w_") || file.name.endsWith(".tmp")) {
                        try { file.delete() } catch (_: Exception) {}
                    }
                }

                // 对活跃的组件实例，若存在多次更新留存的历史位图文件，仅保留最新一份，删除过往文件
                for ((_, fileList) in filesByWidgetId) {
                    if (fileList.size > 1) {
                        fileList.sortByDescending { it.lastModified() }
                        for (i in 1 until fileList.size) {
                            try { fileList[i].delete() } catch (_: Exception) {}
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        /**
         * 根据 ID 检索卡片：内存优先，冷启动回退同步读取持久化 JSON
         */
        fun getCardById(context: Context, cardId: String?): MemorialCard? {
            if (cardId.isNullOrBlank()) return null
            val repository = MemorialRepository.getInstance(context)
            val cached = repository.cards.value.find { it.id == cardId }
            if (cached != null) return cached

            // 冷启动或进程拉起时若 StateFlow 尚未加载完成，直接同步解析本地 JSON
            return try {
                val file = File(context.filesDir, "aura_memorial_cards.json")
                if (!file.exists()) return null
                val jsonArray = JSONArray(file.readText(Charsets.UTF_8))
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    if (obj.optString("id") == cardId) {
                        return parseCardFromJsonObject(obj)
                    }
                }
                null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        /**
         * 从 JSONObject 解析单张 MemorialCard (与 MemorialRepository.kt 解析规则 100% 对齐)
         */
        private fun parseCardFromJsonObject(obj: JSONObject): MemorialCard {
            val stickerPathsArray = obj.optJSONArray("stickerImagePaths")
            val stickerPaths = if (stickerPathsArray != null) {
                List(stickerPathsArray.length()) { stickerPathsArray.getString(it) }
            } else emptyList()

            val stickerCropMapObj = obj.optJSONObject("stickerCropMap")
            val stickerCropMap = mutableMapOf<String, ImageCropSpec>()
            if (stickerCropMapObj != null) {
                val keys = stickerCropMapObj.keys()
                while (keys.hasNext()) {
                    val pathKey = keys.next()
                    val cropObj = stickerCropMapObj.optJSONObject(pathKey)
                    if (cropObj != null) {
                        stickerCropMap[pathKey] = ImageCropSpec(
                            scale = cropObj.optDouble("scale", 1.0).toFloat().coerceIn(1.0f, 3.0f),
                            offsetX = cropObj.optDouble("offsetX", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                            offsetY = cropObj.optDouble("offsetY", 0.0).toFloat().coerceIn(-1.0f, 1.0f)
                        )
                    }
                }
            }

            val sizeStr = obj.optString("size", MemorialCardSize.SIZE_2X2.name)
            val cardSize = when (sizeStr.trim().uppercase()) {
                "SIZE_4X2", "4X2", "4×2", "SIZE_4X4", "4X4", "4×4" -> MemorialCardSize.SIZE_4X2
                else -> MemorialCardSize.SIZE_2X2
            }

            return MemorialCard(
                id = obj.optString("id", UUID.randomUUID().toString()),
                type = MemorialCardType.valueOf(obj.optString("type", MemorialCardType.STICKER.name)),
                size = cardSize,
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                imagePath = obj.optString("imagePath").takeIf { it.isNotBlank() },
                frameStyle = runCatching {
                    StickerFrameStyle.valueOf(obj.optString("frameStyle", StickerFrameStyle.BORDERLESS.name))
                }.getOrDefault(StickerFrameStyle.BORDERLESS),
                polaroidCaption = obj.optString("polaroidCaption", ""),
                stickerImagePaths = stickerPaths,
                isRotationEnabled = obj.optBoolean("isRotationEnabled", false),
                rotationIntervalMinutes = obj.optInt("rotationIntervalMinutes", 5),
                rotationAnchorMillis = obj.optLong("rotationAnchorMillis", 0L),
                stickerCropMap = stickerCropMap,
                eventName = obj.optString("eventName", ""),
                targetDateMillis = obj.optLong("targetDateMillis", System.currentTimeMillis()),
                autoMode = obj.optBoolean("autoMode", true),
                manualMode = runCatching {
                    CountdownMode.valueOf(obj.optString("manualMode", CountdownMode.DAYS_REMAINING.name))
                }.getOrDefault(CountdownMode.DAYS_REMAINING),
                repeatWeekly = obj.optBoolean("repeatWeekly", false),
                repeatMonthly = obj.optBoolean("repeatMonthly", false),
                repeatAnnually = obj.optBoolean("repeatAnnually", false),
                gradientIndex = obj.optInt("gradientIndex", 1),
                bgImagePath = obj.optString("bgImagePath").takeIf { it.isNotBlank() },
                imageCropScale = obj.optDouble("imageCropScale", 1.0).toFloat().coerceIn(1.0f, 3.0f),
                imageCropOffsetX = obj.optDouble("imageCropOffsetX", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                imageCropOffsetY = obj.optDouble("imageCropOffsetY", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                textColorHex = obj.optString("textColorHex", "#FFFFFF").ifBlank { "#FFFFFF" }
            )
        }
    }
}
