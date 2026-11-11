package com.arrv.arrvtracker.Activitys.Service

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.arrv.arrvtracker.Adapters.WorkLogsAdapter
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.WorkLogsResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityWorkLogBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.app.DatePickerDialog
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import com.arrv.arrvtracker.Models.AddWorkLogRequest
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.text.DateFormatSymbols
import java.util.Calendar

class WorkLogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkLogBinding


    private lateinit var workLogsAdapter: WorkLogsAdapter

    private var searchQuery = ""

    private var selectedMonth: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityWorkLogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvMonth.setOnClickListener {
            showMonthPicker()
        }

        binding.btnAdd.setOnClickListener {
            showAddWorkLogBottomSheet()
        }

        setupWorkLogs()

    }

    private fun showMonthPicker() {

        val calendar = Calendar.getInstance()

        // Get selected year and month
        val parts = selectedMonth.split("-")

        val selectedYear = if (parts.size == 2) {
            parts[0].toInt()
        } else {
            calendar.get(Calendar.YEAR)
        }

        val currentMonthIndex = if (parts.size == 2) {
            parts[1].toInt() - 1
        } else {
            calendar.get(Calendar.MONTH)
        }

        val months = DateFormatSymbols.getInstance()
            .months
            .take(12)
            .toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Select Month")

            .setSingleChoiceItems(months, currentMonthIndex) { dialog, which ->

                // API format: yyyy-MM
                selectedMonth = String.format(
                    Locale.US,
                    "%04d-%02d",
                    selectedYear,
                    which + 1
                )

                // Update month label
                binding.tvMonth.text = SimpleDateFormat(
                    "MMM yyyy",
                    Locale.getDefault()
                ).format(
                    Calendar.getInstance().apply {
                        set(selectedYear, which, 1)
                    }.time
                )

                // Reload work logs
                getWorkLogs(selectedMonth, searchQuery)

                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupWorkLogs() {

        workLogsAdapter = WorkLogsAdapter(emptyList()) { item ->

            if (item.canEdit == true) {
                // Open your edit work log screen here.
                // Pass item.id to the edit screen.
            }
        }

        binding.rvWorkLogs.apply {
            layoutManager = LinearLayoutManager(this@WorkLogActivity)
            adapter = workLogsAdapter
        }

        getWorkLogs(selectedMonth, searchQuery)

        binding.etSearch.addTextChangedListener(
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
                    searchQuery = s?.toString()?.trim().orEmpty()
                    getWorkLogs(selectedMonth, searchQuery)
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

    }

    private fun getWorkLogs(month: String, query: String) {

        val token = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString().trim()

        if (token.isBlank()) {
            ViewController.showToast(this, "Session expired. Please login again.")
            startActivity(
                Intent(this@WorkLogActivity, LoginActivity::class.java)
            )
            return
        }

        RetrofitClient.apiInterface.getWorkLogs(
            "Bearer $token",
            month,
            query
        ).enqueue(object : Callback<WorkLogsResponse> {

            override fun onResponse(
                call: Call<WorkLogsResponse>,
                response: Response<WorkLogsResponse>
            ) {

                if (response.isSuccessful) {

                    val result = response.body()

                    if (result?.success == true) {

                        val data = result.data

                        binding.tvMonth.text = data?.monthLabel
                            ?: selectedMonth

                        workLogsAdapter.updateList(
                            data?.logs ?: emptyList()
                        )

                    } else {

                        ViewController.showToast(
                            this@WorkLogActivity,
                            result?.message ?: "Unable to load work logs"
                        )
                    }

                } else {

                    val error = response.errorBody()?.string().orEmpty()

                    Log.e("WorkLogsAPI", "HTTP ${response.code()}: $error")

                    ViewController.showToast(
                        this@WorkLogActivity,
                        "Failed to load work logs"
                    )
                }
            }

            override fun onFailure(
                call: Call<WorkLogsResponse>,
                t: Throwable
            ) {

                Log.e("WorkLogsAPI", "API failure", t)

                ViewController.showToast(
                    this@WorkLogActivity,
                    t.message ?: "Network error"
                )
            }
        })
    }


    private fun showAddWorkLogBottomSheet() {

        val bottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(this)

        val view = layoutInflater.inflate(
            R.layout.bottom_sheet_add_work_log,
            null
        )

        bottomSheet.setContentView(view)

        val etLogDate = view.findViewById<EditText>(R.id.etLogDate)
        val etLocation = view.findViewById<EditText>(R.id.etLocation)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val etHours = view.findViewById<EditText>(R.id.etHours)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitWorkLog)

        val siteName = Preferences.loadStringValue(
            this,
            Preferences.siteName,
            ""
        ).toString()

        etLocation.setText(siteName)

        // Default current date
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        val selectedDate = Calendar.getInstance()

        etLogDate.setText(displayFormat.format(selectedDate.time))

        etLogDate.setOnClickListener {

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    selectedDate.set(year, month, day)

                    etLogDate.setText(
                        displayFormat.format(selectedDate.time)
                    )
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Submit work log
        btnSubmit.setOnClickListener {

            val location = etLocation.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val hoursText = etHours.text.toString().trim()

            if (location.isEmpty()) {
                etLocation.error = "Enter location"
                return@setOnClickListener
            }

            if (description.isEmpty()) {
                etDescription.error = "Enter description"
                return@setOnClickListener
            }

            if (hoursText.isEmpty()) {
                etHours.error = "Enter working hours"
                return@setOnClickListener
            }

            val hours = hoursText.toDoubleOrNull()

            if (hours == null || hours <= 0) {
                etHours.error = "Enter valid hours"
                return@setOnClickListener
            }

            val request = AddWorkLogRequest(
                log_date = dateFormat.format(selectedDate.time),
                location_label = location,
                description = description,
                hours = hours
            )

            addWorkLogApi(request, bottomSheet, btnSubmit)
        }

        bottomSheet.show()
    }
    private fun addWorkLogApi(
        request: AddWorkLogRequest,
        bottomSheet: BottomSheetDialog,
        btnSubmit: Button
    ) {

        val token = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString().trim()

        if (token.isBlank()) {
            ViewController.showToast(this, "Session expired. Please login again.")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        btnSubmit.isEnabled = false
        btnSubmit.text = "Submitting..."

        RetrofitClient.apiInterface.addWorkLog(
            "Bearer $token",
            request
        ).enqueue(object : Callback<WorkLogsResponse> {

            override fun onResponse(
                call: Call<WorkLogsResponse>,
                response: Response<WorkLogsResponse>
            ) {

                btnSubmit.isEnabled = true
                btnSubmit.text = "Submit"

                if (response.isSuccessful) {

                    val result = response.body()

                    if (result?.success == true) {

                        ViewController.showToast(
                            this@WorkLogActivity,
                            result.message ?: "Work log added successfully"
                        )

                        bottomSheet.dismiss()

                        // Refresh selected month's work logs
                        getWorkLogs(selectedMonth, searchQuery)

                    } else {

                        ViewController.showToast(
                            this@WorkLogActivity,
                            result?.message ?: "Unable to add work log"
                        )
                    }

                } else {

                    val error = response.errorBody()?.string().orEmpty()

                    Log.e("AddWorkLogAPI", "HTTP ${response.code()}: $error")

                    ViewController.showToast(
                        this@WorkLogActivity,
                        "Failed to add work log"
                    )
                }
            }

            override fun onFailure(
                call: Call<WorkLogsResponse>,
                t: Throwable
            ) {

                btnSubmit.isEnabled = true
                btnSubmit.text = "Submit"

                Log.e("AddWorkLogAPI", "API failure", t)

                ViewController.showToast(
                    this@WorkLogActivity,
                    t.message ?: "Network error"
                )
            }
        })
    }

}