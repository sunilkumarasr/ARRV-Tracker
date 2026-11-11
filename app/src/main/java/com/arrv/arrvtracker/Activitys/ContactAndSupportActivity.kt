package com.arrv.arrvtracker.Activitys

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.arrv.arrvtracker.databinding.ActivitySupportBinding

class ContactAndSupportActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySupportBinding

    private var selectedPhoto: Uri? = null

    private val phoneNumber = "+919876543210"
    private val supportEmail = "support@arrvinfra.com"

    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            handlePhoto(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySupportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            val keyboard = insets.getInsets(
                WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                maxOf(bars.bottom, keyboard.bottom)
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)

        setupCategoryDropdown()
        setupClicks()
    }

    private fun setupCategoryDropdown() {
        val categories = listOf(
            "Site Punch-In / Geofence Error",
            "Attendance / Shift Issue",
            "Technical Support",
            "Safety / Site Incident",
            "HR / General Inquiry",
            "Other"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spinnerCategory.adapter = adapter
    }

    private fun setupClicks() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCall.setOnClickListener {
            openExternal(
                Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:$phoneNumber")
                )
            )
        }

        binding.btnEmergency.setOnClickListener {
            // Replace with your verified emergency number.
            openExternal(
                Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:18004252778")
                )
            )
        }

        binding.btnCopy.setOnClickListener {
            val clipboard = getSystemService(
                Context.CLIPBOARD_SERVICE
            ) as ClipboardManager

            clipboard.setPrimaryClip(
                ClipData.newPlainText("Support phone", phoneNumber)
            )

            toast("Phone number copied")
        }

        binding.btnEmail.setOnClickListener {
            openExternal(
                Intent(
                    Intent.ACTION_SENDTO,
                    Uri.parse("mailto:$supportEmail")
                ).apply {
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "ARRV Tracker Support"
                    )
                }
            )
        }

        binding.btnMaps.setOnClickListener {
            val address =
                "Royal IT Park, Tower B, Hitec City, Madhapur, Hyderabad"

            openExternal(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "geo:0,0?q=${Uri.encode(address)}"
                    )
                )
            )
        }

        binding.btnAttach.setOnClickListener {
            photoPicker.launch("image/*")
        }

        binding.btnSend.setOnClickListener {
            val message = binding.edtMessage.text
                ?.toString()
                ?.trim()
                .orEmpty()

            if (message.isEmpty()) {
                binding.edtMessage.error = "Please enter your message"
                binding.edtMessage.requestFocus()
                return@setOnClickListener
            }

            val category =
                binding.spinnerCategory.selectedItem.toString()

            /*
             * Connect your support API here:
             *
             * category = category
             * message = message
             * photoUri = selectedPhoto
             *
             * Read selectedPhoto through contentResolver;
             * a content URI is not a filesystem path.
             */

            toast("Support API needs to be connected")
        }
    }

    private fun handlePhoto(uri: Uri) {
        try {
            var fileName = "Selected site photo"
            var fileSize: Long? = null

            contentResolver.query(
                uri,
                arrayOf(
                    OpenableColumns.DISPLAY_NAME,
                    OpenableColumns.SIZE
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                    )
                    val sizeIndex = cursor.getColumnIndex(
                        OpenableColumns.SIZE
                    )

                    if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                        fileName = cursor.getString(nameIndex)
                    }

                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        fileSize = cursor.getLong(sizeIndex)
                    }
                }
            }

            val maxBytes = 10L * 1024 * 1024

            // Count bytes when the provider does not report a size.
            val actualSize = fileSize ?: run {
                var total = 0L

                val stream = contentResolver.openInputStream(uri)
                    ?: error("Unable to open photo")

                stream.use { input ->
                    val buffer = ByteArray(8192)

                    while (true) {
                        val count = input.read(buffer)
                        if (count == -1) break

                        total += count
                        if (total > maxBytes) break
                    }
                }

                total
            }

            if (actualSize > maxBytes) {
                toast("Please select a photo smaller than 10MB")
                return
            }

            selectedPhoto = uri
            binding.txtAttachment.text = fileName
            binding.txtAttachment.visibility = View.VISIBLE
            binding.btnAttach.text = "Change Site Photo"

        } catch (_: Exception) {
            toast("Unable to read the selected photo")
        }
    }

    private fun openExternal(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            toast("No compatible app found")
        }
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}