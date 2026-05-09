package com.example.civicissue

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ComplaintAdapter(private val list: List<Complaint>) :
    RecyclerView.Adapter<ComplaintAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val issue: TextView = view.findViewById(R.id.issueType)
        val desc: TextView = view.findViewById(R.id.description)
        val loc: TextView = view.findViewById(R.id.location)
        val img: ImageView = view.findViewById(R.id.image)
        val date: TextView = view.findViewById(R.id.date)
        val time: TextView = view.findViewById(R.id.time)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_complaints, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.issue.text = item.issueType
        holder.desc.text = item.description
        holder.loc.text = item.location
        holder.date.text = "📅 ${item.date ?: "N/A"}"
        holder.time.text = "⏰ ${item.time ?: "N/A"}"

        Glide.with(holder.itemView.context)
            .load(item.image)
            .into(holder.img)
    }
}