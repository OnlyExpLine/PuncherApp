package Domain

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "cart")
data class CartItemList(

    var title:String,
    var description:String,
    var pictureUrl :String,
    var review :Int,
    var score:Double,
    var price:Int,
    var countCartItem : Int = 0,

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0

) : Serializable