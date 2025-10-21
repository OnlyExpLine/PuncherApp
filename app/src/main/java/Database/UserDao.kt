package Database

import Domain.User
import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    //регистрация
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    //проверка существования юзера
    @Query("SELECT *  FROM users WHERE username = :username OR email = :email")
    suspend fun checkUser(username: String, email: String) : User?

    //авторизация
    @Query("SELECT *  FROM users WHERE username = :username AND password = :password")
    suspend fun loginUser(username: String, password: String) : User?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    fun getUserLiveData(username: String): LiveData<User>

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)

    @Query("DELETE FROM users WHERE username = :username")
    fun deleteUserByUsername(username: String)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("UPDATE users SET password = :newPasswordHash WHERE username = :username")
    suspend fun updatePassword(username: String, newPasswordHash: String)
}