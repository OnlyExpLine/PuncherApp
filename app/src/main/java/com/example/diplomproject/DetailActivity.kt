package com.example.diplomproject

import Domain.CartItemList
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class DetailActivity : AppCompatActivity() {

    private var addToCartButton : Button? = null

    private var titleTextView : TextView? = null
    private var feeTextView : TextView? = null
    private var descriptionTextView : TextView? = null
    private var reviewTextView : TextView? = null
    private var scoreTextView : TextView? = null

    private var picture : ImageView? = null
    private var backButton : ImageView? = null

    private var product : CartItemList? = null

    private var numberOrder: Int = 1

    private var managmentCart: ManagmentCart? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_detail)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = android.graphics.Color.TRANSPARENT
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
       }
        findViewById<View>(R.id.main).setPadding(0, 0, 0, 0)

        managmentCart = ManagmentCart(this)

        initViews()
        getBundle()
    }


    @SuppressLint("DiscouragedApi")
    fun getBundle(){
        initViews()
        product = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("object", CartItemList::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("object") as? CartItemList
        }

        val drawableResourceId : Int = resources
            .getIdentifier(
            product?.pictureUrl,
            "drawable",
            this.packageName
        )


        picture?.let {
            Glide.with(this)
                .load(drawableResourceId)
                .into(it)
        }

        titleTextView?.text = product?.title
        feeTextView?.text = "${product?.price}₽"
        descriptionTextView?.text = product?.description
        reviewTextView?.text = product?.review.toString()
        scoreTextView?.text = product?.score.toString()

        addToCartButton?.setOnClickListener {
            product?.countCartItem = numberOrder
            product?.let { it1 -> managmentCart?.insert(it1) }
        }

        backButton?.setOnClickListener{
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun initViews() {
        addToCartButton = findViewById(R.id.addToCartButton)
        titleTextView = findViewById(R.id.titleText)
        descriptionTextView = findViewById(R.id.descriptionTextView)
        reviewTextView = findViewById(R.id.reviewsTextView)
        scoreTextView = findViewById(R.id.ratingTextView)
        feeTextView = findViewById(R.id.price)
        picture = findViewById(R.id.itemPic)
        backButton = findViewById(R.id.backBtn)
    }
}