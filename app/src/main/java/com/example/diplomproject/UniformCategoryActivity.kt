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

class UniformCategoryActivity : AppCompatActivity() {

    private var adapterUniformCategory: PopularListAdapter? = null
    private var recyclerViewUniformCategory: RecyclerView? = null
    private var backButton : ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_uniform_category)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initRecyclerView()

        backButton = findViewById(R.id.backButtonUniform)
        backButton?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun initRecyclerView(){
        val items: MutableList<CartItemList> = mutableListOf()
        items.add(CartItemList(getString(R.string.clinch_uniform_title), getString(R.string.description_clinch_uniform), "clinch_uniform", 0, 5.0, 3490))
        items.add(CartItemList(getString(R.string.clinch_uniform_blue_title), getString(R.string.description_clinch_uniform), "clinch_uniform_blue", 2, 5.0, 3490))
        items.add(CartItemList(getString(R.string.green_hill_blue_uniform_title), getString(R.string.description_green_hill_uniform), "green_hill_uniform_blue", 5, 4.7, 4990))
        items.add(CartItemList(getString(R.string.green_hill_red_uniform_title), getString(R.string.description_green_hill_uniform), "green_hill_uniform_red", 3, 5.0, 4990))


        recyclerViewUniformCategory = findViewById(R.id.recyclerViewUniformCategory)
        recyclerViewUniformCategory?.layoutManager = GridLayoutManager(this, 2)

        adapterUniformCategory = PopularListAdapter(items)
        recyclerViewUniformCategory?.adapter = adapterUniformCategory
    }
}