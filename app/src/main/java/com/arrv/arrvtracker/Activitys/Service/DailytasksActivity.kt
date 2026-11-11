package com.arrv.arrvtracker.Activitys.Service

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Adapters.DailyTasksAdapter
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.AttendanceResponse
import com.arrv.arrvtracker.Models.DailyTask
import com.arrv.arrvtracker.Models.DailyTasksResponse
import com.arrv.arrvtracker.Models.UpdateTaskPointRequest
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DailytasksActivity : AppCompatActivity() {

    private lateinit var recyclerDailyTasks: RecyclerView
    private lateinit var progressLoading: ProgressBar
    private lateinit var txtNoData: TextView
    private lateinit var txtSelectedDate: TextView
    private lateinit var txtOverallProgress: TextView
    private lateinit var progressOverall: ProgressBar

    private lateinit var adapter: DailyTasksAdapter

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private var selectedDate = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_dailytasks)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        initializeViews()
        setupRecyclerView()

        selectedDate = dateFormat.format(Date())
        txtSelectedDate.text = selectedDate

        findViewById<View>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.dateContainer).setOnClickListener {
            showDatePicker()
        }

        getDailyTasks()
    }

    private fun initializeViews() {
        recyclerDailyTasks = findViewById(R.id.recyclerDailyTasks)
        progressLoading = findViewById(R.id.progressLoading)
        txtNoData = findViewById(R.id.txtNoData)
        txtSelectedDate = findViewById(R.id.txtSelectedDate)
        txtOverallProgress = findViewById(R.id.txtOverallProgress)
        progressOverall = findViewById(R.id.progressOverall)
    }



    private fun showDatePicker() {

        val calendar = Calendar.getInstance()

        try {
            calendar.time = dateFormat.parse(selectedDate) ?: Date()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                calendar.set(year, month, dayOfMonth)

                selectedDate = dateFormat.format(calendar.time)
                txtSelectedDate.text = selectedDate

                getDailyTasks()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun getDailyTasks() {

        val bearerToken = Preferences.loadStringValue(
            this@DailytasksActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {
            ViewController.showToast(
                this@DailytasksActivity,
                "Please log in again"
            )

            startActivity(
                Intent(this@DailytasksActivity, LoginActivity::class.java)
            )
            finish()
            return
        }


        progressLoading.visibility = View.VISIBLE
        txtNoData.visibility = View.GONE

        RetrofitClient.apiInterface.getDailyTasks(
            "Bearer $bearerToken",
            date = selectedDate,
            status = "assigned"
        ).enqueue(object : Callback<DailyTasksResponse> {


            override fun onResponse(
                call: Call<DailyTasksResponse>,
                response: Response<DailyTasksResponse>
            ) {

                progressLoading.visibility = View.GONE

                if (response.isSuccessful && response.body()?.success == true) {

                    val tasks = response.body()?.data?.tasks ?: emptyList()

                    adapter.updateList(tasks)

                    updateOverallProgress(tasks)

                    if (tasks.isEmpty()) {
                        txtNoData.visibility = View.VISIBLE
                        txtNoData.text = "No daily tasks found"
                    }

                } else {

                    txtNoData.visibility = View.VISIBLE
                    txtNoData.text = "Unable to load daily tasks"
                }
            }

            override fun onFailure(
                call: Call<DailyTasksResponse>,
                t: Throwable
            ) {

                progressLoading.visibility = View.GONE
                txtNoData.visibility = View.VISIBLE
                txtNoData.text = t.localizedMessage ?: "Something went wrong"

                Log.e("DailyTasks", "API Error", t)
            }
        })
    }

    private fun setupRecyclerView() {

        adapter = DailyTasksAdapter(emptyList()) { taskId, pointId ->

            updateDailyTaskPoint(taskId, pointId)

        }

        recyclerDailyTasks.layoutManager =
            LinearLayoutManager(this)

        recyclerDailyTasks.adapter = adapter
    }

    private fun updateOverallProgress(tasks: List<DailyTask>) {

        val totalPoints = tasks.sumOf { it.totalPoints }
        val completedPoints = tasks.sumOf { it.donePoints }

        val percentage = if (totalPoints > 0) {
            (completedPoints * 100) / totalPoints
        } else {
            0
        }

        txtOverallProgress.text =
            "$completedPoints of $totalPoints points completed"

        progressOverall.progress = percentage
    }


    private fun updateDailyTaskPoint(
        taskId: Int,
        pointId: Int
    ) {


        val bearerToken = Preferences.loadStringValue(
            this@DailytasksActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {
            ViewController.showToast(
                this@DailytasksActivity,
                "Please log in again"
            )

            startActivity(
                Intent(this@DailytasksActivity, LoginActivity::class.java)
            )
            finish()
            return
        }

        ViewController.showLoading(this)


        RetrofitClient.apiInterface
            .updateDailyTaskPoint(
                "Bearer $bearerToken",
                taskId,
                pointId,
                UpdateTaskPointRequest(isDone = true)
            )
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {

                    ViewController.hideLoading()

                    if (response.isSuccessful) {

                        ViewController.showToast(
                            this@DailytasksActivity,
                            "Task point completed successfully"
                        )

                        // Refresh daily tasks from API
                        getDailyTasks()

                    } else {

                        ViewController.showToast(
                            this@DailytasksActivity,
                            "Unable to update task point"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ResponseBody>,
                    t: Throwable
                ) {

                    ViewController.hideLoading()

                    ViewController.showToast(
                        this@DailytasksActivity,
                        t.message ?: "Something went wrong"
                    )
                }
            })
    }

}