package com.arrv.arrvtracker.Models

data class LeaveDropdownItem(
    val id: String,
    val name: String
) {
    override fun toString(): String = name
}

data class LeaveApplyResponse(
    val success: Boolean = false,
    val message: String? = null
)
