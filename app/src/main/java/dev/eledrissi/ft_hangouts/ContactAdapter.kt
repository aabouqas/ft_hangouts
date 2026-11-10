package dev.eledrissi.ft_hangouts

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import com.example.fthangouts.DatabaseHelper
import dev.eledrissi.ft_hangouts.moduls.Contact


class ContactAdapter(context: Context, private val contacts: List<Contact>, private val onOptionSelected: (Contact, ContactActions) -> Unit) : ArrayAdapter<Contact>(context, 0, contacts) {
    private val dbHelper = DatabaseHelper(context)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false)
        val firstName = view.findViewById<TextView>(R.id.contact_name)
        val phone = view.findViewById<TextView>(R.id.contact_phone)
        val btnMenu = view.findViewById<ImageButton>(R.id.btn_menu)

        firstName.text = contacts[position].firstName
        phone.text = contacts[position].phone

        btnMenu.setOnClickListener { anchorView ->
            val popup = androidx.appcompat.widget.PopupMenu(context, anchorView)
            popup.menuInflater.inflate(R.menu.contact_item_menu, popup.menu)

            popup.setOnMenuItemClickListener { menuItem ->
                val currentContact = contacts[position]
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        onOptionSelected(currentContact, ContactActions.EDIT)
                        true
                    }
                    R.id.action_delete -> {
                        onOptionSelected(currentContact, ContactActions.DELETE)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
        return view
    }
}
