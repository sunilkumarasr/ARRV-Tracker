
package com.arrv.arrvtracker.Adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Models.DailyTask
import com.arrv.arrvtracker.R

class DailyTasksAdapter(
    private var items: List<DailyTask>,
    private val onPointConfirm: (taskId: Int, pointId: Int) -> Unit
) : RecyclerView.Adapter<DailyTasksAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val heading: TextView =
            view.findViewById(R.id.txtTaskHeading)

        val status: TextView =
            view.findViewById(R.id.txtTaskStatus)

        val date: TextView =
            view.findViewById(R.id.txtTaskDate)

        val pointsProgress: TextView =
            view.findViewById(R.id.txtPointsProgress)

        val progress: ProgressBar =
            view.findViewById(R.id.progressTask)

        val layoutPoints: LinearLayout =
            view.findViewById(R.id.layoutPoints)

        val adminNote: TextView =
            view.findViewById(R.id.txtAdminNote)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_daily_task, parent, false)

        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        val task = items[position]

        holder.heading.text = task.heading
        holder.status.text = task.statusLabel
        holder.date.text = task.dateLabel

        // Progress calculation
        holder.pointsProgress.text =
            "${task.donePoints} / ${task.totalPoints} completed"

        val percentage = if (task.totalPoints > 0) {
            (task.donePoints * 100) / task.totalPoints
        } else {
            0
        }

        holder.progress.progress = percentage.coerceIn(0, 100)

        // Status color
        when (task.status.lowercase()) {

            "assigned" -> {
                holder.status.setTextColor(Color.parseColor("#B7791F"))
                holder.status.setBackgroundColor(Color.parseColor("#FFF4D6"))
            }

            "submitted" -> {
                holder.status.setTextColor(Color.parseColor("#2563EB"))
                holder.status.setBackgroundColor(Color.parseColor("#DBEAFE"))
            }

            "approved" -> {
                holder.status.setTextColor(Color.parseColor("#15803D"))
                holder.status.setBackgroundColor(Color.parseColor("#DCFCE7"))
            }

            "rejected" -> {
                holder.status.setTextColor(Color.parseColor("#DC2626"))
                holder.status.setBackgroundColor(Color.parseColor("#FEE2E2"))
            }

            else -> {
                holder.status.setTextColor(Color.DKGRAY)
                holder.status.setBackgroundColor(Color.LTGRAY)
            }
        }

        // Checklist points
        holder.layoutPoints.removeAllViews()

        task.points.forEach { point ->

            val checkBox = LayoutInflater.from(holder.itemView.context)
                .inflate(
                    R.layout.item_task_point,
                    holder.layoutPoints,
                    false
                ) as CheckBox

            checkBox.text = point.title
            checkBox.isChecked = point.isDone
            checkBox.isEnabled = !point.isDone
            checkBox.isClickable = !point.isDone

            checkBox.setOnClickListener {

                // Keep unchecked until API confirms completion
                checkBox.isChecked = false

                AlertDialog.Builder(holder.itemView.context)
                    .setTitle("Confirm Completion")
                    .setMessage(
                        "Are you sure you want to complete this point?"
                    )
                    .setPositiveButton("Yes") { dialog, _ ->

                        onPointConfirm(task.id, point.id)

                        dialog.dismiss()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }

            holder.layoutPoints.addView(checkBox)
        }

        // Admin note
        if (!task.adminNote.isNullOrBlank()) {

            holder.adminNote.visibility = View.VISIBLE
            holder.adminNote.text = "Admin Note: ${task.adminNote}"

        } else {

            holder.adminNote.visibility = View.GONE
            holder.adminNote.text = ""
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<DailyTask>) {
        items = newItems
        notifyDataSetChanged()
    }
}
