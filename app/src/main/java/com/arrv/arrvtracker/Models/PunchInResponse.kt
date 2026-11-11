package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class PunchInResponse(
    @SerializedName("success")
    var success: Boolean? = null,

    @SerializedName("message")
    var message: String? = null
)
