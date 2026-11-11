package com.arrv.arrvtracker.Adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.graphics.Color
import android.text.TextUtils
import com.arrv.arrvtracker.Models.DashboardAnnouncement
import com.arrv.arrvtracker.R


class AnnouncementAdapter(
    private val announcements: ArrayList<DashboardAnnouncement>
) : RecyclerView.Adapter<AnnouncementAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView =
            itemView.findViewById(R.id.TitleAnnouncements)

        val date: TextView =
            itemView.findViewById(R.id.DateAnnouncements)

        val body: TextView =
            itemView.findViewById(R.id.bodyAnnouncements)

        val viewMore: TextView =
            itemView.findViewById(R.id.tvViewMore)

        val colorView: View =
            itemView.findViewById(R.id.viewAnnouncements)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_announcement, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val item = announcements[position]

        holder.title.text = item.title.orEmpty()
        holder.date.text = item.date.orEmpty()
        holder.body.text = item.body.orEmpty()

        holder.body.maxLines = 2
        holder.body.ellipsize = TextUtils.TruncateAt.END

        holder.viewMore.visibility = View.GONE
        holder.viewMore.text = "View More"

        holder.body.post {
            val lineCount = holder.body.lineCount

            holder.viewMore.visibility =
                if (lineCount > 1) View.VISIBLE else View.GONE
        }

        holder.viewMore.setOnClickListener {
            if (holder.body.maxLines == 2) {
                holder.body.maxLines = Int.MAX_VALUE
                holder.body.ellipsize = null
                holder.viewMore.text = "View Less"
            } else {
                holder.body.maxLines = 2
                holder.body.ellipsize = TextUtils.TruncateAt.END
                holder.viewMore.text = "View More"
            }
        }


        val color = when (item.color?.lowercase()) {
            "green" -> "#10B981"
            "red" -> "#EF4444"
            "blue" -> "#3B82F6"
            "yellow" -> "#F59E0B"
            "orange" -> "#F97316"
            "purple" -> "#8B5CF6"
            else -> "#10B981"
        }

        holder.colorView.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                Color.parseColor(color)
            )
    }

    override fun getItemCount(): Int = announcements.size

}