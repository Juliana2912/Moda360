package com.onkot.moda360.model

data class Product(
    val id: String,
    val title: String,
    val price: Double,
    val imageUrl: String? = null
)

