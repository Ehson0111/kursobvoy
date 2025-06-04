package com.example.kursobvoy.Screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Badge
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.kursobvoy.R
import com.example.kursobvoy.viewmodel.CartViewModel
import kotlinx.coroutines.delay

@Composable
fun CatalogueScreen(
    navController: NavController,
    products: List<Product>,
    categories: List<Category>,
    cartViewModel: CartViewModel,
    catalogueViewModel: CatalogueViewModel
) {
    LaunchedEffect(cartViewModel.cart) {
        catalogueViewModel.updateCart(cartViewModel.cart)
    }

    val cart = cartViewModel.cart
    val totalCost: Int = cart.entries.sumOf { (product, count) ->
        product.price_current * count / 100
    }
    val saleCount: Int = cart.entries.sumOf { (product, count) ->
        (product.price_old?.times(count) ?: product.price_current.times(count)) / 100
    }

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var selectedFilters by remember { mutableStateOf<MutableSet<Int>>(mutableSetOf()) }
    var isSearchActive by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var isSpecialOffersVisible by remember { mutableStateOf(false) }

    // Автоматическое скрытие через 5 секунд
    LaunchedEffect(Unit) {
        delay(5000)
        isSpecialOffersVisible = false
    }

    val filteredProducts = filterProductsByCategory(
        products,
        selectedCategory,
        selectedFilters.toSet(),
        searchText,
        catalogueViewModel
    )

    val imageResources = listOf(
        R.drawable.ad,
        R.drawable.ad1,
        R.drawable.ad3
    )

    // Получение адреса из SharedPreferences
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
    val userAddress by remember {
        mutableStateOf(prefs.getString("address", "Выберите адрес") ?: "Выберите адрес")
    }

    AppTheme {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFFFFFF))) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (isSearchActive) {
//                    Box(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(68.dp)
//                            .background(Color(0xFFFFFFFF))
//                    ) {
//                        TextField(
//                            value = searchText,
//                            modifier = Modifier
//                                .align(Alignment.CenterStart)
//                                .fillMaxHeight()
//                                .padding(top = 16.dp),
//                            onValueChange = { searchText = it },
//                            colors = TextFieldDefaults.textFieldColors(
//                                backgroundColor = Color(0xFFFFFFFF),
//                                placeholderColor = Color(0xFF888D91),
//                                leadingIconColor = colorResource(R.color.button),
//                                textColor = Color.Black,
//                                focusedIndicatorColor = Color.Transparent,
//                                unfocusedIndicatorColor = Color.Transparent,
//                                cursorColor = Color(0xFF888D91)
//                            ),
//                            leadingIcon = {
//                                IconButton(
//                                    onClick = {
//                                        isSearchActive = false
//                                        searchText = ""
//                                    },
//                                    modifier = Modifier
//                                        .align(Alignment.Center)
//                                        .size(24.dp)
//                                ) {
//                                    Icon(
//                                        imageVector = Icons.Default.ArrowBack,
//                                        contentDescription = "Back",
//                                        modifier = Modifier.align(Alignment.CenterStart)
//                                    )
//                                }
//                            },
//                            placeholder = {
//                                Text(
//                                    text = "Найти блюдо",
//                                    fontSize = 16.sp,
//                                    modifier = Modifier.align(Alignment.Center)
//                                )
//                            }
//                        )
//                    }
                } else {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(Color.White)
                    ) {
                        IconButton(
                            onClick = { navController.navigate("MapScreen") },
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.location),
                                contentDescription = "Location",
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        if (selectedFilters.isNotEmpty()) {
                            Badge(
                                modifier = Modifier
                                    .padding(start = 32.dp, top = 10.dp)
                                    .size(16.dp)
                                    .background(colorResource(R.color.button), CircleShape),
                                backgroundColor = colorResource(R.color.button)
                            ) {
                                Text(
                                    text = selectedFilters.size.toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Text(
                            text = userAddress,
                            modifier = Modifier.align(Alignment.Center).padding(start=61.dp,end=61.dp),
                            fontSize = 10.sp,
                            color = Color.Black
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .height(56.dp)
                            .background(
                                color = MaterialTheme.colors.surface,
                                shape = RoundedCornerShape(28.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color(0xFFE0E0E0), // Светло-серый
                                shape = RoundedCornerShape(28.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            placeholder = {
                                Text(
                                    text = "Найти продукты...",
                                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.4f)
                                )
                            },
                            colors = TextFieldDefaults.textFieldColors(
                                backgroundColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = MaterialTheme.colors.primary
                            ),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.body1.copy(
                                color = MaterialTheme.colors.onSurface
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {})
                        )
                    }

                    // Специальные предложения с автоматическим скрытием
                    if (isSpecialOffersVisible) {

                        LazyRow(
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            items(imageResources) { imageRes ->
                                Image(
                                    painter = painterResource(id = imageRes),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .height(181.dp)
                                        .width(348.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    Slider(
                        items = categories,
                        selectedCategory = selectedCategory,
                        onItemSelected = { category ->
                            selectedCategory = category
                        }
                    )
                }

                if (filteredProducts.isNotEmpty()) {
                    LazyVerticalGrid(
                        columns = if (screenWidth > 500.dp) GridCells.Fixed(4) else GridCells.Fixed(2),
                        modifier = if (totalCost > 0) Modifier
                            .fillMaxSize()
                            .padding(bottom = 72.dp) else Modifier.fillMaxSize()
                    ) {
                        items(filteredProducts) { product ->
                            CatalogueItem(
                                product = product,
                                cartViewModel = cartViewModel,
                                navController = navController
                            )
                        }
                    }
                } else if (selectedCategory.id == 676153) {
                    Text(
                        text = if (cartViewModel.cart.isEmpty()) {
                            "Добавьте товары в корзину для рекомендаций"
                        } else {
                            "Рекомендации загружаются..."
                        },
                        fontSize = 16.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    Text(
                        text = "Нет товаров в выбранной категории",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (totalCost > 0) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .height(72.dp)
                            .fillMaxWidth()
                            .background(Color.White)
                    ) {
                        Button(
                            onClick = { navController.navigate("cart") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(start = 16.dp, end = 16.dp)
                                .background(colorResource(R.color.button), RoundedCornerShape(8.dp)),
                            colors = ButtonDefaults.buttonColors(colorResource(R.color.button)),
                            elevation = null,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.cart),
                                contentDescription = "Cart",
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .size(25.dp)
                                    .padding(end = 8.dp),
                                tint = Color.White
                            )
                            Text(
                                "$totalCost ₽",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            if (totalCost != saleCount) {
                                Text(
                                    "$saleCount ₽",
                                    modifier = Modifier.padding(start = 8.dp),
                                    color = Color(0x99FFFFFF),
                                    fontSize = 14.sp,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}