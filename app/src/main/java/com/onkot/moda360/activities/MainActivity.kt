package com.onkot.moda360.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.onkot.moda360.R
import com.onkot.moda360.adapters.ProductsAdapter
import com.onkot.moda360.model.Product
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.EditText
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.badge.BadgeUtils
import com.onkot.moda360.cart.CartManager
import androidx.lifecycle.Observer
import android.view.ViewGroup
import androidx.annotation.OptIn
import com.google.android.material.badge.ExperimentalBadgeUtils

class MainActivity : AppCompatActivity() {
    private lateinit var adapter: ProductsAdapter
    private val allProducts = mutableListOf<Product>()

    @OptIn(ExperimentalBadgeUtils::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val rv = findViewById<RecyclerView>(R.id.rvProducts)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val fab = findViewById<FloatingActionButton>(R.id.fabCart)

        adapter = ProductsAdapter(listOf())
        rv.layoutManager = GridLayoutManager(this, 2)
        rv.adapter = adapter

        loadSample()
        adapter.update(allProducts)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val q = s.toString().trim().lowercase()
                val filtered = if (q.isEmpty()) allProducts else allProducts.filter { it.title.lowercase().contains(q) }
                adapter.update(filtered)
            }
        })

        // Crear badge para el FAB
        val badge = BadgeDrawable.create(this)
        badge.backgroundColor = resources.getColor(R.color.greenDark, theme)
        badge.badgeTextColor = resources.getColor(android.R.color.white, theme)
        badge.isVisible = false

        // Adjuntar el badge al FAB
        // Esta es la forma recomendada y corrige el error de tipo de argumento.
        BadgeUtils.attachBadgeDrawable(badge, fab)

        // Observar cambios en el carrito para actualizar el badge
        CartManager.items.observe(this, Observer { list ->
            val count = list?.size ?: 0
            if (count <= 0) {
                badge.isVisible = false
            } else {
                badge.number = count
                badge.isVisible = true
            }
        })

        fab.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

    }

    private fun loadSample() {
        allProducts.clear()
        for (i in 1..20) {
            allProducts.add(Product(id = i.toString(), title = "Producto $i", price = (5 + i).toDouble()))
        }
    }
}