package dev.eledrissi.ft_hangouts.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import dev.eledrissi.ft_hangouts.R
import dev.eledrissi.ft_hangouts.moduls.Message
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessageAdapter(
    private val context: Context,
    private val messages: MutableList<Message>
) : BaseAdapter() {

    private val VIEW_TYPE_SENT = 0
    private val VIEW_TYPE_RECEIVED = 1

    override fun getCount(): Int = messages.size

    override fun getItem(position: Int): Message = messages[position]

    override fun getItemId(position: Int): Long = messages[position].id

    override fun getViewTypeCount(): Int = 2

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isSent) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        val message = getItem(position)
        val viewType = getItemViewType(position)

        if (convertView == null) {
            val layoutId = if (viewType == VIEW_TYPE_SENT) {
                R.layout.item_message_sent
            } else {
                R.layout.item_message_received
            }
            view = LayoutInflater.from(context).inflate(layoutId, parent, false)
            holder = ViewHolder(
                view.findViewById(R.id.tv_message_body),
                view.findViewById(R.id.tv_message_time)
            )
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        holder.tvBody.text = message.content

        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        holder.tvTime.text = sdf.format(Date(message.timestamp))

        return view
    }
    fun refresh(messages: List<Message>) {
        this.messages.clear()
        this.messages.addAll(messages)
        notifyDataSetChanged()
    }

    fun addMessage(message: Message) {
        messages.add(message)
        notifyDataSetChanged()
    }


    private class ViewHolder(
        val tvBody: TextView,
        val tvTime: TextView
    )
}