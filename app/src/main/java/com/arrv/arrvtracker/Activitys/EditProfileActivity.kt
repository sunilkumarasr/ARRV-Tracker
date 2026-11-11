package com.arrv.arrvtracker.Activitys

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.UpdateMobileRequest
import com.arrv.arrvtracker.Models.UpdateMobileResponse
import com.arrv.arrvtracker.Models.UploadPhotoResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.databinding.ActivityEditProfileBinding
import com.bumptech.glide.Glide
import java.io.File
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding

    private var selectedImageUri: Uri? = null



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor =
            ContextCompat.getColor(this, R.color.colorPrimary)

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
        }
        setupInsets()

        // Avoid including personal field values in automatic saved state.
        binding.edtFullName.isSaveEnabled = false
        binding.edtEmail.isSaveEnabled = false
        binding.edtMobile.isSaveEnabled = false
        binding.edtDesignation.isSaveEnabled = false

        loadProfile()

        selectedImageUri = savedInstanceState
            ?.getString("selected_photo")
            ?.let(Uri::parse)

        selectedImageUri?.let {
            binding.imgProfile.setImageURI(it)
        }

        // Restore unsaved text after a configuration change.
        savedInstanceState?.let { state ->
            binding.edtFullName.setText(state.getString("name"))
            binding.edtEmail.setText(state.getString("email"))
            binding.edtMobile.setText(state.getString("mobile"))
            binding.edtDesignation.setText(state.getString("designation"))
        }

        val employeeName = Preferences.loadStringValue(
            this@EditProfileActivity,
            Preferences.employeeName,
            ""
        ).toString().trim()
        val email = Preferences.loadStringValue(
            this@EditProfileActivity,
            Preferences.email,
            ""
        ).toString().trim()
        val phone = Preferences.loadStringValue(
            this@EditProfileActivity,
            Preferences.phone,
            ""
        ).toString().trim()
        val Designation = Preferences.loadStringValue(
            this@EditProfileActivity,
            Preferences.Designation,
            ""
        ).toString().trim()
        val PhotoUrl = Preferences.loadStringValue(
            this@EditProfileActivity,
            Preferences.PhotoUrl,
            ""
        ).toString().trim()
        binding.edtFullName.setText(employeeName.toString())
        binding.edtEmail.setText(email.toString())
        binding.edtMobile.setText(phone.toString())
        binding.edtDesignation.setText(Designation.toString())
        Glide.with(binding.imgProfile).load(PhotoUrl).error(R.drawable.ic_dashboard_profile).into(binding.imgProfile)


        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnChangePhoto.setOnClickListener {
            choosePhoto.launch(arrayOf("image/*"))
        }

        binding.btnSave.setOnClickListener {
            validateAndSave()
        }

        binding.edtDesignation.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                validateAndSave()
                true
            } else {
                false
            }
        }
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }

    private fun loadProfile() {
        binding.edtFullName.setText(
            intent.getStringExtra("full_name").orEmpty()
        )

        binding.edtEmail.setText(
            intent.getStringExtra("email").orEmpty()
        )

        binding.edtMobile.setText(
            intent.getStringExtra("mobile").orEmpty()
        )

        binding.edtDesignation.setText(
            intent.getStringExtra("designation").orEmpty()
        )
    }

    private fun validateAndSave() {

        binding.tilMobile.error = null


        val mobile = binding.edtMobile.text
            ?.toString()?.trim().orEmpty()


        when {

            !isValidPhone(mobile) -> {
                binding.tilMobile.error = "Enter a valid mobile number"
                binding.edtMobile.requestFocus()
            }

            else -> {
                WindowCompat.getInsetsController(
                    window,
                    binding.root
                ).hide(WindowInsetsCompat.Type.ime())

                currentFocus?.clearFocus()

                updateMobileNumberApi(
                    mobile = mobile,
                )
            }
        }
    }

    private fun isValidPhone(value: String): Boolean {
        // Basic format validation; use your API's country-specific rules.
        val normalized = value.replace(Regex("[\\s()\\-]"), "")

        return normalized.matches(
            Regex("^\\+?[0-9]{7,15}$")
        )
    }

    private fun updateMobileNumberApi(mobile: String) {


        if (mobile.length != 10 || !mobile.all { it.isDigit() }) {
            Toast.makeText(this, "Enter a valid 10-digit mobile number", Toast.LENGTH_SHORT).show()
            return
        }

        val token = Preferences.loadStringValue(
            this@EditProfileActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        val request = UpdateMobileRequest(phone = mobile)

        RetrofitClient.apiInterface.updateMobileNumber(
            "Bearer $token",
            request
        ).enqueue(object : Callback<UpdateMobileResponse> {

            override fun onResponse(
                call: Call<UpdateMobileResponse>,
                response: Response<UpdateMobileResponse>
            ) {
                if (response.isSuccessful && response.body()?.success == true) {

                    Toast.makeText(
                        this@EditProfileActivity,
                        response.body()?.message ?: "Mobile number updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(
                            this@EditProfileActivity,
                            DashBoardActivity::class.java
                        )
                    )

                } else {
                    Log.e("UPDATE_MOBILE", response.errorBody()?.string().orEmpty())

                    Toast.makeText(
                        this@EditProfileActivity,
                        "Mobile number update failed",
                        Toast.LENGTH_SHORT
                    ).show()

                }
            }

            override fun onFailure(
                call: Call<UpdateMobileResponse>,
                t: Throwable
            ) {
                Log.e("UPDATE_MOBILE", "API error", t)
                Toast.makeText(
                    this@EditProfileActivity,
                    t.message ?: "Network error",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }


    //upload image
    private val choosePhoto = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Temporary permission is sufficient for immediate upload.
            }

            selectedImageUri = uri
            binding.imgProfile.setImageURI(uri)

            uploadProfilePhoto(uri)
        }
    }
    private fun uriToFile(uri: Uri): File? {
        return try {
            val file = File(cacheDir, "profile_${System.currentTimeMillis()}.jpg")

            contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            file
        } catch (e: Exception) {
            Log.e("PROFILE_PHOTO", "Uri conversion failed", e)
            null
        }
    }
    private fun uploadProfilePhoto(uri: Uri) {

        val file = uriToFile(uri)

        if (file == null || !file.exists() || file.length() == 0L) {
            Toast.makeText(this, "Unable to read selected photo", Toast.LENGTH_SHORT).show()
            return
        }

        if (file.length() > 2 * 1024 * 1024) {
            file.delete()
            Toast.makeText(this, "Photo size must not exceed 2 MB", Toast.LENGTH_SHORT).show()
            return
        }

        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"

        val requestBody = file.asRequestBody(mimeType.toMediaType())

        val photoPart = MultipartBody.Part.createFormData(
            "photo",
            file.name,
            requestBody
        )

        val token = Preferences.loadStringValue(
            this@EditProfileActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        RetrofitClient.apiInterface.uploadProfilePhoto(
            "Bearer $token",
            photoPart
        ).enqueue(object : Callback<UploadPhotoResponse> {

            override fun onResponse(
                call: Call<UploadPhotoResponse>,
                response: Response<UploadPhotoResponse>
            ) {
                if (response.isSuccessful && response.body()?.success == true) {

                    val photoUrl = response.body()?.data?.photoUrl

                    Preferences.saveStringValue(
                        this@EditProfileActivity,
                        Preferences.PhotoUrl,
                        photoUrl.toString()
                    )
                    Toast.makeText(
                        this@EditProfileActivity,
                        response.body()?.message ?: "Photo updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    Log.d("PROFILE_PHOTO", "Photo URL: $photoUrl")

                } else {
                    Log.e("PROFILE_PHOTO", "Error: ${response.errorBody()?.string()}")
                    Toast.makeText(
                        this@EditProfileActivity,
                        "Photo upload failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<UploadPhotoResponse>, t: Throwable) {
                Log.e("PROFILE_PHOTO", "Upload failed", t)
                Toast.makeText(
                    this@EditProfileActivity,
                    t.message ?: "Network error",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

}