package com.mrsanglier.tsumegohero.localdatasources.room.converters

import androidx.room.TypeConverter
import kotlinx.datetime.LocalDate

/** Days are stored as epoch days: comparable and sortable in SQL. */
internal class EpochDayConverter {
    @TypeConverter
    fun fromLocalDate(date: LocalDate): Long = date.toEpochDays()

    @TypeConverter
    fun toLocalDate(epochDays: Long): LocalDate = LocalDate.fromEpochDays(epochDays)
}
