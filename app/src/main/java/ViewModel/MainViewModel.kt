package ViewModel

import Domain.CartItemList
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat.getString
import androidx.lifecycle.ViewModel
import com.example.diplomproject.R

class MainViewModel : ViewModel() {
    // Получение данных логина из Intent
    fun getLoginData(context: Context): String =
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            .getString("USERNAME", "") ?: ""

    // Получение данных для профиля
    fun getProfileData(intent: Intent?): Triple<String, String, String> {
        return Triple(
            intent?.getStringExtra("USERNAME") ?: "",
            intent?.getStringExtra("EMAIL") ?: "",
            intent?.getStringExtra("PHONE") ?: ""
        )
    }

}