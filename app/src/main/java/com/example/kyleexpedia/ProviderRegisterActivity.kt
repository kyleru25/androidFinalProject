package com.example.kyleexpedia

import android.os.Bundle
import android.widget.Button
import android.widget.EditText

class ProviderRegisterActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_provider_register)
        setupSystemBars()

        val companyName = findViewById<EditText>(R.id.editCompanyName)
        val repFirst = findViewById<EditText>(R.id.editRepresentativeFirstName)
        val repLast = findViewById<EditText>(R.id.editRepresentativeLastName)
        val email = findViewById<EditText>(R.id.editEmail)
        val contact = findViewById<EditText>(R.id.editContact)
        val permit = findViewById<EditText>(R.id.editPermit)
        val type = findViewById<EditText>(R.id.editProviderType)
        val address = findViewById<EditText>(R.id.editAddress)
        val password = findViewById<EditText>(R.id.editPassword)

        findViewById<Button>(R.id.btnSubmitProvider).setOnClickListener {
            repo.registerProvider(
                companyName.text.toString(),
                repFirst.text.toString(),
                repLast.text.toString(),
                email.text.toString(),
                contact.text.toString(),
                permit.text.toString(),
                type.text.toString(),
                password.text.toString(),
                address.text.toString(),
                onSuccess = {
                    toast("Provider registration submitted. Wait for admin approval.")
                    finish()
                },
                onError = { toast(it) }
            )
        }
    }
}
