package com.arrv.arrvtracker.Adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Models.FaqItem
import com.arrv.arrvtracker.R

class FaqAdapter(
    private val faqList: List<FaqItem>
) : RecyclerView.Adapter<FaqAdapter.FaqViewHolder>() {

    private var expandedPosition = -1

    inner class FaqViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val txtQuestion: TextView =
            itemView.findViewById(R.id.txtQuestion)

        val txtAnswer: TextView =
            itemView.findViewById(R.id.txtAnswer)

        val imgArrow: ImageView =
            itemView.findViewById(R.id.imgArrow)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FaqViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_faq, parent, false)

        return FaqViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: FaqViewHolder,
        position: Int
    ) {

        val item = faqList[position]

        holder.txtQuestion.text = item.question
        holder.txtAnswer.text = item.answer

        val isExpanded = position == expandedPosition

        holder.txtAnswer.visibility =
            if (isExpanded) View.VISIBLE else View.GONE

        holder.imgArrow.rotation =
            if (isExpanded) 180f else 0f

        holder.itemView.setOnClickListener {

            val previousPosition = expandedPosition

            expandedPosition =
                if (isExpanded) -1 else position

            if (previousPosition != -1) {
                notifyItemChanged(previousPosition)
            }

            if (expandedPosition != -1) {
                notifyItemChanged(expandedPosition)
            }
        }
    }

    override fun getItemCount(): Int = faqList.size
}