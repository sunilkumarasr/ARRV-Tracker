package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: ProfileItem,

    )

data class ProfileItem(
    @SerializedName("employee")
    val employee: EmployeeItem,

    @SerializedName("stats")
    val stats: StatsItem,
)

data class EmployeeItem(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("name")
    val name: String? = null,
)

data class StatsItem(
    @SerializedName("hours_this_month")
    val hours_this_month: String? = null,

    @SerializedName("on_time_percent")
    val on_time_percent: String? = null,

    @SerializedName("leave_days_this_month")
    val leave_days_this_month: String? = null,

    @SerializedName("leave_balance")
    val leave_balance: String? = null,
)