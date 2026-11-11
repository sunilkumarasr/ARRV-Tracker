package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class NotificationsResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: List<NotificationItem> = emptyList(),

    @SerializedName("meta")
    val meta: NotificationMeta? = null
)

data class NotificationItem(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("type")
    val type: String? = null,

    @SerializedName("reference_id")
    val referenceId: Int = 0,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("body")
    val body: String? = null,

    @SerializedName("is_read")
    val isRead: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("time_ago")
    val timeAgo: String? = null
)

data class NotificationMeta(
    @SerializedName("current_page")
    val currentPage: Int = 1,

    @SerializedName("last_page")
    val lastPage: Int = 1,

    @SerializedName("per_page")
    val perPage: Int = 20,

    @SerializedName("total")
    val total: Int = 0,

    @SerializedName("unread_count")
    val unreadCount: Int = 0
)
