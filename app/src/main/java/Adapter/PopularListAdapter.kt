package Adapter

import Domain.CartItemList
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners
import com.example.diplomproject.DetailActivity
import com.example.diplomproject.R

class PopularListAdapter(private var items: MutableList<CartItemList>) : RecyclerView.Adapter<PopularListAdapter.ViewHolder>() {
    private var context:Context? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val inflate = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.viewholder_popular_list,
                parent,
                false
            )
        context = parent.context
        return ViewHolder(inflate)
    }

    @SuppressLint("DiscouragedApi")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.titleTextView.text = items[position].title
        holder.feeTextView.text = items[position].price.toString() + "₽"
        holder.scoreTextView.text = items[position].score.toString()
        holder.reviewTextView.text = items[position].review.toString()

        val drawableResourceId = holder.itemView.resources
            .getIdentifier(
                items[position].pictureUrl,
                "drawable",
                holder.itemView.context.packageName
            )

        Glide.with(holder.itemView.context)
            .load(drawableResourceId)
            .transform(GranularRoundedCorners(30F, 30F, 0F, 0F))
            .into(holder.popularPicture)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailActivity::class.java)
            intent.putExtra("object", items[position])
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun updateList(newList: List<CartItemList>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var titleTextView = itemView.findViewById<TextView>(R.id.titleTextView)
        var feeTextView  = itemView.findViewById<TextView>(R.id.feeTextView)
        var scoreTextView = itemView.findViewById<TextView>(R.id.scoreTextView)
        var popularPicture = itemView.findViewById<ImageView>(R.id.popularPicture)
        var reviewTextView = itemView.findViewById<TextView>(R.id.reviewTextView)
    }
}