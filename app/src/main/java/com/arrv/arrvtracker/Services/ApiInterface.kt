package com.arrv.arrvtracker.Services

import com.arrv.arrvtracker.Models.AddWorkLogRequest
import com.arrv.arrvtracker.Models.AttendanceResponse
import com.arrv.arrvtracker.Models.DailyTasksResponse
import com.arrv.arrvtracker.Models.DashboardResponse
import com.arrv.arrvtracker.Models.FaqResponse
import com.arrv.arrvtracker.Models.LeaveApplyResponse
import com.arrv.arrvtracker.Models.LeaveResponse
import com.arrv.arrvtracker.Models.LocationTrackRequest
import com.arrv.arrvtracker.Models.LocationTrackResponse
import com.arrv.arrvtracker.Models.LogoutRequest
import com.arrv.arrvtracker.Models.LogoutResponse
import com.arrv.arrvtracker.Models.MonthlyAttendanceResponse
import com.arrv.arrvtracker.Models.NotificationsResponse
import com.arrv.arrvtracker.Models.PaymentApiResponse
import com.arrv.arrvtracker.Models.PaymentDetailsResponse
import com.arrv.arrvtracker.Models.PaymentRequestsResponse
import com.arrv.arrvtracker.Models.ProfileResponse
import com.arrv.arrvtracker.Models.PunchInResponse
import com.arrv.arrvtracker.Models.PunchResponse
import com.arrv.arrvtracker.Models.SendOtpRequest
import com.arrv.arrvtracker.Models.SendOtpResponse
import com.arrv.arrvtracker.Models.UpdateMobileRequest
import com.arrv.arrvtracker.Models.UpdateMobileResponse
import com.arrv.arrvtracker.Models.UpdateTaskPointRequest
import com.arrv.arrvtracker.Models.UploadPhotoResponse
import com.arrv.arrvtracker.Models.VerifyOtpRequest
import com.arrv.arrvtracker.Models.VerifyOtpResponse
import com.arrv.arrvtracker.Models.WorkLogsResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ApiInterface {

    //send-otp
    @POST("v1/auth/send-otp")
    fun sendOtp(@Body sendOtpRequest: SendOtpRequest): Call<SendOtpResponse>


    //logins
    @POST("v1/auth/verify-otp")
    fun verifyOtpApi(@Body verifyOtpRequest: VerifyOtpRequest): Call<VerifyOtpResponse>


    @POST("v1/location/track")
    fun trackLocation(@Header("Authorization") token: String, @Body locationTrackingService: LocationTrackRequest): Call<LocationTrackResponse>


    @Multipart
    @POST("v1/attendance/punch-in")
    fun punchInApi(
        @Header("Authorization") token: String,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("work_plan") workPlan: RequestBody,
        @Part selfie: MultipartBody.Part
    ): Call<PunchResponse>


    @Multipart
    @POST("v1/attendance/punch-out")
    fun punchOutApi(
        @Header("Authorization") authorization: String,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("work_log") workLog: RequestBody,
        @Part selfie: MultipartBody.Part
    ): Call<PunchResponse>

    @GET("v1/dashboard")
    fun dashboardApi(
        @Header("Authorization") token: String
    ): Call<DashboardResponse>

    @GET("v1/attendance")
    fun getAttendance(
        @Header("Authorization") token: String,
        @Query("month") month: String
    ): Call<AttendanceResponse>

    @GET("v1/leaves")
    fun getLeaves(
        @Header("Authorization") token: String,
        @Query("status") status: String = "all",
        @Query("page") page: Int = 1
    ): Call<LeaveResponse>

    @GET("v1/leaves/summary")
    fun getLeaveSummary(
        @Header("Authorization") token: String
    ): Call<ResponseBody>

    @GET("v1/leaves/{id}")
    fun getLeaveDetail(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Call<ResponseBody>


    @GET("v1/leaves/relievers")
    fun getLeaveRelievers(
        @Header("Authorization") token: String
    ): Call<ResponseBody>

    @Multipart
    @POST("v1/leaves")
    fun applyLeave(
        @Header("Authorization") token: String,
        @Part parts: List<MultipartBody.Part>
    ): Call<LeaveApplyResponse>

    @GET("v1/notifications")
    fun getNotifications(
        @Header("Authorization") token: String,
        @Query("page") page: Int
    ): Call<NotificationsResponse>

    // Mark one notification as read
    @POST("v1/notifications/{id}/read")
    fun markNotificationAsRead(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Call<ResponseBody>


    // Mark all notifications as read
    @POST("v1/notifications/read-all")
    fun markAllNotificationsAsRead(
        @Header("Authorization") token: String
    ): Call<ResponseBody>


    @GET("v1/profile")
    fun getProfile(
        @Header("Authorization") token: String,
    ): Call<ProfileResponse>

    @Multipart
    @POST("v1/profile/photo")
    fun uploadProfilePhoto(
        @Header("Authorization") authorization: String,
        @Part photo: MultipartBody.Part
    ): Call<UploadPhotoResponse>

    @PUT("v1/profile")
    fun updateMobileNumber(
        @Header("Authorization") authorization: String,
        @Body request: UpdateMobileRequest
    ): Call<UpdateMobileResponse>

    @GET("v1/daily-tasks")
    fun getDailyTasks(
        @Header("Authorization") authorization: String,
        @Query("date") date: String,
        @Query("status") status: String
    ): Call<DailyTasksResponse>

    @POST("v1/daily-tasks/{id}/submit")
    fun submitDailyTask(
        @Header("Authorization") token: String,
        @Path("id") taskId: Int
    ): Call<ResponseBody>

    @PUT("v1/daily-tasks/{id}/points/{pointId}")
    fun updateDailyTaskPoint(
        @Header("Authorization") token: String,
        @Path("id") taskId: Int,
        @Path("pointId") pointId: Int,
        @Body request: UpdateTaskPointRequest
    ): Call<ResponseBody>

    @GET("v1/faqs")
    fun getFaqs(): Call<FaqResponse>

    @GET("v1/payment-requests")
    fun getPaymentRequests(
        @Header("Authorization") token: String,
        @Query("status") status: String,
        @Query("page") page: Int
    ): Call<PaymentRequestsResponse>


    @Multipart
    @POST("v1/payment-requests")
    fun createPaymentRequest(
        @Header("Authorization") token: String,
        @Part("type") type: RequestBody,
        @Part("scope") scope: RequestBody,
        @Part("amount") amount: RequestBody,
        @Part("remarks") remarks: RequestBody,
        @Part("site_id") site: RequestBody,
        @Part attachment: MultipartBody.Part?
    ): Call<PaymentApiResponse>

    @GET("v1/work-logs")
    fun getWorkLogs(
        @Header("Authorization") authorization: String,
        @Query("month") month: String,
        @Query("q") query: String
    ): Call<WorkLogsResponse>

    @POST("v1/auth/logout")
    fun logoutApi(
        @Header("Authorization") authorization: String,
        @Body request: LogoutRequest?
    ): Call<LogoutResponse>


    @GET("v1/attendance/monthly-report")
    fun getMonthlyAttendanceReport(
        @Header("Authorization") token: String,
        @Query("month") month: String
    ): Call<MonthlyAttendanceResponse>


    @GET("v1/payment-requests/{id}")
    fun getPaymentRequestsDetails(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Call<PaymentDetailsResponse>

    @POST("v1/work-logs")
    fun addWorkLog(
        @Header("Authorization") token: String,
        @Body request: AddWorkLogRequest
    ): Call<WorkLogsResponse>

}