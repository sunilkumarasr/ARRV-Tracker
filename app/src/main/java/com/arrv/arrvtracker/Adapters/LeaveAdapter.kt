package com.arrv.arrvtracker.Adapters

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Activitys.Service.LeaveDetailActivity
import com.arrv.arrvtracker.Models.LeaveItem
import com.arrv.arrvtracker.Models.LeaveStatus
import com.arrv.arrvtracker.R

class LeaveAdapter : RecyclerView.Adapter<LeaveAdapter.LeaveViewHolder>() {

    private var items: List<LeaveItem> = emptyList()

    fun submitItems(newItems: List<LeaveItem>) {
        items = newItems.toList()
        notifyDataSetChanged()
    }

    class LeaveViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val line: View = view.findViewById(R.id.statusLine)
        val title: TextView = view.findViewById(R.id.txtLeaveTitle)
        val reason: TextView = view.findViewById(R.id.txtLeaveReason)
        val status: TextView = view.findViewById(R.id.txtLeaveStatus)
        val duration: TextView = view.findViewById(R.id.txtLeaveDuration)
        val action: TextView = view.findViewById(R.id.txtLeaveAction)
        val note: TextView = view.findViewById(R.id.txtLeaveNote)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LeaveViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_leave, parent, false)

        return LeaveViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: LeaveViewHolder,
        position: Int
    ) {
        val item = items[position]

        val accent: String
        val background: String
        val border: String
        val label: String

        when (item.status) {

            LeaveStatus.APPROVED -> {
                accent = "#059669"
                background = "#ECFDF5"
                border = "#BBF7D0"
                label = "● Approved"
            }

            LeaveStatus.PENDING -> {
                accent = "#D97706"
                background = "#FFFBEB"
                border = "#FDE68A"
                label = "● Pending review"
            }

            LeaveStatus.REJECTED -> {
                accent = "#F43F5E"
                background = "#FFF1F2"
                border = "#FECDD3"
                label = "● Rejected"
            }

            LeaveStatus.CANCELLED -> {
                accent = "#64748B"
                background = "#F1F5F9"
                border = "#CBD5E1"
                label = "● Cancelled"
            }
        }

        val color = Color.parseColor(accent)
        val density = holder.itemView.resources.displayMetrics.density

        with(holder) {
            title.text = item.title
            reason.text = "Reason: ${item.reason}"
            duration.text = "Duration: ${item.duration}"
            action.text = item.action
            status.text = label
            note.text = item.note

            note.visibility =
                if (item.note.isBlank()) View.GONE else View.VISIBLE

            line.setBackgroundColor(color)
            status.setTextColor(color)
            action.setTextColor(color)

            status.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 20f * density
                setColor(Color.parseColor(background))
                setStroke(
                    density.toInt().coerceAtLeast(1),
                    Color.parseColor(border)
                )
            }
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context

            val intent = Intent(context, LeaveDetailActivity::class.java)
            intent.putExtra("leave_id", item.id)

            Log.e("LEAVE_ADAPTER", "Sending ID: ${item.id}")

            context.startActivity(intent)
        }



    }

    override fun getItemCount(): Int = items.size
}