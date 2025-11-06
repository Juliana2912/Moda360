package com.onkot.moda360.activities

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.onkot.moda360.R
import com.onkot.moda360.adapters.CartAdapter
import com.onkot.moda360.cart.CartManager

class CartActivity : AppCompatActivity() {
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val rv = findViewById<RecyclerView>(R.id.rvCart)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)

        adapter = CartAdapter(listOf())
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        CartManager.items.observe(this, Observer { list ->
            adapter.update(list ?: listOf())
        })

        btnCheckout.setOnClickListener {
            // Simular compra
            CartManager.clear()
            Toast.makeText(this, "Compra realizada", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}

