package com.example.diplomproject

import ViewModel.AuthorizationViewModel
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AuthorizationActivity : AppCompatActivity() {
    var login : EditText? = null
    var password : EditText? = null
    var registrationButton : TextView? = null
    var authorizationButton : Button? = null
    var isPasswordVisible = false

    private val viewModel: AuthorizationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_authorization)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        passwordOpen()

        authorizationButton?.setOnClickListener {
            val username = login?.text.toString().trim()
            val pass = password?.text.toString().trim()

            if (username.isNotEmpty() && pass.isNotEmpty()) {
                viewModel.loginUser(username, pass) { success, error ->
                    if (success) {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            }
        }

        registrationButton?.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun passwordOpen() {
        password?.setOnTouchListener { v, event ->
            val DRAWABLE_END = 2

            val drawableEnd = password?.compoundDrawables?.get(DRAWABLE_END)
            if (event.action == android.view.MotionEvent.ACTION_UP && drawableEnd != null) {
                val drawableWidth = drawableEnd.bounds.width()
                val touchAreaStart = ((password?.paddingEnd?.let { password?.width?.minus(it) } ?: 0) - drawableWidth)

                if (event.x >= touchAreaStart) {
                    isPasswordVisible = !isPasswordVisible

                    if (isPasswordVisible) {
                        // Показать пароль
                        password?.inputType = android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        password?.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.icon_eye_open, 0)
                    } else {
                        // Скрыть пароль
                        password?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                        password?.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.icon_eye_close, 0)
                    }

                    password?.setSelection(password?.text?.length ?: 0)
                    return@setOnTouchListener true
                }
            }
            false
        }

    }

    fun initViews(){
        login = findViewById(R.id.user_login_auth)
        password = findViewById(R.id.user_password_auth)
        authorizationButton = findViewById(R.id.auth_button)
        registrationButton = findViewById(R.id.registration)
    }
}
