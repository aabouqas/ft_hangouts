package dev.eledrissi.ft_hangouts

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.widget.EditText
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.fthangouts.DatabaseHelper
import dev.eledrissi.ft_hangouts.MessageAdapter
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.moduls.Message

class ChatActivity : AppCompatActivity() {
    val dbHelper = DatabaseHelper(this)

    var contact : Contact? = null

    lateinit var etMessage: EditText
    lateinit var rvMessages: RecyclerView

    lateinit var messageAdapter: MessageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)
        etMessage = findViewById(R.id.et_message)
        rvMessages = findViewById(R.id.rv_messages)
        messageAdapter = MessageAdapter(this, mutableListOf())
//        rvMessages?.adapter = messageAdapter
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        checkAndRequestSmsPermissions()

        val contactId = intent.getLongExtra("contact_id", -1L)

        if (contactId == -1L) {
            finish()
            return
        }

        contact = dbHelper.getContactById(contactId) ?: run {
            finish()
            return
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

    private fun sendSmsMessage(message: Message) {
        if (message.content.isBlank()) return

        try {
            // SmsManager
            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            smsManager.sendTextMessage(contact!!.phone , null, message.content, null, null)

            val currentTime = System.currentTimeMillis()

            //  SQLite
            val insertedId = dbHelper.insertMessage(Message(
                id = 0,
                contactId = contact!!.id,
                content = message.content,
                timestamp = currentTime,
                isSent = true
            ))

            // 2. ListView
            val newMessage = Message(
                id = insertedId,
                contactId = contact!!.id,
                content = message.content,
                timestamp = currentTime,
                isSent = true
            )

            messageAdapter.addMessage(newMessage)

            // clear and scroll to latest msg
            etMessage.text.clear()
            rvMessages.smoothScrollToPosition(messageAdapter.count - 1)

        } catch (e: Exception) {
            showToast(this, "Failed to send SMS: ${e.message}")
        }
    }
}