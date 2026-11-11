package com.arrv.arrvtracker.Activitys.Service

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.arrv.arrvtracker.Models.PaymentApiResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.databinding.ActivityCreatePaymentBinding
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.math.BigDecimal
import java.util.Locale

class PaymentCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreatePaymentBinding

    private var selectedType = "service"

    private var attachmentUri: Uri? = null
    private var attachmentName = ""
    private var attachmentSize = 0L

    private val maxFileSize = 10L * 1024 * 1024

    // --------------------------------
    // ATTACHMENT PICKER
    // --------------------------------

    private val attachmentPicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {

                val size = getFileSize(uri)

                if (size > maxFileSize) {

                    Toast.makeText(
                        this,
                        "File size must not exceed 10 MB",
                        Toast.LENGTH_LONG
                    ).show()

                    return@registerForActivityResult
                }

                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }

                attachmentUri = uri
                attachmentSize = size
                attachmentName = getFileName(uri)

                binding.tvAttachmentName.text = attachmentName

                binding.tvAttachmentSize.text =
                    if (size > 0) formatFileSize(size)
                    else "Size unavailable"

                binding.layoutSelectedFile.visibility = View.VISIBLE
            }
        }

    // --------------------------------
    // ON CREATE
    // --------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityCreatePaymentBinding.inflate(layoutInflater)

        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        setupForm()
        setupClicks()
    }

    // --------------------------------
    // FILE NAME
    // --------------------------------

    private fun getFileName(uri: Uri): String {

        var name = "Attachment"

        contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )?.use { cursor ->

            val index = cursor.getColumnIndex(
                OpenableColumns.DISPLAY_NAME
            )

            if (index >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(index) ?: name
            }
        }

        return name
    }

    // --------------------------------
    // FILE SIZE
    // --------------------------------

    private fun getFileSize(uri: Uri): Long {

        var size = 0L

        contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )?.use { cursor ->

            val index = cursor.getColumnIndex(
                OpenableColumns.SIZE
            )

            if (index >= 0 && cursor.moveToFirst()) {
                size = cursor.getLong(index)
            }
        }

        return size
    }

    // --------------------------------
    // FORMAT FILE SIZE
    // --------------------------------

    private fun formatFileSize(size: Long): String {

        return if (size >= 1024 * 1024) {

            String.format(
                Locale.getDefault(),
                "%.1f MB",
                size / (1024.0 * 1024.0)
            )

        } else {

            String.format(
                Locale.getDefault(),
                "%.1f KB",
                size / 1024.0
            )
        }
    }

    // --------------------------------
    // SETUP FORM
    // --------------------------------

    private fun setupForm() {

        selectedType = "service"

        updatePaymentTypeUI()

        binding.layoutSelectedFile.visibility = View.GONE

        binding.tvAmountValid.visibility = View.GONE

        binding.tvRemarksCount.text = "0 / 250 characters"

        // Remarks character counter

        binding.etRemarks.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    binding.tvRemarksCount.text =
                        "${s?.length ?: 0} / 250 characters"
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

        // Amount validation

        binding.etAmount.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    val amount = s.toString().toBigDecimalOrNull()

                    binding.tvAmountValid.visibility =
                        if (amount != null &&
                            amount > BigDecimal.ZERO
                        ) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )
    }

    // --------------------------------
    // SERVICE / PRODUCT UI
    // --------------------------------

    private fun updatePaymentTypeUI() {

        if (selectedType == "service") {

            binding.btnService.setBackgroundResource(
                R.drawable.bg_payment_primary
            )

            binding.btnService.setTextColor(
                android.graphics.Color.WHITE
            )

            binding.btnProduct.setBackgroundColor(
                android.graphics.Color.TRANSPARENT
            )

            binding.btnProduct.setTextColor(
                android.graphics.Color.parseColor("#464B5C")
            )

            binding.etScope.hint =
                "Please write service / work scope"

        } else {

            binding.btnProduct.setBackgroundResource(
                R.drawable.bg_payment_primary
            )

            binding.btnProduct.setTextColor(
                android.graphics.Color.WHITE
            )

            binding.btnService.setBackgroundColor(
                android.graphics.Color.TRANSPARENT
            )

            binding.btnService.setTextColor(
                android.graphics.Color.parseColor("#464B5C")
            )

            binding.etScope.hint =
                "Please write product description"
        }
    }

    // --------------------------------
    // SETUP CLICK EVENTS
    // --------------------------------

    private fun setupClicks() {

        // Back

        binding.btnBack.setOnClickListener {
            finish()
        }

        // Service

        binding.btnService.setOnClickListener {

            selectedType = "service"

            updatePaymentTypeUI()
        }

        // Product

        binding.btnProduct.setOnClickListener {

            selectedType = "product"

            updatePaymentTypeUI()
        }

        // Add ₹500

        binding.btnAdd500.setOnClickListener {
            addAmount(500)
        }

        // Add ₹1000

        binding.btnAdd1000.setOnClickListener {
            addAmount(1000)
        }

        // Add ₹5000

        binding.btnAdd5000.setOnClickListener {
            addAmount(5000)
        }

        // Reset amount

        binding.btnResetAmount.setOnClickListener {

            binding.etAmount.setText("")
        }

        // Choose attachment

        binding.btnChooseAttachment.setOnClickListener {

            attachmentPicker.launch(
                arrayOf(
                    "application/pdf",
                    "image/png",
                    "image/jpeg"
                )
            )
        }

        // Remove attachment

        binding.btnRemoveAttachment.setOnClickListener {

            attachmentUri = null
            attachmentName = ""
            attachmentSize = 0L

            binding.layoutSelectedFile.visibility = View.GONE

            binding.tvAttachmentName.text = ""
            binding.tvAttachmentSize.text = ""
        }

        // Submit payment

        binding.btnSubmitPayment.setOnClickListener {

            validateAndSubmit()
        }
    }

    // --------------------------------
    // ADD QUICK AMOUNT
    // --------------------------------

    private fun addAmount(value: Int) {

        val current = binding.etAmount.text.toString()
            .trim()
            .toBigDecimalOrNull() ?: BigDecimal.ZERO

        val updated = current.add(BigDecimal(value))

        binding.etAmount.setText(
            updated.stripTrailingZeros().toPlainString()
        )

        binding.etAmount.setSelection(
            binding.etAmount.text.length
        )
    }

    // --------------------------------
    // VALIDATION
    // --------------------------------

    private fun validateAndSubmit() {

        val type = selectedType

        val scope = binding.etScope.text.toString().trim()

        val amount = binding.etAmount.text.toString().trim()

        val remarks = binding.etRemarks.text.toString().trim()

        if (scope.isEmpty()) {

            binding.etScope.error =
                "Enter payment description"

            binding.etScope.requestFocus()

            return
        }

        val amountValue = amount.toBigDecimalOrNull()

        if (amountValue == null ||
            amountValue <= BigDecimal.ZERO
        ) {

            binding.etAmount.error =
                "Enter valid amount"

            binding.etAmount.requestFocus()

            return
        }

        if (remarks.length > 250) {

            Toast.makeText(
                this,
                "Remarks cannot exceed 250 characters",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (attachmentUri == null) {

            Toast.makeText(
                this,
                "Please attach tax invoice / bill slip",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        createPayment(
            type,
            scope,
            amount,
            remarks
        )
    }

    // --------------------------------
    // CREATE PAYMENT API
    // --------------------------------

    private fun createPayment(
        type: String,
        scope: String,
        amount: String,
        remarks: String
    ) {

        binding.progressBar.visibility = View.VISIBLE

        binding.btnSubmitPayment.isEnabled = false

        val token = Preferences.loadStringValue(
            this@PaymentCreateActivity,
            Preferences.BearerToken,
            ""
        ).toString().trim()

        if (token.isBlank()) {

            binding.progressBar.visibility = View.GONE
            binding.btnSubmitPayment.isEnabled = true

            Toast.makeText(
                this,
                "Session expired. Please login again.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val siteId = Preferences.loadStringValue(
            this@PaymentCreateActivity,
            Preferences.siteId,
            ""
        ).toString()

        val typeBody = type.toRequestBody(
            "text/plain".toMediaTypeOrNull()
        )

        val scopeBody = scope.toRequestBody(
            "text/plain".toMediaTypeOrNull()
        )

        val amountBody = amount.toRequestBody(
            "text/plain".toMediaTypeOrNull()
        )

        val remarksBody = remarks.toRequestBody(
            "text/plain".toMediaTypeOrNull()
        )

        val siteBody = siteId.toRequestBody(
            "text/plain".toMediaTypeOrNull()
        )

        var attachmentPart: MultipartBody.Part? = null

        try {

            val uri = attachmentUri
                ?: throw IllegalStateException("Attachment missing")

            val bytes = contentResolver
                .openInputStream(uri)
                ?.use { it.readBytes() }
                ?: throw IllegalStateException("Unable to read attachment")

            // Verify actual file size too

            if (bytes.size.toLong() > maxFileSize) {

                binding.progressBar.visibility = View.GONE
                binding.btnSubmitPayment.isEnabled = true

                Toast.makeText(
                    this,
                    "File size must not exceed 10 MB",
                    Toast.LENGTH_LONG
                ).show()

                return
            }

            val mimeType = contentResolver.getType(uri)
                ?: "application/octet-stream"

            val fileName = attachmentName.ifBlank {
                "payment_attachment"
            }

            val requestBody = bytes.toRequestBody(
                mimeType.toMediaTypeOrNull()
            )

            attachmentPart = MultipartBody.Part.createFormData(
                "attachment",
                fileName,
                requestBody
            )

        } catch (e: Exception) {

            binding.progressBar.visibility = View.GONE

            binding.btnSubmitPayment.isEnabled = true

            Toast.makeText(
                this,
                e.message ?: "Unable to read attachment",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        // Retrofit API

        RetrofitClient.apiInterface.createPaymentRequest(
            "Bearer $token",
            typeBody,
            scopeBody,
            amountBody,
            remarksBody,
            siteBody,
            attachmentPart
        ).enqueue(object : Callback<PaymentApiResponse> {

            override fun onResponse(
                call: Call<PaymentApiResponse>,
                response: Response<PaymentApiResponse>
            ) {

                binding.progressBar.visibility = View.GONE

                binding.btnSubmitPayment.isEnabled = true

                if (response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    Toast.makeText(
                        this@PaymentCreateActivity,
                        response.body()?.message
                            ?: "Payment request created successfully",
                        Toast.LENGTH_LONG
                    ).show()

                    setResult(RESULT_OK)

                    finish()

                } else {

                    val errorMessage = response.body()?.message
                        ?: response.errorBody()?.string()
                        ?: "Payment request failed (${response.code()})"

                    Toast.makeText(
                        this@PaymentCreateActivity,
                        errorMessage,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<PaymentApiResponse>,
                t: Throwable
            ) {

                binding.progressBar.visibility = View.GONE

                binding.btnSubmitPayment.isEnabled = true

                Toast.makeText(
                    this@PaymentCreateActivity,
                    t.message ?: "Network error",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }
}
