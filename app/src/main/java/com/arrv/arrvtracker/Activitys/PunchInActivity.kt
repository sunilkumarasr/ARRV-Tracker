package com.arrv.arrvtracker.Activitys

import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.PunchInResponse
import com.arrv.arrvtracker.Services.LocationTrackingService
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityPunchInBinding
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.util.UUID

import android.Manifest
import android.content.pm.PackageManager
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import com.arrv.arrvtracker.Models.PunchResponse
import java.io.FileOutputStream

class PunchInActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPunchInBinding

    var lat: String = "16.752859"
    var longi: String = "81.686236"

    private var selectedImageUri: Uri? = null
    private var currentLocation: Location? = null


    private var cameraImageUri: Uri? = null
    private lateinit var previewView: PreviewView

    private var imageCapture: ImageCapture? = null
    private var selfieFile: File? = null

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            if (success) {

                selectedImageUri = cameraImageUri

                binding.imgSelfie.setImageURI(cameraImageUri)
                binding.imgSelfie.visibility = android.view.View.VISIBLE
                binding.cameraPlaceholder.visibility = android.view.View.GONE

                Log.d("SELFIE", "Selfie captured: ${selfieFile?.absolutePath}")

                ViewController.showToast(this, "Selfie captured successfully")

            } else {

                selfieFile?.delete()
                selfieFile = null
                cameraImageUri = null

                ViewController.showToast(this, "Selfie capture cancelled")
            }
        }

    private val cameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                startCamera()
            } else {
                Toast.makeText(
                    this,
                    "Camera permission is required to capture selfie",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPunchInBinding.inflate(layoutInflater)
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

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Camera initialization
        previewView = PreviewView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )

            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }

        binding.cameraContainer.removeAllViews()
        binding.cameraContainer.addView(previewView)

        binding.imgSelfie.visibility = View.GONE
        binding.cameraContainer.visibility = View.VISIBLE
        binding.cameraPlaceholder.visibility = View.GONE

        checkCameraPermission()

        binding.btnRetakeSelfie.setOnClickListener {

            if (selfieFile != null) {
                // Retake selfie
                selfieFile?.delete()
                selfieFile = null

                binding.imgSelfie.visibility = View.GONE
                binding.cameraContainer.visibility = View.VISIBLE
                binding.imgSelfy.visibility = View.VISIBLE

                binding.btnRetakeSelfie.text = "Capture Selfie"

                startCamera()

            } else {
                captureSelfie()
            }
        }

        binding.btnSiteWorkPlan.setOnClickListener {
            binding.edtWorkPlan.requestFocus()
        }

        binding.btnConfirmPunch.setOnClickListener {
            val workPlan = binding.edtWorkPlan.text
                .toString()
                .trim()

            if (workPlan.isEmpty()) {
                binding.edtWorkPlan.error = "Enter today's work plan"
                binding.edtWorkPlan.requestFocus()
                return@setOnClickListener
            }

            // Validate actual geofence and selfie verification results.
            // Then call your punch-in API with workPlan.
            punchInApi()



        }
    }
    //camera
    private fun checkCameraPermission() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            cameraPermissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }
    private fun startCamera() {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            try {

                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(
                        ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                    )
                    .build()

                val cameraSelector =
                    CameraSelector.DEFAULT_FRONT_CAMERA

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture
                )

                Log.d("CameraX", "Front camera started")

            } catch (e: Exception) {

                Log.e("CameraX", "Camera initialization failed", e)

                Toast.makeText(
                    this,
                    "Unable to start front camera",
                    Toast.LENGTH_SHORT
                ).show()
            }

        }, ContextCompat.getMainExecutor(this))
    }
    private fun captureSelfie() {

        val capture = imageCapture

        if (capture == null) {
            Toast.makeText(this, "Camera is not ready", Toast.LENGTH_SHORT).show()
            return
        }

        val file = File(
            cacheDir,
            "selfie_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions =
            ImageCapture.OutputFileOptions.Builder(file).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),

            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults: ImageCapture.OutputFileResults
                ) {

                    val flippedFile = flipSelfieImage(file)

                    if (flippedFile == null) {

                        file.delete()

                        Toast.makeText(
                            this@PunchInActivity,
                            "Unable to process selfie",
                            Toast.LENGTH_SHORT
                        ).show()

                        return
                    }

                    selfieFile = flippedFile

                    binding.imgSelfie.setImageURI(
                        Uri.fromFile(flippedFile)
                    )

                    binding.imgSelfie.visibility = View.VISIBLE
                    binding.cameraContainer.visibility = View.GONE
                    binding.cameraPlaceholder.visibility = View.GONE
                    binding.imgSelfy.visibility = View.GONE

                    binding.btnRetakeSelfie.text = "Retake Selfie"

                    Log.d("SELFIE", "Upload file: ${flippedFile.absolutePath}")
                    Log.d("SELFIE", "Upload size: ${flippedFile.length()}")

                    Toast.makeText(
                        this@PunchInActivity,
                        "Selfie captured successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onError(exception: ImageCaptureException) {

                    file.delete()

                    Log.e("CameraX", "Selfie capture failed", exception)

                    Toast.makeText(
                        this@PunchInActivity,
                        "Selfie capture failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    private fun flipSelfieImage(sourceFile: File): File? {

        var originalBitmap: Bitmap? = null
        var flippedBitmap: Bitmap? = null

        return try {

            originalBitmap = BitmapFactory.decodeFile(sourceFile.absolutePath)
                ?: return null

            val matrix = Matrix().apply {
                preScale(-1f, 1f)
            }

            flippedBitmap = Bitmap.createBitmap(
                originalBitmap,
                0,
                0,
                originalBitmap.width,
                originalBitmap.height,
                matrix,
                true
            )

            val outputFile = File(
                cacheDir,
                "punchin_selfie_${System.currentTimeMillis()}.jpg"
            )

            val compressed = FileOutputStream(outputFile).use { output ->
                flippedBitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    85,
                    output
                )
            }

            if (!compressed || !outputFile.exists() ||
                outputFile.length() == 0L
            ) {
                outputFile.delete()
                return null
            }

            Log.d("SELFIE", "JPEG created: ${outputFile.absolutePath}")
            Log.d("SELFIE", "JPEG size: ${outputFile.length()}")


            outputFile

        } catch (e: Exception) {

            Log.e("SELFIE", "Image processing failed", e)
            null

        } finally {
            originalBitmap?.recycle()
            flippedBitmap?.recycle()
        }
    }


    private fun punchInApi() {
        val BearerToken = Preferences.loadStringValue(applicationContext, Preferences.BearerToken, "")

        val workPlan = binding.edtWorkPlan.text.toString().trim()

        // Validate work plan
        if (workPlan.length < 3) {
            ViewController.showToast(
                applicationContext,
                "Work plan must be at least 3 characters"
            )
            return
        }

        if (workPlan.length > 500) {
            ViewController.showToast(
                applicationContext,
                "Work plan cannot exceed 500 characters"
            )
            return
        }

        // Validate GPS
        if (!isGpsEnabled(this)) {
            ViewController.showToast(applicationContext, "Turn on your GPS")
            return
        }

        if (lat.isEmpty()) {
            ViewController.showToast(applicationContext, "Location latitude not available")
            return
        }

        if (longi.isEmpty()) {
            ViewController.showToast(applicationContext, "Location longitude not available")
            return
        }


        val file = selfieFile

        if (file == null || !file.exists() || file.length() == 0L) {
            Toast.makeText(
                this,
                "Please capture selfie again",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

// Verify that the image can actually be decoded
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(file.absolutePath, options)

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            Toast.makeText(
                this,
                "Invalid selfie. Please capture again",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Log.d("SELFIE_UPLOAD", "File: ${file.name}")
        Log.d("SELFIE_UPLOAD", "Size: ${file.length()} bytes")
        Log.d("SELFIE_UPLOAD", "Width: ${options.outWidth}")
        Log.d("SELFIE_UPLOAD", "Height: ${options.outHeight}")



        // Detect mock location
        val mockLocation = currentLocation?.let { location ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                location.isMock
            } else {
                @Suppress("DEPRECATION")
                location.isFromMockProvider
            }
        } ?: false


        val authorization = "Bearer $BearerToken"

        val mockLocationValue = mockLocation.toString()


        Log.e("mockLocationValue_",mockLocationValue)
        // Prepare multipart request
        val mediaType = "text/plain".toMediaType()

        val latBody = lat.toRequestBody(mediaType)
        val longBody = longi.toRequestBody(mediaType)
        val workPlanBody = workPlan.toRequestBody(mediaType)
        val mockLocationBody = mockLocationValue.toRequestBody("text/plain".toMediaType())
        val imageRequestBody = file.asRequestBody(
            "image/jpeg".toMediaType()
        )

        val imagePart = MultipartBody.Part.createFormData(
            "selfie",
            "selfie.jpg",
            imageRequestBody
        )

        Log.d("PUNCH_OUT", "Latitude: $lat")
        Log.d("PUNCH_OUT", "Longitude: $longi")
        Log.d("PUNCH_OUT", "Work log length: ${workPlan.length}")
        Log.d("PUNCH_OUT", "Mock location: $mockLocation")
        Log.d("PUNCH_OUT", "Selfie exists: ${file.exists()}")
        Log.d("PUNCH_OUT", "Selfie size: ${file.length()}")
        Log.d("PUNCH_OUT", "Selfie MIME: image/jpeg")


        ViewController.showLoading(this@PunchInActivity)


        RetrofitClient.apiInterface.punchInApi(
            authorization,
            latBody,
            longBody,
            workPlanBody,
            imagePart
        ).enqueue(object : Callback<PunchResponse> {

            override fun onResponse(
                call: Call<PunchResponse>,
                response: Response<PunchResponse>
            ) {

                ViewController.hideLoading()

                if (response.isSuccessful) {

                    val result = response.body()

                    Log.d(
                        "PunchOutAPI",
                        "HTTP ${response.code()}, response: $result"
                    )

                    if (result?.success == true) {

                        val message = result.message
                            ?: "Punched out successfully"

                        val punchData = result.data

                        val punchInTime =
                            punchData?.punchIn?.time ?: "-"

                        val punchOutTime =
                            punchData?.punchOut?.time ?: "-"

                        val duration =
                            punchData?.durationText ?: "-"

                        val workLog =
                            punchData?.workLog ?: "-"

                        ViewController.showToast(
                            this@PunchInActivity,
                            message.trim()
                        )

                        Log.d("PunchOutAPI", "State: ${punchData?.state}")
                        Log.d("PunchOutAPI", "Punch In: $punchInTime")
                        Log.d("PunchOutAPI", "Punch Out: $punchOutTime")
                        Log.d("PunchOutAPI", "Duration: $duration")
                        Log.d("PunchOutAPI", "Work Log: $workLog")

                        startLocationTracking()

                        val intent = Intent(
                            this@PunchInActivity,
                            DashBoardActivity::class.java
                        )

                        startActivity(intent)
                        finish()

                    } else {

                        ViewController.showSnackBar(
                            this@PunchInActivity,
                            result?.message ?: "Punch-out failed"
                        )
                    }

                } else {

                    val errorText =
                        response.errorBody()?.string().orEmpty()

                    Log.e(
                        "PunchOutAPI",
                        "HTTP ${response.code()}: $errorText"
                    )

                    val errorMessage = try {
                        org.json.JSONObject(errorText)
                            .optString(
                                "message",
                                "Punch-out failed"
                            )
                    } catch (e: Exception) {
                        "Punch-out failed: HTTP ${response.code()}"
                    }

                    ViewController.showSnackBar(
                        this@PunchInActivity,
                        if (response.code() == 401) {
                            "Session expired. Please log in again."
                        } else {
                            errorMessage
                        }
                    )
                }
            }

            override fun onFailure(
                call: Call<PunchResponse>,
                t: Throwable
            ) {

                ViewController.hideLoading()

                Log.e("PunchOutAPI", "API failure", t)

                ViewController.showSnackBar(
                    this@PunchInActivity,
                    "Try again: ${t.message}"
                )
            }
        })

    }


    private fun startLocationTracking() {

        val finePermission =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        // High accuracy tracking requires precise location
        if (!finePermission) {

            Toast.makeText(
                this,
                "Please allow precise location permission",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val locationManager =
            getSystemService(LOCATION_SERVICE) as LocationManager

        if (!locationManager.isLocationEnabled) {

            Toast.makeText(
                this,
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
                this,
                LocationTrackingService::class.java
            )

            ContextCompat.startForegroundService(
                this,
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
                this,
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
                this,
                "Service error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return

            selectedImageUri = uri
            binding.imgSelfy.setImageURI(uri)
        }
    }

    fun isGpsEnabled(context: Context): Boolean {
        val locationManager =
            context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }


}