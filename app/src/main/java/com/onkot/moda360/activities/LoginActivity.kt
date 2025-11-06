package com.onkot.moda360.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.onkot.moda360.R
import com.onkot.moda360.viewmodel.AuthState
import com.onkot.moda360.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        ).get(LoginViewModel::class.java)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.signIn(email, password)
            btnLogin.isEnabled = false
            btnLogin.alpha = 0.7f
        }

        viewModel.state.observe(this) { state ->
            when (state) {
                is AuthState.Loading -> {
                    // puedes mostrar un progress si quieres
                }
                is AuthState.Success -> {
                    // Guardar tokens en SharedPreferences
                    val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)
                    prefs.edit().putString("access_token", state.auth.accessToken)
                        .putString("refresh_token", state.auth.refreshToken)
                        .apply()

                    Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                }
                is AuthState.SuccessWithProfile -> {
                    val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)
                    prefs.edit().putString("access_token", state.auth.accessToken)
                        .putString("refresh_token", state.auth.refreshToken)
                        .putString("profile_json", state.profileJson)
                        .apply()

                    Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show()
                    // TODO: navegar a la siguiente pantalla
                }
                is AuthState.Error -> {
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
            // reactivar el botón
            btnLogin.isEnabled = true
            btnLogin.alpha = 1.0f
        }

        // Click en texto registrarse: navegar a RegisterActivity
        findViewById<TextView>(R.id.tvRegister)?.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}