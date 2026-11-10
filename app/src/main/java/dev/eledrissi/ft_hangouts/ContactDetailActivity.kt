package dev.eledrissi.ft_hangouts

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fthangouts.DatabaseHelper
import dev.eledrissi.ft_hangouts.moduls.Contact

class ContactDetailActivity : BaseActivity() {
    var contact: Contact? = null




    val dbHelper = DatabaseHelper(this)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_contact_detail)

        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        val contactId = intent.getLongExtra("contact_id", -1L)
        Log.d("ContactDetailActivity", "Received contact ID: $contactId")
        if (contactId == -1L) {
            finish()
            return
        }
        contact = dbHelper.getContactById(contactId)
        if (contact == null) {
            finish()
            return
        }
        // Populate the UI with contact details

        val btnCall = findViewById<Button>(R.id.btn_call)
        val btnMessage = findViewById<Button>(R.id.btn_message)

        val tvName = findViewById<TextView>(R.id.tv_contact_name)
        val tvPhone = findViewById<TextView>(R.id.tv_contact_phone)
        val tvEmail = findViewById<TextView>(R.id.tv_contact_email)
        val tvAddress = findViewById<TextView>(R.id.tv_contact_address)

        contact?.let {
            tvName.text = "${it.firstName} ${it.lastName}"
            tvPhone.text = it.phone

            if (!it.email.isNullOrBlank()) {
                tvEmail.text = it.email
                tvEmail.visibility = View.VISIBLE
            } else {
                tvEmail.visibility = View.GONE
            }

            if (!it.address.isNullOrBlank()) {
                tvAddress.visibility = View.VISIBLE
                tvAddress.text = it.address
            } else {
                tvAddress.visibility = View.GONE
            }
        }

        btnCall.setOnClickListener {
            contact?.phone?.let { phone ->
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phone")
                }
                startActivity(intent)
            }
        }

        btnMessage.setOnClickListener {
            contact?.let {
                val intent = Intent(this, ChatActivity::class.java).apply {
                    putExtra("contact_id", it.id)
                    putExtra("contact_phone", it.phone)
                    putExtra("contact_name", "${it.firstName} ${it.lastName}")
                }
                startActivity(intent)
            }
        }
    }
}