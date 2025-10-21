package ViewModel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import Database.AppDatabase
import Domain.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getInstance(application).userDao()

    fun registerUser(
        username: String,
        email: String,
        password: String,
        phone: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val validationError = validateInput(username, email, password, phone)
        if (validationError != null) {
            onError(validationError)
            return
        }

        viewModelScope.launch {
            val existingUser = withContext(Dispatchers.IO) {
                userDao.checkUser(username, email)
            }

            if (existingUser == null) {
                val hashedPassword = hashPasswordSHA256(password)
                val newUser = User(
                    username = username,
                    email = email,
                    password = hashedPassword,
                    phoneNumber = phone
                )
                try {
                    withContext(Dispatchers.IO) {
                        userDao.insertUser(newUser)
                    }
                    onSuccess()
                } catch (e: Exception) {
                    onError("Ошибка регистрации: ${e.message}")
                }
            } else {
                onError("Пользователь уже существует")
            }
        }
    }

    private fun validateInput(
        username: String,
        email: String,
        password: String,
        phone: String
    ): String? {
        if (username.isBlank() || username.length !in 4..20 || !username.matches(Regex("^[a-zA-Zа-яА-Я0-9_]+$"))) {
            return "Введите корректный логин от 4 до 20 символов"
        }

        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Введите корректный email"
        }

        if (password.length < 6) {
            return "Пароль должен содержать минимум 6 символов"
        }

        val phoneRegex = Regex("^((\\+7|8)[0-9]{10})$")
        if (!phoneRegex.matches(phone)) {
            return "Введите корректный номер телефона"
        }

        return null
    }

    private fun hashPasswordSHA256(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
