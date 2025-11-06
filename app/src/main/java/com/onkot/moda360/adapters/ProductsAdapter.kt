package com.onkot.moda360.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.onkot.moda360.R
import com.onkot.moda360.cart.CartManager
import com.onkot.moda360.model.Product
import java.util.Locale

class ProductsAdapter(private var items: List<Product>) : RecyclerView.Adapter<ProductsAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val iv: ImageView = view.findViewById(R.id.ivProduct)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnAdd: Button = view.findViewById(R.id.btnAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.tvTitle.text = p.title
        holder.tvPrice.text = String.format(Locale.getDefault(), "$%.2f", p.price)
        // image placeholder
        holder.iv.setImageResource(R.drawable.ic_user_center)
        holder.btnAdd.setOnClickListener {
            CartManager.add(p)
        }
    }

    fun update(list: List<Product>) {
        items = list
        notifyDataSetChanged()
    }
}
