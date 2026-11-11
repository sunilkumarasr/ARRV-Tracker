package com.arrv.arrvtracker.Fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.arrv.arrvtracker.Activitys.AboutActivity
import com.arrv.arrvtracker.Activitys.ChangePasswordActivity
import com.arrv.arrvtracker.Activitys.EditProfileActivity
import com.arrv.arrvtracker.Activitys.NotificationsActivity
import com.arrv.arrvtracker.Activitys.PrivacyPolicyActivity
import com.arrv.arrvtracker.Activitys.QrCodeActivity
import com.arrv.arrvtracker.Activitys.ContactAndSupportActivity
import com.arrv.arrvtracker.Activitys.FaqActivity
import com.arrv.arrvtracker.Activitys.TermsAndConditionsActivity
import com.arrv.arrvtracker.Activitys.Service.WorkLogActivity
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.LogoutRequest
import com.arrv.arrvtracker.Models.LogoutResponse
import com.arrv.arrvtracker.Models.ProfileResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.FragmentProfileBinding
import com.arrv.arrvtracker.databinding.ItemProfileSettingBinding
import com.bumptech.glide.Glide
import com.google.firebase.messaging.FirebaseMessaging
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        profileApi()

        binding.tvLogout.setOnClickListener {
            logOut()
        }

        setupRow(
            binding.rowEditProfile,
            "Edit Profile",
            "Personal details, contact & site team",
            R.drawable.ic_profile_person,
            true
        )


        setupRow(
            binding.rowPassword,
            "Change Password & PIN",
            "Security credentials & biometric lock",
            R.drawable.ic_profile_lock,
            true
        )

        setupRow(
            binding.rowAbout,
            "About Us",
            "ARRV Tracker v1.0.0 & Organization info",
            R.drawable.ic_profile_info
        )

        setupRow(
            binding.rowSupport,
            "Contact Site Support",
            "Emergency line, WhatsApp & Helpdesk",
            R.drawable.ic_profile_support
        )

        setupRow(
            binding.rowFaq,
            "FAQs",
            "Frequently Asked Questions & Field Guides",
            R.drawable.ic_profile_shield
        )

        setupRow(
            binding.rowTerms,
            "Terms & Site Safety",
            "App usage & site protocol compliance",
            R.drawable.ic_profile_document
        )

        setupRow(
            binding.rowPrivacy,
            "Privacy & Geofence Policy",
            "Punch GPS data & telemetry policy",
            R.drawable.ic_profile_shield
        )

        binding.rowEditProfile.root.setOnClickListener {
            // Open Edit Profile.
            startActivity(Intent(requireActivity(), EditProfileActivity::class.java))
        }

        binding.rowPassword.root.setOnClickListener {
            // Open Change Password & PIN.
            startActivity(Intent(requireActivity(), ChangePasswordActivity::class.java))
        }

        binding.rowAbout.root.setOnClickListener {
            // Open About Us.
            startActivity(Intent(requireActivity(), AboutActivity::class.java))
        }

        binding.rowSupport.root.setOnClickListener {
            // Open Site Support.
            startActivity(Intent(requireActivity(), ContactAndSupportActivity::class.java))
        }

        binding.rowFaq.root.setOnClickListener {
            // Open Site Support.
            startActivity(Intent(requireActivity(), FaqActivity::class.java))
        }


        binding.rowTerms.root.setOnClickListener {
            // Open Terms & Site Safety.
            startActivity(Intent(requireActivity(), TermsAndConditionsActivity::class.java))
        }

        binding.rowPrivacy.root.setOnClickListener {
            // Open Privacy & Geofence Policy.
            startActivity(Intent(requireActivity(), PrivacyPolicyActivity::class.java))
        }

        binding.btnNotifications.setOnClickListener {
            // Open Notifications.
            startActivity(Intent(requireActivity(), NotificationsActivity::class.java))
        }

        binding.btnQrCode.setOnClickListener {
            // Open QR code.
            startActivity(Intent(requireActivity(), QrCodeActivity::class.java))
        }
    }


    private fun profileApi() {

        val savedToken = Preferences.loadStringValue(
            requireActivity(),
            Preferences.BearerToken,
            ""
        ).toString().trim()

        val PhotoUrl = Preferences.loadStringValue(
            requireActivity(),
            Preferences.PhotoUrl,
            ""
        ).toString().trim()

        val Designation = Preferences.loadStringValue(
            requireActivity(),
            Preferences.Designation,
            ""
        ).toString().trim()

        val employeeCode = Preferences.loadStringValue(
            requireActivity(),
            Preferences.employeeCode,
            ""
        ).toString().trim()

        val siteName = Preferences.loadStringValue(
            requireActivity(),
            Preferences.siteName,
            ""
        ).toString().trim()

        Glide.with(binding.txtInitials).load(PhotoUrl).error(R.drawable.ic_dashboard_profile).into(binding.txtInitials)
        binding.txtDesignation.text = Designation
        binding.txtEmployeeId.text = "ID: "+employeeCode
        binding.txtSite.text = siteName

        if (savedToken.isEmpty()) {
            ViewController.showToast(requireActivity(), "Please login again")
            return
        }

        val token = if (savedToken.startsWith("Bearer ")) {
            savedToken
        } else {
            "Bearer $savedToken"
        }


        RetrofitClient.apiInterface
            .getProfile(token)
            .enqueue(object : Callback<ProfileResponse> {

                override fun onResponse(
                    call: Call<ProfileResponse>,
                    response: Response<ProfileResponse>
                ) {

                    if (response.isSuccessful) {

                        val result = response.body()

                        if (result?.success == true) {


                            binding.txtName.text = result.data.employee.name
                            binding.txtMonthlyHours.text = result.data.stats.hours_this_month+" hr"
                            binding.txtOnTime.text = result.data.stats.on_time_percent+"%"
                            binding.txtLeaves.text = result.data.stats.leave_days_this_month+" days"


                        } else {

                            ViewController.showToast(
                                requireActivity(),
                                result?.message ?: "Unable to load profile"
                            )
                        }

                    } else {

                        val error = response.errorBody()?.string()

                        Log.e(
                            "profile",
                            "Code: ${response.code()}, Error: $error"
                        )

                        ViewController.showToast(
                            requireActivity(),
                            "profile API error: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ProfileResponse>,
                    t: Throwable
                ) {

                    Log.e("profile", "API failure", t)

                    ViewController.showToast(
                        requireActivity(),
                        t.localizedMessage ?: "Something went wrong"
                    )
                }
            })
    }


    private fun setupRow(
        row: ItemProfileSettingBinding,
        title: String,
        subtitle: String,
        icon: Int,
        primary: Boolean = false
    ) {
        row.txtTitle.text = title
        row.txtSubtitle.text = subtitle
        row.imgIcon.setImageResource(icon)

        row.imgIcon.imageTintList =
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor(
                    if (primary) "#4776EF" else "#718198"
                )
            )

        row.imgIcon.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor(
                    if (primary) "#EFF5FF" else "#F1F5F9"
                )
            )
    }

    private fun logOut() {

        val builder = AlertDialog.Builder(requireActivity())

        builder.setTitle("Alert!")
        builder.setMessage("Are you sure you want to logout?")
        builder.setCancelable(false)

        builder.setPositiveButton("Yes") { _, _ ->

            val token = Preferences.loadStringValue(
                requireActivity(),
                Preferences.BearerToken,
                ""
            ).toString()

            if (token.isBlank()) {
                performLocalLogout()
                return@setPositiveButton
            }

            ViewController.showLoading(requireActivity())

            try {
                FirebaseMessaging.getInstance().token
                    .addOnCompleteListener { task ->
                        val fcmToken = if (task.isSuccessful) {
                            task.result
                        } else {
                            ""
                        }
                        callLogoutApi(token, fcmToken)
                    }

            } catch (e: Exception) {
                callLogoutApi(token, "")
            }
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.cancel()
        }

        builder.create().show()
    }

    private fun callLogoutApi(
        token: String,
        fcmToken: String
    ) {

        val request = if (fcmToken.isNotBlank()) {
            LogoutRequest(fcmToken)
        } else {
            null
        }

        RetrofitClient.apiInterface.logoutApi(
            "Bearer $token",
            request
        ).enqueue(object : Callback<LogoutResponse> {

            override fun onResponse(
                call: Call<LogoutResponse>,
                response: Response<LogoutResponse>
            ) {

                ViewController.hideLoading()

                val result = response.body()

                if (response.isSuccessful && result?.success == true) {

                    ViewController.showToast(
                        requireActivity(),
                        result.message?.trim()
                            ?.takeIf { it.isNotEmpty() }
                            ?: "Logged out successfully"
                    )

                } else {

                    Log.e(
                        "LogoutAPI",
                        "HTTP ${response.code()}: ${response.errorBody()?.string()}"
                    )
                }

                performLocalLogout()
            }

            override fun onFailure(
                call: Call<LogoutResponse>,
                t: Throwable
            ) {

                ViewController.hideLoading()

                Log.e("LogoutAPI", "Logout failed", t)

                // Clear local session even if the server is unavailable.
                performLocalLogout()
            }
        })
    }

    private fun performLocalLogout() {

        val activity = requireActivity()

        Preferences.deleteSharedPreferences(activity)

        val intent = Intent(activity, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        activity.finishAffinity()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}