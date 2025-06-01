package com.example.kursobvoy.Screens

import android.content.Context
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.kursobvoy.R
import com.example.kursobvoy.viewmodel.CartViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CelebrateScreen(navController: NavController, context: Context, cartViewModel: CartViewModel) {
    var animationState by remember { mutableStateOf(AnimationState.Packing) }
    val animationFinished = remember { mutableStateOf(false) }
    val cart = cartViewModel.cart
    val scaffoldState = rememberScaffoldState()
    val coroutineScope = rememberCoroutineScope()

    val userId = Firebase.auth.currentUser?.uid ?: "anonymous"
    val cartData = cart.entries.associate { (product, count) ->
        product.name.toString() to count
    }

    LaunchedEffect(animationState) {
        when (animationState) {
            AnimationState.Packing -> {
                delay(4000)
                animationState = AnimationState.Done
            }
            AnimationState.Done -> {
                if (!animationFinished.value) {
                    try {
                        Firebase.database.reference
                            .child("carts")
                            .child(userId)
                            .setValue(cartData)
                            .addOnSuccessListener {
                                // Успешно сохранено
//                                cartViewModel.clearCart()
                                animationFinished.value = true
                            }
                            .addOnFailureListener { e ->
                                // Показываем ошибку в Snackbar
                                coroutineScope.launch {
                                    scaffoldState.snackbarHostState.showSnackbar(
                                        message = "Ошибка сохранения: ${e.message}",
                                        duration = SnackbarDuration.Long
                                    )
                                    animationFinished.value = true // Завершаем после ошибки
                                }
                            }
                    } catch (e: Exception) {
                        coroutineScope.launch {
                            scaffoldState.snackbarHostState.showSnackbar(
                                message = "Исключение: ${e.message}",
                                duration = SnackbarDuration.Long
                            )
                            animationFinished.value = true
                        }
                    }
                }
            }
        }
    }

    AppTheme {
        Scaffold(
            scaffoldState = scaffoldState,
            modifier = Modifier.fillMaxSize(),
            content = { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .padding(paddingValues),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Crossfade(targetState = animationState, label = "") { target ->
                        when (target) {
                            AnimationState.Packing -> {
                                ComposeLottieAnimation(
                                    animationResId = R.raw.celebrate,
                                    modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
                                    onFinish = { animationState = AnimationState.Done }
                                )
                            }
                            AnimationState.Done -> {
                                if (animationFinished.value) {
                                    Card(
                                        modifier = Modifier
                                            .height(260.dp)
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        elevation = 8.dp,
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "Заказ оформлен",
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = "Ваш заказ успешно сохранен!",
                                                fontSize = 16.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = { navController.navigate("catalogue") },
                                                colors = ButtonDefaults.buttonColors(Color(0xFF6200EE)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "Вернуться в каталог",
                                                    color = Color.White,
                                                    fontSize = 16.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun ComposeLottieAnimation(
    animationResId: Int,
    modifier: Modifier = Modifier,
    onFinish: () -> Unit
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animationResId))
    val isPlaying by remember { mutableStateOf(true) }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) {
            onFinish()
        }
    }

    LottieAnimation(
        modifier = modifier,
        composition = composition,
        isPlaying = isPlaying
    )
}

enum class AnimationState {
    Packing,
    Done
}