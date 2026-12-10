package dev.eledrissi.ft_hangouts.adapters

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import com.example.fthangouts.DatabaseHelper
import dev.eledrissi.ft_hangouts.R
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.utils.ContactActions
import androidx.core.net.toUri


class ContactAdapter(context: Context, contacts: List<Contact>, private val onMessageClicked: (contact: Contact) -> Unit, val onCallClicked: (contact: Contact) -> Unit) : ArrayAdapter<Contact>(context, 0, contacts) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false)
        val firstName = view.findViewById<TextView>(R.id.contact_name)
        val phone = view.findViewById<TextView>(R.id.contact_phone)
        val btnCall = view.findViewById<ImageButton>(R.id.btn_call)
        val btnMsg = view.findViewById<ImageButton>(R.id.btn_msg)

        val contact = getItem(position) ?: return view

        firstName.text = contact.firstName
        phone.text = contact.phone

        btnCall.setOnClickListener { anchorView ->
            onCallClicked(contact)
//            val intent = Intent(Intent.ACTION_CALL, "tel:${contact.phone}".toUri())
//            context.startActivity(intent)
        }
        btnMsg.setOnClickListener { anchorView ->
            onMessageClicked(contact)
        }
        return view
    }



    fun refresh(contacts: List<Contact>) {
        clear()
        addAll(contacts)
        notifyDataSetChanged()
    }
}
