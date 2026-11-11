package com.arrv.arrvtracker.Activitys.Service

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.arrv.arrvtracker.Activitys.AboutActivity
import com.arrv.arrvtracker.Activitys.ChangePasswordActivity
import com.arrv.arrvtracker.Activitys.ContactAndSupportActivity
import com.arrv.arrvtracker.Activitys.EditProfileActivity
import com.arrv.arrvtracker.Activitys.FaqActivity
import com.arrv.arrvtracker.Activitys.NotificationsActivity
import com.arrv.arrvtracker.Activitys.PrivacyPolicyActivity
import com.arrv.arrvtracker.Activitys.QrCodeActivity
import com.arrv.arrvtracker.Activitys.TermsAndConditionsActivity
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.ProfileResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivitySettingsBinding
import com.arrv.arrvtracker.databinding.ActivitySplashBinding
import com.arrv.arrvtracker.databinding.ItemProfileSettingBinding
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        inits()

        profileApi()
    }

    private fun inits() {

        binding.btnBack.setOnClickListener {
            finish()
        }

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
            startActivity(Intent(this@SettingsActivity, EditProfileActivity::class.java))
        }

        binding.rowPassword.root.setOnClickListener {
            // Open Change Password & PIN.
            startActivity(Intent(this@SettingsActivity, ChangePasswordActivity::class.java))
        }

        binding.rowAbout.root.setOnClickListener {
            // Open About Us.
            startActivity(Intent(this@SettingsActivity, AboutActivity::class.java))
        }

        binding.rowSupport.root.setOnClickListener {
            // Open Site Support.
            startActivity(Intent(this@SettingsActivity, ContactAndSupportActivity::class.java))
        }

        binding.rowFaq.root.setOnClickListener {
            // Open Site Support.
            startActivity(Intent(this@SettingsActivity, FaqActivity::class.java))
        }


        binding.rowTerms.root.setOnClickListener {
            // Open Terms & Site Safety.
            startActivity(Intent(this@SettingsActivity, TermsAndConditionsActivity::class.java))
        }

        binding.rowPrivacy.root.setOnClickListener {
            // Open Privacy & Geofence Policy.
            startActivity(Intent(this@SettingsActivity, PrivacyPolicyActivity::class.java))
        }

        binding.btnNotifications.setOnClickListener {
            // Open Notifications.
            startActivity(Intent(this@SettingsActivity, NotificationsActivity::class.java))
        }

        binding.btnQrCode.setOnClickListener {
            // Open QR code.
            startActivity(Intent(this@SettingsActivity, QrCodeActivity::class.java))
        }

    }

    private fun profileApi() {

        val savedToken = Preferences.loadStringValue(
            this@SettingsActivity,
            Preferences.BearerToken,
            ""
        ).toString().trim()

        val PhotoUrl = Preferences.loadStringValue(
            this@SettingsActivity,
            Preferences.PhotoUrl,
            ""
        ).toString().trim()

        val Designation = Preferences.loadStringValue(
            this@SettingsActivity,
            Preferences.Designation,
            ""
        ).toString().trim()

        val employeeCode = Preferences.loadStringValue(
            this@SettingsActivity,
            Preferences.employeeCode,
            ""
        ).toString().trim()

        val siteName = Preferences.loadStringValue(
            this@SettingsActivity,
            Preferences.siteName,
            ""
        ).toString().trim()

        Glide.with(binding.imgInitials).load(PhotoUrl).error(R.drawable.ic_dashboard_profile).into(binding.imgInitials)
        binding.txtDesignation.text = Designation
        binding.txtEmployeeId.text = "ID: "+employeeCode
        binding.txtSite.text = siteName

        if (savedToken.isEmpty()) {
            ViewController.showToast(this@SettingsActivity, "Please login again")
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
                                this@SettingsActivity,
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
                            this@SettingsActivity,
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
                        this@SettingsActivity,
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
        val builder = AlertDialog.Builder(this@SettingsActivity)
        builder.setMessage("Are you sure you want to logout?")
        builder.setTitle("Alert!")
        builder.setCancelable(false)
        builder.setPositiveButton(
            "Yes"
        ) { dialog: DialogInterface?, which: Int ->
            Preferences.deleteSharedPreferences(this@SettingsActivity)
            startActivity(Intent(this@SettingsActivity, LoginActivity::class.java))
            this@SettingsActivity.finishAffinity()
        }
        builder.setNegativeButton(
            "No"
        ) { dialog: DialogInterface, which: Int ->
            dialog.cancel()
        }
        val alertDialog = builder.create()
        alertDialog.show()
    }

}