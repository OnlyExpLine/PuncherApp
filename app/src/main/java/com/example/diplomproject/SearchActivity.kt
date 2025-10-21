package com.example.diplomproject

import Adapter.PopularListAdapter
import Domain.CartItemList
import ViewModel.SearchViewModel
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class SearchActivity : AppCompatActivity() {

    private var adapterRecommendations: PopularListAdapter? = null
    private var recyclerViewRecommendations: RecyclerView? = null
    private var adapterSearchResults: PopularListAdapter? = null
    private var recyclerViewSearchResults: RecyclerView? = null
    private var bottomNav: BottomNavigationView? = null
    private var searchEditText: EditText? = null
    private var searchTextView: TextView? = null
    private var recommendationTextView: TextView? = null

    private var allItems: List<CartItemList> = listOf()

    private lateinit var viewModel: SearchViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        searchEditText = findViewById(R.id.searchView)
        searchTextView = findViewById(R.id.searchTv)
        recommendationTextView = findViewById(R.id.recomendationTv)
        viewModel = ViewModelProvider(this)[SearchViewModel::class.java]
        initRecyclerView()
        setupSearchListener()
        bottomNavigation()
    }

    fun initRecyclerView() {
        // Рекомендации
        recyclerViewRecommendations = findViewById(R.id.recommendationsRecyclerView)
        recyclerViewRecommendations?.layoutManager = GridLayoutManager(this, 2)
        adapterRecommendations = PopularListAdapter(mutableListOf())
        recyclerViewRecommendations?.adapter = adapterRecommendations

        // Поиск
        recyclerViewSearchResults = findViewById(R.id.searchRecyclerView)
        recyclerViewSearchResults?.layoutManager = GridLayoutManager(this, 2)
        adapterSearchResults = PopularListAdapter(mutableListOf())
        recyclerViewSearchResults?.adapter = adapterSearchResults

        // Наблюдение за товарами
        viewModel.items.observe(this) { items ->
            allItems = items
            adapterRecommendations?.updateList(items)
        }
    }

    private fun bottomNavigation() {
        bottomNav = findViewById(R.id.bottom_navigation_search)
        bottomNav?.selectedItemId = R.id.search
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
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupSearchListener() {
        searchEditText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(query: CharSequence?, start: Int, before: Int, count: Int) {
                val searchText = query.toString().trim()

                if (searchText.isEmpty()) {
                    // Показываем рекомендации, скрываем результаты
                    searchTextView?.visibility = View.GONE
                    recommendationTextView?.visibility = View.VISIBLE
                    recyclerViewSearchResults?.visibility = View.GONE
                    recyclerViewRecommendations?.visibility = View.VISIBLE


                } else {
                    // Фильтрация
                    val filtered = allItems.filter {
                        it.title.contains(searchText, ignoreCase = true)
                    }

                    // Обновляем адаптер результатов
                    adapterSearchResults?.updateList(filtered)

                    // Показываем результаты, скрываем рекомендации
                    searchTextView?.visibility = View.VISIBLE
                    recommendationTextView?.visibility = View.GONE
                    recyclerViewRecommendations?.visibility = View.GONE
                    recyclerViewSearchResults?.visibility = View.VISIBLE
                }
            }
        })
    }
}
