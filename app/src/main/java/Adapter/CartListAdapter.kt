package Adapter

import Utils.ChangeNumberItemListener
import com.example.diplomproject.ManagmentCart
import Domain.CartItemList
import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners
import com.example.diplomproject.R

class CartListAdapter(
    private var listItemSelected: MutableList<CartItemList>,
    context: Context,
    private var changeNumberItemListener : ChangeNumberItemListener

) : RecyclerView.Adapter<CartListAdapter.ViewHolder>() {

    private var managmentCart : ManagmentCart = ManagmentCart(context)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflate = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.viewholder_cart,
                parent,
                false
            )
        return ViewHolder(inflate)
    }

    @SuppressLint("SetTextI18n", "DiscouragedApi")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.titleTextView.text = listItemSelected[position].title
        holder.feeEachItemTextView.text = listItemSelected[position].price.toString() + "₽"
        holder.totalEachItemTextView.text = Math.round(
            (listItemSelected[position].countCartItem * listItemSelected[position].price).toDouble()
        ).toString() + "₽"
        holder.numTextView.text = listItemSelected[position].countCartItem.toString()


        val drawableResourceId = holder.itemView.resources
            .getIdentifier(
                listItemSelected[position].pictureUrl,
                "drawable",
                holder.itemView.context.packageName
            )

        Glide.with(holder.itemView.context)
            .load(drawableResourceId)
            .transform(GranularRoundedCorners(30F, 30F, 0F, 0F))
            .into(holder.picture)

        holder.plusItemTextView.setOnClickListener {
            managmentCart.plusNumberItem(listItemSelected, position, ChangeNumberItemListener {
                notifyDataSetChanged()
                changeNumberItemListener.change()
            })

        }

        holder.minusItemTextView.setOnClickListener {
            managmentCart.minusNumberItem(listItemSelected, position, ChangeNumberItemListener {
                notifyDataSetChanged()
                changeNumberItemListener.change()
            })
        }
    }

    override fun getItemCount(): Int {
        return listItemSelected.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var titleTextView = itemView.findViewById<TextView>(R.id.titleCartTextView)
        var feeEachItemTextView = itemView.findViewById<TextView>(R.id.totalEachItem2)
        var plusItemTextView = itemView.findViewById<TextView>(R.id.plusCartButton)
        var minusItemTextView = itemView.findViewById<TextView>(R.id.minusCartButton)
        var picture = itemView.findViewById<ImageView>(R.id.cartPicture)
        var totalEachItemTextView = itemView.findViewById<TextView>(R.id.totalEachItem)
        var numTextView = itemView.findViewById<TextView>(R.id.countCartItem)
    }
}