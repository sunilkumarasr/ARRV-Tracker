package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class AttendanceResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: AttendanceData? = null
)

data class AttendanceData(
    @SerializedName("month")
    val month: String? = null,

    @SerializedName("month_label")
    val monthLabel: String? = null,

    @SerializedName("summary")
    val summary: AttendanceSummary? = null,

    @SerializedName("current_week")
    val currentWeek: AttendanceWeek? = null,

    @SerializedName("records")
    val records: List<AttendanceRecord> = emptyList()
)

data class AttendanceSummary(
    @SerializedName("working_days")
    val workingDays: Int = 0,

    @SerializedName("present")
    val present: Int = 0,

    @SerializedName("absent")
    val absent: Int = 0,

    @SerializedName("leave")
    val leave: Int = 0,

    @SerializedName("total_hours")
    val totalHours: Double = 0.0,

    @SerializedName("avg_hours_per_day")
    val avgHoursPerDay: Double = 0.0
)

data class AttendanceWeek(
    @SerializedName("label")
    val label: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("records")
    val records: List<AttendanceRecord> = emptyList()
)

data class AttendanceRecord(
    @SerializedName("date")
    val date: String? = null,

    @SerializedName("day_name")
    val dayName: String? = null,

    @SerializedName("day")
    val day: Int = 0,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("tag")
    val tag: String? = null,

    @SerializedName("site")
    val site: String? = null,

    @SerializedName("punch_in")
    val punchIn: String? = null,

    @SerializedName("punch_out")
    val punchOut: String? = null,

    @SerializedName("hours")
    val hours: Double? = null,

    @SerializedName("overtime_hours")
    val overtimeHours: Double = 0.0,

    @SerializedName("leave_type")
    val leaveType: String? = null,

    @SerializedName("reference_no")
    val referenceNo: String? = null
)
