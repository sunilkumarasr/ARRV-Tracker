package com.arrv.arrvtracker.Activitys.Service

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.arrv.arrvtracker.Models.PaymentDetailsData
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Services.RetrofitClient
import com.arrv.arrvtracker.databinding.ActivityPaymentDetailsBinding
import com.arrv.arrvtracker.Models.PaymentDetailsResponse
import com.arrv.arrvtracker.Utils.Preferences
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PaymentDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentDetailsBinding

    private var paymentRequest: PaymentDetailsData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val requestId = intent.getStringExtra("requestId") ?: ""


        binding.btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.btnSlip.setOnClickListener { openInvoiceOrSlip() }

        if (requestId.isNullOrBlank()) {
            showError("Payment request ID is missing")
        } else {
            loadPaymentDetails(requestId)
        }
    }



    private fun loadPaymentDetails(id: String) {

        binding.progressBar.visibility = View.VISIBLE
        binding.contentGroup.visibility = View.GONE
        binding.errorGroup.visibility = View.GONE

        val token = Preferences.loadStringValue(
            this,
            Preferences.BearerToken,
            ""
        )

        RetrofitClient.apiInterface.getPaymentRequestsDetails(
            "Bearer $token",
            id
        ).enqueue(object : Callback<PaymentDetailsResponse> {

            override fun onResponse(
                call: Call<PaymentDetailsResponse>,
                response: Response<PaymentDetailsResponse>
            ) {
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body()?.data != null) {

                    val data = response.body()!!.data!!

                    paymentRequest = data

                    bindDetails(data)

                    binding.contentGroup.visibility = View.VISIBLE
                    binding.errorGroup.visibility = View.GONE

                } else {

                    showError(
                        "Unable to load payment details (${response.code()})"
                    )
                }
            }

            override fun onFailure(
                call: Call<PaymentDetailsResponse>,
                t: Throwable
            ) {
                binding.progressBar.visibility = View.GONE

                showError(
                    t.message ?: "Please check your internet connection"
                )
            }
        })
    }

    private fun bindDetails(item: PaymentDetailsData) = with(binding) {

        tvDepartment.text = "ARRV Infra & Engineering • PR System"

        tvTitle.text = item.scope ?: "Payment Request"

        tvRequestId.text = "ID: ${item.requestNo ?: item.id ?: "—"}"

        tvStatus.text = item.statusLabel ?: item.status ?: "Pending"

        tvWorkflow.text = "Standard Workflow"

        tvType.text = item.type ?: "—"

        tvCategory.text = item.scope ?: "—"

        tvAmount.text = item.amountText
            ?: formatCurrency("₹", item.amount)

        tvBudget.text = "Budget Allocated"

        tvRequestDate.text = item.requestDate ?: "—"

        tvRequestedBy.text = item.requestedBy?.name ?: "—"

        tvDesignation.text = listOfNotNull(
            item.requestedBy?.designation,
            item.requestedBy?.employeeCode
        ).joinToString(" • ")

        tvLocation.text = item.site ?: "—"

        tvRemarks.text = item.remarks ?: "—"

        // Attachment
        if (!item.attachmentUrl.isNullOrBlank()) {

            documentCard.visibility = View.VISIBLE

            tvDocumentName.text = item.attachmentUrl
                .substringAfterLast("/")

            tvDocumentMeta.text = "Attachment available"

            tvDocumentVerified.visibility = View.GONE

            btnDownload.setOnClickListener {
                downloadDocument(
                    item.attachmentUrl,
                    "Payment_Attachment"
                )
            }

        } else {

            documentCard.visibility = View.GONE
        }

        // Admin note
        // Show it only if your layout has an admin-note TextView.
    }

    private fun formatCurrency(symbol: String, amount: Double?): String {
        if (amount == null) return "$symbol—"
        val formatted = NumberFormat.getNumberInstance(Locale("en", "IN")).format(amount)
        return "$symbol$formatted"
    }

    private fun openInvoiceOrSlip() {

        val url = paymentRequest?.attachmentUrl

        if (url.isNullOrBlank()) {
            Toast.makeText(
                this,
                "No attachment available",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        openUrl(url)
    }

    private fun downloadDocument(url: String?, fileName: String?) {
        if (url.isNullOrBlank()) {
            Toast.makeText(this, "Document URL is not available", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(fileName ?: "Payment document")
                .setDescription("Downloading attachment")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to download document", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "No app can open this file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showError(message: String) {
        binding.errorGroup.visibility = View.VISIBLE
        binding.tvError.text = message
        binding.contentGroup.visibility = View.GONE
        binding.progressBar.visibility = View.GONE
        binding.btnRetry.setOnClickListener {
            val id = intent.getStringExtra(EXTRA_REQUEST_ID)
                ?: intent.getLongExtra(EXTRA_REQUEST_ID, -1L).takeIf { it > 0 }?.toString()
            if (!id.isNullOrBlank()) loadPaymentDetails(id)
        }
    }

    companion object {
        const val EXTRA_REQUEST_ID = "payment_request_id"
    }
}
