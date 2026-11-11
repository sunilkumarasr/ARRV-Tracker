package com.arrv.arrvtracker.Activitys.Service

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.arrv.arrvtracker.Activitys.DashBoardActivity
import com.arrv.arrvtracker.Models.LeaveApplyResponse
import com.arrv.arrvtracker.Models.LeaveDropdownItem
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class ApplyForLeaveActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var spLeaveType: Spinner
    private lateinit var spReliever: Spinner

    private lateinit var edtFromDate: EditText
    private lateinit var edtToDate: EditText
    private lateinit var edtReason: EditText

    private lateinit var txtTotalDays: TextView
    private lateinit var txtCasual: TextView
    private lateinit var txtSick: TextView
    private lateinit var txtAttachment: TextView
    private lateinit var btnChooseFile: TextView
    private lateinit var btnSubmitLeave: TextView

    private val leaveTypes = mutableListOf<LeaveDropdownItem>()
    private val relievers = mutableListOf<LeaveDropdownItem>()

    private var selectedFileUri: Uri? = null
    private var totalDays = 0
    private var isSubmitting = false

    private val dateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    private val filePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->

            if (uri != null) {
                selectedFileUri = uri

                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }

                txtAttachment.text = getFileName(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_apply_for_leave)

        val root = findViewById<View>(R.id.main)

        val left = root.paddingLeft
        val top = root.paddingTop
        val right = root.paddingRight
        val bottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) {
                view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(
                left = left + bars.left,
                top = top + bars.top,
                right = right + bars.right,
                bottom = bottom + bars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(root)

        initViews()
        setupListeners()
        loadDropdowns()
    }

    private fun initViews() {


        btnBack = findViewById(R.id.btnBack)
        txtCasual = findViewById(R.id.txtCasual)
        txtSick = findViewById(R.id.txtSick)
        spLeaveType = findViewById(R.id.spLeaveType)
        spReliever = findViewById(R.id.spReliever)

        edtFromDate = findViewById(R.id.edtFromDate)
        edtToDate = findViewById(R.id.edtToDate)
        edtReason = findViewById(R.id.edtReason)

        txtTotalDays = findViewById(R.id.txtTotalDays)
        txtAttachment = findViewById(R.id.txtAttachment)

        btnChooseFile = findViewById(R.id.btnChooseFile)
        btnSubmitLeave = findViewById(R.id.btnSubmitLeave)


        val CasualLeaves = intent.getStringExtra("CasualLeaves") ?: ""
        val SickLeaves = intent.getStringExtra("SickLeaves") ?: ""
        txtCasual.text = CasualLeaves+" left"
        txtSick.text = SickLeaves+" left"
    }

    private fun setupListeners() {

        btnBack.setOnClickListener {
            finish()
        }

        edtFromDate.setOnClickListener {
            showDatePicker(edtFromDate)
        }

        edtToDate.setOnClickListener {
            showDatePicker(edtToDate)
        }

        btnChooseFile.setOnClickListener {
            filePicker.launch(
                arrayOf("image/*", "application/pdf")
            )
        }

        btnSubmitLeave.setOnClickListener {
            validateAndSubmit()
        }
    }

    // GET LEAVE TYPES AND RELIEVERS
    private fun loadDropdowns() {

        val token = getBearerToken().trim()

        if (token.isEmpty()) {
            ViewController.showToast(this, "Please login again")
            finish()
            return
        }

        val bearerToken = if (token.startsWith("Bearer ")) {
            token
        } else {
            "Bearer $token"
        }

        loadLeaveTypes(bearerToken)
        loadRelievers(bearerToken)
    }

    private fun loadLeaveTypes(token: String) {

        RetrofitClient.apiInterface
            .getLeaveSummary(token)
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {

                    if (response.isSuccessful) {

                        try {
                            val jsonString = response.body()?.string()
                                ?: return

                            val root = JSONObject(jsonString)

                            if (!root.optBoolean("success")) {
                                ViewController.showToast(
                                    this@ApplyForLeaveActivity,
                                    root.optString("message", "Unable to load leave types")
                                )
                                return
                            }

                            val data = root.optJSONObject("data")
                            val balances = data?.optJSONArray("balances")

                            leaveTypes.clear()

                            leaveTypes.add(
                                LeaveDropdownItem("", "Select Leave Type")
                            )

                            if (balances != null) {

                                for (i in 0 until balances.length()) {

                                    val item = balances.optJSONObject(i)
                                        ?: continue

                                    val id = item.optString("leave_type_id")
                                    val name = item.optString("name")

                                    if (id.isNotBlank() && name.isNotBlank()) {

                                        leaveTypes.add(
                                            LeaveDropdownItem(id, name)
                                        )
                                    }
                                }
                            }

                            setSpinnerAdapter(spLeaveType, leaveTypes)

                            if (leaveTypes.size == 1) {
                                ViewController.showToast(
                                    this@ApplyForLeaveActivity,
                                    "No leave types found"
                                )
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()

                            ViewController.showToast(
                                this@ApplyForLeaveActivity,
                                "Unable to parse leave types"
                            )
                        }

                    } else {

                        ViewController.showToast(
                            this@ApplyForLeaveActivity,
                            "Leave types failed: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ResponseBody>,
                    t: Throwable
                ) {
                    ViewController.showToast(
                        this@ApplyForLeaveActivity,
                        t.localizedMessage ?: "Leave types API failed"
                    )
                }
            })
    }


    private fun loadRelievers(token: String) {

        RetrofitClient.apiInterface
            .getLeaveRelievers(token)
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {

                    if (response.isSuccessful) {

                        try {

                            val json = response.body()?.string()

                            val items = parseDropdownItems(
                                json,
                                listOf(
                                    "relievers",
                                    "employees",
                                    "users",
                                    "data"
                                ),
                                listOf(
                                    "reliever_id",
                                    "employee_id",
                                    "user_id",
                                    "id"
                                ),
                                listOf(
                                    "employee_name",
                                    "full_name",
                                    "name",
                                    "reliever_name"
                                )
                            )

                            relievers.clear()
                            relievers.add(
                                LeaveDropdownItem("", "Select Reliever")
                            )
                            relievers.addAll(items)

                            setSpinnerAdapter(spReliever, relievers)

                        } catch (e: Exception) {
                            e.printStackTrace()
                            ViewController.showToast(
                                this@ApplyForLeaveActivity,
                                "Unable to load relievers"
                            )
                        }

                    } else {
                        ViewController.showToast(
                            this@ApplyForLeaveActivity,
                            "Relievers failed: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ResponseBody>,
                    t: Throwable
                ) {
                    ViewController.showToast(
                        this@ApplyForLeaveActivity,
                        t.localizedMessage ?: "Relievers API failed"
                    )
                }
            })
    }

    private fun setSpinnerAdapter(
        spinner: Spinner,
        items: List<LeaveDropdownItem>
    ) {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            items
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    // JSON PARSER

    private fun parseDropdownItems(
        json: String?,
        possibleArrayKeys: List<String>,
        possibleIdKeys: List<String>,
        possibleNameKeys: List<String>
    ): List<LeaveDropdownItem> {

        if (json.isNullOrBlank()) return emptyList()

        val root = JSONObject(json)

        val array = findArray(root, possibleArrayKeys)
            ?: return emptyList()

        val result = mutableListOf<LeaveDropdownItem>()

        for (i in 0 until array.length()) {

            val item = array.optJSONObject(i) ?: continue

            val id = getFirstString(item, possibleIdKeys)
            val name = getFirstString(item, possibleNameKeys)

            if (id.isNotBlank() && name.isNotBlank()) {
                result.add(
                    LeaveDropdownItem(id, name)
                )
            }
        }

        return result
    }

    private fun findArray(
        obj: JSONObject,
        possibleKeys: List<String>
    ): JSONArray? {

        for (key in possibleKeys) {
            val value = obj.opt(key)

            if (value is JSONArray) return value
        }

        val keys = obj.keys()

        while (keys.hasNext()) {

            val value = obj.opt(keys.next())

            if (value is JSONObject) {
                val result = findArray(value, possibleKeys)
                if (result != null) return result
            }
        }

        return null
    }

    private fun getFirstString(
        obj: JSONObject,
        keys: List<String>
    ): String {

        for (key in keys) {

            val value = obj.opt(key)

            if (value != null && value != JSONObject.NULL) {

                val text = value.toString().trim()

                if (text.isNotEmpty() && text != "null") {
                    return text
                }
            }
        }

        return ""
    }

    // DATE PICKER

    private fun showDatePicker(editText: EditText) {

        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->

                calendar.set(year, month, day)

                editText.setText(
                    dateFormat.format(calendar.time)
                )

                calculateTotalDays()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun calculateTotalDays() {

        val fromDate = edtFromDate.text.toString().trim()
        val toDate = edtToDate.text.toString().trim()

        if (fromDate.isEmpty() || toDate.isEmpty()) {
            totalDays = 0
            txtTotalDays.text = "0 Days (Working Days)"
            return
        }

        try {

            val start = dateFormat.parse(fromDate)
            val end = dateFormat.parse(toDate)

            if (start == null || end == null || end.before(start)) {
                totalDays = 0
                txtTotalDays.text = "Invalid date range"
                return
            }

            val difference = TimeUnit.MILLISECONDS.toDays(
                end.time - start.time
            )

            totalDays = (difference + 1).toInt()

            txtTotalDays.text =
                "$totalDays ${if (totalDays == 1) "Day" else "Days"}"

        } catch (e: Exception) {
            totalDays = 0
            txtTotalDays.text = "0 Days"
        }
    }

    // VALIDATION

    private fun validateAndSubmit() {

        val leaveType =
            spLeaveType.selectedItem as? LeaveDropdownItem

        val reliever =
            spReliever.selectedItem as? LeaveDropdownItem

        val fromDate = edtFromDate.text.toString().trim()
        val toDate = edtToDate.text.toString().trim()
        val reason = edtReason.text.toString().trim()

        if (leaveType == null || leaveType.id.isEmpty()) {
            ViewController.showToast(this, "Please select leave type")
            return
        }

        if (reliever == null || reliever.id.isEmpty()) {
            ViewController.showToast(this, "Please select reliever")
            return
        }

        if (fromDate.isEmpty()) {
            edtFromDate.error = "Select from date"
            return
        }

        if (toDate.isEmpty()) {
            edtToDate.error = "Select to date"
            return
        }

        if (totalDays <= 0) {
            ViewController.showToast(this, "Select a valid date range")
            return
        }

        if (reason.isEmpty()) {
            edtReason.error = "Enter reason"
            edtReason.requestFocus()
            return
        }

        applyLeaveApi(
            fromDate,
            toDate,
            reason,
            reliever.id,
            leaveType.id
        )
    }

    // POST MULTIPART API

    private fun applyLeaveApi(
        fromDate: String,
        toDate: String,
        reason: String,
        relieverId: String,
        leaveTypeId: String
    ) {

        if (isSubmitting) return

        val token = getBearerToken()

        if (token.isEmpty()) {
            ViewController.showToast(this, "Please login again")
            return
        }

        val parts = mutableListOf<MultipartBody.Part>()

        fun addTextPart(key: String, value: String) {
            parts.add(
                MultipartBody.Part.createFormData(key, value)
            )
        }

        addTextPart("from_date", fromDate)
        addTextPart("to_date", toDate)
        addTextPart("reason", reason)
        addTextPart("reliever_id", relieverId)
        addTextPart("leave_type_id", leaveTypeId)

        selectedFileUri?.let { uri ->

            val file = copyUriToCache(uri)

            if (file == null) {
                ViewController.showToast(this, "Unable to read attachment")
                return
            }

            val mimeType = contentResolver.getType(uri)
                ?: "application/octet-stream"

            val requestBody = file.asRequestBody(
                mimeType.toMediaTypeOrNull()
            )

            parts.add(
                MultipartBody.Part.createFormData(
                    "attachment",
                    file.name,
                    requestBody
                )
            )
        }

        isSubmitting = true
        btnSubmitLeave.isEnabled = false
        btnSubmitLeave.text = "Submitting..."

        ViewController.showLoading(this)

        RetrofitClient.apiInterface.applyLeave(
            token = "Bearer $token",
            parts = parts
        ).enqueue(object : Callback<LeaveApplyResponse> {

            override fun onResponse(
                call: Call<LeaveApplyResponse>,
                response: Response<LeaveApplyResponse>
            ) {

                ViewController.hideLoading()

                isSubmitting = false
                btnSubmitLeave.isEnabled = true
                btnSubmitLeave.text = "Submit Leave Request"

                if (response.isSuccessful) {

                    val result = response.body()

                    if (result?.success == true) {

                        ViewController.showToast(
                            this@ApplyForLeaveActivity,
                            result.message ?: "Leave applied successfully"
                        )

                        startActivity(
                            Intent(
                                this@ApplyForLeaveActivity,
                                DashBoardActivity::class.java
                            )
                        )

                    } else {

                        ViewController.showToast(
                            this@ApplyForLeaveActivity,
                            result?.message ?: "Unable to apply leave"
                        )
                    }

                } else {

                    val error = response.errorBody()?.string()

                    val message = try {
                        JSONObject(error ?: "").optString("message")
                    } catch (_: Exception) {
                        ""
                    }

                    ViewController.showToast(
                        this@ApplyForLeaveActivity,
                        message.ifBlank {
                            "Request failed: ${response.code()}"
                        }
                    )
                }
            }

            override fun onFailure(
                call: Call<LeaveApplyResponse>,
                t: Throwable
            ) {

                ViewController.hideLoading()

                isSubmitting = false
                btnSubmitLeave.isEnabled = true
                btnSubmitLeave.text = "Submit Leave Request"

                ViewController.showToast(
                    this@ApplyForLeaveActivity,
                    t.localizedMessage ?: "Something went wrong"
                )
            }
        })
    }

    // FILE HANDLING

    private fun copyUriToCache(uri: Uri): File? {

        return try {

            val fileName = getFileName(uri)
                .replace(Regex("[^A-Za-z0-9._-]"), "_")

            val extension = fileName.substringAfterLast(".", "tmp")

            val file = File.createTempFile(
                "leave_attachment_",
                ".$extension",
                cacheDir
            )

            contentResolver.openInputStream(uri)?.use { input ->

                file.outputStream().use { output ->
                    input.copyTo(output)
                }

            } ?: return null

            file

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getFileName(uri: Uri): String {

        var fileName = "attachment"

        contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->

            if (cursor.moveToFirst()) {

                val index = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )

                if (index >= 0) {
                    fileName = cursor.getString(index)
                }
            }
        }

        return fileName
    }

    private fun getBearerToken(): String {

        return Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString()
    }
}