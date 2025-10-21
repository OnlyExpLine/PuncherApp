package com.example.diplomproject

import Adapter.PopularListAdapter
import Domain.CartItemList
import ViewModel.MainViewModel
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels()

    private var adapterPopular: PopularListAdapter? = null
    private var recyclerViewPopular: RecyclerView? = null

    private var bottomNav : BottomNavigationView? = null
    private var bannerButton : TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        initRecyclerView()
        bannerButton()
        categoryNavigation()
        getLogin()
        bottomNavigation()
    }

    private fun initViews() {
        bottomNav = findViewById(R.id.bottom_navigation)
        bannerButton = findViewById(R.id.productBannerButton)
    }

    private fun getLogin(){
        val loginTextView = findViewById<TextView>(R.id.login_main)
        val login = viewModel.getLoginData(this)

        loginTextView.text = login
    }
    private fun bannerButton() {
        bannerButton?.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
    }

    private fun bottomNavigation() {
        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                R.id.search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    true
                }
                R.id.cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    true
                }
                R.id.profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun categoryNavigation() {
        val glovesCategoryButton : ConstraintLayout = findViewById(R.id.gloves_category)
        val helmetCategoryButton : ConstraintLayout = findViewById(R.id.helmet_category)
        val uniformCategoryButton : ConstraintLayout = findViewById(R.id.uniform_category)
        val inventoryCategoryButton : ConstraintLayout = findViewById(R.id.inventory_category)

        glovesCategoryButton.setOnClickListener{
            startActivity(Intent(this, GlovesCategoryActivity::class.java))
        }

        helmetCategoryButton.setOnClickListener{
            startActivity(Intent(this, HelmetCategoryActivity::class.java))
        }

        uniformCategoryButton.setOnClickListener{
            startActivity(Intent(this, UniformCategoryActivity::class.java))
        }

        inventoryCategoryButton.setOnClickListener{
            startActivity(Intent(this, InventoryCategoryActivity::class.java))
        }

    }

    private fun initRecyclerView(){
        val items: MutableList<CartItemList> = mutableListOf()
        items.add(CartItemList(getString(R.string.clinch_gloves_mist_blue_title), getString(R.string.description_clinch_gloves_mist_blue), "clinch_g", 3, 5.0, 3490))
        items.add(CartItemList(getString(R.string.clinch_helmet_blue_title), getString(R.string.description_clinch_blue_helmet), "clinch_helmet", 1, 5.0, 3990))
        items.add(CartItemList(getString(R.string.clinch_uniform_title), getString(R.string.description_clinch_uniform), "clinch_uniform", 0, 5.0, 3490))
        items.add(CartItemList(getString(R.string.clinch_paws_title), getString(R.string.description_clinch_paws), "clinch_paws", 1, 5.0, 4290))
        items.add(CartItemList(getString(R.string.clinch_gloves_olimp_red_title), getString(R.string.description_clinch_gloves_olimp_red), "clinch_gloves_olimp_red", 10, 5.0, 4990))

        recyclerViewPopular = findViewById(R.id.rv1)
        recyclerViewPopular?.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        adapterPopular = PopularListAdapter(items)
        recyclerViewPopular?.adapter = adapterPopular
    }

}