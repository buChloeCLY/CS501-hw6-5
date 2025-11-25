//package com.example.locationapp
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import com.example.locationapp.ui.theme.LocationAppTheme
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        setContent {
//            LocationAppTheme {
//
//                // Permission state
//                var permissionGranted by remember { mutableStateOf(false) }
//
//                // Permission launcher
//                val launcher = rememberLauncherForActivityResult(
//                    ActivityResultContracts.RequestPermission()
//                ) { granted ->
//                    permissionGranted = granted
//                }
//
//                // Launch permission request once
//                LaunchedEffect(Unit) {
//                    launcher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
//                }
//
//                if (permissionGranted) {
//                    MapScreen()
//                } else {
//                    Text(text = "Location permission is required.")
//                }
//            }
//        }
//    }
//}
package com.example.locationapp

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.locationapp.ui.theme.LocationAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LocationAppTheme {
                var permissionGranted by remember { mutableStateOf(false) }
                var showRationale by remember { mutableStateOf(false) }

                // Request both FINE and COARSE location permissions
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
                    val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
                    permissionGranted = fineGranted || coarseGranted

                    if (!permissionGranted) {
                        // Check if we should show rationale
                        showRationale = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                }

                // Launch permission request
                LaunchedEffect(Unit) {
                    launcher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }

                if (permissionGranted) {
                    MapScreen()
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (showRationale) {
                            Text(
                                text = "Location permission is required to show your position on the map. Please grant the permission in app settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Button(onClick = {
                                launcher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }) {
                                Text("Request Again")
                            }
                        } else {
                            Text(
                                text = "Requesting location permission...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}