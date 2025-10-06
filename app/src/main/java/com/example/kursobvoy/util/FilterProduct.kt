package com.example.kursobvoy.Screens

fun filterProductsByCategory(
    products: List<Product>,
    category: Category,
    selectedFilters: Set<Int>,
    searchText: String,
): List<Product> {

    if (category.id == 676153) {
        return emptyList()
    }

    if (selectedFilters.isEmpty()) {

        if (searchText.isEmpty()) {
            return products.filter { it.category_id == category.id }
        } else {
            return products.filter { product ->
                (product.name.contains(searchText, ignoreCase = true) ||
                        product.description.contains(searchText, ignoreCase = true))
            }
       }
    } else {
        return products.filter { product ->

//            if (category.id==676153){
//
//            }
            product.category_id == category.id && product.tag_ids.any { it in selectedFilters }
        }
    }
}