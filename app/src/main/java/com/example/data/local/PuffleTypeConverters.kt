package com.example.data.local

import androidx.room.TypeConverter
import org.json.JSONArray

class PuffleTypeConverters {
    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        val arr = JSONArray()
        list.orEmpty().forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { index -> arr.optString(index, "") }.filter { it.isNotEmpty() }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
