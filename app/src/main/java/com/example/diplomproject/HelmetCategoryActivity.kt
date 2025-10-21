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

class HelmetCategoryActivity : AppCompatActivity() {

    private var adapterHelmetCategory: PopularListAdapter? = null
    private var recyclerViewHelmetCategory: RecyclerView? = null
    private var backButton : ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_helmet_category)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initRecyclerView()

        backButton = findViewById(R.id.backButtonHelmets)
        backButton?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun initRecyclerView(){
        val items: MutableList<CartItemList> = mutableListOf()
        items.add(CartItemList(getString(R.string.clinch_helmet_blue_title), getString(R.string.description_clinch_blue_helmet), "clinch_helmet", 1, 5.0, 3990))
        items.add(CartItemList(getString(R.string.clinch_helmet_red_title), getString(R.string.description_clinch_red_helmet), "clinch_helmet_red", 2, 5.0, 3990))
        items.add(CartItemList(getString(R.string.green_hill_helmet_blue_title), getString(R.string.description_green_hill_blue_helmet), "green_hill_blue_helmet", 0, 4.0, 4490))
        items.add(CartItemList(getString(R.string.green_hill_helmet_white_title), getString(R.string.description_green_hill_white_helmet), "green_hill_white_helmet", 1, 5.0, 4490))

        recyclerViewHelmetCategory = findViewById(R.id.recyclerViewHelmetsCategory)
        recyclerViewHelmetCategory?.layoutManager = GridLayoutManager(this, 2)

        adapterHelmetCategory = PopularListAdapter(items)
        recyclerViewHelmetCategory?.adapter = adapterHelmetCategory
    }


}