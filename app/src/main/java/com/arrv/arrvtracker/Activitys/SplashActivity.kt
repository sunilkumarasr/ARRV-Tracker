
package com.arrv.arrvtracker.Activitys

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.Toast

import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat

import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Services.LocationTrackingService
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    private val handler = Handler(Looper.getMainLooper())

    private var isLoggedIn = false

    // Location permission launcher
    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocation =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseLocation =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineLocation || coarseLocation) {
                requestNotificationPermission()
            } else {
                navigateToDashboard()
            }
        }

    // Notification permission launcher
    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            Log.d("SplashActivity", "Notification permission: $granted")

            // Continue tracking even if notification permission is denied.
            // Android still requires the foreground service notification.
//            startLocationTrackingService()
            navigateToDashboard()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        enableEdgeToEdge()


        methodRun()
    }

    private fun methodRun() {

        handler.postDelayed({

            val loginCheck = Preferences.loadStringValue(
                applicationContext,
                Preferences.LOGINCHECK,
                ""
            )

            isLoggedIn = loginCheck == "Login"

            if (isLoggedIn) {
                checkLocationPermission()
            } else {
                startActivity(
                    Intent(
                        this@SplashActivity,
                        LoginActivity::class.java
                    )
                )
                finish()
            }

        }, 3000)
    }

    // Check location permissions
    private fun checkLocationPermission() {

        val fineLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineLocation || coarseLocation) {
            requestNotificationPermission()
        } else {

            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Request notification permission on Android 13+
    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val notificationGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!notificationGranted) {

                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )

                return
            }
        }

//        startLocationTrackingService()
        navigateToDashboard()
    }

//    // Start foreground location service
//    private fun startLocationTrackingService() {
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//
//            val fineLocation = ContextCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) == PackageManager.PERMISSION_GRANTED
//
//            val coarseLocation = ContextCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_COARSE_LOCATION
//            ) == PackageManager.PERMISSION_GRANTED
//
//            if (!fineLocation && !coarseLocation) {
//                Log.e("SplashActivity", "Cannot start service: location permission missing")
//                return
//            }
//        }
//
//        try {
//
//            val serviceIntent = Intent(
//                this,
//                LocationTrackingService::class.java
//            )
//
//            ContextCompat.startForegroundService(
//                this,
//                serviceIntent
//            )
//
//            Log.d("SplashActivity", "Location service started")
//
//        } catch (e: Exception) {
//
//            Log.e(
//                "SplashActivity",
//                "Location service start failed",
//                e
//            )
//        }
//    }

    // Navigate to dashboard
    private fun navigateToDashboard() {

        startActivity(
            Intent(
                this@SplashActivity,
                DashBoardActivity::class.java
            )
        )

        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

}
