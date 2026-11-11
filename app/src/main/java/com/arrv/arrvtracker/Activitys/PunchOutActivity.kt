package com.arrv.arrvtracker.Activitys

import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.arrv.arrvtracker.Services.LocationTrackingService
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityPunchOutBinding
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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider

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
import androidx.core.content.ContextCompat
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import com.arrv.arrvtracker.Models.PunchResponse
import java.io.FileOutputStream

class PunchOutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPunchOutBinding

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

        binding = ActivityPunchOutBinding.inflate(layoutInflater)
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

        previewView = PreviewView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )

            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }

        //camera
        binding.cameraContainer.addView(previewView, 0)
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
                binding.edtWorkPlan.error = "Enter today's work report"
                binding.edtWorkPlan.requestFocus()
                return@setOnClickListener
            }

            // Validate actual geofence and selfie verification results.
            // Then call your punch-in API with workPlan.
            punchOutApi()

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
                            this@PunchOutActivity,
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
                        this@PunchOutActivity,
                        "Selfie captured successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onError(exception: ImageCaptureException) {

                    file.delete()

                    Log.e("CameraX", "Selfie capture failed", exception)

                    Toast.makeText(
                        this@PunchOutActivity,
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


    private fun punchOutApi() {

        val bearerToken = Preferences.loadStringValue(
            applicationContext,
            Preferences.BearerToken,
            ""
        )

        val workPlan = binding.edtWorkPlan.text.toString().trim()

        // Backend requires minimum 5 characters
        if (workPlan.length < 5) {
            binding.edtWorkPlan.error =
                "Work report must be at least 5 characters"

            binding.edtWorkPlan.requestFocus()
            return
        }

        if (workPlan.length > 500) {
            binding.edtWorkPlan.error =
                "Work report cannot exceed 500 characters"
            return
        }

        if (!isGpsEnabled(this)) {
            ViewController.showToast(this, "Turn on your GPS")
            return
        }

        if (lat.isBlank() || longi.isBlank()) {
            ViewController.showToast(
                this,
                "Location coordinates not available"
            )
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


        val mockLocation = currentLocation?.let { location ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                location.isMock
            } else {
                @Suppress("DEPRECATION")
                location.isFromMockProvider
            }
        } ?: false

        val authorization = "Bearer $bearerToken"

        val textMediaType = "text/plain".toMediaType()

        val latBody = lat.toRequestBody(textMediaType)
        val longBody = longi.toRequestBody(textMediaType)
        val workPlanBody = workPlan.toRequestBody(textMediaType)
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

        ViewController.showLoading(this)

        RetrofitClient.apiInterface.punchOutApi(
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

                    Log.d("PunchOutAPI", "Response: $result")

                    if (result?.success == true) {

                        val apiMessage = result.message
                            ?.trim()
                            ?.takeIf { it.isNotEmpty() }
                            ?: "Punched out successfully"

                        ViewController.showToast(
                            this@PunchOutActivity,
                            apiMessage
                        )

                        // Log punch details
                        result.data?.let { data ->
                            Log.d("PunchOutAPI", "State: ${data.state}")
                            Log.d("PunchOutAPI", "Punch In: ${data.punchIn?.time}")
                            Log.d("PunchOutAPI", "Punch Out: ${data.punchOut?.time}")
                            Log.d("PunchOutAPI", "Duration: ${data.durationText}")
                            Log.d("PunchOutAPI", "Work Log: ${data.workLog}")
                        }

                        stopLocationTracking()

                        startActivity(
                            Intent(
                                this@PunchOutActivity,
                                DashBoardActivity::class.java
                            )
                        )

                        finish()

                    } else {

                        val apiMessage = result?.message
                            ?.trim()
                            ?.takeIf { it.isNotEmpty() }
                            ?: "Punch-out failed"

                        ViewController.showSnackBar(
                            this@PunchOutActivity,
                            apiMessage
                        )
                    }

                } else {

                    val errorText = response.errorBody()?.string().orEmpty()
                    Log.e(
                        "PunchOutAPI",
                        "HTTP ${response.code()}: $errorText"
                    )

                    val errorMessage = try {
                        org.json.JSONObject(errorText)
                            .optString("message", "Punch-out failed")
                    } catch (e: Exception) {
                        "Punch-out failed. Please try again."
                    }

                    ViewController.showSnackBar(
                        this@PunchOutActivity,
                        errorMessage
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
                    this@PunchOutActivity,
                    "Try again: ${t.message ?: "Network error"}"
                )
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