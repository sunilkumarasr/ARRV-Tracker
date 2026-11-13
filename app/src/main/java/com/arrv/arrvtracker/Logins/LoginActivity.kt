package com.arrv.arrvtracker.Logins

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.arrv.arrvtracker.Models.SendOtpRequest
import com.arrv.arrvtracker.Models.SendOtpResponse
import com.arrv.arrvtracker.Services.LocationTrackingService
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityLoginBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()
        setupInsets()

        WindowInsetsControllerCompat(window, binding.root).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        //clear db
        Preferences.deleteSharedPreferences(this@LoginActivity)
        stopLocationTracking()

        binding.btnTogglePassword.setOnClickListener {
            passwordVisible = !passwordVisible

            binding.edtPassword.apply {
                transformationMethod = if (passwordVisible) {
                    HideReturnsTransformationMethod.getInstance()
                } else {
                    PasswordTransformationMethod.getInstance()
                }

                setSelection(text.length)
            }

            binding.btnTogglePassword.contentDescription =
                if (passwordVisible) "Hide password" else "Show password"
        }

        binding.btnSignIn.setOnClickListener {
            signIn()
        }

        binding.edtPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                signIn()
                true
            } else {
                false
            }
        }

        binding.txtForgotPassword.setOnClickListener {
            // Open your ForgotPasswordActivity here.
            Toast.makeText(
                this,
                "Connect your password recovery flow",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun signIn() {
        val email = binding.edtUsername.text.toString().trim()
//        val password = binding.edtPassword.text.toString()

        if (email.isEmpty()) {
            binding.edtUsername.error = "Enter Email"
            binding.edtUsername.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.edtUsername.error = "Enter a valid email address"
            binding.edtUsername.requestFocus()
            return
        }

//        if (password.isEmpty()) {
//            binding.edtPassword.error = "Enter password"
//            binding.edtPassword.requestFocus()
//            return
//        }

        val trustDevice = binding.chkTrustDevice.isChecked

        WindowInsetsControllerCompat(window, binding.root)
            .hide(WindowInsetsCompat.Type.ime())

        sendOtp()


    }

    private fun setupInsets() {
        val root = binding.root
        val left = root.paddingLeft
        val top = root.paddingTop
        val right = root.paddingRight
        val bottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())

            view.setPadding(
                left + bars.left,
                top + bars.top,
                right + bars.right,
                bottom + maxOf(bars.bottom, keyboard.bottom)
            )

            insets
        }

        ViewCompat.requestApplyInsets(root)
    }


    private fun sendOtp() {
        val apiInterface = RetrofitClient.apiInterface
        val sendOtpRequest = SendOtpRequest(binding.edtUsername.text.toString().trim())

        apiInterface.sendOtp(sendOtpRequest).enqueue(object : Callback<SendOtpResponse> {
            override fun onResponse(
                call: Call<SendOtpResponse>,
                response: Response<SendOtpResponse>
            ) {
                ViewController.hideLoading()
                val loginResponse = response.body()
                if (response.isSuccessful) {
                    if (loginResponse != null && loginResponse.success == true) {
                       // ViewController.showSnackBar(this@LoginActivity, "success please Login")
                        val intent = Intent(this@LoginActivity, OTPActivity::class.java)
                        intent.putExtra("email", binding.edtUsername.text.toString().trim())
                        startActivity(intent)
                    } else {
                        ViewController.showSnackBar(
                            this@LoginActivity,
                            loginResponse?.message.toString()
                        )
                    }
                } else {
                    ViewController.showSnackBar(this@LoginActivity, loginResponse?.message.toString())
                }
            }

            override fun onFailure(call: Call<SendOtpResponse>, t: Throwable) {
                ViewController.hideLoading()
                ViewController.showSnackBar(this@LoginActivity, "Try again: ${t.message}")
            }

        })

    }

    private fun stopLocationTracking() {
        try {
            val serviceIntent = Intent(
                this,
                LocationTrackingService::class.java
            )

            stopService(serviceIntent)

            Log.d("LocationService", "Tracking service stop requested")

        } catch (e: Exception) {
            Log.e("LocationService", "Unable to stop service", e)
        }
    }

}