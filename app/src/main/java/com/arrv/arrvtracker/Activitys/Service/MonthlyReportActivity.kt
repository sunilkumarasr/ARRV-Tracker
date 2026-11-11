package com.arrv.arrvtracker.Activitys.Service

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Adapters.AttendanceCalendarAdapter
import com.arrv.arrvtracker.Models.AttendanceDay
import com.arrv.arrvtracker.Models.AttendanceStatus
import com.arrv.arrvtracker.Models.MonthlyAttendanceResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MonthlyReportActivity : AppCompatActivity() {

    private lateinit var adapter: AttendanceCalendarAdapter

    private val selectedMonth = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }

    private val attendanceList = arrayListOf<AttendanceDay>()

    private var isReportLoading = false
    private var isDownloading = false

    private var monthlyReportDownloadUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_money_request)

        val root = findViewById<View>(R.id.main)

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(root)

        setupBackgrounds()
        setupWeekHeader()
        setupLegend()
        setupCalendar()
        setupClicks()

        loadMonth()
    }

    private fun setupClicks() {

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.btnPrevious).setOnClickListener {

            if (!isReportLoading) {
                selectedMonth.add(Calendar.MONTH, -1)
                loadMonth()
            }
        }

        findViewById<View>(R.id.btnNext).setOnClickListener {

            if (!isReportLoading) {
                selectedMonth.add(Calendar.MONTH, 1)
                loadMonth()
            }
        }

        findViewById<View>(R.id.btnDownload).setOnClickListener {
            downloadMonthlyReport()
        }
    }

    private fun setupCalendar() {

        adapter = AttendanceCalendarAdapter(arrayListOf()) { item ->

            if (item.isCurrentMonth) {

                Toast.makeText(
                    this,
                    "Day ${item.day}: ${item.status.name.lowercase(Locale.ENGLISH)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        findViewById<RecyclerView>(R.id.rvCalendar).apply {

            layoutManager = GridLayoutManager(
                this@MonthlyReportActivity,
                7
            )

            adapter = this@MonthlyReportActivity.adapter

            isNestedScrollingEnabled = false
        }
    }

    private fun loadMonth() {

        val month = SimpleDateFormat(
            "yyyy-MM",
            Locale.ENGLISH
        ).format(selectedMonth.time)

        val totalDays = selectedMonth.getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

        findViewById<TextView>(R.id.txtMonth).text =
            "${SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(selectedMonth.time)} • $totalDays Days"

        findViewById<TextView>(R.id.txtShortMonth).text =
            SimpleDateFormat(
                "MMM",
                Locale.ENGLISH
            ).format(selectedMonth.time)

        if (isReportLoading) return

        isReportLoading = true

        attendanceList.clear()
        adapter.updateItems(buildCalendar())

        val token = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        )

        RetrofitClient.apiInterface
            .getMonthlyAttendanceReport(
                "Bearer $token",
                month
            )
            .enqueue(object : Callback<MonthlyAttendanceResponse> {

                override fun onResponse(
                    call: Call<MonthlyAttendanceResponse>,
                    response: Response<MonthlyAttendanceResponse>
                ) {

                    isReportLoading = false

                    if (response.isSuccessful &&
                        response.body()?.success == true
                    ) {

                        val report = response.body()?.data

                        if (report != null) {
                            monthlyReportDownloadUrl = report.downloadUrl
                            attendanceList.clear()

                            report.days?.forEach { item ->

                                val status = when (
                                    item.status?.lowercase(Locale.ENGLISH)
                                ) {

                                    "present" -> AttendanceStatus.PRESENT
                                    "absent" -> AttendanceStatus.ABSENT
                                    "leave" -> AttendanceStatus.LEAVE
                                    "off", "upcoming" -> AttendanceStatus.OFF

                                    else -> AttendanceStatus.OFF
                                }

                                attendanceList.add(
                                    AttendanceDay(
                                        day = item.day,
                                        status = status,
                                        hours = 0.0
                                    )
                                )
                            }

                            adapter.updateItems(buildCalendar())

                            updateSummary(
                                report.present,
                                report.absent,
                                report.leave,
                                report.totalHours,
                                report.loggedDays
                            )

                        }

                    } else {

                        Toast.makeText(
                            this@MonthlyReportActivity,
                            "Unable to load attendance report",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<MonthlyAttendanceResponse>,
                    t: Throwable
                ) {

                    isReportLoading = false

                    Toast.makeText(
                        this@MonthlyReportActivity,
                        t.message ?: "Network error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun buildCalendar(): ArrayList<AttendanceDay> {

        val cells = arrayListOf<AttendanceDay>()

        val firstDay = selectedMonth.clone() as Calendar

        firstDay.set(Calendar.DAY_OF_MONTH, 1)

        val leadingDays = firstDay.get(Calendar.DAY_OF_WEEK) -
                Calendar.SUNDAY

        val previousMonth = firstDay.clone() as Calendar

        previousMonth.add(Calendar.MONTH, -1)

        val previousMonthDays = previousMonth.getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

        for (index in 0 until leadingDays) {

            cells.add(
                AttendanceDay(
                    day = previousMonthDays - leadingDays + index + 1,
                    status = AttendanceStatus.OFF,
                    isCurrentMonth = false
                )
            )
        }

        val totalDays = firstDay.getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

        for (day in 1..totalDays) {

            val record = attendanceList.firstOrNull {
                it.day == day
            }

            cells.add(
                record ?: AttendanceDay(
                    day = day,
                    status = AttendanceStatus.OFF
                )
            )
        }

        var nextMonthDay = 1

        while (cells.size % 7 != 0) {

            cells.add(
                AttendanceDay(
                    day = nextMonthDay++,
                    status = AttendanceStatus.OFF,
                    isCurrentMonth = false
                )
            )
        }

        return cells
    }

    private fun updateSummary(
        present: Int,
        absent: Int,
        leave: Int,
        hours: Double,
        loggedDays: Int
    ) {

        findViewById<TextView>(R.id.txtPresent).text =
            "$present\nPRESENT"

        findViewById<TextView>(R.id.txtAbsent).text =
            "$absent\nABSENT"

        findViewById<TextView>(R.id.txtLeave).text =
            "$leave\nLEAVE"

        findViewById<TextView>(R.id.txtHours).text =
            "${String.format(Locale.ENGLISH, "%.0f", hours)} hr\nHOURS"

        findViewById<TextView>(R.id.txtLoggedDays).text =
            "Total: $loggedDays Logged Days"
    }


    private fun downloadMonthlyReport() {

        val url = monthlyReportDownloadUrl

        if (url.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "Please wait. Report is loading",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {

            val month = SimpleDateFormat(
                "yyyy-MM",
                Locale.ENGLISH
            ).format(selectedMonth.time)

            val request = DownloadManager.Request(
                Uri.parse(url)
            )

            request.setTitle("ARRV Attendance Report")
            request.setDescription("Downloading attendance report for $month")

            request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )

            request.setAllowedOverMetered(true)
            request.setAllowedOverRoaming(true)

            request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "ARRV_Attendance_Report_$month.pdf"
            )

            val downloadManager =
                getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

            downloadManager.enqueue(request)

            Toast.makeText(
                this,
                "Report download started",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {

            Log.e("Download_", e.message.toString())
            Toast.makeText(
                this,
                "Download failed: ${e.message}",
                Toast.LENGTH_LONG
            ).show()

        }
    }

    private fun setupBackgrounds() {

        findViewById<View>(R.id.header).background =
            GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.parseColor("#175CE5"),
                    Color.parseColor("#4935CF")
                )
            ).apply {

                cornerRadii = floatArrayOf(
                    0f, 0f,
                    0f, 0f,
                    dp(24).toFloat(), dp(24).toFloat(),
                    dp(24).toFloat(), dp(24).toFloat()
                )
            }

        setRoundedBackground(R.id.txtPresent, "#10B981", 16)
        setRoundedBackground(R.id.txtAbsent, "#F43F5E", 16)
        setRoundedBackground(R.id.txtLeave, "#FF7911", 16)
        setRoundedBackground(R.id.txtHours, "#5545EF", 16)
        setRoundedBackground(R.id.calendarCard, "#FFFFFF", 24)
        setRoundedBackground(R.id.btnDownload, "#593BC8", 16)
    }

    private fun setupWeekHeader() {

        val container = findViewById<LinearLayout>(
            R.id.weekHeader
        )

        container.removeAllViews()

        arrayListOf("S", "M", "T", "W", "T", "F", "S")
            .forEach { day ->

                container.addView(
                    TextView(this).apply {

                        text = day
                        textSize = 11f
                        gravity = Gravity.CENTER

                        setTextColor(
                            Color.parseColor("#94A3B8")
                        )

                        layoutParams = LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1f
                        )
                    }
                )
            }
    }

    private fun setupLegend() {

        val container = findViewById<LinearLayout>(
            R.id.legendContainer
        )

        container.removeAllViews()

        val legends = arrayListOf(
            "Present" to "#10B981",
            "Leave" to "#FF7911",
            "Absent" to "#F43F5E",
            "Off/Upcoming" to "#CBD5E1"
        )

        legends.forEach { (label, color) ->

            val group = LinearLayout(this).apply {

                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = dp(8)
                }
            }

            group.addView(
                View(this).apply {

                    layoutParams = LinearLayout.LayoutParams(
                        dp(8),
                        dp(8)
                    ).apply {
                        marginEnd = dp(4)
                    }

                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(Color.parseColor(color))
                    }
                }
            )

            group.addView(
                TextView(this).apply {

                    text = label
                    textSize = 9f

                    setTypeface(null, Typeface.NORMAL)
                    setTextColor(Color.parseColor("#64748B"))
                }
            )

            container.addView(group)
        }
    }

    private fun setRoundedBackground(
        viewId: Int,
        color: String,
        radius: Int
    ) {

        findViewById<View>(viewId).background =
            GradientDrawable().apply {

                setColor(Color.parseColor(color))
                cornerRadius = dp(radius).toFloat()
            }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
