package com.example.kyleexpedia

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner

class StaffRegisterActivity : BaseActivity() {
    private var providers: List<FlightProvider> = emptyList()
    private lateinit var providerSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_staff_register)
        setupSystemBars()

        val firstName = findViewById<EditText>(R.id.editFirstName)
        val lastName = findViewById<EditText>(R.id.editLastName)
        val email = findViewById<EditText>(R.id.editEmail)
        val contact = findViewById<EditText>(R.id.editContact)
        val role = findViewById<EditText>(R.id.editRole)
        val password = findViewById<EditText>(R.id.editPassword)
        providerSpinner = findViewById(R.id.spinnerProvider)
        loadProviders()

        findViewById<Button>(R.id.btnSubmitStaff).setOnClickListener {
            val provider = providers.getOrNull(providerSpinner.selectedItemPosition)
            if (provider == null) {
                toast("No approved provider selected.")
                return@setOnClickListener
            }
            repo.registerStaff(
                firstName.text.toString(),
                lastName.text.toString(),
                email.text.toString(),
                contact.text.toString(),
                role.text.toString(),
                password.text.toString(),
                provider,
                onSuccess = {
                    toast("Staff registration submitted. Wait for provider approval.")
                    finish()
                },
                onError = { toast(it) }
            )
        }
    }

    private fun loadProviders() {
        repo.getApprovedProviders(onSuccess = { loaded ->
            providers = loaded
            val labels = if (loaded.isEmpty()) listOf("No approved providers yet") else loaded.map { it.companyName }
            providerSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        }, onError = { toast(it) })
    }
}
