package com.example.wxxx.widget

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * 🗃️ [Aura 桌面小组件实例与卡片绑定关系仓库]
 * 使用独立 SharedPreferences ("aura_widget_bindings") 维护：
 * 1. 桌面组件实例 appWidgetId 与 MemorialCard.id 的双向映射；
 * 2. 多选顺序钉选时的待安放卡片 ID 队列。
 */
object WidgetBindingStore {

    private const val PREFS_NAME = "aura_widget_bindings"
    private const val KEY_WIDGET_PREFIX = "widget_bound_card_"
    private const val KEY_PIN_QUEUE = "pin_queue_card_ids"
    private const val KEY_KEEP_ALIVE_GUIDE_DISMISSED = "widget_keep_alive_guide_dismissed"
    private const val KEY_PENDING_KEEP_ALIVE_GUIDE = "widget_pending_keep_alive_guide"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 判断是否已标记「不再提示」小组件后台保活自检弹窗
     */
    fun isWidgetKeepAliveGuideDismissed(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_KEEP_ALIVE_GUIDE_DISMISSED, false)
    }

    /**
     * 设置是否标记「不再提示」小组件后台保活自检弹窗
     */
    fun setWidgetKeepAliveGuideDismissed(context: Context, dismissed: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_KEEP_ALIVE_GUIDE_DISMISSED, dismissed).apply()
    }

    /**
     * 判断是否有待展示的保活引导弹窗请求
     */
    fun hasPendingKeepAliveGuide(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_PENDING_KEEP_ALIVE_GUIDE, false)
    }

    /**
     * 设置是否有待展示的保活引导弹窗请求
     */
    fun setPendingKeepAliveGuide(context: Context, pending: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_PENDING_KEEP_ALIVE_GUIDE, pending).apply()
    }

    /**
     * 绑定桌面实例 ID 与 MemorialCard.id
     */
    fun bindWidget(context: Context, appWidgetId: Int, cardId: String) {
        getPrefs(context).edit()
            .putString(KEY_WIDGET_PREFIX + appWidgetId, cardId)
            .apply()
    }

    /**
     * 查询指定桌面组件绑定的卡片 ID
     */
    fun getBoundCardId(context: Context, appWidgetId: Int): String? {
        return getPrefs(context).getString(KEY_WIDGET_PREFIX + appWidgetId, null)
    }

    /**
     * 桌面组件被移除时清理映射
     */
    fun unbindWidget(context: Context, appWidgetId: Int) {
        getPrefs(context).edit()
            .remove(KEY_WIDGET_PREFIX + appWidgetId)
            .apply()
    }

    /**
     * 获取所有当前已绑定的桌面组件 ID 列表
     */
    fun getAllBoundWidgetIds(context: Context): List<Int> {
        val prefs = getPrefs(context)
        return prefs.all.keys
            .filter { it.startsWith(KEY_WIDGET_PREFIX) }
            .mapNotNull { it.removePrefix(KEY_WIDGET_PREFIX).toIntOrNull() }
    }

    /**
     * 查询所有绑定了指定卡片 ID 的桌面组件 ID 列表
     */
    fun getWidgetsBoundToCard(context: Context, cardId: String): List<Int> {
        val prefs = getPrefs(context)
        val result = mutableListOf<Int>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith(KEY_WIDGET_PREFIX) && value == cardId) {
                key.removePrefix(KEY_WIDGET_PREFIX).toIntOrNull()?.let { result.add(it) }
            }
        }
        return result
    }

    /**
     * 从队列队首取出一个待安放的卡片 ID (并移出队列)，供系统回调逐个认领绑定
     */
    fun dequeueNextPinCardId(context: Context): String? {
        val prefs = getPrefs(context)
        val existingJson = prefs.getString(KEY_PIN_QUEUE, null) ?: return null
        return try {
            val jsonArray = JSONArray(existingJson)
            if (jsonArray.length() == 0) return null
            val nextId = jsonArray.getString(0)
            val remaining = mutableListOf<String>()
            for (i in 1 until jsonArray.length()) {
                remaining.add(jsonArray.getString(i))
            }
            prefs.edit().putString(KEY_PIN_QUEUE, JSONArray(remaining).toString()).apply()
            nextId
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 判断排队安放队列是否仍有待安放卡片
     */
    fun hasPendingPinCards(context: Context): Boolean {
        val prefs = getPrefs(context)
        val existingJson = prefs.getString(KEY_PIN_QUEUE, null) ?: return false
        return try {
            val jsonArray = JSONArray(existingJson)
            jsonArray.length() > 0
        } catch (_: Exception) {
            false
        }
    }

    /**
     * 当某张卡片被删除时，原子批量移除所有指向该 cardId 的桌面组件绑定映射，并返回被解绑的 appWidgetId 列表
     */
    fun unbindCard(context: Context, cardId: String): List<Int> {
        val prefs = getPrefs(context)
        val boundWidgetIds = mutableListOf<Int>()
        val editor = prefs.edit()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith(KEY_WIDGET_PREFIX) && value == cardId) {
                key.removePrefix(KEY_WIDGET_PREFIX).toIntOrNull()?.let { boundWidgetIds.add(it) }
                editor.remove(key)
            }
        }
        editor.apply()
        return boundWidgetIds
    }

    /**
     * 当某张卡片被删除时，从待安放排队队列中移除该 cardId（若存在）
     */
    fun removeCardFromPinQueue(context: Context, cardId: String) {
        val prefs = getPrefs(context)
        val existingJson = prefs.getString(KEY_PIN_QUEUE, null) ?: return
        try {
            val jsonArray = JSONArray(existingJson)
            val updated = mutableListOf<String>()
            var changed = false
            for (i in 0 until jsonArray.length()) {
                val id = jsonArray.getString(i)
                if (id != cardId) {
                    updated.add(id)
                } else {
                    changed = true
                }
            }
            if (changed) {
                if (updated.isEmpty()) {
                    prefs.edit().remove(KEY_PIN_QUEUE).apply()
                } else {
                    prefs.edit().putString(KEY_PIN_QUEUE, JSONArray(updated).toString()).apply()
                }
            }
        } catch (_: Exception) {}
    }
}
