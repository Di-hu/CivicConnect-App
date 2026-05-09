package com.example.civicissue

import android.content.Intent
import android.net.Uri
import android.text.method.LinkMovementMethod
import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.ArrayList

class ChatAdapter(private val list: ArrayList<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun getItemViewType(position: Int) =
        if (list[position].isUser) 1 else 2

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return if (viewType == 1) {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_user, parent, false)
            UserVH(v)
        } else {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_bot, parent, false)
            BotVH(v)
        }
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        val item = list[position]

        if (holder is UserVH) {
            holder.msg.text = item.message
            holder.msg.movementMethod = LinkMovementMethod.getInstance()
        }

        if (holder is BotVH) {
            holder.msg.text = item.message
            holder.msg.movementMethod = LinkMovementMethod.getInstance()

            // 🔥 CLICK LISTENER FOR CALL
            holder.msg.setOnClickListener {
                val number = extractNumber(item.message)

                if (number != null) {
                    val intent = Intent(Intent.ACTION_DIAL)
                    intent.data = Uri.parse("tel:$number")
                    holder.itemView.context.startActivity(intent)
                }
            }
        }
    }

    // 🔥 Extract number from text
    private fun extractNumber(text: String): String? {
        val regex = Regex("\\d{3,}")
        val match = regex.find(text)
        return match?.value
    }

    class UserVH(v: View) : RecyclerView.ViewHolder(v) {
        val msg: TextView = v.findViewById(R.id.msgText)
    }

    class BotVH(v: View) : RecyclerView.ViewHolder(v) {
        val msg: TextView = v.findViewById(R.id.msgText)
    }
}