package com.yakin.app.core.database.converters

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val converterJson = Json { ignoreUnknownKeys = true }

class ListConverters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String? =
        value?.let { converterJson.encodeToString(it) }

    @TypeConverter
    fun toStringList(value: String?): List<String>? =
        value?.let { converterJson.decodeFromString(it) }

    @TypeConverter
    fun fromIntList(value: List<Int>?): String? =
        value?.let { converterJson.encodeToString(it) }

    @TypeConverter
    fun toIntList(value: String?): List<Int>? =
        value?.let { converterJson.decodeFromString(it) }
}
