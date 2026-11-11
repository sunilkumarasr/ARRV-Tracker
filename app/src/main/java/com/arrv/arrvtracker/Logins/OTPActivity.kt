package com.arrv.arrvtracker.Logins

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.doAfterTextChanged
import com.arrv.arrvtracker.Activitys.DashBoardActivity
import com.arrv.arrvtracker.Models.SendOtpRequest
import com.arrv.arrvtracker.Models.SendOtpResponse
import com.arrv.arrvtracker.Models.VerifyOtpRequest
import com.arrv.arrvtracker.Models.VerifyOtpResponse
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityOtpactivityBinding
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class OTPActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpactivityBinding
    private var resendTimer: CountDownTimer? = null
    private var resendAvailableAt = 0L

    private var email: String = ""
    private var fcmToken: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityOtpactivityBinding.inflate(layoutInflater)
        setContentView(binding.root)


        supportActionBar?.hide()
        setupInsets()

        WindowInsetsControllerCompat(window, binding.root).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }
        email = intent.getStringExtra("email").toString()

        binding.txtEmail.text = "Sent to $email  ✎"

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.edtOtp.doAfterTextChanged {
            updateOtpBoxes()
        }

        binding.edtOtp.setOnFocusChangeListener { _, _ ->
            updateOtpBoxes()
        }

        binding.edtOtp.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                verifyOtp()
                true
            } else {
                false
            }
        }

        binding.btnVerify.setOnClickListener {
            verifyOtp()
        }

        binding.btnResend.setOnClickListener {
            // Call your resend API here.
            // On success, call onOtpResent().
            onOtpResent()
            sendOtp()
        }

        val contactText = "Didn't receive code? Contact Site Supervisor"
        binding.txtContact.text = SpannableString(contactText).apply {
            setSpan(
                ForegroundColorSpan(Color.parseColor("#5543FF")),
                contactText.indexOf("Contact"),
                contactText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        binding.txtContact.setOnClickListener {
            // Open your supervisor contact screen here.
            Toast.makeText(
                this,
                "Connect your supervisor contact",
                Toast.LENGTH_SHORT
            ).show()
        }

        resendAvailableAt = savedInstanceState?.getLong("resend_at")
            ?: (System.currentTimeMillis() + 30_000L)

// Fetch the token safely without duplication
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.e("FCM_TOKEN", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            // Get the new FCM registration token
            fcmToken = task.result.toString()

            // Log or save token
            Log.d("FCM_TOKEN", "FCM Token: $fcmToken")
        }

        startResendCountdown()
        updateOtpBoxes()
    }

    private fun updateOtpBoxes() {
        val code = binding.edtOtp.text.toString()

        val boxes = listOf(
            binding.otp1,
            binding.otp2,
            binding.otp3,
            binding.otp4,
            binding.otp5,
            binding.otp6
        )

        boxes.forEachIndexed { index, box ->
            val filled = index < code.length

            box.text = if (filled) code[index].toString() else "·"
            box.setTextColor(
                Color.parseColor(if (filled) "#202C42" else "#CBD5E3")
            )

            box.isSelected = filled
            box.isActivated =
                binding.edtOtp.hasFocus() && index == code.length
        }
    }

    private fun sendOtp() {
        val apiInterface = RetrofitClient.apiInterface
        val sendOtpRequest = SendOtpRequest(email)

        apiInterface.sendOtp(sendOtpRequest).enqueue(object : Callback<SendOtpResponse> {
            override fun onResponse(
                call: Call<SendOtpResponse>,
                response: Response<SendOtpResponse>
            ) {
                ViewController.hideLoading()
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null && loginResponse.success == true) {
                         ViewController.showSnackBar(this@OTPActivity, "success")
                    }else{
                        ViewController.showSnackBar(this@OTPActivity, loginResponse?.message.toString())
                    }
                }
            }

            override fun onFailure(call: Call<SendOtpResponse>, t: Throwable) {
                ViewController.hideLoading()
                ViewController.showSnackBar(this@OTPActivity, "Try again: ${t.message}")
            }

        })

    }

    private fun verifyOtp() {
        val otp = binding.edtOtp.text.toString()

        if (!otp.matches(Regex("[0-9]{6}"))) {

            ViewController.showSnackBar(this@OTPActivity, "Enter the complete 6-digit code")

            binding.edtOtp.requestFocus()

            WindowInsetsControllerCompat(window, binding.root)
                .show(WindowInsetsCompat.Type.ime())

            return
        }

        WindowInsetsControllerCompat(window, binding.root)
            .hide(WindowInsetsCompat.Type.ime())

        // Call your verification API here.
        // Navigate only after successful server verification.
         verifyOtpApi(otp)


    }

    private fun verifyOtpApi(otp: String) {

        val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"

        val apiInterface = RetrofitClient.apiInterface
        val verifyOtpRequest = VerifyOtpRequest(email, otp, deviceName, fcmToken, "android")

        apiInterface.verifyOtpApi(verifyOtpRequest).enqueue(object : Callback<VerifyOtpResponse> {
            override fun onResponse(
                call: Call<VerifyOtpResponse>,
                response: Response<VerifyOtpResponse>
            ) {
                ViewController.hideLoading()
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null && loginResponse.success == true) {
                        //ViewController.showSnackBar(this@OTPActivity, "success")
                        val token = loginResponse.data?.token
                        val employee = loginResponse.data?.employee

                        val employeeId = employee?.id
                        val employeeName = employee?.name
                        val employeeCode = employee?.employeeCode
                        val siteName = employee?.site?.name
                        val shiftName = employee?.shift?.name

                        Preferences.saveStringValue(
                            applicationContext,
                            Preferences.BearerToken,
                            token.toString()
                        )
                        Preferences.saveStringValue(
                            applicationContext,
                            Preferences.employeeId,
                            employeeId.toString()
                        )
                        Preferences.saveStringValue(
                            applicationContext,
                            Preferences.employeeName,
                            employeeName.toString()
                        )
                        Preferences.saveStringValue(
                            applicationContext,
                            Preferences.employeeCode,
                            employeeCode.toString()
                        )
                        Preferences.saveStringValue(
                            applicationContext,
                            Preferences.siteName,
                            siteName.toString()
                        )
                        Preferences.saveStringValue(
                            applicationContext,
                            Preferences.shiftName,
                            shiftName.toString()
                        )

                        startActivity(Intent(this@OTPActivity, DashBoardActivity::class.java))
                        finish()
                    } else {
                        ViewController.showSnackBar(
                            this@OTPActivity,
                            loginResponse?.message.toString()
                        )
                    }
                } else {
                    ViewController.showSnackBar(this@OTPActivity, "Error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<VerifyOtpResponse>, t: Throwable) {
                ViewController.hideLoading()
                ViewController.showSnackBar(this@OTPActivity, "Try again: ${t.message}")
            }

        })

    }

    private fun onOtpResent() {
        binding.edtOtp.text?.clear()
        resendAvailableAt = System.currentTimeMillis() + 30_000L
        startResendCountdown()
    }

    private fun startResendCountdown() {
        resendTimer?.cancel()

        val remaining = resendAvailableAt - System.currentTimeMillis()

        if (remaining <= 0L) {
            enableResend()
            return
        }

        binding.btnResend.isEnabled = false
        binding.btnResend.setTextColor(Color.parseColor("#92A2BC"))
        updateTimerText(remaining)

        resendTimer = object : CountDownTimer(remaining, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                updateTimerText(millisUntilFinished)
            }

            override fun onFinish() {
                enableResend()
            }
        }.start()
    }

    private fun updateTimerText(remaining: Long) {
        val seconds = (remaining + 999L) / 1_000L

        binding.txtTimer.text = String.format(
            Locale.US,
            "Resend OTP in %02d:%02d",
            seconds / 60,
            seconds % 60
        )
    }

    private fun enableResend() {
        binding.txtTimer.text = "You can resend the code now"
        binding.btnResend.isEnabled = true
        binding.btnResend.setTextColor(Color.parseColor("#5543FF"))
    }

    private fun setupInsets() {
        val root = binding.root

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                maxOf(bars.bottom, keyboard.bottom)
            )

            insets
        }

        ViewCompat.requestApplyInsets(root)
    }


    override fun onDestroy() {
        resendTimer?.cancel()
        super.onDestroy()
    }

}