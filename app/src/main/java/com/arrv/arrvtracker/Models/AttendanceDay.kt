package com.arrv.arrvtracker.Models


enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LEAVE,
    OFF
}

data class AttendanceDay(
    val day: Int,
    val status: AttendanceStatus,
    val hours: Double = 0.0,
    val isCurrentMonth: Boolean = true
)
