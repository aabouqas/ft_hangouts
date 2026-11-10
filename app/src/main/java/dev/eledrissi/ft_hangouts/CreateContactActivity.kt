package dev.eledrissi.ft_hangouts

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.widget.Toolbar
import androidx.activity.enableEdgeToEdge
import com.example.fthangouts.DatabaseHelper
import dev.eledrissi.ft_hangouts.moduls.Contact

class CreateContactActivity : BaseActivity() {
    val dbHelper = DatabaseHelper(this)
     var contact: Contact? = null
    // Edit texts
    var firstName: EditText? = null
    var lastName: EditText? = null
    var phoneNumber: EditText? = null
    var email: EditText? = null
    var address: EditText? = null

    var button: android.widget.Button? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_contact)
        firstName = findViewById(R.id.first_name)
        lastName = findViewById(R.id.last_name)
        phoneNumber = findViewById(R.id.phone)
        email = findViewById(R.id.email)
        address = findViewById(R.id.address)
        button = findViewById(R.id.save_button)
        toolbar = findViewById(R.id.toolbar)

        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        val intent = intent
        val contactId = intent.getLongExtra("contact_id", -1)
        val isEditMode = contactId != -1L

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
            button?.text = "Update"
            toolbar?.title = "Edit Contact"
        }

        button?.setOnClickListener {
            val firstNameText = firstName?.text.toString()
            val lastNameText = lastName?.text.toString()
            val phoneNumberText = phoneNumber?.text.toString()
            val emailText = email?.text.toString()
            val addressText = address?.text.toString()

            if (firstNameText.isEmpty()) {
                showToast(this, "First name is required.")
                return@setOnClickListener
            }

            if (phoneNumberText.isEmpty()) {
                showToast(this, "Phone number is required.")
                return@setOnClickListener
            }

            if (phoneNumberText.any { !it.isDigit() } && !phoneNumberText.contains('+')) {
                showToast(this, "Phone number must contain only digits.")
                return@setOnClickListener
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
                if (isEditMode) {
                    contact = contact!!.copy(id = contactId)
                    dbHelper.updateContact(contact!!)
                } else {
                dbHelper.insertContact(contact!!)
                    }
                finish() // Close the activity after saving
            } else {
                // Show error message if required fields are empty
                showToast(this, "First name and phone number are required.")
            }
        }
    }
}