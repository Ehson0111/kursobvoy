package com.example.kursobvoy.Screens

//fun filterProductsByCategory(
//    products: List<Product>,
//    category: Category,
//    selectedFilters: Set<Int>,
//    searchText: String,
//): List<Product> {
//
//    if (category.id == 676153) {
//        return emptyList()
//    }
//
//    if (selectedFilters.isEmpty()) {
//
//        if (searchText.isEmpty()) {
//            return products.filter { it.category_id == category.id }
//        } else {
//            return products.filter { product ->
//                (product.name.contains(searchText, ignoreCase = true) ||
//                        product.description.contains(searchText, ignoreCase = true))
//            }
//       }
//    } else {
//        return products.filter { product ->
//
////            if (category.id==676153){
////
////            }
//            product.category_id == category.id && product.tag_ids.any { it in selectedFilters }
//        }
//    }
//}
fun filterProductsByCategory(
    products: List<Product>,
    category: Category,
    selectedFilters: Set<Int>,
    searchText: String,
    catalogueViewModel: CatalogueViewModel
): List<Product> {
    // Если это "Особая категория"
    if (category.id == 676153) {
        val specialCategoryProductIds = catalogueViewModel.getProductsForSpecialCategory()
        return products.filter { it.id in specialCategoryProductIds }
    }
    if (category.id == 1) {
//        val specialCategoryProductIds = catalogueViewModel.getProductsForSpecialCategory()
        return products.toList()
    }

    // Логика для остальных категорий
    if (selectedFilters.isEmpty()) {
        if (searchText.isEmpty()) {
            return products.filter { it.category_id == category.id }
        } else {
            return products.filter { product ->
                product.name.contains(searchText, ignoreCase = true) ||
                        product.description.contains(searchText, ignoreCase = true)
            }
        }
    } else {
        return products.filter { product ->
            product.category_id == category.id &&
                    product.tag_ids.any { it in selectedFilters } &&
                    (searchText.isEmpty() ||
                            product.name.contains(searchText, ignoreCase = true) ||
                            product.description.contains(searchText, ignoreCase = true))
        }
    }
}