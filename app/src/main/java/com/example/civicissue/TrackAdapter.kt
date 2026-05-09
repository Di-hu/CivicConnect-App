package com.example.civicissue

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TrackAdapter(private val list: List<Complaint>) :
    RecyclerView.Adapter<TrackAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val issue: TextView = view.findViewById(R.id.issueText)
        val status: TextView = view.findViewById(R.id.statusText)
        val date: TextView = view.findViewById(R.id.dateText)
        val time: TextView = view.findViewById(R.id.timeText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_track, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.issue.text = item.issueType ?: "No Issue"
        holder.status.text = item.status ?: "Unknown"

        // ✅ DATE & TIME
        holder.date.text = "📅 ${item.date ?: "N/A"}"
        holder.time.text = "⏰ ${item.time ?: "N/A"}"

        // 🎨 Status Color Logic
        when (item.status) {
            "Pending" -> holder.status.setTextColor(Color.RED)
            "Processing" -> holder.status.setTextColor(Color.YELLOW)
            "Done" -> holder.status.setTextColor(Color.GREEN)
            else -> holder.status.setTextColor(Color.WHITE)
        }
    }

    override fun getItemCount() = list.size
}