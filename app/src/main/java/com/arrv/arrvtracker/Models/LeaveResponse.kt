package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class LeaveResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: List<LeaveRecord> = emptyList(),

    @SerializedName("meta")
    val meta: LeaveMeta? = null
)

data class LeaveRecord(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("reference_no")
    val referenceNo: String? = null,

    @SerializedName("leave_type")
    val leaveType: String? = null,

    @SerializedName("leave_type_id")
    val leaveTypeId: Int? = null,

    @SerializedName("from_date")
    val fromDate: String? = null,

    @SerializedName("to_date")
    val toDate: String? = null,

    @SerializedName("days")
    val days: Int = 0,

    @SerializedName("duration_text")
    val durationText: String? = null,

    @SerializedName("reliever")
    val reliever: String? = null,

    @SerializedName("reason")
    val reason: String? = null,

    @SerializedName("attachment_url")
    val attachmentUrl: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("status_label")
    val statusLabel: String? = null,

    @SerializedName("admin_note")
    val adminNote: String? = null,

    @SerializedName("applied_on")
    val appliedOn: String? = null,

    @SerializedName("actioned_at")
    val actionedAt: String? = null,

    @SerializedName("can_cancel")
    val canCancel: Boolean = false,

    @SerializedName("can_edit")
    val canEdit: Boolean = false
)


data class LeaveMeta(
    @SerializedName("current_page")
    val currentPage: Int = 1,

    @SerializedName("last_page")
    val lastPage: Int = 1,

    @SerializedName("per_page")
    val perPage: Int = 20,

    @SerializedName("total")
    val total: Int = 0
)