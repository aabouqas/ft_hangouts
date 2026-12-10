package dev.eledrissi.ft_hangouts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.example.fthangouts.DatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dev.eledrissi.ft_hangouts.adapters.ContactAdapter
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.utils.ContactActions
import kotlin.jvm.java
import androidx.core.content.edit
import dev.eledrissi.ft_hangouts.utils.LocaleHelper

class MainActivity : BaseActivity() {
    private val dbHelper = DatabaseHelper(this)
    private var contactsList: MutableList<Contact> = mutableListOf()
    private lateinit var adapter: ContactAdapter

    private var fab: FloatingActionButton? = null
    private lateinit var sharedPrefs : SharedPreferences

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

        sharedPrefs = getSharedPreferences("MyPrefs", MODE_PRIVATE)
        val listView = findViewById<ListView>(R.id.contact)
        fab = findViewById(R.id.floatingActionButton)
        fab?.setOnClickListener {
            val intent = Intent(this, CreateContactActivity::class.java)
            startActivity(intent)
        }

        supportActionBar?.title = getString(R.string.app_name)
        supportActionBar?.setDisplayShowHomeEnabled(true)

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

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate( R.menu.settings, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.header_color -> {
                true
            }
            R.id.language -> {
                val languages = arrayOf("English", "Español")
                var selectedIndex: Int = if (LocaleHelper.getSavedLanguage(this) == "en") 0 else 1
                val dialog =  AlertDialog.Builder(this)
                dialog.setTitle(R.string.language)
                dialog.setSingleChoiceItems(languages, selectedIndex, { dialog, which ->
                    selectedIndex = which
                })
                dialog.setPositiveButton(R.string.applay) { dialog, which ->
                    sharedPrefs.edit { putInt("language", selectedIndex) }
                    LocaleHelper.setLocale(applicationContext, languages[selectedIndex].take(2).lowercase())
                    invalidateOptionsMenu()
                    dialog.dismiss()
                }
                dialog.setNegativeButton(R.string.cancel) { dialog, which ->
                    dialog.dismiss()
                }
                dialog.show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        return super.onPrepareOptionsMenu(menu)
    }
}