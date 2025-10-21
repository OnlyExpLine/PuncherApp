package com.example.diplomproject

import Database.AppDatabase
import Utils.ChangeNumberItemListener
import Domain.CartItemList
import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ManagmentCart(private val context: Context) {
    private val cartDao = AppDatabase.getInstance(context).cartDao()

    fun insert(item: CartItemList) {
        CoroutineScope(Dispatchers.IO).launch {
            val existingItem = cartDao.getAll().find { it.title == item.title }

            if (existingItem != null) {
                existingItem.countCartItem += item.countCartItem
                cartDao.update(existingItem)
            } else {
                cartDao.insert(item)
            }

            launch(Dispatchers.Main) {
                Toast.makeText(context, "Товар успешно добавлен в корзину!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun getListCart(callback: (List<CartItemList>) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val list = cartDao.getAll()
            launch(Dispatchers.Main) {
                callback(list)
            }
        }
    }

    fun minusNumberItem(
        listItem: MutableList<CartItemList>,
        position: Int,
        changeNumberItemsListener: ChangeNumberItemListener
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val item = listItem[position]
            if (item.countCartItem <= 1) {
                cartDao.delete(item)
                listItem.removeAt(position)
            } else {
                item.countCartItem -= 1
                cartDao.update(item)
            }
            launch(Dispatchers.Main) {
                changeNumberItemsListener.change()
            }
        }
    }

    fun plusNumberItem(
        listItem: MutableList<CartItemList>,
        position: Int,
        changeNumberItemsListener: ChangeNumberItemListener
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val item = listItem[position]
            item.countCartItem += 1
            cartDao.update(item)
            launch(Dispatchers.Main) {
                changeNumberItemsListener.change()
            }
        }
    }

    fun getTotalFee(callback: (Double) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val total = cartDao.getAll().sumOf { it.price * it.countCartItem.toDouble() }
            launch(Dispatchers.Main) {
                callback(total)
            }
        }
    }
}
