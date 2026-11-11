package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class VerifyOtpResponse(
    @SerializedName("success")
    var success: Boolean? = null,

    @SerializedName("message")
    var message: String? = null,

    @SerializedName("data")
    var data: VerifyOtpData? = null
)

data class VerifyOtpData(
    @SerializedName("token")
    var token: String? = null,

    @SerializedName("token_type")
    var tokenType: String? = null,

    @SerializedName("employee")
    var employee: EmployeeData? = null
)

data class EmployeeData(
    @SerializedName("id")
    var id: Int? = null,

    @SerializedName("employee_code")
    var employeeCode: String? = null,

    @SerializedName("name")
    var name: String? = null,

    @SerializedName("initials")
    var initials: String? = null,

    @SerializedName("email")
    var email: String? = null,

    @SerializedName("phone")
    var phone: String? = null,

    @SerializedName("designation")
    var designation: String? = null,

    @SerializedName("department")
    var department: String? = null,

    @SerializedName("photo_url")
    var photoUrl: String? = null,

    @SerializedName("status")
    var status: String? = null,

    @SerializedName("date_of_joining")
    var dateOfJoining: String? = null,

    @SerializedName("site")
    var site: EmployeeSite? = null,

    @SerializedName("sites")
    var sites: List<EmployeeSite>? = null,

    @SerializedName("shift")
    var shift: EmployeeShift? = null
)

data class EmployeeSite(
    @SerializedName("id")
    var id: Int? = null,

    @SerializedName("name")
    var name: String? = null
)

data class EmployeeShift(
    @SerializedName("name")
    var name: String? = null,

    @SerializedName("start")
    var start: String? = null,

    @SerializedName("end")
    var end: String? = null
)


data class VerifyOtpRequest(
    val email: String,
    val otp: String,
    val device_name: String,
    val fcm_token: String,
    val platform: String,
)