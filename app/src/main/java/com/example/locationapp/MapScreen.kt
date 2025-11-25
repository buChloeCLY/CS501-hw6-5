package com.example.locationapp

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

// Default location (Times Square)
val DEFAULT_LOCATION = LatLng(40.7580, -73.9855)

@SuppressLint("MissingPermission")
@Composable
fun MapScreen() {
    val context = LocalContext.current

    // Holds user's current LatLng
    val userLatLng = remember { mutableStateOf<LatLng?>(null) }

    // Holds the detected address string
    val addressText = remember { mutableStateOf("Getting your location...") }

    // Loading state
    val isLoading = remember { mutableStateOf(true) }

    // Map properties
    val mapProperties by remember {
        mutableStateOf(
            MapProperties(
                mapType = MapType.NORMAL,
                isMyLocationEnabled = true
            )
        )
    }

    // Map UI settings
    val mapUiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                zoomControlsEnabled = true,
                compassEnabled = true,
                myLocationButtonEnabled = true
            )
        )
    }

    // List of custom user-added markers
    val customMarkers = remember { mutableStateListOf<LatLng>() }

    // Load user location when the screen starts
    LaunchedEffect(Unit) {
        try {
            isLoading.value = true

            val loc = LocationUtils.getUserLocation(context)
            Log.d("DEBUG", "Location result: $loc")

            if (loc != null) {
                userLatLng.value = loc
                val address = LocationUtils.getSimpleAddressFromLatLng(context, loc)
                addressText.value = address
                Log.d("DEBUG", "Address: $address")
            } else {
                addressText.value = "Using default location (Times Square)"
                userLatLng.value = DEFAULT_LOCATION
            }
        } catch (e: Exception) {
            Log.e("DEBUG", "Error in MapScreen: ${e.message}")
            addressText.value = "Error: ${e.message ?: "Unknown error"}"
            userLatLng.value = DEFAULT_LOCATION
        } finally {
            isLoading.value = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        // Display address information
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "Your Location:",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = addressText.value,
                    style = MaterialTheme.typography.bodyMedium
                )

                userLatLng.value?.let { location ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coordinates: ${String.format("%.6f", location.latitude)}, ${String.format("%.6f", location.longitude)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isLoading.value) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Show map with current location or default location
        val mapCenter = userLatLng.value ?: DEFAULT_LOCATION

        // Center map at user location or default location
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(mapCenter, 16f)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = mapProperties,
                uiSettings = mapUiSettings,
                onMapClick = { latLng ->
                    customMarkers.add(latLng)
                }
            ) {
                // User location marker
                Marker(
                    state = MarkerState(mapCenter),
                    title = if (userLatLng.value == DEFAULT_LOCATION) "Default Location" else "You are here"
                )

                // Custom markers
                customMarkers.forEachIndexed { index, markerPosition ->
                    Marker(
                        state = MarkerState(markerPosition),
                        title = "Marker ${index + 1}"
                    )
                }
            }

            // Custom center button
            Button(
                onClick = {
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(
                        mapCenter,
                        16f
                    )
                },
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Center on location"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Center")
            }
        }
    }
}