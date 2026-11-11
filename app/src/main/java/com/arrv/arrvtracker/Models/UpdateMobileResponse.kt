package com.arrv.arrvtracker.Models

data class UpdateMobileResponse(
    val success: Boolean,
    val message: String
)

data class UpdateMobileRequest(
    val phone: String
)