package com.example.kyleexpedia

import android.content.Intent
import android.os.Bundle
import android.widget.Button

class MainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setupSystemBars()

        findViewById<Button>(R.id.btnSearchFlights).setOnClickListener { openLogin() }
        findViewById<Button>(R.id.btnLogin).setOnClickListener { openLogin() }
        findViewById<Button>(R.id.btnRegisterCustomer).setOnClickListener { go(CustomerRegisterActivity::class.java) }
        findViewById<Button>(R.id.btnRegisterProvider).setOnClickListener { go(ProviderRegisterActivity::class.java) }
        findViewById<Button>(R.id.btnRegisterStaff).setOnClickListener { go(StaffRegisterActivity::class.java) }
    }

    private fun openLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
    }
}
