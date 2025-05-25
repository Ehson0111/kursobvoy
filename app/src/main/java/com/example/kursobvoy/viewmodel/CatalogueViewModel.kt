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
import kotlinx.coroutines.launch
class CatalogueViewModel : ViewModel() {
    private var _selectedFilters by mutableStateOf<Set<Int>>(emptySet())
    val selectedFilters: Set<Int>
        get() = _selectedFilters

    private var _specialCategory by mutableStateOf<String?>(null)
    val specialCategory: String?
        get() = _specialCategory

    private var _recommendedFirebaseCategory by mutableStateOf<Category?>(null)
    val recommendedFirebaseCategory: Category?
        get() = _recommendedFirebaseCategory

    private val classificationApi = ClassificationApi()

    private val cartClassifications = mutableMapOf<Int, String>() // productId -> category

    fun updateFilters(newFilters: Set<Int>) {
        _selectedFilters = newFilters
    }

    fun classifyProduct(product: Product) {
        viewModelScope.launch {
            try {
                val category = classificationApi.classifyDescription(product.description)
                if (category != null) {
                    cartClassifications[product.id] = category
                    Log.d("CatalogueViewModel", "Классификация для productId=${product.id}: $category")
                    updateSpecialCategory()
                } else {
                    Log.w("CatalogueViewModel", "Классификация не удалась для productId=${product.id}")
                }
            } catch (e: Exception) {
                Log.e("CatalogueViewModel", "Ошибка классификации productId=${product.id}: ${e.message}")
            }
        }
    }

    fun updateCart(cart: Map<Product, Int>, categories: List<Category>) {
        viewModelScope.launch {
            cartClassifications.clear()
            cart.keys.forEach { product ->
                val category = classificationApi.classifyDescription(product.description)
                if (category != null) {
                    cartClassifications[product.id] = category
                    Log.d("CatalogueViewModel", "Классификация для productId=${product.id}: $category")
                }
            }
            updateSpecialCategory(categories)
        }
    }

    private fun updateSpecialCategory(categories: List<Category> = emptyList()) {
        if (cartClassifications.isEmpty()) {
            _specialCategory = null
            _recommendedFirebaseCategory = null
            Log.d("CatalogueViewModel", "Корзина пуста, рекомендации сброшены")
            return
        }

        val categoryCounts = cartClassifications.values.groupingBy { it }.eachCount()
        Log.d("CatalogueViewModel", "Подсчёт категорий: $categoryCounts")

        val dominantCategory = categoryCounts.maxByOrNull { it.value }?.key
        _specialCategory = dominantCategory
        Log.d("CatalogueViewModel", "Особая категория: $dominantCategory")

        if (dominantCategory != null && categories.isNotEmpty()) {
            _recommendedFirebaseCategory = mapToFirebaseCategory(dominantCategory, categories)
            Log.d("CatalogueViewModel", "Рекомендуемая Firebase категория: $_recommendedFirebaseCategory")
        } else {
            _recommendedFirebaseCategory = null
        }
    }

    private fun mapToFirebaseCategory(classification: String, categories: List<Category>): Category? {
        return when (classification) {
            "Обед" -> categories.firstOrNull { it.id == 676173 } // Бизнес ланчи
            "Ужин" -> categories.firstOrNull { it.id == 676168 } // Роллы
            "Завтрак" -> categories.firstOrNull { it.id == 676156 } // Детское меню
            "Праздник" -> categories.firstOrNull { it.id == 1667058 } // Мероприятия
            else -> null
        }
    }
}