package dev.eledrissi.ft_hangouts

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ListView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import dev.eledrissi.ft_hangouts.adapters.MessageAdapter
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.utils.DatabaseHelper
import dev.eledrissi.ft_hangouts.moduls.Message
import dev.eledrissi.ft_hangouts.utils.showToast

class ChatActivity : BaseActivity() {
    val dbHelper = DatabaseHelper(this)

    var contact : Contact? = null

    var messages: MutableList<Message> = mutableListOf()

    lateinit var etMessage: EditText
    lateinit var rvMessages: ListView
    lateinit var btn_send_sms: ImageButton

    lateinit var messageAdapter: MessageAdapter

    var contactId: Long = 0L

    private val chatRefreshReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val incomingContactId = intent?.getLongExtra("contact_id", -1L)
            Log.d("SMS", "incomingContactId ==> $incomingContactId");
            if (incomingContactId == contact?.id) {
                messageAdapter.refresh(dbHelper.getMessagesByContactId(contactId))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)
        etMessage = findViewById(R.id.et_message)
        rvMessages = findViewById(R.id.rv_messages)
        btn_send_sms = findViewById(R.id.btn_send_sms)


        contactId = intent.getLongExtra("contact_id", -1L)
        contact = dbHelper.getContactById(contactId) ?: run {
            finish()
            return
        }

        if (contactId == -1L || contact == null) {
            finish()
            return
        }
        val savedMessages = dbHelper.getMessagesByContactId(contact!!.id)

        supportActionBar?.title = "${contact!!.firstName} ${contact!!.lastName}"
        supportActionBar?.subtitle = contact!!.phone
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        messageAdapter = MessageAdapter(this, savedMessages)
        rvMessages.adapter = messageAdapter
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        checkAndRequestSmsPermissions()

        btn_send_sms.setOnClickListener {
            sendSmsMessage()
        }

    }

    val requestSmsPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val sendGranted = permissions[Manifest.permission.SEND_SMS] ?: false
        val receiveGranted = permissions[Manifest.permission.RECEIVE_SMS] ?: false

        if (sendGranted && receiveGranted) {
            // accepted
        } else {
            // rejected
        }
    }

    private fun checkAndRequestSmsPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.SEND_SMS)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.RECEIVE_SMS)
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestSmsPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    private fun sendSmsMessage() {
        val msg = etMessage.text.toString()
        if (msg.isEmpty()) return

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            checkAndRequestSmsPermissions()
            return
        }

        try {
            // SmsManager
            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            smsManager.sendTextMessage(
                contact!!.phone,
                null,
                msg,
                null,
                null
            )

            val currentTime = System.currentTimeMillis()

            //  SQLite
            val insertedId = dbHelper.insertMessage(
                Message(
                    contactId = contact!!.id,
                    content = msg,
                    timestamp = currentTime,
                    isSent = true
                )
            )

            // 2. ListView
            val newMessage = Message(
                id = insertedId,
                contactId = contact!!.id,
                content = msg,
                timestamp = currentTime,
                isSent = true
            )

            messageAdapter.addMessage(newMessage)

            // clear and scroll to latest msg
            etMessage.text.clear()

        } catch (e: Exception) {
            showToast(this, "Failed to send SMS: ${e.message}")
        }
    }

    override fun onResume() {
        super.onResume()
        val updatedMessages = dbHelper.getMessagesByContactId(contactId)
        messageAdapter.refresh(updatedMessages)
        ContextCompat.registerReceiver(
            this,
            chatRefreshReceiver,
            IntentFilter("dev.eledrissi.ft_hangouts.NEW_SMS"),
            ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(chatRefreshReceiver)
    }
}