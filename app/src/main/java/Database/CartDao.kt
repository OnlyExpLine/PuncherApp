package Database

import Domain.CartItemList
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface CartDao {
    @Query("SELECT * FROM cart")
    suspend fun getAll(): List<CartItemList>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CartItemList)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CartItemList>)

    @Delete
    suspend fun delete(item: CartItemList)

    @Update
    suspend fun update(item: CartItemList)

    @Query("DELETE FROM cart WHERE title = :title")
    suspend fun deleteByTitle(title: String)

    @Query("DELETE FROM cart")
    suspend fun clearCart()
}
