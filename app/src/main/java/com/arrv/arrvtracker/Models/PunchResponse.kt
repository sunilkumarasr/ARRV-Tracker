
package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class PunchResponse(
    val success: Boolean,
    val message: String?,
    val data: PunchData?
)

data class PunchData(
    val state: String?,
    @SerializedName("can_punch_in")
    val canPunchIn: Boolean,
    @SerializedName("can_punch_out")
    val canPunchOut: Boolean,

    @SerializedName("punch_in")
    val punchIn: PunchTime?,

    @SerializedName("punch_out")
    val punchOut: PunchTime?,

    @SerializedName("work_log")
    val workLog: String?,

    @SerializedName("duration_text")
    val durationText: String?,

    val hours: Double?,

    @SerializedName("at")
    val timestamp: String?,

    val label: String?
)

data class PunchTime(
    val done: Boolean,
    val time: String?,
    val at: String?,
    val label: String?
)
