package com.cl0udly.clipflutuante

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ClipItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val pinned: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class WindowPrefs(
    val widthPx: Int,
    val heightPx: Int,
    val opacity: Float,
    val themeId: Int
)

class ClipboardRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _items = MutableStateFlow(loadItems())
    val items: StateFlow<List<ClipItem>> = _items.asStateFlow()

    fun addItem(rawText: String, pinned: Boolean = false) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val current = _items.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.text == text }
        if (existingIndex >= 0) {
            val existing = current.removeAt(existingIndex)
            current.add(
                existing.copy(
                    pinned = existing.pinned || pinned,
                    timestamp = System.currentTimeMillis()
                )
            )
        } else {
            current.add(ClipItem(text = text, pinned = pinned))
        }
        persist(sortItems(current))
    }

    fun updateItem(id: String, newRawText: String) {
        val newText = newRawText.trim()
        if (newText.isEmpty()) return
        val updated = _items.value.map { item ->
            if (item.id == id) {
                item.copy(text = newText, timestamp = System.currentTimeMillis())
            } else {
                item
            }
        }
        persist(sortItems(updated))
    }

    fun togglePin(id: String) {
        val updated = _items.value.map { item ->
            if (item.id == id) item.copy(pinned = !item.pinned) else item
        }
        persist(sortItems(updated))
    }

    fun deleteItem(id: String) {
        val updated = _items.value.filterNot { it.id == id }
        persist(sortItems(updated))
    }

    fun clearUnpinned() {
        val updated = _items.value.filter { it.pinned }
        persist(sortItems(updated))
    }

    fun loadWindowPrefs(defaultWidthPx: Int, defaultHeightPx: Int): WindowPrefs {
        return WindowPrefs(
            widthPx = prefs.getInt(KEY_WIDTH, defaultWidthPx),
            heightPx = prefs.getInt(KEY_HEIGHT, defaultHeightPx),
            opacity = prefs.getFloat(KEY_OPACITY, 0.94f).coerceIn(0.35f, 1.0f),
            themeId = prefs.getInt(KEY_THEME, 0)
        )
    }

    fun saveWindowSize(widthPx: Int, heightPx: Int) {
        prefs.edit()
            .putInt(KEY_WIDTH, widthPx)
            .putInt(KEY_HEIGHT, heightPx)
            .apply()
    }

    fun saveOpacity(opacity: Float) {
        prefs.edit().putFloat(KEY_OPACITY, opacity.coerceIn(0.35f, 1.0f)).apply()
    }

    fun saveTheme(themeId: Int) {
        prefs.edit().putInt(KEY_THEME, themeId).apply()
    }

    private fun sortItems(list: List<ClipItem>): List<ClipItem> {
        return list
            .sortedWith(
                compareByDescending<ClipItem> { it.pinned }
                    .thenByDescending { it.timestamp }
            )
            .take(MAX_ITEMS)
    }

    private fun persist(list: List<ClipItem>) {
        _items.value = list
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("text", item.text)
            obj.put("pinned", item.pinned)
            obj.put("timestamp", item.timestamp)
            array.put(obj)
        }
        prefs.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    private fun loadItems(): List<ClipItem> {
        val raw = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<ClipItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    ClipItem(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        text = obj.optString("text", ""),
                        pinned = obj.optBoolean("pinned", false),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
            sortItems(result.filter { it.text.isNotBlank() })
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val PREFS_NAME = "clip_flutuante_prefs"
        private const val KEY_ITEMS = "clip_items_json"
        private const val KEY_WIDTH = "window_width_px"
        private const val KEY_HEIGHT = "window_height_px"
        private const val KEY_OPACITY = "window_opacity"
        private const val KEY_THEME = "window_theme"
        private const val MAX_ITEMS = 100
    }
}
