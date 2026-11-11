package com.arrv.arrvtracker.Models

data class AttendanceItem(
    val day: String,
    val date: String,
    val location: String,
    val status: String,
    val inTime: String,
    val outTime: String,
    val hours: String,
    val startTime: String,
    val note: String,
    val color: String,
    val progress: Int = 100,
    val isLeave: Boolean = false,
    val leaveReference: String = ""
)