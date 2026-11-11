
package com.arrv.arrvtracker.Adapters

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Activitys.Service.PaymentDetailsActivity
import com.arrv.arrvtracker.Models.PaymentRequest
import com.arrv.arrvtracker.R

class PaymentRequestsAdapter(
    private val list: ArrayList<PaymentRequest>,
    private val onClick: (PaymentRequest) -> Unit
) : RecyclerView.Adapter<PaymentRequestsAdapter.PaymentViewHolder>() {

    class PaymentViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val tvRequestNo: TextView =
            view.findViewById(R.id.tvRequestNo)

        val tvType: TextView =
            view.findViewById(R.id.tvType)

        val tvScope: TextView =
            view.findViewById(R.id.tvScope)

        val tvAmount: TextView =
            view.findViewById(R.id.tvAmount)

        val tvSite: TextView =
            view.findViewById(R.id.tvSite)

        val tvDate: TextView =
            view.findViewById(R.id.tvDate)

        val tvStatus: TextView =
            view.findViewById(R.id.tvStatus)

        val tvRequestedBy: TextView =
            view.findViewById(R.id.tvRequestedBy)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PaymentViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment_request, parent, false)

        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: PaymentViewHolder,
        position: Int
    ) {

        val item = list[position]

        holder.tvRequestNo.text =
            item.requestNo ?: "N/A"

        holder.tvType.text =
            item.type?.replaceFirstChar { it.uppercase() } ?: "N/A"

        holder.tvScope.text =
            item.scope ?: "N/A"

        holder.tvAmount.text =
            item.amountText ?: "₹${item.amount ?: 0.0}"

        holder.tvSite.text =
            "Site: ${item.site ?: "N/A"}"

        holder.tvDate.text =
            "Date: ${item.requestDate ?: "N/A"}"

        holder.tvStatus.text =
            item.statusLabel ?: item.status ?: "N/A"

        holder.tvRequestedBy.text =
            "Requested by: ${item.requestedBy?.name ?: "N/A"}"

        val statusColor = when (
            item.status?.lowercase()
        ) {
            "approved" -> Color.parseColor("#16834A")
            "pending" -> Color.parseColor("#D58A00")
            "rejected" -> Color.parseColor("#D32F2F")
            else -> Color.DKGRAY
        }

        holder.tvStatus.setTextColor(statusColor)

        holder.itemView.setOnClickListener {

            val context = holder.itemView.context

            val intent = Intent(context, PaymentDetailsActivity::class.java)

            intent.putExtra(
                "requestId",
                item.id.toString()
            )

            context.startActivity(intent)
        }

    }

    override fun getItemCount(): Int = list.size
}
