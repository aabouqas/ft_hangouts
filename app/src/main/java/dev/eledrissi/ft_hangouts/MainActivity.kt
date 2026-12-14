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
import android.view.View
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.net.toUri

class MainActivity : BaseActivity() {
    private var contactsList: MutableList<Contact> = mutableListOf()
    private lateinit var adapter: ContactAdapter

    private var fab: ExtendedFloatingActionButton? = null
    private lateinit var sharedPrefs : SharedPreferences


    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Optional: check which ones were granted or denied
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            Toast.makeText(this, "Some permissions are needed for SMS and calls", Toast.LENGTH_SHORT).show()
        }
    }

    private val emptyStateLayout: LinearLayout by lazy {
        findViewById(R.id.emptyStateLayout)
    }

    private  val listView by lazy {
        findViewById<ListView>(R.id.contact)
    }

    private val refreshReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            // Reload messages or contacts from SQLite here
            Log.d("SMS", "Refresh received")
            contactsList = dbHelper.getAllContactsList().toMutableList()
            adapter.refresh(contactsList)
            handleListViewVisibility()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        checkAndRequestPermissions()

        sharedPrefs = getSharedPreferences("MyPrefs", MODE_PRIVATE)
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

        handleListViewVisibility()


        listView.setOnItemClickListener { parent, view, position, id ->
            val selectedContact = adapter.getItem(position)
            val intent = Intent(this, CreateContactActivity::class.java)
            intent.putExtra("contact_id", selectedContact?.id)
            startActivity(intent)
            // Handle contact selection here
        }
    }

    private fun handleListViewVisibility() {
        Log.d("Visibility", "handleListViewVisibility called ${listView.adapter.count}")
        if (contactsList.isEmpty()) {
            emptyStateLayout.visibility = View.VISIBLE
            listView.visibility = View.GONE
        } else {
            emptyStateLayout.visibility = View.GONE
            listView.visibility = View.VISIBLE
        }
    }

    private fun makeDirectCall(phoneNumber: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            val callIntent = Intent(Intent.ACTION_CALL, "tel:$phoneNumber".toUri())
            startActivity(callIntent)
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_DENIED) {
            Toast.makeText(this, "Permission denied, Please allow it from settings.", Toast.LENGTH_SHORT).show()
        } else {
            val REQUEST_CALL_PERMISSION = 100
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
        handleListViewVisibility()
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
    private fun checkAndRequestPermissions() {
        val requiredPermissions = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE
        )

        // Filter only the permissions that are NOT granted yet
        val missingPermissions = requiredPermissions.filter { permission ->
            ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED
        }

        // Launch the system dialog only if at least one permission is missing
        if (missingPermissions.isNotEmpty()) {
            requestPermissionsLauncher.launch(missingPermissions.toTypedArray())
        }
    }
}