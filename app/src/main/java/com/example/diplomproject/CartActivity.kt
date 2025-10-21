package com.example.diplomproject

import ViewModel.CartViewModel
import Yandex.DeliveryMapActivity
import Yandex.DeliveryMapActivity.Companion.EXTRA_SELECTED_ADDRESS
import Yandex.DeliveryMapActivity.Companion.EXTRA_SELECTED_LAT
import Yandex.DeliveryMapActivity.Companion.EXTRA_SELECTED_LON
import Yandex.DeliveryMapActivity.Companion.REQUEST_CODE_SELECT_ADDRESS
import Utils.NotificationUtils
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog

class CartActivity : AppCompatActivity() {

    private lateinit var totalFeeTextView: TextView
    private lateinit var taxTextView: TextView
    private lateinit var deliveryTextView: TextView
    private lateinit var totalTextView: TextView
    private lateinit var emptyTextView: TextView
    private lateinit var addressTextView: TextView
    private lateinit var recyclerViewCart: RecyclerView
    private lateinit var linearLayoutEmptyCart: LinearLayout
    private lateinit var backButton: ImageView
    private lateinit var selectedAddressButton: ImageView
    private lateinit var paymentSelectedButton: ImageView
    private lateinit var paymentSelectedTextView: TextView
    private lateinit var makeOrderButton: Button
    private lateinit var bottomNav: BottomNavigationView

    private val cartViewModel: CartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        NotificationUtils.createNotificationChannel(this)
        initViews()
        setupObservers()
        cartViewModel.initCartList()
        bottomNavigation()

        backButton.setOnClickListener { finish() }

        makeOrderButton.setOnClickListener {
            cartViewModel.makeOrder()
        }

        selectedAddressButton.setOnClickListener {
            val intent = Intent(this, DeliveryMapActivity::class.java)
            startActivityForResult(intent, REQUEST_CODE_SELECT_ADDRESS)
        }

        paymentSelectedButton.setOnClickListener {
            showPaymentMethodBottomSheet()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1002)
            }
        }
    }

    private fun initViews() {
        totalFeeTextView = findViewById(R.id.textViewSubtotal)
        taxTextView = findViewById(R.id.textViewTax)
        deliveryTextView = findViewById(R.id.textViewDelivery)
        totalTextView = findViewById(R.id.textViewTotal)
        emptyTextView = findViewById(R.id.orderEmpty)
        recyclerViewCart = findViewById(R.id.recyclerViewCart)
        linearLayoutEmptyCart = findViewById(R.id.linearLayoutEmptyCart)
        backButton = findViewById(R.id.backButton)
        selectedAddressButton = findViewById(R.id.selectedAddressButton)
        paymentSelectedButton = findViewById(R.id.paymentImageView)
        paymentSelectedTextView = findViewById(R.id.paymentSelectedTextView)
        addressTextView = findViewById(R.id.textViewAddress)
        makeOrderButton = findViewById(R.id.makeOrderButton)
        bottomNav = findViewById(R.id.bottom_navigation)
    }

    private fun setupObservers() {
        cartViewModel.cartAdapter.observe(this) { adapter ->
            adapter?.let {
                recyclerViewCart.layoutManager = LinearLayoutManager(this)
                recyclerViewCart.adapter = it
            }
        }

        cartViewModel.isCartEmpty.observe(this) { isEmpty ->
            if (isEmpty) {
                emptyTextView.visibility = View.VISIBLE
                linearLayoutEmptyCart.visibility = View.GONE
            } else {
                emptyTextView.visibility = View.GONE
                linearLayoutEmptyCart.visibility = View.VISIBLE
            }
        }

        cartViewModel.itemTotal.observe(this) { totalFeeTextView.text = it }
        cartViewModel.tax.observe(this) { taxTextView.text = it }
        cartViewModel.delivery.observe(this) { deliveryTextView.text = it }
        cartViewModel.total.observe(this) { totalTextView.text = it }

        cartViewModel.navigateToMain.observe(this) { shouldNavigate ->
            if (shouldNavigate) {
                startActivity(Intent(this, MainActivity::class.java))
                cartViewModel.resetNavigationFlag()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_SELECT_ADDRESS && resultCode == RESULT_OK) {
            val address = data?.getStringExtra(EXTRA_SELECTED_ADDRESS)
            addressTextView.text = address ?: ""
        }
    }

    private fun bottomNavigation() {
        bottomNav.selectedItemId = R.id.cart
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> startActivity(Intent(this, MainActivity::class.java))
                R.id.search -> startActivity(Intent(this, SearchActivity::class.java))
                R.id.cart -> startActivity(Intent(this, CartActivity::class.java))
                R.id.profile -> startActivity(Intent(this, ProfileActivity::class.java))
            }
            true
        }
    }

    private fun showPaymentMethodBottomSheet() {
        val bottomSheetView = layoutInflater.inflate(R.layout.bottom_sheet_payment, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(bottomSheetView)

        val tvPayCash = bottomSheetView.findViewById<TextView>(R.id.tvPayCash)
        val tvPayCard = bottomSheetView.findViewById<TextView>(R.id.tvPayCard)

        tvPayCash.setOnClickListener {
            paymentSelectedTextView.text = "Наличные"
            dialog.dismiss()
        }

        tvPayCard.setOnClickListener {
            paymentSelectedTextView.text = "Картой"
            dialog.dismiss()
        }

        dialog.show()
    }
}
