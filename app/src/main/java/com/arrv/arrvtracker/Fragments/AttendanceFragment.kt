package com.arrv.arrvtracker.Fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.arrv.arrvtracker.Adapters.AttendanceAdapter
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.AttendanceItem
import com.arrv.arrvtracker.Models.AttendanceRecord
import com.arrv.arrvtracker.Models.AttendanceResponse
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.FragmentShiftsBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.collections.map
import kotlin.collections.orEmpty


class AttendanceFragment : Fragment() {


    private lateinit var binding: FragmentShiftsBinding

    private lateinit var attendanceAdapter: AttendanceAdapter

    private val attendanceList = ArrayList<AttendanceItem>()

    private var selectedMonth: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        // Inflate the layout for this fragment
        binding = FragmentShiftsBinding.inflate(inflater, container, false)

        inits()


        return binding.root
    }

    private fun inits() {

        //current month
        monthList()

        setupRecyclerView()

        attendanceApi()
    }

    private fun monthList() {

        val calendar = Calendar.getInstance()

        // Current month: yyyy-MM
        selectedMonth = SimpleDateFormat(
            "yyyy-MM",
            Locale.getDefault()
        ).format(calendar.time)

        // Display current month: November
        val monthFormat = SimpleDateFormat("MMMM", Locale.getDefault())
        binding.txtMonth.text = monthFormat.format(calendar.time)
        binding.txtMonthLabel.text = monthFormat.format(calendar.time)

        binding.txtMonth.setOnClickListener {

            val months = DateFormatSymbols.getInstance()
                .months
                .take(12)
                .toTypedArray()

            val currentMonth = calendar.get(Calendar.MONTH)

            AlertDialog.Builder(requireActivity())
                .setTitle("Select Month")
                .setSingleChoiceItems(months, currentMonth) { dialog, which ->

                    val selectedCalendar = Calendar.getInstance()

                    selectedCalendar.set(Calendar.MONTH, which)

                    // Selected month: yyyy-MM
                    selectedMonth = SimpleDateFormat(
                        "yyyy-MM",
                        Locale.getDefault()
                    ).format(selectedCalendar.time)

                    // Display month name
                    binding.txtMonth.text = months[which]
                    binding.txtMonthLabel.text = months[which]

                    attendanceApi()

                    dialog.dismiss()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun setupRecyclerView() {

        attendanceAdapter = AttendanceAdapter(attendanceList)

        binding.rvAttendance.apply {
            layoutManager = LinearLayoutManager(requireActivity())
            adapter = attendanceAdapter
            isNestedScrollingEnabled = false
            setHasFixedSize(true)
        }
    }

    private fun attendanceApi() {

        val bearerToken = Preferences.loadStringValue(
            requireActivity(),
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {
            ViewController.showToast(
                requireActivity(),
                "Please log in again"
            )

            startActivity(
                Intent(requireActivity(), LoginActivity::class.java)
            )
            return
        }


        ViewController.showLoading(requireActivity())

        RetrofitClient.apiInterface.getAttendance(
            "Bearer $bearerToken",
            selectedMonth
        ).enqueue(object : Callback<AttendanceResponse> {

            override fun onResponse(
                call: Call<AttendanceResponse>,
                response: Response<AttendanceResponse>
            ) {

                ViewController.hideLoading()

                if (response.isSuccessful && response.body()?.success == true) {

                    val responseData = response.body()?.data

                    val records = responseData?.records.orEmpty()

                    Log.d("AttendanceAPI", "Month: ${responseData?.month}")
                    Log.d("AttendanceAPI", "Records: ${records.size}")

                    // Month label
                    // Update this if your XML has a month TextView
                    binding.txtMonth.text = responseData?.monthLabel.orEmpty()

                    // Convert API records into your adapter model
                    val attendanceItems = records.map { record ->
                        mapAttendanceItem(record)
                    }

                    attendanceList.clear()
                    attendanceList.addAll(attendanceItems)

                    attendanceAdapter.notifyDataSetChanged()

                    // Monthly summary
                    val summary = responseData?.summary

                    Log.d("AttendanceAPI", "Present: ${summary?.present}")
                    Log.d("AttendanceAPI", "Absent: ${summary?.absent}")
                    Log.d("AttendanceAPI", "Leave: ${summary?.leave}")
                    Log.d("AttendanceAPI", "Total Hours: ${summary?.totalHours}")


                    binding.txtDays.text = records.size.toString()

                    binding.txtPresent.text =
                        summary?.present?.toString() ?: "0"

                    binding.txtLeave.text =
                        summary?.leave?.toString() ?: "0"

                    val totalHours = summary?.totalHours
                        ?.toString()
                        ?.toDoubleOrNull() ?: 0.0

                    val presentDays = summary?.present ?: 0

                    val average = if (presentDays > 0) {
                        totalHours / presentDays
                    } else {
                        0.0
                    }

                    binding.txtAverage.text = String.format(
                        Locale.getDefault(),
                        "%.1fh",
                        average
                    )

                    binding.txtRecordCount.text =
                        "${records.size} attendance records"

                } else {

                    val errorMessage = response.errorBody()?.string()
                        ?: response.body()?.message
                        ?: "Unable to load attendance"

                    Log.e(
                        "AttendanceAPI",
                        "HTTP ${response.code()}: $errorMessage"
                    )

                    ViewController.showToast(
                        requireActivity(),
                        errorMessage
                    )
                }
            }

            override fun onFailure(
                call: Call<AttendanceResponse>,
                t: Throwable
            ) {

                ViewController.hideLoading()

                Log.e("AttendanceAPI", "Failure: ${t.message}", t)

                ViewController.showToast(
                    requireActivity(),
                    "Try again: ${t.message}"
                )
            }
        })
    }

    private fun mapAttendanceItem(
        record: AttendanceRecord
    ): AttendanceItem {

        val status = record.status?.lowercase() ?: ""

        val color = when (status) {
            "present" -> "#10B981"
            "absent" -> "#EF4444"
            "leave" -> "#F43F5E"
            "overtime" -> "#9333EA"
            else -> "#2563EB"
        }

        val displayStatus = when (status) {
            "present" -> if (record.overtimeHours > 0) "Overtime" else "Present"
            "absent" -> "Absent"
            "leave" -> "Leave"
            else -> record.status.orEmpty()
        }

        val hoursText = record.hours?.let {
            String.format(Locale.getDefault(), "%.2f hr", it)
        } ?: if (status == "leave") "Leave" else "—"

        val note = when {
            status == "leave" -> record.leaveType.orEmpty()

            status == "absent" -> "Absent"

            record.overtimeHours > 0 -> String.format(
                Locale.getDefault(),
                "+%.2f hr OT",
                record.overtimeHours
            )

            else -> record.tag.orEmpty()
        }

        return AttendanceItem(
            day = record.dayName.orEmpty(),
            date = record.day.toString(),
            location = record.site ?: record.leaveType ?: "—",
            status = displayStatus,
            inTime = record.punchIn ?: "—",
            outTime = record.punchOut ?: "—",
            hours = hoursText,
            startTime = record.punchIn ?: "",
            note = note,
            color = color,
            isLeave = status == "leave",
            leaveReference = record.referenceNo?.let {
                "Ref #$it"
            } ?: ""
        )
    }

}