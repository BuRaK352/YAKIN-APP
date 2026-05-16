package com.yakin.app.core.database.converters

import androidx.room.TypeConverter
import java.util.Date

class TimestampConverters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time
}
