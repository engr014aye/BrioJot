package com.usmanini.briojot.data.local

import com.usmanini.briojot.domain.model.ChecklistItem
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Serializes and deserializes checklist items using Android's built-in org.json
 * to avoid reflection-based serializer issues under R8 minification.
 */
object ChecklistCodec {

    fun encode(items: List<ChecklistItem>): String {
        if (items.isEmpty()) return "[]"
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("isChecked", item.isChecked)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(raw: String?): List<ChecklistItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
                    val text = obj.optString("text", "")
                    val isChecked = obj.optBoolean("isChecked", false)
                    add(ChecklistItem(id = id, text = text, isChecked = isChecked))
                }
            }
        }.getOrDefault(emptyList())
    }
}
