package ViewModel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import Database.AppDatabase
import Database.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class AuthorizationViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao: UserDao = AppDatabase.getInstance(application).userDao()
    private val sharedPref = application.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    fun loginUser(
        username: String,
        password: String,
        onResult: (success: Boolean, error: String?) -> Unit
    ) {
        val hashedPassword = hashPasswordSHA256(password)

        viewModelScope.launch {
            val user = withContext(Dispatchers.IO) {
                userDao.loginUser(username, hashedPassword)
            }

            if (user != null) {
                with(sharedPref.edit()) {
                    putString("USERNAME", user.username)
                    putString("EMAIL", user.email)
                    putString("PHONE", user.phoneNumber)
                    apply()
                }
                onResult(true, null)
            } else {
                onResult(false, "Неверные данные")
            }
        }
    }

    private fun hashPasswordSHA256(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
