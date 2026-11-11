package com.arrv.arrvtracker.Models

import com.google.gson.annotations.SerializedName

data class DashboardResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: DashboardData? = null
)

data class DashboardData(
    @SerializedName("employee")
    val employee: DashboardEmployee? = null,

    @SerializedName("gps_verified")
    val gpsVerified: Boolean = false,

    @SerializedName("today")
    val today: TodayAttendance? = null,

    @SerializedName("announcements")
    val announcements: List<DashboardAnnouncement> = emptyList(),

    @SerializedName("unread_notifications")
    val unreadNotifications: Int = 0
)

data class DashboardEmployee(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("employee_code")
    val employeeCode: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("initials")
    val initials: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("phone")
    val phone: String? = null,

    @SerializedName("designation")
    val designation: String? = null,

    @SerializedName("department")
    val department: String? = null,

    @SerializedName("photo_url")
    val photoUrl: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("date_of_joining")
    val dateOfJoining: String? = null,

    @SerializedName("site")
    val site: DashboardSite? = null,

    @SerializedName("sites")
    val sites: List<DashboardSite> = emptyList(),

    @SerializedName("shift")
    val shift: DashboardShift? = null
)

data class DashboardSite(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("radius_m")
    val radiusM: Int? = null
)

data class DashboardShift(
    @SerializedName("name")
    val name: String? = null,

    @SerializedName("start")
    val start: String? = null,

    @SerializedName("end")
    val end: String? = null
)

data class TodayAttendance(
    @SerializedName("state")
    val state: String? = null,

    @SerializedName("can_punch_in")
    val canPunchIn: Boolean = false,

    @SerializedName("can_punch_out")
    val canPunchOut: Boolean = false,

    @SerializedName("date")
    val date: String? = null,

    @SerializedName("server_time")
    val serverTime: String? = null,

    @SerializedName("site")
    val site: DashboardSite? = null,

    @SerializedName("sites")
    val sites: List<DashboardSite> = emptyList(),

    @SerializedName("punch_in")
    val punchIn: PunchStatus? = null,

    @SerializedName("punch_out")
    val punchOut: PunchStatus? = null,

    @SerializedName("work_plan")
    val workPlan: String? = null,

    @SerializedName("work_log")
    val workLog: String? = null,

    @SerializedName("in_geofence")
    val inGeofence: Boolean? = null,

    @SerializedName("duration_minutes")
    val durationMinutes: Int? = null,

    @SerializedName("duration_text")
    val durationText: String? = null,

    @SerializedName("hours")
    val hours: Double? = null
)

data class PunchStatus(
    @SerializedName("done")
    val done: Boolean = false,

    @SerializedName("time")
    val time: String? = null,

    @SerializedName("at")
    val at: String? = null,

    @SerializedName("label")
    val label: String? = null
)

data class DashboardAnnouncement(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("body")
    val body: String? = null,

    @SerializedName("color")
    val color: String? = null,

    @SerializedName("date")
    val date: String? = null,

    @SerializedName("date_label")
    val dateLabel: String? = null
)
