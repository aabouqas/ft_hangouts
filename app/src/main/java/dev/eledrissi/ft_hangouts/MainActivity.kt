package dev.eledrissi.ft_hangouts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.ListView
import androidx.core.content.ContextCompat
import com.example.fthangouts.DatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dev.eledrissi.ft_hangouts.adapters.ContactAdapter
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.utils.ContactActions
import kotlin.jvm.java

class MainActivity : BaseActivity() {
    private val dbHelper = DatabaseHelper(this)
    private var contactsList: MutableList<Contact> = mutableListOf()
    private lateinit var adapter: ContactAdapter

    private var fab: FloatingActionButton? = null

    private val refreshReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            // Reload messages or contacts from SQLite here
            Log.d("SMS", "Refresh received")
            contactsList = dbHelper.getAllContactsList().toMutableList()
            adapter.refresh(contactsList)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val listView = findViewById<ListView>(R.id.contact)
        fab = findViewById(R.id.floatingActionButton)
        fab?.setOnClickListener {
            val intent = Intent(this, CreateContactActivity::class.java)
            startActivity(intent)
        }

        supportActionBar?.title = getString(R.string.app_name)

        contactsList = dbHelper.getAllContactsList().toMutableList()
        adapter = ContactAdapter(this, contactsList) { contact ->
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("contact_id", contact.id)
            startActivity(intent)
        }
        listView.adapter = adapter

        listView.setOnItemClickListener { parent, view, position, id ->
            val selectedContact = contactsList[position]
            val intent = Intent(this, CreateContactActivity::class.java)
            intent.putExtra("contact_id", selectedContact.id)
            startActivity(intent)
            // Handle contact selection here
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter("dev.eledrissi.ft_hangouts.NEW_SMS")
        ContextCompat.registerReceiver(
            this,
            refreshReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        adapter.refresh(dbHelper.getAllContactsList())
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(refreshReceiver)
    }
}