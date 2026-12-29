package lk.senevilabs.subztrack.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/** Room already stores enums by name; only dates need converting. */
class Converters {
    @TypeConverter
    fun toEpochDay(date: LocalDate): Long = date.toEpochDay()

    @TypeConverter
    fun toLocalDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)
}
