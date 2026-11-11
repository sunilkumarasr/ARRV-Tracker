package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class LogoutRequest(
    @SerializedName("fcm_token")
    val fcmToken: String
)

data class LogoutResponse(
    val success: Boolean,
    val message: String?,
    val data: Any?
)