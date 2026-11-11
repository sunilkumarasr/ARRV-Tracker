package com.arrv.arrvtracker.Activitys.Service

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.View
import android.widget.TextView
import androidx.cardview.widget.CardView
import java.text.SimpleDateFormat
import java.util.Locale

class LeaveDetailActivity : AppCompatActivity() {

    private var leaveId: String = ""

    private lateinit var txtReference: TextView
    private lateinit var txtStatus: TextView
    private lateinit var txtLeaveType: TextView
    private lateinit var txtDays: TextView
    private lateinit var txtFromDate: TextView
    private lateinit var txtToDate: TextView
    private lateinit var txtReliever: TextView
    private lateinit var txtReason: TextView
    private lateinit var txtAdminNote: TextView
    private lateinit var txtAppliedOn: TextView
    private lateinit var txtActionedAt: TextView
    private lateinit var btnAttachment: TextView

    private lateinit var layoutAttachment: View
    private lateinit var cardAdminNote: CardView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_leave_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val receivedId = intent.extras?.get("leave_id")

        Log.e("LEAVE_DETAIL", "Raw ID: $receivedId")
        Log.e("LEAVE_DETAIL", "ID Type: ${receivedId?.javaClass?.simpleName}")

        leaveId = receivedId?.toString() ?: "0"

        Log.e("leave_id_activity", leaveId)

        if (leaveId != "0") {
            getLeaveDetail()
        } else {
            ViewController.showToast(this, "Leave ID not received")
        }

        txtReference = findViewById(R.id.txtReference)
        txtStatus = findViewById(R.id.txtStatus)
        txtLeaveType = findViewById(R.id.txtLeaveType)
        txtDays = findViewById(R.id.txtDays)
        txtFromDate = findViewById(R.id.txtFromDate)
        txtToDate = findViewById(R.id.txtToDate)
        txtReliever = findViewById(R.id.txtReliever)
        txtReason = findViewById(R.id.txtReason)
        txtAdminNote = findViewById(R.id.txtAdminNote)
        txtAppliedOn = findViewById(R.id.txtAppliedOn)
        txtActionedAt = findViewById(R.id.txtActionedAt)
        btnAttachment = findViewById(R.id.btnAttachment)

        layoutAttachment = findViewById(R.id.layoutAttachment)
        cardAdminNote = findViewById(R.id.cardAdminNote)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }


    }


    private fun getLeaveDetail() {

        val bearerToken = Preferences.loadStringValue(
            this@LeaveDetailActivity,
            Preferences.BearerToken,
            ""
        ).toString()

        RetrofitClient.apiInterface
            .getLeaveDetail("Bearer $bearerToken", leaveId.toString())
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {

                    if (response.isSuccessful) {

                        try {
                            val jsonString = response.body()?.string() ?: return
                            val root = JSONObject(jsonString)

                            if (root.optBoolean("success")) {

                                val data = root.optJSONObject("data")

                                if (data != null) {

                                    val referenceNo = data.optString("reference_no")
                                    val leaveType = data.optString("leave_type")
                                    val fromDate = data.optString("from_date")
                                    val toDate = data.optString("to_date")
                                    val days = data.optInt("days")
                                    val reason = data.optString("reason")
                                    val status = data.optString("status_label")
                                    val reliever = data.optString("reliever")
                                    val adminNote = data.optString("admin_note")
                                    val appliedOn = data.optString("applied_on")
                                    val actionedAt = data.optString("actioned_at")
                                    val attachmentUrl = data.optString("attachment_url")

                                    txtReference.text = referenceNo
                                    txtLeaveType.text = leaveType
                                    txtDays.text = "$days Days"
                                    txtFromDate.text = formatLeaveDate(fromDate)
                                    txtToDate.text = formatLeaveDate(toDate)
                                    txtReliever.text = reliever
                                    txtReason.text = reason
                                    txtAppliedOn.text = formatLeaveDate(appliedOn)
                                    txtActionedAt.text = if (actionedAt == "null" || actionedAt.isBlank()) {
                                        "Not actioned yet"
                                    } else {
                                        formatActionDate(actionedAt)
                                    }

                                    txtStatus.text = status

                                    when (data.optString("status").lowercase()) {
                                        "approved" -> {
                                            txtStatus.setTextColor(Color.rgb(22, 130, 76))
                                            txtStatus.setBackgroundColor(Color.rgb(225, 247, 235))
                                        }
                                        "rejected" -> {
                                            txtStatus.setTextColor(Color.rgb(211, 47, 47))
                                            txtStatus.setBackgroundColor(Color.rgb(255, 235, 235))
                                        }
                                        "pending" -> {
                                            txtStatus.setTextColor(Color.rgb(184, 116, 15))
                                            txtStatus.setBackgroundColor(Color.rgb(255, 246, 220))
                                        }
                                        "cancelled" -> {
                                            txtStatus.setTextColor(Color.DKGRAY)
                                            txtStatus.setBackgroundColor(Color.LTGRAY)
                                        }
                                    }

                                    if (adminNote.isNotBlank() && adminNote != "null") {
                                        cardAdminNote.visibility = View.VISIBLE
                                        txtAdminNote.text = adminNote
                                    }

                                    if (attachmentUrl.isNotBlank() && attachmentUrl != "null") {
                                        layoutAttachment.visibility = View.VISIBLE

                                        btnAttachment.setOnClickListener {
                                            val openIntent = Intent(Intent.ACTION_VIEW, Uri.parse(attachmentUrl))
                                            startActivity(openIntent)
                                        }
                                    }

                                }

                            } else {
                                ViewController.showToast(
                                    this@LeaveDetailActivity,
                                    root.optString("message", "Unable to load leave detail")
                                )
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                    } else {
                        ViewController.showToast(
                            this@LeaveDetailActivity,
                            "Failed: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<ResponseBody>,
                    t: Throwable
                ) {
                    ViewController.showToast(
                        this@LeaveDetailActivity,
                        t.localizedMessage ?: "API failed"
                    )
                }
            })
    }


    private fun formatLeaveDate(date: String): String {
        return try {
            val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val output = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            output.format(input.parse(date)!!)
        } catch (e: Exception) {
            date
        }
    }

    private fun formatActionDate(date: String): String {
        return try {
            val input = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                Locale.getDefault()
            )
            val output = SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            )
            output.format(input.parse(date)!!)
        } catch (e: Exception) {
            date
        }
    }


}