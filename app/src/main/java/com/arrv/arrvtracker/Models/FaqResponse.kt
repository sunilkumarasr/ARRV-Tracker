package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class FaqResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<FaqItem>?
)

data class FaqItem(
    @SerializedName("id")
    val id: Int,

    @SerializedName("question")
    val question: String,

    @SerializedName("answer")
    val answer: String
)
