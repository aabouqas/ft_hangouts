package dev.eledrissi.ft_hangouts

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dev.eledrissi.ft_hangouts.utils.DatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dev.eledrissi.ft_hangouts.adapters.ContactAdapter
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.utils.ContactActions
import kotlin.jvm.java
import androidx.core.content.edit
import dev.eledrissi.ft_hangouts.utils.LocaleHelper
import androidx.core.graphics.drawable.toDrawable
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import dev.eledrissi.ft_hangouts.utils.ColorHelper

class MainActivity : BaseActivity() {
    private val dbHelper = DatabaseHelper(this)
    private var contactsList: MutableList<Contact> = mutableListOf()
    private lateinit var adapter: ContactAdapter

    private var fab: ExtendedFloatingActionButton? = null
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
        adapter = ContactAdapter(
            this,
            contactsList,
            onMessageClicked =  { contact ->
                val intent = Intent(this, ChatActivity::class.java)
                intent.putExtra("contact_id", contact.id)
                startActivity(intent)
            },
            onCallClicked = { contact ->
                makeDirectCall(contact.phone)
            }
        )
        listView.adapter = adapter

        listView.setOnItemClickListener { parent, view, position, id ->
            val selectedContact = contactsList[position]
            val intent = Intent(this, CreateContactActivity::class.java)
            intent.putExtra("contact_id", selectedContact.id)
            startActivity(intent)
            // Handle contact selection here
        }
    }

    private fun makeDirectCall(phoneNumber: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            val callIntent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$phoneNumber"))
            startActivity(callIntent)
        } else {
            val REQUEST_CALL_PERMISSION = 0
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                REQUEST_CALL_PERMISSION
            )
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
                val colors = mapOf<String, Int>(
                    "Amber yellow" to ContextCompat.getColor(this, R.color.amber_yellow),
                    "Soft blue" to ContextCompat.getColor(this, R.color.soft_blue),
                    "Sage green" to ContextCompat.getColor(this, R.color.sage_green),
                )
                var selectedColor: Int = sharedPrefs.getInt("header_color_index", 0)
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.header_color)
                    .setSingleChoiceItems(colors.keys.toTypedArray(), selectedColor, {dialog, which ->
                        selectedColor = which
                    })
                    .setPositiveButton(R.string.applay) {dialog, which ->
                        val chosenColor = colors.values.toTypedArray()[selectedColor]
                        sharedPrefs.edit {
                            putInt("header_color", chosenColor)
                            putInt("header_color_index", selectedColor)
                        }
                        dialog.dismiss()
                        recreate()
                    }
                    .setNegativeButton(R.string.cancel) {dialog, which ->
                        dialog.dismiss()
                    }
                    .show()
                true
            }
            R.id.language -> {
                val languages = arrayOf("English", "Español")
                var selectedIndex: Int = if (LocaleHelper.getSavedLanguage(this) == "en") 0 else 1
                MaterialAlertDialogBuilder(this)
                .setTitle(R.string.language)
                .setSingleChoiceItems(languages, selectedIndex, { dialog, which ->
                    selectedIndex = which
                })
                .setPositiveButton(R.string.applay) { dialog, which ->
                    sharedPrefs.edit { putInt("language", selectedIndex) }
                    LocaleHelper.setLocale(applicationContext, languages[selectedIndex].take(2).lowercase())
                    dialog.dismiss()
                    recreate()
                }
                .setNegativeButton(R.string.cancel) { dialog, which ->
                    dialog.dismiss()
                }
                .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}