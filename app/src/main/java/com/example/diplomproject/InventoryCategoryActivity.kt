package com.example.diplomproject

import Adapter.PopularListAdapter
import Domain.CartItemList
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class InventoryCategoryActivity : AppCompatActivity() {

    private var adapterInventoryCategory: PopularListAdapter? = null
    private var recyclerViewInventoryCategory: RecyclerView? = null
    private var backButton : ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inventory_category)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initRecyclerView()

        backButton = findViewById(R.id.backButtonInventory)
        backButton?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun initRecyclerView(){
        val items: MutableList<CartItemList> = mutableListOf()
        items.add(CartItemList(getString(R.string.green_hill_bint_orange_title), getString(R.string.description_green_hill_bint_orange), "green_hill_bint_orange", 1, 5.0, 1790))
        items.add(CartItemList(getString(R.string.green_hill_bint_green_title), getString(R.string.description_green_hill_bint_green), "green_hill_bint_green", 0, 5.0, 1790))
        items.add(CartItemList(getString(R.string.green_hill_mouse_title), getString(R.string.description_green_hill_mouse), "green_hill_mouth", 7, 4.4, 790))
        items.add(CartItemList(getString(R.string.clinch_paws_title), getString(R.string.description_clinch_paws), "clinch_paws", 1, 5.0, 4290))
        items.add(CartItemList(getString(R.string.clinch_pillow_title), getString(R.string.description_clinch_pillow), "clinch_pillow", 0, 5.0, 25990))

        recyclerViewInventoryCategory = findViewById(R.id.recyclerViewInventoryCategory)
        recyclerViewInventoryCategory?.layoutManager = GridLayoutManager(this, 2)

        adapterInventoryCategory = PopularListAdapter(items)
        recyclerViewInventoryCategory?.adapter = adapterInventoryCategory
    }
}