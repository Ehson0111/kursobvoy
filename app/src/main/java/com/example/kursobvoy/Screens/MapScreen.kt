package com.example.kursobvoy.Screens

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Locale

@Composable
fun MapScreen(navController: NavController) {
    val context = LocalContext.current
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cameraPositionState = rememberCameraPositionState()

    // Location permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            getCurrentLocation(context) { location, error ->
                if (location != null) {
                    currentLocation = LatLng(location.latitude, location.longitude)
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(
                        currentLocation!!,
                        15f
                    )
                } else {
                    errorMessage = error
                }
            }
        } else {
            errorMessage = "Location permission denied"
        }
    }

    // Request permission when screen is launched
    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (currentLocation != null) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    mapType = MapType.NORMAL,
                    isBuildingEnabled = true
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    mapToolbarEnabled = false
                )
            ) {
                Marker(
                    state = MarkerState(position = currentLocation!!),
                    title = "Your Location",
                    snippet = "Lat: ${currentLocation!!.latitude}, Lng: ${currentLocation!!.longitude}"
                )
            }
            // Кнопка для сохранения и перехода
            Button(
                onClick = {
                    // Получение адреса из координат
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val address = try {
                        val addresses: List<Address>? = geocoder.getFromLocation(
                            currentLocation!!.latitude,
                            currentLocation!!.longitude,
                            1
                        )
                        addresses?.firstOrNull()?.getAddressLine(0) ?: "Адрес не найден"
                    } catch (e: Exception) {
                        "Ошибка получения адреса"
                    }

                    // Сохранение координат и адреса в SharedPreferences
                    val prefs: SharedPreferences = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
                    prefs.edit().apply {
                        putFloat("latitude", currentLocation!!.latitude.toFloat())
                        putFloat("longitude", currentLocation!!.longitude.toFloat())
                        putString("address", address)
                        apply()
                    }
                    // Переход на другой экран
                    navController.navigate("catalogue") {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text(text = "Save & Exit")
            }
        } else {
            Text(
                text = errorMessage ?: "Getting location...",
                modifier = Modifier.fillMaxSize(),
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun getCurrentLocation(
    context: Context,
    callback: (Location?, String?) -> Unit
) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    try {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    callback(location, null)
                } else {
                    callback(null, "Location not available")
                }
            }
            .addOnFailureListener { e ->
                callback(null, "Error getting location: ${e.message}")
            }
    } catch (e: SecurityException) {
        callback(null, "Location permission not granted")
    }
}