package ViewModel

import Adapter.CartListAdapter
import Database.AppDatabase
import Utils.ChangeNumberItemListener
import com.example.diplomproject.ManagmentCart
import Utils.NotificationUtils
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context = application.applicationContext
    private val database = AppDatabase.getInstance(context)
    private val managmentCart = ManagmentCart(context)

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

    fun initCartList() {
        managmentCart.getListCart { cartList ->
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

    fun calculateCart() {
        managmentCart.getListCart { cartList ->
            _isCartEmpty.postValue(cartList.isEmpty())

            managmentCart.getTotalFee { totalFee ->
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
    }


    fun makeOrder() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                database?.cartDao()?.clearCart()
            }
            NotificationUtils.showOrderNotification(context)
            _navigateToMain.postValue(true)
        }
    }

    fun resetNavigationFlag() {
        _navigateToMain.value = false
    }
}
