
package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class WorkLogsResponse(
    val success: Boolean,
    val message: String?,
    val data: WorkLogsData?
)

data class WorkLogsData(
    val month: String?,

    @SerializedName("month_label")
    val monthLabel: String?,

    @SerializedName("total_hours")
    val totalHours: Double?,

    val logs: List<WorkLogItem>?
)

data class WorkLogItem(
    val id: Int,

    @SerializedName("log_date")
    val logDate: String?,

    @SerializedName("date_label")
    val dateLabel: String?,

    @SerializedName("location_label")
    val locationLabel: String?,

    val description: String?,

    val hours: Double?,

    @SerializedName("punch_in")
    val punchIn: String?,

    @SerializedName("punch_out")
    val punchOut: String?,

    @SerializedName("time_range")
    val timeRange: String?,

    @SerializedName("can_edit")
    val canEdit: Boolean?
)

data class AddWorkLogRequest(
    val log_date: String,
    val location_label: String,
    val description: String,
    val hours: Double
)