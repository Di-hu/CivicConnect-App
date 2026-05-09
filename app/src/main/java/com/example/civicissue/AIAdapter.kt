package com.example.civicissue
import androidx.recyclerview.widget.RecyclerView
import android.view.*
import android.widget.TextView

class AIAdapter(private val list: List<AIModel>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val USER = 1
    private val AI = 2

    override fun getItemViewType(position: Int): Int {
        return if (list[position].isUser) USER else AI
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        val inflater = LayoutInflater.from(parent.context)

        return if (viewType == USER) {
            val view = inflater.inflate(R.layout.item_chat_user, parent, false)
            UserHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_chat_ai, parent, false)
            AIHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        val item = list[position]

        if (holder is UserHolder) {
            holder.text.text = item.message
        } else if (holder is AIHolder) {
            holder.text.text = item.message
        }
    }

    override fun getItemCount() = list.size

    class UserHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.chatText)
    }

    class AIHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.chatText)
    }
}