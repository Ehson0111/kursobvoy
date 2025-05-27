//package com.example.kursobvoy.Screens
//
//import android.content.Context
//import android.util.Log
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.example.kursobvoy.network.ClassificationApi
//import kotlinx.coroutines.launch
//
////class   CatalogueViewModel : ViewModel() {
////    private var _selectedFilters by mutableStateOf<Set<Int>>(emptySet())
////    val selectedFilters: Set<Int>
////        get() = _selectedFilters
////
////    fun updateFilters(newFilters: Set<Int>) {
////        _selectedFilters = newFilters
////    }
////}
//
//
//class CatalogueViewModel : ViewModel() {
//    private var _selectedFilters by mutableStateOf<Set<Int>>(emptySet())
//    val selectedFilters: Set<Int>
//        get() = _selectedFilters
//
//    private val classificationApi = ClassificationApi()
//
//    fun updateFilters(newFilters: Set<Int>) {
//        _selectedFilters = newFilters
//    }
//
//    fun testServerConnection(description: String = "паста с сыром") {
//        viewModelScope.launch {
//            try {
//                val category = classificationApi.classifyDescription(description)
//                Log.d("CatalogueViewModel", "Получена категория: $category")
//            } catch (e: Exception) {
//                Log.e("CatalogueViewModel", "Ошибка подключения: ${e.message}")
//            }
//        }
//    }
//}
package com.example.kursobvoy.Screens

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kursobvoy.network.ClassificationApi
import com.example.kursobvoy.viewmodel.ViewHistoryViewModel
import kotlinx.coroutines.launch
class CatalogueViewModel : ViewModel() {
    private var _selectedFilters by mutableStateOf<Set<Int>>(emptySet())
//    val selectedFilters: Set<Int>
//        get() = _selectedFilters




    private var _specialCategory by mutableStateOf<String?>(null)
//    val specialCategory: String?
//        get() = _specialCategory

    private val classificationApi = ClassificationApi()

    // Храним классификации всех продуктов (productId -> category)
    private val productClassifications = mutableMapOf<Int, String>()

    // Храним классификации товаров в корзине
    private val cartClassifications = mutableMapOf<Int, String>()

    private var _viewHistoryViewModel: ViewHistoryViewModel? = null
//
//    fun setViewHistory(viewHistory: ViewHistoryViewModel) {
//        _viewHistoryViewModel = viewHistory
//    }

    // Обновляем метод updateSpecialCategory
    private fun updateSpecialCategory() {
        val allProducts = mutableMapOf<Int, String>()

        // Добавляем товары из корзины
        cartClassifications.forEach { (id, category) ->
            allProducts[id] = category
        }

        // Добавляем просмотренные товары (если есть)
        _viewHistoryViewModel?.getViewedProducts()?.keys?.forEach { product ->
            val category = productClassifications[product.id]
            if (category != null) {
                allProducts[product.id] = category
            }
        }

        if (allProducts.isEmpty()) {
            _specialCategory = null
            Log.d("CatalogueViewModel", "Нет данных для рекомендаций")
            return
        }

        val categoryCounts = allProducts.values.groupingBy { it }.eachCount()
        Log.d("CatalogueViewModel", "Подсчёт категорий: $categoryCounts")

        _specialCategory = categoryCounts.maxByOrNull { it.value }?.key
        Log.d("CatalogueViewModel", "Особая категория: ${_specialCategory}")
    }
    // Классифицируем все продукты при загрузке
    fun classifyAllProducts(products: List<Product>) {
        viewModelScope.launch {
            products.forEach { product ->
                if (productClassifications[product.id] == null) {
                    try {
                        val category = classificationApi.classifyDescription(product.description)
                        if (category != null) {
                            productClassifications[product.id] = category
                            Log.d("CatalogueViewModel", "Классификация для productId=${product.id}: $category")
                        }
                    } catch (e: Exception) {
                        Log.e("CatalogueViewModel", "Ошибка классификации productId=${product.id}: ${e.message}")
                    }
                }
            }
        }
    }

    // Классифицируем один продукт
    fun classifyProduct(product: Product) {
        viewModelScope.launch {
            try {
                val category = classificationApi.classifyDescription(product.description)
                if (category != null) {
                    productClassifications[product.id] = category
                    cartClassifications[product.id] = category
                    Log.d("CatalogueViewModel", "Классификация для productId=${product.id}: $category")
                    updateSpecialCategory()
                }
            } catch (e: Exception) {
                Log.e("CatalogueViewModel", "Ошибка классификации productId=${product.id}: ${e.message}")
            }
        }
    }

    // Обновляем корзину и пересчитываем особую категорию
    fun updateCart(cart: Map<Product, Int>) {
        viewModelScope.launch {
            cartClassifications.clear()
            cart.keys.forEach { product ->
                val category = productClassifications[product.id]
                    ?: classificationApi.classifyDescription(product.description)
                if (category != null) {
                    cartClassifications[product.id] = category
                    productClassifications[product.id] = category
                    Log.d("CatalogueViewModel", "Классификация для productId=${product.id}: $category")
                }
            }
            updateSpecialCategory()
        }
    }

    // Определяем доминирующую категорию корзины
//    private fun updateSpecialCategory() {
//        if (cartClassifications.isEmpty()) {
//            _specialCategory = null
//            Log.d("CatalogueViewModel", "Корзина пуста, особая категория сброшена")
//            return
//        }
//
//        val categoryCounts = cartClassifications.values.groupingBy { it }.eachCount()
//        Log.d("CatalogueViewModel", "Подсчёт категорий: $categoryCounts")
//
//        val dominantCategory = categoryCounts.maxByOrNull { it.value }?.key
//        _specialCategory = dominantCategory
//        Log.d("CatalogueViewModel", "Особая категория: $dominantCategory")
//    }

    // Получаем продукты для особой категории
    fun getProductsForSpecialCategory(): List<Int> {
        val specialCategory = _specialCategory ?: return emptyList()
        return productClassifications.filter { it.value == specialCategory }.keys.toList()
    }

    fun updateFilters(newFilters: Set<Int>) {
        _selectedFilters = newFilters
    }
}