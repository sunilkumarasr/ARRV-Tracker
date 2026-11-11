package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class PaymentDetailsResponse(
    val success: Boolean,
    val message: String,
    val data: PaymentDetailsData?
)

data class PaymentDetailsData(
    val id: Int?,

    @SerializedName("request_no")
    val requestNo: String?,

    val type: String?,
    val scope: String?,
    val amount: Double?,

    @SerializedName("amount_text")
    val amountText: String?,

    val remarks: String?,
    val site: String?,

    @SerializedName("request_date")
    val requestDate: String?,

    val status: String?,

    @SerializedName("status_label")
    val statusLabel: String?,

    val reference: String?,

    @SerializedName("attachment_url")
    val attachmentUrl: String?,

    @SerializedName("admin_note")
    val adminNote: String?,

    @SerializedName("requested_by")
    val requestedBy: PaymentRequestedByDe?
)

data class PaymentRequestedByDe(
    val name: String?,
    val designation: String?,

    @SerializedName("employee_code")
    val employeeCode: String?
)