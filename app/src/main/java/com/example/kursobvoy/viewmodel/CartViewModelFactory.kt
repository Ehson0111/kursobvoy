package com.example.kursobvoy.viewmodel

//package com.example.kursobvoy.Screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kursobvoy.Screens.CartViewModel
import com.example.kursobvoy.Screens.CatalogueViewModel

class CartViewModelFactory(private val catalogueViewModel: CatalogueViewModel) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CartViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CartViewModel(catalogueViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}