package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class UploadPhotoResponse(
    val success: Boolean,
    val message: String,
    val data: EmployeePhotoData?
)

data class EmployeePhotoData(
    @SerializedName("photo_url")
    val photoUrl: String?
)
