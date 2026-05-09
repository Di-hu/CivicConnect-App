package com.example.civicissue

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

class AdminComplaintAdapter(private val list: List<Complaint>) :
    RecyclerView.Adapter<AdminComplaintAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val sno: TextView = view.findViewById(R.id.sno)
        val icon: ImageView = view.findViewById(R.id.icon)
        val title: TextView = view.findViewById(R.id.title)
        val desc: TextView = view.findViewById(R.id.desc)
        val status: TextView = view.findViewById(R.id.status)
        val btnUpdate: Button = view.findViewById(R.id.btnUpdate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_complaint, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        // ✅ BASIC DATA
        holder.sno.text = (position + 1).toString()
        holder.title.text = item.issueType
        holder.desc.text = item.description

        // 🔥 ICON (THIS WAS YOUR ISSUE)
        when (item.issueType) {
            "Electricity" -> holder.icon.setImageResource(R.drawable.img_14)
            "Water" -> holder.icon.setImageResource(R.drawable.img_15)
            "Road" -> holder.icon.setImageResource(R.drawable.img_16)
            "Garbage" -> holder.icon.setImageResource(R.drawable.img_20)
            "Other" -> holder.icon.setImageResource(R.drawable.img_19)
            else -> holder.icon.setImageResource(R.drawable.img_19)
        }

        // 🔥 STATUS UI
        holder.status.text = item.status
        setStatusColor(holder.status, item.status)

        holder.btnUpdate.text = "Update"

        // 🔥 POPUP MENU FOR STATUS UPDATE (BEST METHOD)
        holder.btnUpdate.setOnClickListener {

            val popup = PopupMenu(holder.itemView.context, holder.btnUpdate)

            popup.menu.add("Pending")
            popup.menu.add("Processing")
            popup.menu.add("Done")

            popup.setOnMenuItemClickListener { menuItem ->

                val newStatus = menuItem.title.toString()

                if (newStatus == item.status) return@setOnMenuItemClickListener true

                FirebaseDatabase.getInstance()
                    .getReference("Complaints")
                    .child(item.id)
                    .child("status")
                    .setValue(newStatus)
                    .addOnSuccessListener {

                        // 🔥 UPDATE LOCAL DATA
                        item.status = newStatus

                        // 🔥 UPDATE UI
                        holder.status.text = newStatus
                        setStatusColor(holder.status, newStatus)

                        Toast.makeText(
                            holder.itemView.context,
                            "Updated to $newStatus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                true
            }

            popup.show()
        }
    }

    // 🔥 STATUS COLOR FUNCTION
    private fun setStatusColor(view: TextView, status: String) {
        when (status) {
            "Pending" -> view.setBackgroundResource(R.drawable.bg_status_pending)
            "Processing" -> view.setBackgroundResource(R.drawable.bg_status_processing)
            "Done" -> view.setBackgroundResource(R.drawable.bg_status_done)
        }
    }

    override fun getItemCount() = list.size
}