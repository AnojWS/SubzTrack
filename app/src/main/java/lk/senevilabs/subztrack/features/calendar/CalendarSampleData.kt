package lk.senevilabs.subztrack.features.calendar

import androidx.compose.ui.graphics.Color

data class CalendarDay(
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val hasRenewal: Boolean = false,
    val isSelected: Boolean = false,
)

data class ScheduledSub(
    val name: String,
    val plan: String,
    val price: Double,
    val status: String,
    val color: Color,
)

// Static representation of October 2023 for UI review.
val october2023Days = listOf(
    // Week 1
    CalendarDay(25, false), CalendarDay(26, false), CalendarDay(27, false),
    CalendarDay(28, false), CalendarDay(29, false), CalendarDay(30, false),
    CalendarDay(1, true),
    // Week 2
    CalendarDay(2, true), CalendarDay(3, true), CalendarDay(4, true),
    CalendarDay(5, true, hasRenewal = true), CalendarDay(6, true), CalendarDay(7, true),
    CalendarDay(8, true),
    // Week 3
    CalendarDay(9, true), CalendarDay(10, true), CalendarDay(11, true),
    CalendarDay(12, true, isSelected = true), CalendarDay(13, true), CalendarDay(14, true),
    CalendarDay(15, true),
    // Week 4
    CalendarDay(16, true), CalendarDay(17, true), CalendarDay(18, true),
    CalendarDay(19, true), CalendarDay(20, true), CalendarDay(21, true),
    CalendarDay(22, true),
    // Week 5
    CalendarDay(23, true, hasRenewal = true), CalendarDay(24, true), CalendarDay(25, true),
    CalendarDay(26, true), CalendarDay(27, true), CalendarDay(28, true),
    CalendarDay(29, true),
    // Week 6
    CalendarDay(30, true), CalendarDay(31, true), CalendarDay(1, false),
    CalendarDay(2, false), CalendarDay(3, false), CalendarDay(4, false),
    CalendarDay(5, false),
)

val todaysSchedule = listOf(
    ScheduledSub(
        name = "Netflix",
        plan = "Standard Plan • Monthly",
        price = 19.99,
        status = "DUE TODAY",
        color = Color.Black,
    ),
    ScheduledSub(
        name = "Spotify",
        plan = "Family Account • Monthly",
        price = 14.99,
        status = "CONFIRMED",
        color = Color(0xFF1DB954),
    ),
)
