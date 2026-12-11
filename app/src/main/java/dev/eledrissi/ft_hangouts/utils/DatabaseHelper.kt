package dev.eledrissi.ft_hangouts.utils

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.moduls.Message

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "ft_hangouts.db"
        const val DATABASE_VERSION = 4

        // Contacts Table
        const val TABLE_CONTACTS = "contacts"
        const val COL_CONTACT_ID = "id"
        const val COL_CONTACT_FIRST_NAME = "first_name"
        const val COL_CONTACT_LAST_NAME = "last_name"
        const val COL_CONTACT_PHONE = "phone"
        const val COL_CONTACT_EMAIL = "email"
        const val COL_CONTACT_ADDRESS = "address"

        // Messages Table
        const val TABLE_MESSAGES = "messages"
        const val COL_MSG_ID = "id"
        const val COL_MSG_CONTACT_ID = "contact_id"
        const val COL_MSG_CONTENT = "content"
        const val COL_MSG_TIMESTAMP = "timestamp"
        const val COL_MSG_IS_SENT = "is_sent"

        const val COL_CONTACT_CREATED_AT = "created_at"
        const val COL_CONTACT_UPDATED_AT = "updated_at"

        const val COL_CONTACT_AVATAR = "avatar_path"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Create Contacts Table with 5 fields
        val createContactsTable = """
            CREATE TABLE $TABLE_CONTACTS (
                $COL_CONTACT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CONTACT_FIRST_NAME TEXT NOT NULL,
                $COL_CONTACT_LAST_NAME TEXT,
                $COL_CONTACT_PHONE TEXT NOT NULL UNIQUE,
                $COL_CONTACT_EMAIL TEXT,
                $COL_CONTACT_ADDRESS TEXT,
                $COL_CONTACT_CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                $COL_CONTACT_UPDATED_AT TIMESTAMP DEFAULT NULL,
                $COL_CONTACT_AVATAR TEXT DEFAULT NULL
            )
        """.trimIndent()

        // 2. Create Messages Table
        val createMessagesTable = """
            CREATE TABLE $TABLE_MESSAGES (
                $COL_MSG_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MSG_CONTACT_ID INTEGER NOT NULL,
                $COL_MSG_CONTENT TEXT NOT NULL,
                $COL_MSG_TIMESTAMP INTEGER NOT NULL,
                $COL_MSG_IS_SENT INTEGER NOT NULL,
               FOREIGN KEY($COL_MSG_CONTACT_ID) REFERENCES $TABLE_CONTACTS(id) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createContactsTable)
        db.execSQL(createMessagesTable)
    }

    override fun onConfigure(db: SQLiteDatabase?) {
        super.onConfigure(db)
        db?.setForeignKeyConstraintsEnabled(true)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Drop older tables if version changes and recreate them
//        db.execSQL("DROP TABLE IF EXISTS $TABLE_MESSAGES")
//        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONTACTS")
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE $TABLE_CONTACTS ADD COLUMN $COL_CONTACT_AVATAR TEXT DEFAULT NULL")
        }
    }

    // Insert a new contact
    fun insertContact(contact: Contact): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_CONTACT_FIRST_NAME, contact.firstName)
            put(COL_CONTACT_LAST_NAME, contact.lastName)
            put(COL_CONTACT_PHONE, contact.phone)
            put(COL_CONTACT_EMAIL, contact.email)
            put(COL_CONTACT_ADDRESS, contact.address)
            put(COL_CONTACT_AVATAR, contact.avatarPath)
        }
        return db.insert(TABLE_CONTACTS, null, values)
    }

    // Update existing contact
    fun updateContact(contact: Contact): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_CONTACT_FIRST_NAME, contact.firstName)
            put(COL_CONTACT_LAST_NAME, contact.lastName)
            put(COL_CONTACT_PHONE, contact.phone)
            put(COL_CONTACT_EMAIL, contact.email)
            put(COL_CONTACT_ADDRESS, contact.address)
            put(COL_CONTACT_AVATAR, contact.avatarPath)
        }
        return db.update(TABLE_CONTACTS, values, "$COL_CONTACT_ID = ?", arrayOf(contact.id.toString()))
    }

    // Delete contact
    fun deleteContact(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_CONTACTS, "$COL_CONTACT_ID = ?", arrayOf(id.toString()))
    }

    // Fetch all contacts as a Cursor
    fun getAllContacts(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_CONTACTS ORDER BY $COL_CONTACT_FIRST_NAME ASC", null)
    }

    fun getAllContactsList() : List<Contact> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CONTACTS ORDER BY $COL_CONTACT_FIRST_NAME ASC", null)
        val contacts = mutableListOf<Contact>()
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_CONTACT_ID))
            val firstName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_FIRST_NAME))
            val lastName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_LAST_NAME))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_PHONE))
            val email = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_EMAIL))
            val address = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_ADDRESS))
            val avatarPath = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_AVATAR))
            contacts.add (
                Contact(
                    id,
                    firstName,
                    lastName,
                    phone,
                    email,
                    address,
                    avatarPath
                )
            )
        }
        cursor.close()
        return contacts
    }

    fun getContactById(id: Long): Contact? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CONTACTS WHERE $COL_CONTACT_ID = ?", arrayOf(id.toString()))
        if (cursor.count == 0) {
            cursor.close()
            return null
        }
         cursor.moveToFirst()
        val firstName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_FIRST_NAME))
        val lastName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_LAST_NAME))
        val phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_PHONE))
        val email = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_EMAIL))
        val address = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_ADDRESS))
        val avatarPath = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_AVATAR))
        cursor.close()
        return Contact(id, firstName, lastName, phone, email, address, avatarPath)
    }

    fun getContactByPhoneNumber(phoneNumber: String): Contact? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CONTACTS WHERE $COL_CONTACT_PHONE = ?", arrayOf(phoneNumber))
        if (cursor.count == 0) {
            cursor.close()
            return null
        }
        cursor.moveToFirst()
        val firstName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_FIRST_NAME))
        val lastName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_LAST_NAME))
        val phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_PHONE))
        val email = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_EMAIL))
        val address = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_ADDRESS))
        val avatarPath = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_AVATAR))
        val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_CONTACT_ID))
        cursor.close()
        return Contact(id, firstName, lastName, phone, email, address, avatarPath)
    }

    // MSG CRUD
    fun insertMessage(message: Message): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_MSG_CONTACT_ID, message.contactId)
            put(COL_MSG_CONTENT, message.content)
            put(COL_MSG_TIMESTAMP, message.timestamp)
            put(COL_MSG_IS_SENT, if (message.isSent) 1 else 0)
        }
        return db.insert(TABLE_MESSAGES, null, values)
    }

    fun getMessagesByContactId(contactId: Long): MutableList<Message> {
        val messages = mutableListOf<Message>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_MESSAGES,
            null,
            "$COL_MSG_CONTACT_ID = ?",
            arrayOf(contactId.toString()),
            null,
            null,
            "$COL_MSG_TIMESTAMP ASC"
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val id = it.getLong(it.getColumnIndexOrThrow(COL_MSG_ID))
                    val content = it.getString(it.getColumnIndexOrThrow(COL_MSG_CONTENT))
                    val timestamp = it.getLong(it.getColumnIndexOrThrow(COL_MSG_TIMESTAMP))
                    val isSent = it.getInt(it.getColumnIndexOrThrow(COL_MSG_IS_SENT)) == 1

                    messages.add(Message(id, contactId, content, timestamp, isSent))
                } while (it.moveToNext())
            }
        }
        return messages
    }
}