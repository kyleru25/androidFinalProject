package com.example.kyleexpedia

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText

class LoginActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        setupSystemBars()

        val email = findViewById<EditText>(R.id.editEmail)
        val password = findViewById<EditText>(R.id.editPassword)

        findViewById<Button>(R.id.btnLoginSubmit).setOnClickListener {
            repo.login(email.text.toString(), password.text.toString(), onSuccess = { result ->
                when (result) {
                    LoginResult.Admin -> startActivity(Intent(this, AdminDashboardActivity::class.java))
                    is LoginResult.Customer -> {
                        val intent = Intent(this, CustomerDashboardActivity::class.java)
                        intent.putExtra("userId", result.user.userId)
                        intent.putExtra("firstName", result.user.firstName)
                        intent.putExtra("lastName", result.user.lastName)
                        intent.putExtra("emailAddress", result.user.emailAddress)
                        intent.putExtra("phoneNumber", result.user.phoneNumber)
                        startActivity(intent)
                    }
                    is LoginResult.Provider -> {
                        val intent = Intent(this, ProviderDashboardActivity::class.java)
                        intent.putExtra("providerId", result.provider.flightProviderId)
                        intent.putExtra("companyName", result.provider.companyName)
                        intent.putExtra("emailAddress", result.provider.emailAddress)
                        startActivity(intent)
                    }
                    is LoginResult.StaffMember -> {
                        val intent = Intent(this, StaffDashboardActivity::class.java)
                        intent.putExtra("staffId", result.staff.id)
                        intent.putExtra("staffName", result.staff.fullName)
                        intent.putExtra("providerId", result.staff.flightProviderId)
                        intent.putExtra("providerName", result.staff.flightProviderName)
                        startActivity(intent)
                    }
                }
            }, onError = { toast(it) })
        }

        findViewById<Button>(R.id.btnCreateCustomer).setOnClickListener { go(CustomerRegisterActivity::class.java) }
        findViewById<Button>(R.id.btnCreateProvider).setOnClickListener { go(ProviderRegisterActivity::class.java) }
        findViewById<Button>(R.id.btnCreateStaff).setOnClickListener { go(StaffRegisterActivity::class.java) }
    }
}
