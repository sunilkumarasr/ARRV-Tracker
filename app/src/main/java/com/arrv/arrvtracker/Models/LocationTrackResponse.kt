package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName



data class LocationTrackResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String?
)

data class LocationTrackRequest(
    val latitude: Double,
    val longitude: Double,
    val isMockLocation: Boolean,
    val recordedAt: String
)