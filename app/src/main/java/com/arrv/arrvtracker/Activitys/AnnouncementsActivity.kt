package com.arrv.arrvtracker.Activitys

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.arrv.arrvtracker.Adapters.AnnouncementAdapter
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.DashboardAnnouncement
import com.arrv.arrvtracker.Models.DashboardResponse
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityAnnouncementsBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AnnouncementsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementsBinding

    private lateinit var announcementAdapter: AnnouncementAdapter
    private val announcementList = ArrayList<DashboardAnnouncement>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementsBinding.inflate(layoutInflater)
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


        dashboardApi()

        binding.btnBack.setOnClickListener {
            finish()
        }

    }


    private fun dashboardApi() {
        val bearerToken = Preferences.loadStringValue(
            this@AnnouncementsActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {
            ViewController.showToast(this@AnnouncementsActivity, "Please log in again")
            startActivity(Intent(this@AnnouncementsActivity, LoginActivity::class.java))
            return
        }

        ViewController.showLoading(this@AnnouncementsActivity)

        val apiInterface = RetrofitClient.apiInterface

        // Use the saved token, not a hardcoded token
        apiInterface.dashboardApi("Bearer $bearerToken")
            .enqueue(object : Callback<DashboardResponse> {

                override fun onResponse(
                    call: Call<DashboardResponse>,
                    response: Response<DashboardResponse>
                ) {
                    ViewController.hideLoading()

                    if (response.isSuccessful && response.body()?.success == true) {

                        //announcements
                        val responseData = response.body()?.data
                        val announcements = responseData?.announcements.orEmpty()

                        announcementList.addAll(announcements)

                        announcementAdapter = AnnouncementAdapter(announcementList)

                        binding.recyclerViewAnnouncements.apply {
                            layoutManager = LinearLayoutManager(this@AnnouncementsActivity)
                            adapter = announcementAdapter
                            setHasFixedSize(true)
                        }
                    } else {
                        val errorMessage = response.errorBody()?.string()
                            ?: response.body()?.message
                            ?: "Unable to load dashboard"

                        Log.e(
                            "DashboardAPI",
                            "HTTP ${response.code()}: $errorMessage"
                        )

                    }
                }

                override fun onFailure(
                    call: Call<DashboardResponse>,
                    t: Throwable
                ) {
                    ViewController.hideLoading()
                    Log.e("DashboardAPI", "Failure: ${t.message}", t)
                    ViewController.showToast(
                        this@AnnouncementsActivity,
                        "Try again: ${t.message}"
                    )
                }
            })
    }



}