import Database.AppDatabase
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _username = MutableLiveData<String>()
    val username: LiveData<String> get() = _username

    private val _email = MutableLiveData<String>()
    val email: LiveData<String> get() = _email

    private val _phone = MutableLiveData<String>()
    val phone: LiveData<String> get() = _phone

    private val _changePasswordResult = MutableLiveData<String>()
    val changePasswordResult: LiveData<String> get() = _changePasswordResult

    fun loadUserDataFromPreferences() {
        val sharedPref = getApplication<Application>()
            .getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

        _username.value = sharedPref.getString("USERNAME", "")
        _email.value = sharedPref.getString("EMAIL", "")
        _phone.value = sharedPref.getString("PHONE", "")
    }

    fun deleteUser(onComplete: () -> Unit) {
        val context = getApplication<Application>()
        val sharedPref = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val usernameToDelete = sharedPref.getString("USERNAME", null)

        if (usernameToDelete != null) {
            val userDao = AppDatabase.getInstance(context).userDao()
            viewModelScope.launch {
                withContext(Dispatchers.IO) {
                    userDao.deleteUserByUsername(usernameToDelete)
                }

                sharedPref.edit().clear().apply()
                onComplete()
            }
        }
    }

    // Метод для хеширования строки с использованием SHA-256
    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    // Метод для смены пароля
    fun changePassword(oldPasswordInput: String, newPasswordInput: String) {
        val username = _username.value
        if (username.isNullOrEmpty()) {
            _changePasswordResult.value = "Пользователь не найден"
            return
        }

        if (newPasswordInput.length < 6) {
            _changePasswordResult.value = "Новый пароль должен содержать минимум 6 символов"
            return
        }

        val userDao = AppDatabase.getInstance(getApplication()).userDao()

        viewModelScope.launch {
            val user = withContext(Dispatchers.IO) {
                userDao.getUserByUsername(username)
            }

            if (user == null) {
                _changePasswordResult.postValue("Пользователь не найден в базе")
                return@launch
            }

            val oldPasswordHash = hashPassword(oldPasswordInput)
            if (user.password != oldPasswordHash) {
                _changePasswordResult.postValue("Старый пароль неверный")
                return@launch
            }

            val newPasswordHash = hashPassword(newPasswordInput)

            withContext(Dispatchers.IO) {
                userDao.updatePassword(username, newPasswordHash)
            }

            _changePasswordResult.postValue("Пароль успешно изменён")
        }
    }
}
