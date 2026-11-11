package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class MonthlyAttendanceResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String?,

    @SerializedName("data")
    val data: MonthlyAttendanceData?
)

data class MonthlyAttendanceData(
    @SerializedName("month")
    val month: String?,

    @SerializedName("month_label")
    val monthLabel: String?,

    @SerializedName("days_in_month")
    val daysInMonth: Int,

    @SerializedName("present")
    val present: Int,

    @SerializedName("absent")
    val absent: Int,

    @SerializedName("leave")
    val leave: Int,

    @SerializedName("total_hours")
    val totalHours: Double,

    @SerializedName("logged_days")
    val loggedDays: Int,

    @SerializedName("days")
    val days: List<MonthlyAttendanceDay>?,

    @SerializedName("download_path")
    val downloadPath: String?,

    @SerializedName("download_url")
    val downloadUrl: String?

)

data class MonthlyAttendanceDay(
    @SerializedName("date")
    val date: String?,

    @SerializedName("day")
    val day: Int,

    @SerializedName("status")
    val status: String?
)
