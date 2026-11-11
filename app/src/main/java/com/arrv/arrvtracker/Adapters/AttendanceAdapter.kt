package com.arrv.arrvtracker.Adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Models.AttendanceItem
import com.arrv.arrvtracker.R

class AttendanceAdapter(
    private val items: List<AttendanceItem>
) : RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {

    class AttendanceViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        val dayBadge: LinearLayout = itemView.findViewById(R.id.dayBadge)
        val txtDay: TextView = itemView.findViewById(R.id.txtDay)
        val txtDate: TextView = itemView.findViewById(R.id.txtDate)
        val txtLocation: TextView = itemView.findViewById(R.id.txtLocation)
        val statusDot: View = itemView.findViewById(R.id.statusDot)
        val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        val txtIn: TextView = itemView.findViewById(R.id.txtIn)
        val txtOut: TextView = itemView.findViewById(R.id.txtOut)
        val txtHours: TextView = itemView.findViewById(R.id.txtHours)
        val divider: View = itemView.findViewById(R.id.divider)
        val workFooter: LinearLayout = itemView.findViewById(R.id.workFooter)
        val leaveFooter: LinearLayout = itemView.findViewById(R.id.leaveFooter)
        val txtStartTime: TextView = itemView.findViewById(R.id.txtStartTime)
        val progressHours: ProgressBar = itemView.findViewById(R.id.progressHours)
        val txtWorkNote: TextView = itemView.findViewById(R.id.txtWorkNote)
        val txtLeaveReference: TextView =
            itemView.findViewById(R.id.txtLeaveReference)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AttendanceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attendance, parent, false)

        return AttendanceViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: AttendanceViewHolder,
        position: Int
    ) {
        val item = items[position]
        val color = Color.parseColor(item.color)
        val tint = ColorStateList.valueOf(color)

        with(holder) {
            txtDay.text = item.day
            txtDate.text = item.date
            txtLocation.text = item.location
            txtStatus.text = item.status
            txtIn.text = "In: ${item.inTime}"
            txtOut.text = "Out: ${item.outTime}"
            txtHours.text = item.hours
            txtStartTime.text = item.startTime
            txtWorkNote.text = item.note
            txtLeaveReference.text = item.leaveReference

            dayBadge.backgroundTintList = tint
            txtHours.backgroundTintList = tint
            txtStatus.setTextColor(color)
            txtWorkNote.setTextColor(color)

            progressHours.progress = item.progress.coerceIn(0, 100)
            progressHours.progressTintList = tint

            workFooter.visibility =
                if (item.isLeave) View.GONE else View.VISIBLE

            leaveFooter.visibility =
                if (item.isLeave) View.VISIBLE else View.GONE

            itemView.setBackgroundResource(
                if (item.isLeave) {
                    R.drawable.bg_attendance_leave
                } else {
                    R.drawable.bg_attendance_card
                }
            )

            txtLocation.setTextColor(
                Color.parseColor(
                    if (item.isLeave) "#BE123C" else "#334155"
                )
            )

            val timeColor = Color.parseColor(
                if (item.isLeave) "#94A3B8" else "#263347"
            )

            txtIn.setTextColor(timeColor)
            txtOut.setTextColor(timeColor)

            statusDot.backgroundTintList = ColorStateList.valueOf(
                Color.parseColor(
                    if (item.isLeave) "#FDA4AF" else "#CBD5E1"
                )
            )

            divider.setBackgroundColor(
                Color.parseColor(
                    if (item.isLeave) "#FFE4EC" else "#EEF2F7"
                )
            )
        }
    }

    override fun getItemCount(): Int = items.size
}