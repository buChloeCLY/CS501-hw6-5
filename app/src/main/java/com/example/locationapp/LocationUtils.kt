package com.example.locationapp

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.util.Log
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import java.util.Locale
import java.util.concurrent.TimeoutException

object LocationUtils {

    // Get current location
    @SuppressLint("MissingPermission")
    suspend fun getUserLocation(context: Context): LatLng? {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        return try {
            // Try to get last known location
            val lastLocation = fusedLocationClient.lastLocation.await()

            if (lastLocation != null) {
                Log.d("DEBUG", "Got last location: ${lastLocation.latitude}, ${lastLocation.longitude}")
                LatLng(lastLocation.latitude, lastLocation.longitude)
            } else {
                // If last location is null, request current location
                Log.d("DEBUG", "Last location null, requesting current location")
                getCurrentLocation(fusedLocationClient)
            }
        } catch (e: Exception) {
            Log.e("DEBUG", "Error getting location: ${e.message}")
            null
        }
    }

    // Request current location
    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(fusedLocationClient: FusedLocationProviderClient): LatLng? {
        return try {
            val cancellationTokenSource = CancellationTokenSource()

            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await()

            if (location != null) {
                Log.d("DEBUG", "Got current location: ${location.latitude}, ${location.longitude}")
                LatLng(location.latitude, location.longitude)
            } else {
                Log.d("DEBUG", "Current location also null")
                null
            }
        } catch (e: Exception) {
            Log.e("DEBUG", "Error getting current location: ${e.message}")
            null
        }
    }

    // Reverse geocoding
    suspend fun getAddressFromLatLng(context: Context, latLng: LatLng): String = withContext(Dispatchers.IO) {
        return@withContext try {
            try {
                withTimeout(5000L) {
                    performGeocoding(context, latLng)
                }
            } catch (timeout: TimeoutException) {
                Log.w("DEBUG", "Geocoding timeout, using fallback")
                // Fallback to simple coordinates
                "Location: ${formatCoordinates(latLng)}"
            }
        } catch (e: Exception) {
            Log.e("DEBUG", "Geocoding error: ${e.message}")
            // Final fallback,return coordinates
            "Location: ${formatCoordinates(latLng)}"
        }
    }

    // Geocoding function
    private suspend fun performGeocoding(context: Context, latLng: LatLng): String {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())

                // Check if geocoder is present
                if (!Geocoder.isPresent()) {
                    return@withContext "Geocoder not available"
                }

                val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)

                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    // Try to get a readable address
                    val addressLine = address.getAddressLine(0) ?: buildAddressFromComponents(address)
                    addressLine ?: "Address not available"
                } else {
                    "No address found"
                }
            } catch (e: Exception) {
                Log.e("DEBUG", "Geocoding failed: ${e.message}")
                throw e
            }
        }
    }

    suspend fun getSimpleAddressFromLatLng(context: Context, latLng: LatLng): String {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())

                if (!Geocoder.isPresent()) {
                    return@withContext formatCoordinates(latLng)
                }

                val addresses = try {
                    geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                } catch (e: Exception) {
                    null
                }

                addresses?.firstOrNull()?.let { address ->
                    // Return the first available address component
                    address.thoroughfare ?: address.locality ?: address.adminArea ?:
                    address.countryName ?: formatCoordinates(latLng)
                } ?: formatCoordinates(latLng)

            } catch (e: Exception) {
                formatCoordinates(latLng)
            }
        }
    }

    private fun formatCoordinates(latLng: LatLng): String {
        return "${String.format("%.4f", latLng.latitude)}, ${String.format("%.4f", latLng.longitude)}"
    }

    private fun buildAddressFromComponents(address: android.location.Address): String {
        val parts = mutableListOf<String>()

        address.thoroughfare?.let { parts.add(it) }
        address.subThoroughfare?.let { parts.add(it) }
        address.locality?.let { parts.add(it) }
        address.adminArea?.let { parts.add(it) }
        address.countryName?.let { parts.add(it) }

        return if (parts.isNotEmpty()) {
            parts.joinToString(", ")
        } else {
            "Unknown location"
        }
    }
}