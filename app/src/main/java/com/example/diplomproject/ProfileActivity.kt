package com.example.diplomproject

import ProfileViewModel
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog

class ProfileActivity : AppCompatActivity() {
    private lateinit var viewModel: ProfileViewModel

    private var loginTextView: TextView? = null
    private var emailTextView: TextView? = null
    private var phoneNumberTextView: TextView? = null
    private var exitButton: TextView? = null
    private var descriptionButton: ImageView? = null
    private var changePassword: TextView? = null
    private var deleteAccount: TextView? = null
    private var bottomNav: BottomNavigationView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]

        initViews()
        observeViewModel()
        viewModel.loadUserDataFromPreferences()
        bottomNavigation()

        exitButton?.setOnClickListener {
            startActivity(Intent(this, AuthorizationActivity::class.java))
        }

        changePassword?.setOnClickListener {
            showChangePasswordBottomSheet()
        }

        deleteAccount?.setOnClickListener {
            showDeleteAccountDialog()
        }

        descriptionButton?.setOnClickListener {
            startActivity(Intent(this, DescriptionPuncherActivity::class.java))
        }
    }

    private fun initViews() {
        loginTextView = findViewById(R.id.login_profile)
        emailTextView = findViewById(R.id.email_profile)
        phoneNumberTextView = findViewById(R.id.phoneNumberProfile)
        exitButton = findViewById(R.id.exit)
        changePassword = findViewById(R.id.changePassword)
        descriptionButton = findViewById(R.id.descriptionPuncherButton)
        deleteAccount = findViewById(R.id.deleteAccount)
    }

    private fun observeViewModel() {
        viewModel.username.observe(this) { loginTextView?.text = it }
        viewModel.email.observe(this) { emailTextView?.text = it }
        viewModel.phone.observe(this) { phoneNumberTextView?.text = it }
    }

    private fun bottomNavigation() {
        bottomNav = findViewById(R.id.bottom_navigationProfile)
        bottomNav?.selectedItemId = R.id.profile

        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                R.id.search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    true
                }
                R.id.cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    true
                }
                R.id.profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun showDeleteAccountDialog() {
        val view = layoutInflater.inflate(R.layout.delete_account_bottom_sheet, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(view)

        val confirmButton = view.findViewById<Button>(R.id.btn_confirm)
        val cancelButton = view.findViewById<Button>(R.id.btn_cancel)

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        confirmButton.setOnClickListener {
            viewModel.deleteUser {
                val intent = Intent(this, AuthorizationActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showChangePasswordBottomSheet() {
        val view = layoutInflater.inflate(R.layout.bottom_sheet_change_password, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(view)

        val etOldPassword = view.findViewById<EditText>(R.id.etOldPassword)
        val etNewPassword = view.findViewById<EditText>(R.id.etNewPassword)
        val btnChangePassword = view.findViewById<Button>(R.id.btnChangePassword)

        // Функция для установки слушателя на иконку глаза
        @SuppressLint("ClickableViewAccessibility")
        fun setupPasswordToggle(editText: EditText) {
            var isPasswordVisible = false
            val DRAWABLE_END = 2

            editText.setOnTouchListener { _, event ->
                val drawableEnd = editText.compoundDrawables[DRAWABLE_END]
                if (event.action == android.view.MotionEvent.ACTION_UP && drawableEnd != null) {
                    val drawableWidth = drawableEnd.bounds.width()
                    val touchAreaStart = editText.width - editText.paddingEnd - drawableWidth
                    if (event.x >= touchAreaStart) {
                        isPasswordVisible = !isPasswordVisible
                        if (isPasswordVisible) {
                            // Показать пароль
                            editText.inputType = android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                            editText.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.icon_eye_open, 0)
                        } else {
                            // Скрыть пароль
                            editText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                            editText.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.icon_eye_close, 0)
                        }
                        editText.setSelection(editText.text.length)
                        return@setOnTouchListener true
                    }
                }
                false
            }
        }

        // Применяем к обоим полям пароля
        setupPasswordToggle(etOldPassword)
        setupPasswordToggle(etNewPassword)

        btnChangePassword.setOnClickListener {
            val oldPass = etOldPassword.text.toString()
            val newPass = etNewPassword.text.toString()

            if (newPass.length < 6) {
                etNewPassword.error = "Новый пароль должен содержать минимум 6 символов"
                return@setOnClickListener
            }

            viewModel.changePassword(oldPass, newPass)
        }

        // Наблюдаем результат смены пароля
        viewModel.changePasswordResult.observe(this) { result ->
            Toast.makeText(this, result, Toast.LENGTH_SHORT).show()
            if (result == "Пароль успешно изменён") {
                dialog.dismiss()
            }
        }

        dialog.show()
    }



}
