package dev.eledrissi.ft_hangouts

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fthangouts.DatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dev.eledrissi.ft_hangouts.moduls.Contact
import kotlin.jvm.java

class MainActivity : BaseActivity() {
    private val dbHelper = DatabaseHelper(this)
    private var contactsList: MutableList<Contact> = mutableListOf()
    private lateinit var adapter: ContactAdapter

    private var fab: FloatingActionButton? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val listView = findViewById<ListView>(R.id.contact)
        fab = findViewById(R.id.floatingActionButton)
        fab?.setOnClickListener {
            val intent = Intent(this, CreateContactActivity::class.java)
            startActivity(intent)
        }

        contactsList = dbHelper.getAllContactsList().toMutableList()
        adapter = ContactAdapter(this, contactsList) {
                contact, action ->
            when (action) {
                ContactActions.EDIT -> {
                    val intent = Intent(this, CreateContactActivity::class.java)
                    intent.putExtra("contact_id", contact.id)
                    startActivity(intent)
                }
                ContactActions.DELETE -> {
                    dbHelper.deleteContact(contact.id)
                    contactsList.remove(contact)
                    adapter.notifyDataSetChanged()
                }
            }
        }
        listView.adapter = adapter

        listView.setOnItemClickListener { parent, view, position, id ->
            val selectedContact = contactsList[position]
            val intent = Intent(this, ContactDetailActivity::class.java)
            intent.putExtra("contact_id", selectedContact.id)
            startActivity(intent)
            // Handle contact selection here
        }
    }

    override fun onResume() {
        super.onResume()
        contactsList.clear()
        contactsList.addAll(dbHelper.getAllContactsList())
        adapter.notifyDataSetChanged()
    }
}