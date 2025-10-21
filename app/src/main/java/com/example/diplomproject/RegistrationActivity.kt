// RegistrationActivity.kt
package com.example.diplomproject

import ViewModel.RegistrationViewModel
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

class RegistrationActivity : AppCompatActivity() {

    private val viewModel: RegistrationViewModel by viewModels()
    var login : EditText? = null
    var email : EditText? = null
    var password : EditText? = null
    var phoneNumber : EditText? = null
    var registrationButton : Button? = null
    var authorizationButton : TextView? = null
    var isPasswordVisible = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registration)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        passwordOpen()

        registrationButton?.setOnClickListener {
            val username = login?.text.toString().trim()
            val emailStr = email?.text.toString().trim()
            val passwordStr = password?.text.toString().trim()
            val number = phoneNumber?.text.toString().trim()

            if (username.isNotEmpty() && emailStr.isNotEmpty() && passwordStr.isNotEmpty()) {
                viewModel.registerUser(
                    username = username,
                    email = emailStr,
                    password = passwordStr,
                    phone = number,
                    onSuccess = {
                        Toast.makeText(this, "Вы успешно зарегистрировались!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, AuthorizationActivity::class.java))
                        finish()
                    },
                    onError = {
                        Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                    }
                )
            } else {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            }
        }


        authorizationButton?.setOnClickListener {
            startActivity(Intent(this, AuthorizationActivity::class.java))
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
        login = findViewById<EditText>(R.id.user_login)
        email = findViewById<EditText>(R.id.user_email)
        password = findViewById<EditText>(R.id.user_password)
        phoneNumber = findViewById<EditText>(R.id.user_number)
        registrationButton = findViewById<Button>(R.id.reg_button)
        authorizationButton = findViewById<TextView>(R.id.authorization)
    }
}
