package com.arrv.arrvtracker.Adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Models.WorkLogItem
import com.arrv.arrvtracker.R

class WorkLogsAdapter(
    private var items: List<WorkLogItem>,
    private val onEditClick: (WorkLogItem) -> Unit
) : RecyclerView.Adapter<WorkLogsAdapter.WorkLogViewHolder>() {

    inner class WorkLogViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvHours: TextView = itemView.findViewById(R.id.tvHours)
        val tvEdit: TextView = itemView.findViewById(R.id.tvEdit)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkLogViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_work_log, parent, false)

        return WorkLogViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkLogViewHolder,
        position: Int
    ) {

        val item = items[position]

        holder.tvDate.text = item.dateLabel.orEmpty()
        holder.tvLocation.text = item.locationLabel.orEmpty()
        holder.tvDescription.text = item.description.orEmpty()
        holder.tvHours.text = "${item.hours ?: 0.0} hrs"

//        holder.tvEdit.visibility =
//            if (item.canEdit == true) View.VISIBLE else View.GONE

        holder.tvEdit.setOnClickListener {
            onEditClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<WorkLogItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
