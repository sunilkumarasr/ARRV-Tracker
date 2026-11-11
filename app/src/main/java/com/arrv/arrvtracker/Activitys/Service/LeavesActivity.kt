package com.arrv.arrvtracker.Activitys.Service

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Adapters.LeaveAdapter
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.LeaveItem
import com.arrv.arrvtracker.Models.LeaveRecord
import com.arrv.arrvtracker.Models.LeaveResponse
import com.arrv.arrvtracker.Models.LeaveStatus
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class LeavesActivity : AppCompatActivity() {

    private lateinit var leaveAdapter: LeaveAdapter

    private val allItems = ArrayList<LeaveItem>()
    private lateinit var txtCasualCount: TextView
    private lateinit var txtCasualBalance: TextView
    private lateinit var txtSickCount: TextView
    private lateinit var txtSickBalance: TextView
    private lateinit var txtHolidayCount: TextView

    private var CasualLeaves: String = ""
    private var SickLeaves: String = ""
    private var currentPage = 1
    private var lastPage = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_leaves)

        applyInsets()

        setupRecyclerView()

        setupClickListeners()

        getLeaveSummary()

        leavesApi()


    }

    // RecyclerView
    private fun setupRecyclerView() {

        txtCasualCount = findViewById(R.id.txtCasualCount)
        txtCasualBalance = findViewById(R.id.txtCasualBalance)
        txtSickCount = findViewById(R.id.txtSickCount)
        txtSickBalance = findViewById(R.id.txtSickBalance)
        txtHolidayCount = findViewById(R.id.txtHolidayCount)

        leaveAdapter = LeaveAdapter()

        findViewById<RecyclerView>(R.id.rvLeave).apply {
            layoutManager = LinearLayoutManager(this@LeavesActivity)
            adapter = leaveAdapter
            setHasFixedSize(false)
            isNestedScrollingEnabled = false
            visibility = View.VISIBLE
        }
    }

    // Click listeners
    private fun setupClickListeners() {

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.filterAll).setOnClickListener {
            showFilter(null, R.id.filterAll)
        }

        findViewById<View>(R.id.filterApproved).setOnClickListener {
            showFilter(
                LeaveStatus.APPROVED,
                R.id.filterApproved
            )
        }

        findViewById<View>(R.id.filterPending).setOnClickListener {
            showFilter(
                LeaveStatus.PENDING,
                R.id.filterPending
            )
        }

        findViewById<View>(R.id.btnApplyLeave).setOnClickListener {

            val intent = Intent(
                this@LeavesActivity,
                ApplyForLeaveActivity::class.java
            )

            intent.putExtra("CasualLeaves", CasualLeaves)
            intent.putExtra("SickLeaves", SickLeaves)

            startActivity(intent)
        }

        showFilter(null, R.id.filterAll)
    }


    private fun getLeaveSummary() {

        val bearerToken = Preferences.loadStringValue(
            this@LeavesActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        RetrofitClient.apiInterface
            .getLeaveSummary( "Bearer $bearerToken")
            .enqueue(object : Callback<okhttp3.ResponseBody> {

                override fun onResponse(
                    call: Call<okhttp3.ResponseBody>,
                    response: Response<okhttp3.ResponseBody>
                ) {

                    if (response.isSuccessful) {

                        try {
                            val jsonString = response.body()?.string() ?: return
                            val root = JSONObject(jsonString)

                            if (!root.optBoolean("success")) {
                                ViewController.showToast(
                                    this@LeavesActivity,
                                    root.optString("message", "Unable to load leave summary")
                                )
                                return
                            }

                            val data = root.optJSONObject("data")

                            if (data != null) {

                                val balances = data.optJSONArray("balances")

                                // Default values
                                txtCasualCount.text = "0"
                                txtSickCount.text = "0"
                                txtHolidayCount.text = "0"

                                if (balances != null) {

                                    for (i in 0 until balances.length()) {

                                        val item = balances.optJSONObject(i) ?: continue

                                        val id = item.optInt("leave_type_id")
                                        val name = item.optString("name")

                                        val total = item.optInt("total")
                                        val used = item.optInt("used")
                                        val pending = item.optInt("pending")
                                        val left = item.optInt("left")



                                        when (id) {

                                            1 -> {
                                                CasualLeaves = item.optInt("left").toString()
                                                txtCasualBalance.text = "Left $left/$total"
                                                txtCasualCount.text = left.toString()
                                            }

                                            2 -> {
                                                SickLeaves = item.optInt("left").toString()
                                                txtSickBalance.text = "Left $left/$total"
                                                txtSickCount.text = left.toString()
                                            }

                                            3 -> txtHolidayCount.text = left.toString()
                                        }

                                        Log.d(
                                            "LEAVE_BALANCE",
                                            "$name | Total: $total | Used: $used | Pending: $pending | Left: $left"
                                        )
                                    }
                                }

                                // Total holidays
                                val holidaysCount = data.optInt("holidays_count", 0)

                                Log.d("HOLIDAYS", "Total Holidays: $holidaysCount")

                                // Upcoming holidays
                                val upcomingHolidays = data.optJSONArray("upcoming_holidays")

                                upcomingHolidays?.let {
                                    for (i in 0 until it.length()) {

                                        val holiday = it.optJSONObject(i) ?: continue

                                        val holidayName = holiday.optString("name")
                                        val holidayDate = holiday.optString("date")

                                        Log.d("UPCOMING_HOLIDAY", "$holidayName - $holidayDate")
                                    }
                                }
                            }


                        } catch (e: Exception) {
                            e.printStackTrace()

                            ViewController.showToast(
                                this@LeavesActivity,
                                "Unable to parse leave summary"
                            )
                        }

                    } else {
                        ViewController.showToast(
                            this@LeavesActivity,
                            "Leave summary failed: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<okhttp3.ResponseBody>,
                    t: Throwable
                ) {
                    ViewController.showToast(
                        this@LeavesActivity,
                        t.localizedMessage ?: "Leave summary API failed"
                    )
                }
            })
    }

    // API
    private fun leavesApi() {

        val bearerToken = Preferences.loadStringValue(
            this@LeavesActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {

            ViewController.showToast(
                this@LeavesActivity,
                "Please log in again"
            )

            startActivity(
                Intent(
                    this@LeavesActivity,
                    LoginActivity::class.java
                )
            )

            finish()
            return
        }

        ViewController.showLoading(this@LeavesActivity)

        RetrofitClient.apiInterface.getLeaves(
            token = "Bearer $bearerToken",
            status = "all",
            page = currentPage
        ).enqueue(object : Callback<LeaveResponse> {

            override fun onResponse(
                call: Call<LeaveResponse>,
                response: Response<LeaveResponse>
            ) {

                ViewController.hideLoading()

                if (response.isSuccessful && response.body()?.success == true) {

                    val responseData = response.body()

                    val leaveRecords = responseData?.data ?: emptyList()

                    currentPage = responseData?.meta?.currentPage ?: 1
                    lastPage = responseData?.meta?.lastPage ?: 1

                    Log.d("LeavesAPI", "Records count: ${leaveRecords.size}")

                    allItems.clear()

                    allItems.addAll(
                        leaveRecords.map { record ->
                            mapLeaveItem(record)
                        }
                    )

                    Log.d("LeavesAPI", "Mapped items: ${allItems.size}")

                    // Update RecyclerView
                    leaveAdapter.submitItems(allItems)

                    // Display all recent requests
                    showFilter(null, R.id.filterAll)

                    findViewById<RecyclerView>(R.id.rvLeave).visibility =
                        if (allItems.isNotEmpty()) View.VISIBLE else View.GONE

                }else {

                    val errorMessage =
                        response.errorBody()?.string()
                            ?: response.body()?.message
                            ?: "Unable to load leaves"

                    Log.e(
                        "LeavesAPI",
                        "HTTP ${response.code()}: $errorMessage"
                    )

                    ViewController.showToast(
                        this@LeavesActivity,
                        errorMessage
                    )
                }
            }

            override fun onFailure(
                call: Call<LeaveResponse>,
                t: Throwable
            ) {

                ViewController.hideLoading()

                Log.e(
                    "LeavesAPI",
                    "Failure: ${t.message}",
                    t
                )

                ViewController.showToast(
                    this@LeavesActivity,
                    "Try again: ${t.message}"
                )
            }
        })
    }

    // Convert API response into existing LeaveItem
    private fun mapLeaveItem(item: LeaveRecord): LeaveItem {

        val leaveStatus = when (item.status?.lowercase()) {
            "approved" -> LeaveStatus.APPROVED
            "pending" -> LeaveStatus.PENDING
            "rejected" -> LeaveStatus.REJECTED
            "cancelled" -> LeaveStatus.CANCELLED
            else -> LeaveStatus.PENDING
        }

        val fromDate = formatDate(item.fromDate)
        val toDate = formatDate(item.toDate)

        val id = item.id.toString()

        val title = "${item.leaveType.orEmpty()}  —  $fromDate"

        val duration = item.durationText
            ?: "${item.days} Days"

        val action = item.statusLabel
            ?: item.status.orEmpty()

        val note = item.adminNote
            ?.takeIf { it.isNotBlank() }
            ?.let { "Note: $it" }
            ?: ""

        return LeaveItem(
            id = id,
            title = title,
            reason = "Reason: ${item.reason.orEmpty()}",
            duration = duration,
            action = action,
            status = leaveStatus,
            note = note
        )
    }

    // Convert 2026-10-08 into 08 Oct
    private fun formatDate(date: String?): String {

        if (date.isNullOrBlank()) return ""

        return try {

            val inputFormat = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.ENGLISH
            )

            val outputFormat = SimpleDateFormat(
                "dd MMM",
                Locale.ENGLISH
            )

            inputFormat.parse(date)?.let {
                outputFormat.format(it)
            } ?: date

        } catch (e: Exception) {

            date
        }
    }

    // Filters
    private fun showFilter(
        status: LeaveStatus?,
        selectedId: Int
    ) {

        val filteredItems = if (status == null) {
            allItems
        } else {
            allItems.filter { it.status == status }
        }

        leaveAdapter.submitItems(filteredItems)

        listOf(
            R.id.filterAll,
            R.id.filterApproved,
            R.id.filterPending
        ).forEach { id ->

            findViewById<TextView>(id).apply {
                if (id == selectedId) {
                    setBackgroundResource(R.drawable.bg_leave_round)
                } else {
                    background = null
                }
            }
        }
    }

    // Edge-to-edge insets
    private fun applyInsets() {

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
    }
}