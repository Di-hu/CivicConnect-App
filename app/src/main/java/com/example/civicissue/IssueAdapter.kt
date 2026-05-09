package com.example.civicissue

import android.net.Uri
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView

class IssueAdapter(private val list: ArrayList<IssueModel>) :
    RecyclerView.Adapter<IssueAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgIssue)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val desc: TextView = view.findViewById(R.id.tvDesc)
        val location: TextView = view.findViewById(R.id.tvLocation)
        val status: TextView = view.findViewById(R.id.tvStatus)
        val date: TextView = view.findViewById(R.id.tvDate)
        val time: TextView = view.findViewById(R.id.tvTime)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_issue, parent, false)
        )
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        // ✅ SAFE TEXT
        holder.title.text = item.title ?: "No Title"
        holder.desc.text = item.description ?: "No Description"
        holder.location.text =
            "📍 ${item.latitude ?: 0.0}, ${item.longitude ?: 0.0}"
        holder.status.text = "Status: ${item.status ?: "Pending"}"
        holder.date.text = "📅 ${item.date ?: "N/A"}"
        holder.time.text = "⏰ ${item.time ?: "N/A"}"

        // ✅ SAFE IMAGE LOAD (NO CRASH)
        try {
            if (!item.imageUri.isNullOrEmpty()) {
                holder.img.setImageURI(Uri.parse(item.imageUri))
            } else {
                holder.img.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } catch (e: Exception) {
            holder.img.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }
}