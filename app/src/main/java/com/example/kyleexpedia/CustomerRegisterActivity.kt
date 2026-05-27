package com.example.kyleexpedia

import android.os.Bundle
import android.widget.Button
import android.widget.EditText

class CustomerRegisterActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_register)
        setupSystemBars()

        val firstName = findViewById<EditText>(R.id.editFirstName)
        val lastName = findViewById<EditText>(R.id.editLastName)
        val email = findViewById<EditText>(R.id.editEmail)
        val phone = findViewById<EditText>(R.id.editPhone)
        val password = findViewById<EditText>(R.id.editPassword)

        findViewById<Button>(R.id.btnSubmitCustomer).setOnClickListener {
            repo.registerCustomer(
                firstName.text.toString(),
                lastName.text.toString(),
                email.text.toString(),
                phone.text.toString(),
                password.text.toString(),
                onSuccess = {
                    toast("Customer account created. You can now login.")
                    finish()
                },
                onError = { toast(it) }
            )
        }
    }
}
