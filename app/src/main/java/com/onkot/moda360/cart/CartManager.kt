package com.onkot.moda360.cart

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.onkot.moda360.model.Product

object CartManager {
    private val _items = MutableLiveData<MutableList<Product>>(mutableListOf())
    val items: LiveData<MutableList<Product>> = _items

    fun add(product: Product) {
        val list = _items.value ?: mutableListOf()
        list.add(product)
        _items.postValue(list)
    }

    fun remove(product: Product) {
        val list = _items.value ?: mutableListOf()
        list.remove(product)
        _items.postValue(list)
    }

    fun clear() {
        _items.postValue(mutableListOf())
    }
}

