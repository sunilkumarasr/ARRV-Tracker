
package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class PaymentRequestsResponse(
    val success: Boolean,
    val message: String?,
    val data: ArrayList<PaymentRequest>?,
    val meta: PaymentMeta?
)

data class PaymentRequest(
    val id: Int,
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
    val requestedBy: PaymentRequestedBy?
)

data class PaymentRequestedBy(
    val name: String?,
    val designation: String?,
    @SerializedName("employee_code")
    val employeeCode: String?
)

data class PaymentMeta(
    @SerializedName("current_page")
    val currentPage: Int,
    @SerializedName("last_page")
    val lastPage: Int,
    @SerializedName("per_page")
    val perPage: Int,
    val total: Int
)

data class PaymentApiResponse(
    val success: Boolean,
    val message: String?
)
