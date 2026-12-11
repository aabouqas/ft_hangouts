package dev.eledrissi.ft_hangouts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import dev.eledrissi.ft_hangouts.utils.DatabaseHelper
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.moduls.Message

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION && context != null) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            Log.d("SMS", messages.contentToString())
            val db = DatabaseHelper(context)
            val senderNumber = messages.firstOrNull()?.displayOriginatingAddress ?: return
            for (sms in messages) {
                val body = sms.displayMessageBody ?: ""
                val contact = db.getContactByPhoneNumber(senderNumber)
                var contactId = 0L
                if (contact == null) {
                    contactId = db.insertContact(
                        Contact(
                            id = 0,
                            firstName = senderNumber,
                            lastName = "",
                            phone = senderNumber,
                            email = "",
                            address = ""
                        )
                    )
                }
                val newMsg = Message(
                    id = 0,
                    contactId = contact?.id ?: contactId,
                    content = body,
                    isSent = false,
                    timestamp = System.currentTimeMillis()
                )
                db.insertMessage(newMsg)
                Log.d("SMS", "newMsg ==> $newMsg");
                val refreshIntent = Intent("dev.eledrissi.ft_hangouts.NEW_SMS").apply {
                    setPackage(context.packageName)
                    putExtra("contact_id", newMsg.contactId)
                }
                context.sendBroadcast(refreshIntent)
            }
        }
    }
}