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


package com.example.kursobvoy.Screens

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class CartViewModel(private val catalogueViewModel: CatalogueViewModel) : ViewModel() {
    private val _cart = mutableStateMapOf<Product, Int>()
    val cart: Map<Product, Int> get() = _cart

    fun addToCart(product: Product, count: Int) {
        val newCount = _cart.getOrDefault(product, 0) + count
        if (newCount > 0) {
            _cart[product] = newCount
        } else {
            _cart.remove(product)
        }

        // Классифицируем товар и обновляем корзину
        viewModelScope.launch {
            catalogueViewModel.classifyProduct(product)
            catalogueViewModel.updateCart(_cart, emptyList()) // Категории передадим в CatalogueScreen
        }
    }

    fun getItemCount(product: Product): Int {
        return _cart[product] ?: 0
    }
}