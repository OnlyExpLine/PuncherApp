package ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.diplomproject.R
import Domain.CartItemList

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val _items = MutableLiveData<List<CartItemList>>()
    val items: LiveData<List<CartItemList>> get() = _items

    init {
        loadItems()
    }

    private fun loadItems() {
        val context = getApplication<Application>().applicationContext
        val items = listOf(
            CartItemList(
                context.getString(R.string.clinch_gloves_mist_blue_title),
                context.getString(R.string.description_clinch_gloves_mist_blue),
                "clinch_g", 5, 5.0, 3490
            ),
            CartItemList(
                context.getString(R.string.green_hill_helmet_white_title),
                context.getString(R.string.description_green_hill_white_helmet),
                "green_hill_white_helmet", 1, 5.0, 4490
            ),
            CartItemList(
                context.getString(R.string.clinch_gloves_olimp_red_title),
                context.getString(R.string.description_clinch_gloves_olimp_red),
                "clinch_gloves_olimp_red", 10, 5.0, 4990
            ),
            CartItemList(
                context.getString(R.string.green_hill_gloves_blue_title),
                context.getString(R.string.description_green_hill_gloves_blue),
                "green_hill_gloves_blue", 16, 5.0, 15990
            ),
            CartItemList(
                context.getString(R.string.clinch_helmet_red_title),
                context.getString(R.string.description_clinch_red_helmet),
                "clinch_helmet_red", 2, 5.0, 3990
            ),
            CartItemList(
                context.getString(R.string.green_hill_gloves_red_title),
                context.getString(R.string.description_green_hill_gloves_red),
                "green_hill_gloves_red", 15, 5.0, 15990
            ),
            CartItemList(
                context.getString(R.string.green_hill_gloves_black_title),
                context.getString(R.string.description_green_hill_gloves_black),
                "green_hill_gloves_black", 2, 5.0, 4990
            ),
            CartItemList(context.getString(R.string.clinch_uniform_title), context.getString(R.string.description_clinch_uniform), "clinch_uniform", 0, 5.0, 3490),
            CartItemList(context.getString(R.string.clinch_uniform_blue_title), context.getString(R.string.description_clinch_uniform), "clinch_uniform_blue", 2, 5.0, 3490),
            CartItemList(context.getString(R.string.green_hill_bint_orange_title), context.getString(R.string.description_green_hill_bint_orange), "green_hill_bint_orange", 1, 5.0, 1790),
            CartItemList(context.getString(R.string.green_hill_bint_green_title), context.getString(R.string.description_green_hill_bint_green), "green_hill_bint_green", 0, 5.0, 1790),
            CartItemList(context.getString(R.string.green_hill_mouse_title), context.getString(R.string.description_green_hill_mouse), "green_hill_mouth", 7, 4.4, 790),
            CartItemList(context.getString(R.string.clinch_paws_title), context.getString(R.string.description_clinch_paws), "clinch_paws", 1, 5.0, 4290),
            CartItemList(context.getString(R.string.clinch_pillow_title), context.getString(R.string.description_clinch_pillow), "clinch_pillow", 0, 5.0, 25990),
            CartItemList(context.getString(R.string.clinch_helmet_blue_title), context.getString(R.string.description_clinch_blue_helmet), "clinch_helmet", 1, 5.0, 3990),
            CartItemList(context.getString(R.string.green_hill_helmet_blue_title), context.getString(R.string.description_green_hill_blue_helmet), "green_hill_blue_helmet", 0, 4.0, 4490),
            CartItemList(context.getString(R.string.green_hill_blue_uniform_title), context.getString(R.string.description_green_hill_uniform), "green_hill_uniform_blue", 5, 4.7, 4990),
            CartItemList(context.getString(R.string.green_hill_red_uniform_title), context.getString(R.string.description_green_hill_uniform), "green_hill_uniform_red", 3, 5.0, 4990),
            CartItemList(context.getString(R.string.clinch_gloves_mist_red_title), context.getString(R.string.description_clinch_gloves_mist_red), "clinch_gloves_mist_red", 3, 4.8, 3490),
            CartItemList(context.getString(R.string.clinch_gloves_olimp_blue_title), context.getString(R.string.description_clinch_gloves_olimp_blue), "clinch_gloves_olimp_blue", 11, 5.0, 4990),
            CartItemList(context.getString(R.string.green_hill_gloves_green_title), context.getString(R.string.description_green_hill_gloves_green), "green_hill_gloves_green", 7, 4.8, 4990),
            CartItemList(context.getString(R.string.green_hill_gloves_white_title), context.getString(R.string.description_green_hill_gloves_white), "green_hill_gloves_white", 8, 4.9, 4990),
            CartItemList(context.getString(R.string.green_hill_gloves_black_title), context.getString(R.string.description_green_hill_gloves_black), "green_hill_gloves_black", 2, 5.0, 4990)

        )
        _items.value = items
    }
}
