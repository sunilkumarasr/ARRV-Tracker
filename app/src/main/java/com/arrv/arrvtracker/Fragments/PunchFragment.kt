package com.arrv.arrvtracker.Fragments

import android.Manifest
import android.content.Context.LOCATION_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.arrv.arrvtracker.Activitys.AnnouncementsActivity
import com.arrv.arrvtracker.Activitys.EditProfileActivity
import com.arrv.arrvtracker.Activitys.NotificationsActivity
import com.arrv.arrvtracker.Activitys.PunchInActivity
import com.arrv.arrvtracker.Activitys.PunchOutActivity
import com.arrv.arrvtracker.Activitys.Service.AttendanceActivity
import com.arrv.arrvtracker.Activitys.Service.DailytasksActivity
import com.arrv.arrvtracker.Activitys.Service.LeavesActivity
import com.arrv.arrvtracker.Activitys.Service.MonthlyReportActivity
import com.arrv.arrvtracker.Activitys.Service.SettingsActivity
import com.arrv.arrvtracker.Activitys.Service.WorkLogActivity
import com.arrv.arrvtracker.Adapters.AnnouncementAdapter
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.DashboardAnnouncement
import com.arrv.arrvtracker.Models.DashboardResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.LocationTrackingService
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.FragmentHomeBinding
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PunchFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding

    private lateinit var announcementAdapter: AnnouncementAdapter
    private val announcementList = ArrayList<DashboardAnnouncement>()

    var punchStatus: String = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentHomeBinding.inflate(inflater, container, false)


        binding.btnPunch.setOnClickListener { button ->
            button.isEnabled = false

            button.animate()
                .scaleX(0.94f)
                .scaleY(0.94f)
                .setDuration(100L)
                .withEndAction {
                    button.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150L)
                        .withEndAction {
                            button.isEnabled = true

                            // Call your punch-in API here.
                            startActivity(Intent(requireActivity(), PunchInActivity::class.java))

                        }
                        .start()
                }
                .start()
        }


        dashboardApi()

//        val PunchStatus = Preferences.loadStringValue(requireActivity(), Preferences.PunchStatus, "")
//        if (PunchStatus.equals("1")) {
//            binding.linearWithPunch.visibility = View.VISIBLE
//            binding.linearWithoutPunch.visibility = View.GONE
//        }else{
//            binding.linearWithPunch.visibility = View.GONE
//            binding.linearWithoutPunch.visibility = View.VISIBLE
//        }

        binding.btnPunchOut.setOnClickListener {
            if (punchStatus.equals("true")){
                startActivity(Intent(requireActivity(), PunchOutActivity::class.java))
            }else{
                ViewController.showSnackBar(
                    requireActivity(),
                    "Please PunchIn first"
                )
            }
        }

        binding.btnPunchIn.setOnClickListener {
            startActivity(Intent(requireActivity(), PunchInActivity::class.java))
        }

        binding.btnNotifications.setOnClickListener {
            startActivity(Intent(requireActivity(), NotificationsActivity::class.java))
        }
        binding.btnNotifications2.setOnClickListener {
            startActivity(Intent(requireActivity(), NotificationsActivity::class.java))
        }

        binding.btnAttendance.setOnClickListener {
            startActivity(Intent(requireActivity(), AttendanceActivity::class.java))
        }

        binding.btnLeaves.setOnClickListener {
            startActivity(Intent(requireActivity(), LeavesActivity::class.java))
        }

        binding.btnMoneyReport.setOnClickListener {
            startActivity(Intent(requireActivity(), MonthlyReportActivity::class.java))
        }

        binding.btnWorkLog.setOnClickListener {
            startActivity(Intent(requireActivity(), WorkLogActivity::class.java))
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(requireActivity(), SettingsActivity::class.java))
        }

        binding.btnDailyTasks.setOnClickListener {
            startActivity(Intent(requireActivity(), DailytasksActivity::class.java))
        }

        binding.btnViewAnnouncements.setOnClickListener {
            startActivity(Intent(requireActivity(), AnnouncementsActivity::class.java))
        }



        return binding.root
    }


    private fun dashboardApi() {
        val bearerToken = Preferences.loadStringValue(
            requireActivity(),
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {
            ViewController.showToast(requireActivity(), "Please log in again")
            startActivity(Intent(requireActivity(), LoginActivity::class.java))
            return
        }

        ViewController.showLoading(requireActivity())

        val apiInterface = RetrofitClient.apiInterface

        // Use the saved token, not a hardcoded token
        apiInterface.dashboardApi("Bearer $bearerToken")
            .enqueue(object : Callback<DashboardResponse> {

                override fun onResponse(
                    call: Call<DashboardResponse>,
                    response: Response<DashboardResponse>
                ) {
                    ViewController.hideLoading()

                    if (!isAdded) return

                    if (response.isSuccessful && response.body()?.success == true) {
                        val responseData = response.body()?.data

                        if (responseData != null) {
                            val employee = responseData.employee
                            val today = responseData.today
                            val gpsVerified = responseData.gpsVerified

                            Preferences.saveStringValue(
                                requireActivity(),
                                Preferences.PhotoUrl,
                                employee?.photoUrl.toString()
                            )

                            Preferences.saveStringValue(
                                requireActivity(),
                                Preferences.Designation,
                                employee?.designation.orEmpty()
                            )
                            Preferences.saveStringValue(
                                requireActivity(),
                                Preferences.email,
                                employee?.email.toString()
                            )
                            Preferences.saveStringValue(
                                requireActivity(),
                                Preferences.phone,
                                employee?.phone.toString()
                            )

                            Preferences.saveStringValue(
                                requireActivity(),
                                Preferences.siteId,
                                employee?.site?.id.toString()
                            )

                            Preferences.saveStringValue(
                                requireActivity(),
                                Preferences.siteName,
                                employee?.site?.name.toString()
                            )

                            Glide.with(binding.imgEmpProfile).load(employee?.photoUrl).error(R.drawable.ic_dashboard_profile).into(binding.imgEmpProfile)

                            //withoutpunch
                            binding.txtLocation.text = today?.site?.name.orEmpty()
                            binding.txtEmployee.text = employee?.employeeCode.orEmpty() + " • "+ employee?.designation.orEmpty()
                            binding.txtName.text = employee?.name.orEmpty()


                            binding.txtEmployeeId.text = employee?.employeeCode.orEmpty()
                            binding.txtEmployeeName.text = employee?.name.orEmpty()
                            binding.txtDesignation.text = employee?.designation.orEmpty()
                            binding.txtLocation.text = today?.site?.name.orEmpty()
                            binding.txtShift2.text = employee?.shift?.name.orEmpty()
                            binding.txtNotificationCount.text = responseData?.unreadNotifications.toString()

                            binding.txtDepartment.text = employee?.department.orEmpty()
                            binding.txtSite.text = today?.site?.name.orEmpty()

                            if (today?.punchIn?.done == true && today?.punchOut?.done == false ) {
                                punchStatus = "true"
                                startLocationTracking()
                            }


                            binding.txtPunchInTime.text =
                                today?.punchIn?.time.orEmpty()

                            binding.txtPunchOutTime.text =
                                today?.punchOut?.time.orEmpty()

                            //gps
                            if (gpsVerified){
                                binding.txtActive.text = "● Active"
                                binding.txtGps.text = "GPS Verified"
                                binding.txtActive.setTextColor(Color.parseColor("#059669"))
                            }else{
                                binding.txtActive.text = "● In Active"
                                binding.txtGps.text = "GPS UnVerified"
                                binding.txtActive.setTextColor(Color.parseColor("#E9164E"))
                            }

                            //announcements
                            val responseData = response.body()?.data
                            val announcements = responseData?.announcements.orEmpty()

                            announcementList.addAll(announcements)

                            announcementAdapter = AnnouncementAdapter(announcementList)

                            binding.recyclerViewAnnouncements.apply {
                                layoutManager = LinearLayoutManager(requireActivity())
                                adapter = announcementAdapter
                                setHasFixedSize(true)
                            }

                            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
                                Date()
                            )

//                            if (today?.date.equals(currentDate)){
//                                //punch button show
//                                if (today?.punchIn?.done == true) {
//                                    Log.e("punchIn","4")
//                                    // Already punched in
//                                    binding.linearWithPunch.visibility = View.VISIBLE
//                                    binding.linearWithoutPunch.visibility = View.GONE
//                                }else{
//                                    Log.e("punchIn","3")
//                                    // Not punched in
//                                    binding.linearWithPunch.visibility = View.GONE
//                                    binding.linearWithoutPunch.visibility = View.VISIBLE
//                                }
//                            } else {
//
//                                //punch button show
//                                if (today?.punchIn?.done == true) {
//                                    Log.e("punchIn","1")
//                                    // Already punched in
//                                    binding.linearWithPunch.visibility = View.VISIBLE
//                                    binding.linearWithoutPunch.visibility = View.GONE
//                                }else{
//                                    Log.e("punchIn","2")
//
//                                    // Not punched in
//                                    binding.linearWithPunch.visibility = View.GONE
//                                    binding.linearWithoutPunch.visibility = View.VISIBLE
//                                }
//                            }

                        }
                    } else {
                        val errorMessage = response.errorBody()?.string()
                            ?: response.body()?.message
                            ?: "Unable to load dashboard"

                        Log.e(
                            "DashboardAPI",
                            "HTTP ${response.code()}: $errorMessage"
                        )

                        if (response.code() == 401) {
                            ViewController.showToast(
                                requireActivity(),
                                "Session expired. Please log in again."
                            )
                            // Redirect to login here if required.
                        } else {
                            ViewController.showToast(
                                requireActivity(),
                                errorMessage
                            )
                        }

                        startActivity(Intent(requireActivity(), LoginActivity::class.java))
                    }
                }

                override fun onFailure(
                    call: Call<DashboardResponse>,
                    t: Throwable
                ) {
                    ViewController.hideLoading()

                    if (!isAdded) return

                    Log.e("DashboardAPI", "Failure: ${t.message}", t)

                    ViewController.showToast(
                        requireActivity(),
                        "Try again: ${t.message}"
                    )
                }
            })
    }

    private fun startLocationTracking() {

        val finePermission =
            ContextCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission =
            ContextCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        // High accuracy tracking requires precise location
        if (!finePermission) {

            Toast.makeText(
                requireActivity(),
                "Please allow precise location permission",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val locationManager =
            requireActivity().getSystemService(LOCATION_SERVICE) as LocationManager

        if (!locationManager.isLocationEnabled) {

            Toast.makeText(
                requireActivity(),
                "Please enable device location",
                Toast.LENGTH_LONG
            ).show()

            startActivity(
                Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            )

            return
        }

        try {

            val serviceIntent = Intent(
                requireActivity(),
                LocationTrackingService::class.java
            )

            ContextCompat.startForegroundService(
                requireActivity(),
                serviceIntent
            )

            Log.d(
                "LocationService",
                "Foreground location service requested"
            )

        } catch (e: SecurityException) {

            Log.e(
                "LocationService",
                "Location security exception",
                e
            )

            Toast.makeText(
                requireActivity(),
                "Location permission denied",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {

            Log.e(
                "LocationService",
                "Unable to start location service",
                e
            )

            Toast.makeText(
                requireActivity(),
                "Service error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

}