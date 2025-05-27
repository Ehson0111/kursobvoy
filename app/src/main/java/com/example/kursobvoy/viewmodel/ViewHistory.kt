package com.example.kursobvoy.viewmodel

// ViewHistory.kt
//package com.example.kursobvoy.viewmodel

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import com.example.kursobvoy.Screens.Product

class ViewHistoryViewModel : ViewModel() {
    private val _viewedProducts = mutableStateMapOf<Product, Long>() // Product and timestamp

    fun addViewedProduct(product: Product) {
        _viewedProducts[product] = System.currentTimeMillis()
    }

    fun getViewedProducts(): Map<Product, Long> {
        return _viewedProducts
    }

    fun clearHistory() {
        _viewedProducts.clear()
    }
}