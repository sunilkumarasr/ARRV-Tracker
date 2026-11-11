package com.arrv.arrvtracker.Activitys

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Adapters.FaqAdapter
import com.arrv.arrvtracker.Models.FaqResponse
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.ViewController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FaqActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var btnBack: ImageButton
    private lateinit var txtNoData: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_faq)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        recycler = findViewById(R.id.recycler)
        btnBack = findViewById(R.id.btnBack)
        txtNoData = findViewById(R.id.txtNoData)

        recycler.layoutManager = LinearLayoutManager(this)

        btnBack.setOnClickListener {
            finish()
        }

        getFaqs()
    }

    private fun getFaqs() {

        ViewController.showLoading(this)

        RetrofitClient.apiInterface.getFaqs()
            .enqueue(object : Callback<FaqResponse> {

                override fun onResponse(
                    call: Call<FaqResponse>,
                    response: Response<FaqResponse>
                ) {

                    ViewController.hideLoading()

                    if (response.isSuccessful) {

                        val result = response.body()

                        if (result?.success == true) {

                            val faqList = result.data ?: emptyList()

                            if (faqList.isNotEmpty()) {

                                txtNoData.visibility =
                                    android.view.View.GONE

                                recycler.visibility =
                                    android.view.View.VISIBLE

                                recycler.adapter =
                                    FaqAdapter(faqList)

                            } else {

                                recycler.visibility =
                                    android.view.View.GONE

                                txtNoData.visibility =
                                    android.view.View.VISIBLE
                            }

                        } else {

                            txtNoData.visibility =
                                android.view.View.VISIBLE

                            recycler.visibility =
                                android.view.View.GONE

                            ViewController.showToast(
                                this@FaqActivity,
                                result?.message ?: "Unable to load FAQs"
                            )
                        }

                    } else {

                        ViewController.showToast(
                            this@FaqActivity,
                            "Failed to load FAQs"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<FaqResponse>,
                    t: Throwable
                ) {

                    ViewController.hideLoading()

                    ViewController.showToast(
                        this@FaqActivity,
                        t.message ?: "Something went wrong"
                    )
                }
            })
    }
}