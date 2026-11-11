package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class UpdateTaskPointRequest(
    @SerializedName("is_done")
    val isDone: Boolean
)
