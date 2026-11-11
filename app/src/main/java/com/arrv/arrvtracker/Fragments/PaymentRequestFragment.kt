package com.arrv.arrvtracker.Fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.arrv.arrvtracker.Activitys.Service.PaymentCreateActivity
import com.arrv.arrvtracker.Adapters.PaymentRequestsAdapter
import com.arrv.arrvtracker.Logins.LoginActivity
import com.arrv.arrvtracker.Models.PaymentRequest
import com.arrv.arrvtracker.Models.PaymentRequestsResponse
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.Utils.ViewController
import com.arrv.arrvtracker.databinding.ActivityPaymentRequestsBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class PaymentRequestFragment : Fragment() {

    private lateinit var binding: ActivityPaymentRequestsBinding

    private lateinit var adapter: PaymentRequestsAdapter

    private val paymentList = ArrayList<PaymentRequest>()
    private var selectedStatus = "all"
    private var currentPage = 1
    private var lastPage = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = ActivityPaymentRequestsBinding.inflate(inflater, container, false)

        setupRecyclerView()
        setupClicks()
        getPaymentRequests()

        return binding.root    }

    private fun setupRecyclerView() {

        adapter = PaymentRequestsAdapter(paymentList) { payment ->
            showPaymentDetails(payment)
        }

        binding.rvPayments.layoutManager =
            LinearLayoutManager(requireActivity())

        binding.rvPayments.adapter = adapter
    }

    private fun setupClicks() {


        binding.btnCreatePayment.setOnClickListener {
            startActivity(
                Intent(requireActivity(), PaymentCreateActivity::class.java)
            )
        }

        binding.btnAll.setOnClickListener {
            changeFilter("all")
        }

        binding.btnPending.setOnClickListener {
            changeFilter("pending")
        }

        binding.btnApproved.setOnClickListener {
            changeFilter("approved")
        }

        binding.btnRejected.setOnClickListener {
            changeFilter("rejected")
        }

        binding.swipeRefresh.setOnRefreshListener {
            currentPage = 1
            getPaymentRequests()
        }
    }

    private fun changeFilter(status: String) {
        selectedStatus = status
        currentPage = 1
        updateFilterUI()
        getPaymentRequests()
    }

    private fun updateFilterUI() {

        val buttons = listOf(
            binding.btnAll,
            binding.btnPending,
            binding.btnApproved,
            binding.btnRejected
        )

        buttons.forEach {
            it.setBackgroundColor(
                android.graphics.Color.parseColor("#009688")
            )
            it.setTextColor(
                android.graphics.Color.DKGRAY
            )
        }

        val selected = when (selectedStatus) {
            "pending" -> binding.btnPending
            "approved" -> binding.btnApproved
            "rejected" -> binding.btnRejected
            else -> binding.btnAll
        }

        selected.setBackgroundColor(
            android.graphics.Color.parseColor("#141414")
        )

        selected.setTextColor(
            android.graphics.Color.WHITE
        )
    }

    private fun getPaymentRequests() {

        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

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

        RetrofitClient.apiInterface.getPaymentRequests(
            "Bearer $bearerToken",
            selectedStatus,
            currentPage
        ).enqueue(object : Callback<PaymentRequestsResponse> {


            override fun onResponse(
                call: Call<PaymentRequestsResponse>,
                response: Response<PaymentRequestsResponse>
            ) {

                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false

                if (response.isSuccessful) {

                    val result = response.body()

                    if (result?.success == true) {

                        if (currentPage == 1) {
                            paymentList.clear()
                        }

                        paymentList.addAll(
                            result.data ?: emptyList()
                        )

                        result.meta?.let {
                            lastPage = it.lastPage
                        }

                        adapter.notifyDataSetChanged()

                        binding.tvEmpty.visibility =
                            if (paymentList.isEmpty())
                                View.VISIBLE
                            else
                                View.GONE

                    } else {
                        Toast.makeText(
                            requireActivity(),
                            result?.message ?: "Unable to load payments",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        requireActivity(),
                        "Server error: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<PaymentRequestsResponse>,
                t: Throwable
            ) {

                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false

                Toast.makeText(
                    requireActivity(),
                    t.message ?: "Network error",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun showPaymentDetails(payment: PaymentRequest) {

        val message = """
            Request No: ${payment.requestNo ?: "-"}
            
            Type: ${payment.type ?: "-"}
            
            Scope: ${payment.scope ?: "-"}
            
            Amount: ${payment.amountText ?: payment.amount ?: "-"}
            
            Site: ${payment.site ?: "-"}
            
            Date: ${payment.requestDate ?: "-"}
            
            Status: ${payment.statusLabel ?: payment.status ?: "-"}
            
            Remarks: ${payment.remarks ?: "-"}
            
            Requested By: ${payment.requestedBy?.name ?: "-"}
            
            Designation: ${payment.requestedBy?.designation ?: "-"}
            
            Employee Code: ${payment.requestedBy?.employeeCode ?: "-"}
            
            Admin Note: ${payment.adminNote ?: "-"}
        """.trimIndent()

        androidx.appcompat.app.AlertDialog.Builder(requireActivity())
            .setTitle("Payment Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .apply {
                if (!payment.attachmentUrl.isNullOrBlank()) {
                    setNeutralButton("View Attachment") { _, _ ->
                        try {
                            startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    android.net.Uri.parse(payment.attachmentUrl)
                                )
                            )
                        } catch (e: Exception) {
                            Toast.makeText(
                                requireActivity(),
                                "Unable to open attachment",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
            .show()
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            currentPage = 1
            getPaymentRequests()
        }
    }

}