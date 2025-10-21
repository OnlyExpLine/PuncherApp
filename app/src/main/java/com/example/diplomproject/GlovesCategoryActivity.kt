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

class GlovesCategoryActivity : AppCompatActivity() {

    private var adapterGlovesCategiry: PopularListAdapter? = null
    private var recyclerViewGlovesCategory: RecyclerView? = null
    private var backButton : ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gloves_category)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initRecyclerView()

        backButton = findViewById(R.id.backButtonGloves)
        backButton?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun initRecyclerView(){
        val items: MutableList<CartItemList> = mutableListOf()
        items.add(CartItemList(getString(R.string.clinch_gloves_mist_blue_title), getString(R.string.description_clinch_gloves_mist_blue), "clinch_g", 5, 5.0, 3490))
        items.add(CartItemList(getString(R.string.clinch_gloves_mist_red_title), getString(R.string.description_clinch_gloves_mist_red), "clinch_gloves_mist_red", 3, 4.8, 3490))
        items.add(CartItemList(getString(R.string.clinch_gloves_olimp_blue_title), getString(R.string.description_clinch_gloves_olimp_blue), "clinch_gloves_olimp_blue", 11, 5.0, 4990))
        items.add(CartItemList(getString(R.string.clinch_gloves_olimp_red_title), getString(R.string.description_clinch_gloves_olimp_red), "clinch_gloves_olimp_red", 10, 5.0, 4990))
        items.add(CartItemList(getString(R.string.green_hill_gloves_blue_title), getString(R.string.description_green_hill_gloves_blue), "green_hill_gloves_blue", 16, 5.0, 15990))
        items.add(CartItemList(getString(R.string.green_hill_gloves_red_title), getString(R.string.description_green_hill_gloves_red), "green_hill_gloves_red", 15, 5.0, 15990))
        items.add(CartItemList(getString(R.string.green_hill_gloves_green_title), getString(R.string.description_green_hill_gloves_green), "green_hill_gloves_green", 7, 4.8, 4990))
        items.add(CartItemList(getString(R.string.green_hill_gloves_white_title), getString(R.string.description_green_hill_gloves_white), "green_hill_gloves_white", 8, 4.9, 4990))
        items.add(CartItemList(getString(R.string.green_hill_gloves_black_title), getString(R.string.description_green_hill_gloves_black), "green_hill_gloves_black", 2, 5.0, 4990))


        recyclerViewGlovesCategory = findViewById(R.id.recyclerViewGlovesCategory)
        recyclerViewGlovesCategory?.layoutManager = GridLayoutManager(this, 2)

        adapterGlovesCategiry = PopularListAdapter(items)
        recyclerViewGlovesCategory?.adapter = adapterGlovesCategiry
    }
}