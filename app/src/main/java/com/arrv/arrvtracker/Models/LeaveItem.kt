package com.arrv.arrvtracker.Models

enum class LeaveStatus {
    APPROVED,
    PENDING,
    REJECTED,
    CANCELLED
}

data class LeaveItem(
    val id: String,
    val title: String,
    val reason: String,
    val duration: String,
    val action: String,
    val status: LeaveStatus,
    val note: String = ""
)
