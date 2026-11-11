
package com.arrv.arrvtracker.Services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

import com.arrv.arrvtracker.Models.LocationTrackRequest
import com.arrv.arrvtracker.Models.LocationTrackResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Utils.Preferences

// Import your existing RetrofitClient here.
// Example: import com.arrv.arrvtracker.Network.RetrofitClient

import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationTrackingService : Service() {

    companion object {
        private const val TAG = "LocationTrackingService"
        private const val CHANNEL_ID = "location_tracking"
        private const val NOTIFICATION_ID = 1001

        // GPS updates every 5 seconds
        private const val LOCATION_INTERVAL = 5000L

        // API request every 1 minute
        private const val API_INTERVAL = 60000L

        // Retry GPS registration after failure
        private const val RETRY_INTERVAL = 10000L
    }

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    private val handler = Handler(Looper.getMainLooper())

    private var trackingStarted = false
    private var serviceDestroyed = false
    private var isApiRunning = false

    private var notificationCounter = 0

    private var latestLocation: Location? = null

    private val activeApiCalls =
        mutableSetOf<Call<LocationTrackResponse>>()

    // -----------------------------------------
    // Notification update every 5 seconds
    // -----------------------------------------

    private val notificationRunnable = object : Runnable {
        override fun run() {

            if (serviceDestroyed) return

            notificationCounter++

            updateTrackingNotification(latestLocation)

            handler.postDelayed(this, LOCATION_INTERVAL)
        }
    }

    // -----------------------------------------
    // Location API every 1 minute
    // -----------------------------------------

    private val apiRunnable = object : Runnable {
        override fun run() {

            if (serviceDestroyed) return

            if (!hasLocationPermission()) {
                Log.e(TAG, "Location permission revoked")
                updateTrackingNotification(null, "Location permission required")

                handler.postDelayed(this, API_INTERVAL)
                return
            }

            if (!isGpsEnabled()) {
                Log.e(TAG, "Device location is OFF")
                updateTrackingNotification(null, "Please enable device location")

                handler.postDelayed(this, API_INTERVAL)
                return
            }

            val location = latestLocation

            if (location != null) {
                Log.d(TAG, "Sending location to API")
                sendLocationToApi(location)
            } else {
                Log.d(TAG, "Waiting for first GPS location")
            }

            handler.postDelayed(this, API_INTERVAL)
        }
    }

    // -----------------------------------------
    // Service create
    // -----------------------------------------

    override fun onCreate() {
        super.onCreate()

        serviceDestroyed = false

        createNotificationChannel()

        Log.d(TAG, "Location service created")
    }

    // -----------------------------------------
    // Service start
    // -----------------------------------------

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (!hasLocationPermission()) {
            Log.e(TAG, "Location permission missing")
            stopSelf()
            return START_NOT_STICKY
        }

        try {

            serviceDestroyed = false


            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                createNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )

            if (!handler.hasCallbacks(notificationRunnable)) {
                notificationCounter = 0
                handler.post(notificationRunnable)
            }

            if (!handler.hasCallbacks(apiRunnable)) {
                handler.postDelayed(apiRunnable, API_INTERVAL)
            }

            if (!trackingStarted) {
                startLocationUpdates()
            }

            Log.d(TAG, "Foreground location service running")

        } catch (e: SecurityException) {

            Log.e(TAG, "Foreground service security error", e)

            trackingStarted = false
            stopSelf()

            return START_NOT_STICKY

        } catch (e: Exception) {

            Log.e(TAG, "Service initialization failed", e)

            trackingStarted = false
            stopSelf()

            return START_NOT_STICKY
        }

        return START_STICKY
    }

    // -----------------------------------------
    // Permission check
    // -----------------------------------------

    private fun hasLocationPermission(): Boolean {

        val finePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    // -----------------------------------------
    // Check GPS / Location enabled
    // -----------------------------------------

    private fun isGpsEnabled(): Boolean {

        return try {

            val locationManager =
                getSystemService(LOCATION_SERVICE) as LocationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                locationManager.isLocationEnabled
            } else {
                locationManager.isProviderEnabled(
                    LocationManager.GPS_PROVIDER
                ) || locationManager.isProviderEnabled(
                    LocationManager.NETWORK_PROVIDER
                )
            }

        } catch (e: Exception) {

            Log.e(TAG, "Unable to check location status", e)
            false
        }
    }

    // -----------------------------------------
    // Start GPS location updates
    // -----------------------------------------

    private fun startLocationUpdates() {

        if (serviceDestroyed) return

        if (!hasLocationPermission()) {
            Log.e(TAG, "Location permission missing")

            trackingStarted = false
            updateTrackingNotification(null, "Location permission required")
            stopSelf()

            return
        }

        if (!isGpsEnabled()) {
            Log.e(TAG, "Device location is disabled")
            updateTrackingNotification(null, "Please enable device location")

            scheduleLocationRetry()
            return
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_INTERVAL
        )
            .setMinUpdateIntervalMillis(LOCATION_INTERVAL)
            .setMinUpdateDistanceMeters(0f)
            .setWaitForAccurateLocation(false)
            .build()

        try {

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
                .addOnSuccessListener {

                    if (serviceDestroyed) {
                        fusedLocationClient.removeLocationUpdates(
                            locationCallback
                        )
                        return@addOnSuccessListener
                    }

                    trackingStarted = true

                    Log.d(
                        TAG,
                        "Location updates registered successfully"
                    )
                }
                .addOnFailureListener { exception ->

                    Log.e(
                        TAG,
                        "Location registration failed",
                        exception
                    )

                    trackingStarted = false
                    updateTrackingNotification(
                        latestLocation,
                        "Location update failed. Retrying..."
                    )

                    scheduleLocationRetry()
                }

        } catch (e: SecurityException) {

            Log.e(TAG, "Location permission error", e)

            trackingStarted = false
            updateTrackingNotification(null, "Location permission required")

            stopSelf()

        } catch (e: Exception) {

            Log.e(TAG, "Unable to start location updates", e)

            trackingStarted = false
            scheduleLocationRetry()
        }
    }

    // -----------------------------------------
    // Retry location updates
    // -----------------------------------------

    private fun scheduleLocationRetry() {

        if (serviceDestroyed) return

        handler.removeCallbacks(locationRetryRunnable)
        handler.postDelayed(locationRetryRunnable, RETRY_INTERVAL)
    }

    private val locationRetryRunnable = Runnable {

        if (!serviceDestroyed && !trackingStarted) {

            if (hasLocationPermission() && isGpsEnabled()) {
                Log.d(TAG, "Retrying location updates")
                startLocationUpdates()
            } else {
                updateTrackingNotification(
                    latestLocation,
                    "Waiting for location permission or GPS"
                )
                scheduleLocationRetry()
            }
        }
    }

    // -----------------------------------------
    // Receive GPS updates
    // -----------------------------------------

    private val locationCallback = object : LocationCallback() {

        override fun onLocationResult(result: LocationResult) {

            if (serviceDestroyed) return

            result.locations.forEach { location ->

                latestLocation = location

                Log.d(
                    TAG,
                    "Location received: ${location.latitude}, ${location.longitude}, accuracy=${location.accuracy}m"
                )

                updateTrackingNotification(location)
            }
        }
    }

    // -----------------------------------------
    // Send location to API
    // -----------------------------------------

    private fun sendLocationToApi(location: Location) {

        if (serviceDestroyed) return

        if (isApiRunning) {
            Log.d(TAG, "Previous location API request still running")
            return
        }

        if (!hasLocationPermission()) {
            Log.e(TAG, "Location permission missing")
            return
        }

        val bearerToken = Preferences.loadStringValue(
            applicationContext,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isBlank()) {
            Log.e(TAG, "Authentication token missing")
            return
        }

        val recordedAt = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            Locale.US
        ).format(Date())

        val isMockLocation = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        ) {
            location.isMock
        } else {
            @Suppress("DEPRECATION")
            location.isFromMockProvider
        }

        val request = LocationTrackRequest(
            latitude = location.latitude,
            longitude = location.longitude,
            isMockLocation = isMockLocation,
            recordedAt = recordedAt
        )

        Log.d(
            TAG,
            "Calling location API: ${location.latitude}, ${location.longitude}"
        )

        try {

            val apiCall = RetrofitClient.apiInterface.trackLocation(
                "Bearer $bearerToken",
                request
            )

            isApiRunning = true
            activeApiCalls.add(apiCall)

            apiCall.enqueue(object : Callback<LocationTrackResponse> {

                override fun onResponse(
                    call: Call<LocationTrackResponse>,
                    response: Response<LocationTrackResponse>
                ) {

                    activeApiCalls.remove(call)
                    isApiRunning = activeApiCalls.isNotEmpty()

                    if (serviceDestroyed) return

                    if (response.isSuccessful) {

                        Log.d(
                            TAG,
                            "Location API success: HTTP ${response.code()}"
                        )

                    } else {

                        val errorBody = try {
                            response.errorBody()?.string().orEmpty()
                        } catch (e: Exception) {
                            ""
                        }

                        Log.e(
                            TAG,
                            "Location API failed: HTTP ${response.code()} $errorBody"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<LocationTrackResponse>,
                    t: Throwable
                ) {

                    activeApiCalls.remove(call)
                    isApiRunning = activeApiCalls.isNotEmpty()

                    if (serviceDestroyed) return

                    Log.e(
                        TAG,
                        "Location API error: ${t.message}",
                        t
                    )
                }
            })

        } catch (e: Exception) {

            isApiRunning = false

            Log.e(TAG, "Location API exception", e)
        }
    }

    // -----------------------------------------
    // Update notification
    // -----------------------------------------

    private fun updateTrackingNotification(
        location: Location?,
        statusMessage: String? = null
    ) {

        if (serviceDestroyed) return

        val contentText = when {
            statusMessage != null -> statusMessage

            location != null -> {
                "Lat: ${location.latitude}, Lng: ${location.longitude} | Accuracy: ${location.accuracy.toInt()}m"
            }

            else -> {
                "Location tracking active | Updates: $notificationCounter"
            }
        }

        val notification = NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle("ARRV Tracker")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()

        val manager =
            getSystemService(NotificationManager::class.java)

        manager.notify(NOTIFICATION_ID, notification)
    }

    // -----------------------------------------
    // Create notification channel
    // -----------------------------------------

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "ARRV employee location tracking"
                setShowBadge(false)
            }

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }
    }

    // -----------------------------------------
    // Initial foreground notification
    // -----------------------------------------

    private fun createNotification(): Notification {

        return NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle("ARRV Tracker")
            .setContentText("Work location tracking is active")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
    }

    // -----------------------------------------
    // Stop service
    // -----------------------------------------

    override fun onDestroy() {

        Log.d(TAG, "Location service stopping")

        serviceDestroyed = true
        trackingStarted = false
        isApiRunning = false

        // Remove all scheduled tasks
        handler.removeCallbacks(notificationRunnable)
        handler.removeCallbacks(apiRunnable)
        handler.removeCallbacks(locationRetryRunnable)

        // Stop GPS updates
        try {
            fusedLocationClient.removeLocationUpdates(
                locationCallback
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error removing location updates", e)
        }

        // Cancel active API calls
        activeApiCalls.toList().forEach { call ->
            call.cancel()
        }

        activeApiCalls.clear()

        latestLocation = null

        // Remove foreground notification
        ServiceCompat.stopForeground(
            this,
            ServiceCompat.STOP_FOREGROUND_REMOVE
        )

        Log.d(TAG, "All location tracking stopped")

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
