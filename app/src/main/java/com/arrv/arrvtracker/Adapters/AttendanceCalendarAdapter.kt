package com.arrv.arrvtracker.Adapters

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Models.AttendanceDay
import com.arrv.arrvtracker.Models.AttendanceStatus
import com.arrv.arrvtracker.R

class AttendanceCalendarAdapter(
    private val items: ArrayList<AttendanceDay>,
    private val onClick: (AttendanceDay) -> Unit
) : RecyclerView.Adapter<AttendanceCalendarAdapter.DayViewHolder>() {

    class DayViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtDay: TextView = view.findViewById(R.id.txtDay)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)

        return DayViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val item = items[position]
        val density = holder.itemView.resources.displayMetrics.density

        val backgroundColor = when {
            !item.isCurrentMonth -> "#F8FAFC"
            item.status == AttendanceStatus.PRESENT -> "#10B981"
            item.status == AttendanceStatus.ABSENT -> "#F43F5E"
            item.status == AttendanceStatus.LEAVE -> "#FF7911"
            else -> "#F1F5F9"
        }

        val textColor = when {
            !item.isCurrentMonth -> "#CBD5E1"
            item.status == AttendanceStatus.OFF -> "#94A3B8"
            else -> "#FFFFFF"
        }

        holder.txtDay.text = item.day.toString()
        holder.txtDay.setTextColor(Color.parseColor(textColor))

        holder.txtDay.background = GradientDrawable().apply {
            setColor(Color.parseColor(backgroundColor))
            cornerRadius = 12f * density
        }

        holder.itemView.setOnClickListener {
            if (item.isCurrentMonth) {
                onClick(item)
            }
        }
    }

    fun updateItems(newItems: ArrayList<AttendanceDay>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}