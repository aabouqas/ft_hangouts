package dev.eledrissi.ft_hangouts

import android.content.Context
import android.graphics.Color
import android.graphics.ColorFilter
import android.os.Bundle
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import com.example.fthangouts.DatabaseHelper
import dev.eledrissi.ft_hangouts.moduls.Contact
import dev.eledrissi.ft_hangouts.utils.showToast
import android.view.inputmethod.InputMethodManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputLayout

class CreateContactActivity : BaseActivity() {
    val dbHelper = DatabaseHelper(this)
     var contact: Contact? = null
    // Edit texts
    var firstName: EditText? = null
    var lastName: EditText? = null
    var phoneNumber: EditText? = null
    var email: EditText? = null
    var address: EditText? = null

    var isEditing: Boolean = false

    var contactId: Long = 0

    var isNewContact = true


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_contact)
        firstName = findViewById(R.id.first_name)
        lastName = findViewById(R.id.last_name)
        phoneNumber = findViewById(R.id.phone)
        email = findViewById(R.id.email)
        address = findViewById(R.id.address)

//        setSupportActionBar(toolbar)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }


        val intent = intent
        contactId = intent.getLongExtra("contact_id", -1L)
        isNewContact = contactId == -1L
        val isEditMode = contactId != -1L

        if (contactId == -1L) {
            setFieldReadOnly(false)
            isEditing = true
        } else {
            setFieldReadOnly(true)
        }

        invalidateOptionsMenu()

        if (isEditMode) {
            contact = dbHelper.getContactById(contactId)
            if (contact == null) {
                finish()
                return
            }
            firstName?.setText(contact!!.firstName)
            lastName?.setText(contact!!.lastName)
            phoneNumber?.setText(contact!!.phone)
            email?.setText(contact!!.email)
            address?.setText(contact!!.address)
            supportActionBar?.title = "Edit Contact"
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_save, menu)
        return true
    }

    fun saveContact(): Boolean {
        val firstNameText = firstName?.text.toString()
        val lastNameText = lastName?.text.toString()
        val phoneNumberText = phoneNumber?.text.toString()
        val emailText = email?.text.toString()
        val addressText = address?.text.toString()

        if (firstNameText.isEmpty()) {
            findViewById<TextInputLayout>(R.id.til_first_name)?.error = "First name is required."
            return false
        }

        if (phoneNumberText.isEmpty()) {
            findViewById<TextInputLayout>(R.id.til_phone)?.error = "Phone number is required."
            return false
        }

        if (phoneNumberText.any { !it.isDigit() } && !phoneNumberText.contains('+')) {
            findViewById<TextInputLayout>(R.id.til_phone)?.error = "Phone number must contain only digits."
            return false
        }

        if (firstNameText.isNotEmpty() && phoneNumberText.isNotEmpty()) {
            contact = Contact(
                id = 0,
                firstName = firstNameText,
                lastName = lastNameText,
                phone = phoneNumberText,
                email = emailText,
                address = addressText
            )
            if (isEditing && contactId != -1L) {
                contact = contact!!.copy(id = contactId)
                dbHelper.updateContact(contact!!)
            } else {
                contactId = dbHelper.insertContact(contact!!)
            }
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        Log.d("onOptionsItemSelected", "onOptionsItemSelected: ${item.itemId} ${item.title}")
//        return super.onOptionsItemSelected(item)
        return when (item.itemId) {
            R.id.action_save -> {
                // Execute your save logic here
                Log.d("contact", "SAVINE CONTACT ${isEditing}")
                val success = saveContact()
                if (success) {
                    if (isNewContact)
                        showToast(this, "Contact created successfully")
                    else
                        showToast(this, "Contact updated successfully")
                    setFieldReadOnly(true)
                    isEditing = false
                    findViewById<TextInputLayout?>(R.id.til_first_name)?.error = null
                    findViewById<TextInputLayout?>(R.id.til_phone)?.error = null
                    hideKeyboard()
                    invalidateOptionsMenu()
                }
                true
            }
            R.id.action_delete -> {
                Log.d("contact", "DELETING CONTACT")
                dbHelper.deleteContact(contactId)
                finish()
                true
            }
            R.id.action_edit -> {
                Log.d("contact", "EDITING CONTACT")
                isEditing = true
                setFieldReadOnly(false)
                invalidateOptionsMenu()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.clear()
        if (isEditing) {
            menuInflater.inflate(R.menu.menu_save, menu)
        } else {
            menuInflater.inflate(R.menu.contact_item_menu, menu)
        }
        menu?.findItem(R.id.action_delete)?.let { item ->
            val redTitle = SpannableString(item.title)
            redTitle.setSpan(ForegroundColorSpan(Color.RED), 0, redTitle.length, 0)
            item.title = redTitle
        }
        return super.onPrepareOptionsMenu(menu)
    }

    private fun setFieldReadOnly( readOnly: Boolean) {
        for (editText in mutableListOf(firstName, lastName, phoneNumber, email, address)) {
            editText?.isFocusable = !readOnly
            editText?.isFocusableInTouchMode = !readOnly
            editText?.isCursorVisible = !readOnly
            editText?.isClickable = !readOnly
            editText?.isLongClickable = !readOnly
        }
    }

    fun hideKeyboard() {
        currentFocus?.clearFocus()
        WindowCompat.getInsetsController(window, window.decorView).hide(WindowInsetsCompat.Type.ime())
    }
}