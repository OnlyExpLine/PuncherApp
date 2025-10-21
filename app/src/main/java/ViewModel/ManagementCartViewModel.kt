package ViewModel

import Adapter.CartListAdapter
import Database.AppDatabase
import Utils.ChangeNumberItemListener
import Domain.CartItemList
import Utils.NotificationUtils
import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManagementCartViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context = application.applicationContext
    private val database = AppDatabase.getInstance(context)
    private val cartDao = database.cartDao()

    private val _cartAdapter = MutableLiveData<CartListAdapter?>()
    val cartAdapter: LiveData<CartListAdapter?> get() = _cartAdapter

    private val _isCartEmpty = MutableLiveData<Boolean>()
    val isCartEmpty: LiveData<Boolean> get() = _isCartEmpty

    private val _itemTotal = MutableLiveData<String>()
    val itemTotal: LiveData<String> get() = _itemTotal

    private val _tax = MutableLiveData<String>()
    val tax: LiveData<String> get() = _tax

    private val _delivery = MutableLiveData<String>()
    val delivery: LiveData<String> get() = _delivery

    private val _total = MutableLiveData<String>()
    val total: LiveData<String> get() = _total

    private val _navigateToMain = MutableLiveData<Boolean>()
    val navigateToMain: LiveData<Boolean> get() = _navigateToMain

    fun insert(item: CartItemList) {
        viewModelScope.launch(Dispatchers.IO) {
            val existingItem = cartDao?.getAll()?.find { it.title == item.title }

            if (existingItem != null) {
                existingItem.countCartItem += item.countCartItem
                cartDao?.update(existingItem)
            } else {
                cartDao?.insert(item)
            }

            launch(Dispatchers.Main) {
                Toast.makeText(context, "Товар успешно добавлен в корзину!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun initCartList() {
        getListCart { cartList ->
            if (cartList.isEmpty()) {
                _isCartEmpty.postValue(true)
            } else {
                _isCartEmpty.postValue(false)
            }

            val adapter = CartListAdapter(cartList.toMutableList(), context, object :
                ChangeNumberItemListener {
                override fun change() {
                    calculateCart()
                }
            })

            _cartAdapter.postValue(adapter)
            calculateCart()
        }
    }

    private fun getListCart(callback: (List<CartItemList>) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val list = cartDao?.getAll() ?: emptyList()
            withContext(Dispatchers.Main) {
                callback(list)
            }
        }
    }

    fun minusNumberItem(
        listItem: MutableList<CartItemList>,
        position: Int,
        changeNumberItemsListener: ChangeNumberItemListener
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val item = listItem[position]
            if (item.countCartItem <= 1) {
                cartDao?.delete(item)
                listItem.removeAt(position)
            } else {
                item.countCartItem -= 1
                cartDao?.update(item)
            }
            withContext(Dispatchers.Main) {
                changeNumberItemsListener.change()
            }
        }
    }

    fun plusNumberItem(
        listItem: MutableList<CartItemList>,
        position: Int,
        changeNumberItemsListener: ChangeNumberItemListener
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val item = listItem[position]
            item.countCartItem += 1
            cartDao?.update(item)
            withContext(Dispatchers.Main) {
                changeNumberItemsListener.change()
            }
        }
    }

    fun calculateCart() {
        getTotalFee { totalFee ->
            val percentTax = 0.01
            val deliveryAmount = 500.0

            val taxValue = ((totalFee * percentTax * 100.0).toInt()) / 100.0
            val totalValue = ((totalFee + taxValue + deliveryAmount) * 100.0).toInt() / 100.0
            val itemTotalValue = (totalFee * 100.0).toInt() / 100.0

            _itemTotal.postValue("$itemTotalValue₽")
            _tax.postValue("${taxValue}₽")
            _delivery.postValue("$deliveryAmount₽")
            _total.postValue("$totalValue₽")
        }
    }

    private fun getTotalFee(callback: (Double) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val total = cartDao?.getAll()?.sumOf { it.price * it.countCartItem.toDouble() } ?: 0.0
            withContext(Dispatchers.Main) {
                callback(total)
            }
        }
    }

    fun makeOrder() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                cartDao?.clearCart()
            }
            NotificationUtils.showOrderNotification(context)
            _navigateToMain.postValue(true)
        }
    }

    fun resetNavigationFlag() {
        _navigateToMain.value = false
    }
}
