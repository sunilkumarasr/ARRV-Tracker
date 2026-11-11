package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class DailyTasksResponse(
    val success: Boolean,
    val message: String,
    val data: DailyTasksData
)

data class DailyTasksData(
    val date: String,
    val tasks: List<DailyTask>
)

data class DailyTask(
    val id: Int,
    val heading: String,

    @SerializedName("task_date")
    val taskDate: String,

    @SerializedName("date_label")
    val dateLabel: String,

    val status: String,

    @SerializedName("status_label")
    val statusLabel: String,

    @SerializedName("total_points")
    val totalPoints: Int,

    @SerializedName("done_points")
    val donePoints: Int,

    @SerializedName("all_done")
    val allDone: Boolean,

    @SerializedName("can_edit")
    val canEdit: Boolean,

    @SerializedName("can_submit")
    val canSubmit: Boolean,

    @SerializedName("admin_note")
    val adminNote: String?,

    @SerializedName("submitted_at")
    val submittedAt: String?,

    @SerializedName("actioned_at")
    val actionedAt: String?,

    val points: List<DailyTaskPoint>
)

data class DailyTaskPoint(
    val id: Int,
    val title: String,

    @SerializedName("is_done")
    val isDone: Boolean,

    @SerializedName("done_at")
    val doneAt: String?
)