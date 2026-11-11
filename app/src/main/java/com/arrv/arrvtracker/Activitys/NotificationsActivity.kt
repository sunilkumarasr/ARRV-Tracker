package com.arrv.arrvtracker.Activitys

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.arrv.arrvtracker.Adapters.NotificationAdapter
import com.arrv.arrvtracker.Models.NotificationItem
import com.arrv.arrvtracker.Models.NotificationsResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityNotificationsBinding
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationsBinding
    private lateinit var notificationAdapter: NotificationAdapter

    private val notificationList = mutableListOf<NotificationItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            val ime = insets.getInsets(
                WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                maxOf(bars.bottom, ime.bottom)
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)

        setupRecyclerView()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnMarkAllRead.setOnClickListener {
            markAllNotificationsRead()
        }

        notificationsApi()
    }

    private fun setupRecyclerView() {

        notificationAdapter = NotificationAdapter(notificationList) { item ->

            // Mark notification as read when tapped
            markNotificationRead(item)

            Log.d(
                "NOTIFICATION_CLICK",
                "ID: ${item.id}, Type: ${item.type}, Reference: ${item.referenceId}"
            )

            // Add navigation based on notification type here.
        }

        binding.rvNotifications.apply {
            layoutManager = LinearLayoutManager(this@NotificationsActivity)
            adapter = notificationAdapter
            setHasFixedSize(true)
        }
    }

    private fun notificationsApi() {

        val savedToken = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString().trim()

        if (savedToken.isEmpty()) {
            ViewController.showToast(this, "Please login again")
            return
        }

        val token = if (savedToken.startsWith("Bearer ")) {
            savedToken
        } else {
            "Bearer $savedToken"
        }

        binding.txtEmpty.visibility = View.GONE

        RetrofitClient.apiInterface
            .getNotifications(token, 1)
            .enqueue(object : Callback<NotificationsResponse> {

                override fun onResponse(
                    call: Call<NotificationsResponse>,
                    response: Response<NotificationsResponse>
                ) {

                    if (response.isSuccessful) {

                        val result = response.body()

                        if (result?.success == true) {

                            notificationAdapter.updateList(result.data)

                            binding.txtEmpty.visibility =
                                if (result.data.isEmpty()) {
                                    View.VISIBLE
                                } else {
                                    View.GONE
                                }

                        } else {

                            ViewController.showToast(
                                this@NotificationsActivity,
                                result?.message ?: "Unable to load notifications"
                            )
                        }

                    } else {

                        val error = response.errorBody()?.string()

                        Log.e(
                            "NOTIFICATIONS",
                            "Code: ${response.code()}, Error: $error"
                        )

                        ViewController.showToast(
                            this@NotificationsActivity,
                            "Notification API error: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<NotificationsResponse>,
                    t: Throwable
                ) {

                    Log.e("NOTIFICATIONS", "API failure", t)

                    ViewController.showToast(
                        this@NotificationsActivity,
                        t.localizedMessage ?: "Something went wrong"
                    )
                }
            })
    }

    private fun markNotificationRead(item: NotificationItem) {

        // Already read, no need to call API again
        if (item.isRead) return

        val savedToken = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString().trim()

        if (savedToken.isEmpty()) {
            ViewController.showToast(this, "Please login again")
            return
        }

        val token = if (savedToken.startsWith("Bearer ")) {
            savedToken
        } else {
            "Bearer $savedToken"
        }

        RetrofitClient.apiInterface
            .markNotificationAsRead(token, item.id)
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {
                    if (response.isSuccessful) {

                        notificationAdapter.markAsRead(item.id)

                        Log.d(
                            "NOTIFICATIONS",
                            "Notification ${item.id} marked as read"
                        )

                    } else {
                        Log.e(
                            "NOTIFICATIONS",
                            "Mark read error: ${response.code()}, " +
                                    response.errorBody()?.string()
                        )

                        ViewController.showToast(
                            this@NotificationsActivity,
                            "Unable to mark notification as read"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ResponseBody>,
                    t: Throwable
                ) {
                    Log.e("NOTIFICATIONS", "Mark read failed", t)

                    ViewController.showToast(
                        this@NotificationsActivity,
                        t.localizedMessage ?: "Something went wrong"
                    )
                }
            })
    }

    private fun markAllNotificationsRead() {

        val savedToken = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString().trim()

        if (savedToken.isEmpty()) {
            ViewController.showToast(this, "Please login again")
            return
        }

        val token = if (savedToken.startsWith("Bearer ")) {
            savedToken
        } else {
            "Bearer $savedToken"
        }

        RetrofitClient.apiInterface
            .markAllNotificationsAsRead(token)
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {
                    if (response.isSuccessful) {

                        notificationAdapter.markAllAsRead()

                        ViewController.showToast(
                            this@NotificationsActivity,
                            "All notifications marked as read"
                        )

                    } else {
                        Log.e(
                            "NOTIFICATIONS",
                            "Mark all error: ${response.code()}, " +
                                    response.errorBody()?.string()
                        )

                        ViewController.showToast(
                            this@NotificationsActivity,
                            "Unable to mark all as read"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ResponseBody>,
                    t: Throwable
                ) {
                    Log.e("NOTIFICATIONS", "Mark all failed", t)

                    ViewController.showToast(
                        this@NotificationsActivity,
                        t.localizedMessage ?: "Something went wrong"
                    )
                }
            })
    }

}