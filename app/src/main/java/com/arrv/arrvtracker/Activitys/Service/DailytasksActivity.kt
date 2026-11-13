package com.arrv.arrvtracker.Activitys.Service

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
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
    private lateinit var btnSubmitTask: Button

    private lateinit var adapter: DailyTasksAdapter

    private val dateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private var selectedDate = ""

    private var selectedSubmitTaskId: Int? = null

    private val submittingTaskIds = mutableSetOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_dailytasks)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        initializeViews()
        setupRecyclerView()
        setupClickListeners()

        selectedDate = dateFormat.format(Date())
        txtSelectedDate.text = selectedDate

        getDailyTasks()
    }

    private fun initializeViews() {

        recyclerDailyTasks =
            findViewById(R.id.recyclerDailyTasks)

        progressLoading =
            findViewById(R.id.progressLoading)

        txtNoData =
            findViewById(R.id.txtNoData)

        txtSelectedDate =
            findViewById(R.id.txtSelectedDate)

        txtOverallProgress =
            findViewById(R.id.txtOverallProgress)

        progressOverall =
            findViewById(R.id.progressOverall)

        btnSubmitTask =
            findViewById(R.id.btnSubmitTask)
    }

    private fun setupClickListeners() {

        findViewById<View>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.dateContainer).setOnClickListener {
            showDatePicker()
        }

        btnSubmitTask.setOnClickListener {

            val taskId = selectedSubmitTaskId

            if (taskId != null) {
                submitDailyTask(taskId)
            } else {
                ViewController.showToast(
                    this,
                    "No task available for submission"
                )
            }
        }
    }

    private fun showDatePicker() {

        val calendar = Calendar.getInstance()

        try {
            calendar.time =
                dateFormat.parse(selectedDate) ?: Date()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                calendar.set(year, month, dayOfMonth)

                selectedDate = dateFormat.format(calendar.time)
                txtSelectedDate.text = selectedDate

                selectedSubmitTaskId = null
                btnSubmitTask.visibility = View.GONE

                getDailyTasks()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun getDailyTasks() {

        val bearerToken = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {
            redirectToLogin()
            return
        }

        progressLoading.visibility = View.VISIBLE
        txtNoData.visibility = View.GONE
        btnSubmitTask.visibility = View.GONE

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

                if (response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    val tasks =
                        response.body()?.data?.tasks ?: emptyList()

                    adapter.updateList(tasks)

                    updateOverallProgress(tasks)

                    if (tasks.isEmpty()) {

                        txtNoData.visibility = View.VISIBLE
                        txtNoData.text = "No daily tasks found"

                        selectedSubmitTaskId = null
                        btnSubmitTask.visibility = View.GONE

                    } else {

                        txtNoData.visibility = View.GONE

                        // Find the first completed assigned task
                        // that is allowed to be submitted.
                        val submitTask = tasks.firstOrNull { task ->

                            task.status.equals(
                                "assigned",
                                ignoreCase = true
                            ) &&
                                    task.allDone &&
                                    task.canSubmit &&
                                    task.id !in submittingTaskIds
                        }

                        selectedSubmitTaskId = submitTask?.id

                        btnSubmitTask.visibility =
                            if (submitTask != null) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                    }

                } else {

                    selectedSubmitTaskId = null
                    btnSubmitTask.visibility = View.GONE

                    txtNoData.visibility = View.VISIBLE
                    txtNoData.text =
                        response.message().ifEmpty {
                            "Unable to load daily tasks"
                        }

                    Log.e(
                        "DailyTasks",
                        "API Error: ${response.code()} ${response.errorBody()?.string()}"
                    )
                }
            }

            override fun onFailure(
                call: Call<DailyTasksResponse>,
                t: Throwable
            ) {

                progressLoading.visibility = View.GONE
                selectedSubmitTaskId = null
                btnSubmitTask.visibility = View.GONE

                txtNoData.visibility = View.VISIBLE
                txtNoData.text =
                    t.localizedMessage ?: "Something went wrong"

                Log.e("DailyTasks", "API Error", t)
            }
        })
    }

    private fun setupRecyclerView() {

        adapter = DailyTasksAdapter(emptyList()) {
                taskId, pointId, isDone ->

            updateDailyTaskPoint(
                taskId,
                pointId,
                isDone
            )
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
        pointId: Int,
        isDone: Boolean
    ) {

        val bearerToken = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {
            redirectToLogin()
            return
        }

        ViewController.showLoading(this)

        RetrofitClient.apiInterface
            .updateDailyTaskPoint(
                "Bearer $bearerToken",
                taskId,
                pointId,
                UpdateTaskPointRequest(isDone = isDone)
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
                            if (isDone) {
                                "Task point completed successfully"
                            } else {
                                "Task point marked as incomplete"
                            }
                        )

                        // Refresh list and update button visibility.
                        // Submission happens only when the button is tapped.
                        getDailyTasks()

                    } else {

                        Log.e(
                            "DailyTasks",
                            "Update Error: ${response.code()} ${response.errorBody()?.string()}"
                        )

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

                    Log.e("DailyTasks", "Update API Failure", t)
                }
            })
    }

    private fun submitDailyTask(taskId: Int) {

        if (!submittingTaskIds.add(taskId)) {
            return
        }

        val bearerToken = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        ).toString()

        if (bearerToken.isEmpty()) {

            submittingTaskIds.remove(taskId)
            redirectToLogin()
            return
        }

        btnSubmitTask.isEnabled = false

        ViewController.showLoading(this)

        RetrofitClient.apiInterface
            .submitDailyTask(
                "Bearer $bearerToken",
                taskId
            )
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {

                    ViewController.hideLoading()

                    submittingTaskIds.remove(taskId)
                    btnSubmitTask.isEnabled = true

                    if (response.isSuccessful) {

                        ViewController.showToast(
                            this@DailytasksActivity,
                            "Task submitted for approval successfully"
                        )

                        selectedSubmitTaskId = null
                        btnSubmitTask.visibility = View.GONE

                        // Refresh task list after submission.
                        getDailyTasks()

                    } else {

                        val errorMessage =
                            response.errorBody()?.string()

                        Log.e(
                            "DailyTasks",
                            "Submit API Error: ${response.code()} $errorMessage"
                        )

                        ViewController.showToast(
                            this@DailytasksActivity,
                            "Unable to submit task for approval"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ResponseBody>,
                    t: Throwable
                ) {

                    ViewController.hideLoading()

                    submittingTaskIds.remove(taskId)
                    btnSubmitTask.isEnabled = true

                    Log.e(
                        "DailyTasks",
                        "Submit API Failure",
                        t
                    )

                    ViewController.showToast(
                        this@DailytasksActivity,
                        t.message ?: "Something went wrong"
                    )
                }
            })
    }

    private fun redirectToLogin() {

        ViewController.showToast(
            this,
            "Please log in again"
        )

        startActivity(
            Intent(this, LoginActivity::class.java)
        )

        finish()
    }
}
