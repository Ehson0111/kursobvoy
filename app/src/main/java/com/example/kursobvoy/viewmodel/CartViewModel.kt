//package com.example.kursobvoy.Screens
//
//import android.content.Context
//import androidx.compose.runtime.mutableStateMapOf
//import androidx.lifecycle.ViewModel
//import com.example.kursobvoy.network.ClassificationApi
//
//class CartViewModel : ViewModel() {
//    private val _cart = mutableStateMapOf<Product, Int>() // Key: Product, Value: count
//    val cart: Map<Product, Int> get() = _cart
//
//    fun addToCart(product: Product, count: Int) {
//        val newCount = _cart.getOrDefault(product, 0) + count
//        if (newCount > 0) {
//            _cart[product] = newCount
//        } else {
//            _cart.remove(product)
//        }
//    }
//
//    fun getItemCount(product: Product): Int {
//        return _cart[product] ?: 0 }
//
//
//}
//
//
//

package com.example.kursobvoy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.kursobvoy.Screens.CatalogueViewModel
import com.example.kursobvoy.Screens.Product

class CartViewModel(private val catalogueViewModel: CatalogueViewModel) : ViewModel() {
    private var _cart by mutableStateOf<Map<Product, Int>>(emptyMap())
    val cart: Map<Product, Int>
        get() = _cart

    fun addToCart(product: Product, count: Int) {
        val currentCount = _cart[product] ?: 0
        val newCount = (currentCount + count).coerceAtLeast(0)
        val newCart = if (newCount > 0) {
            _cart.toMutableMap().apply { put(product, newCount) }
        } else {
            _cart.toMutableMap().apply { remove(product) }
        }
        _cart = newCart
        catalogueViewModel.updateCart(_cart)
        catalogueViewModel.classifyProduct(product)
    }

    fun getItemCount(product: Product): Int {
        return _cart[product] ?: 0
    }

    fun clearCart() {
        _cart = emptyMap()
        catalogueViewModel.updateCart(_cart)
    }
}