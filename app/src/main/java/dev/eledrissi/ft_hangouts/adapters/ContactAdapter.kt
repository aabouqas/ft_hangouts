package dev.eledrissi.ft_hangouts.adapters

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.android.material.imageview.ShapeableImageView
import dev.eledrissi.ft_hangouts.R
import dev.eledrissi.ft_hangouts.moduls.Contact


class ContactAdapter(
    context: Context,
    contacts: List<Contact>,
    private val onMessageClicked: (contact: Contact) -> Unit,
    val onCallClicked: (contact: Contact) -> Unit
) : ArrayAdapter<Contact>(context, 0, contacts) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false)
        val firstName = view.findViewById<TextView>(R.id.contact_name)
        val phone = view.findViewById<TextView>(R.id.contact_phone)
        val btnCall = view.findViewById<ImageButton>(R.id.btn_call)
        val btnMsg = view.findViewById<ImageButton>(R.id.btn_msg)
        val ivAvatar =  view.findViewById<ShapeableImageView>(R.id.ivAvatar)

        val contact = getItem(position) ?: return view

        firstName.text = contact.firstName
        phone.text = contact.phone

        if (!contact.avatarPath.isNullOrEmpty()) {
            ivAvatar.setImageURI(null)
            ivAvatar.setImageURI(contact.avatarPath.toUri())
        } else {
            ivAvatar.setImageResource(R.drawable.default_avatar)
        }

        btnCall.setOnClickListener { anchorView ->
            onCallClicked(contact)
        }
        btnMsg.setOnClickListener { anchorView ->
            onMessageClicked(contact)
        }

        val hasValidPhone = contact.phone.trim().isNotEmpty() && contact.phone.none { it.isLetter() }
        btnCall.isEnabled = hasValidPhone
        btnCall.alpha = if (hasValidPhone) 1.0f else 0.4f


        return view
    }



    fun refresh(contacts: List<Contact>) {
        clear()
        addAll(contacts)
        notifyDataSetChanged()
    }
}
