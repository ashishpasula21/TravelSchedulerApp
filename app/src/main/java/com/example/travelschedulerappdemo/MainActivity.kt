// MainActivity.kt
package com.example.travelschedulerappdemo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.travelschedulerappdemo.ui.theme.TravelSchedulerAppDemoTheme
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

class MainActivity : ComponentActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize the FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setContent {
            TravelSchedulerAppDemoTheme {
                // Pass the current activity's context to the MainScreen Composable
                MainScreen(context = this)
            }
        }
    }

    // Function to get the current location
    fun getCurrentLocation(callback: (LatLng) -> Unit) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Handle lack of permission here
            return
        }

        // Get the last known location and return its coordinates through the callback
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                val latLng = LatLng(it.latitude, it.longitude)
                callback(latLng)
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MainScreen(context: Context) {

    val locationPermissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    LaunchedEffect(Unit) {
        locationPermissionState.launchMultiplePermissionRequest()
    }

    var reminderText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                //.padding(16.dp)
                .shadow(4.dp, shape = RoundedCornerShape(12.dp))  // Add shadow and rounded corners
                .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp))  // Background color and shape
                .padding(8.dp),  // Inner padding
            contentAlignment = Alignment.Center  // Center the content
        ) {
            Text(
                text = stringResource(id = R.string.main_screen_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.Black,  // Text color
                    fontSize = 24.sp,     // Font size
                    textAlign = TextAlign.Center  // Center the text
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Set a fixed height for the map and allow buttons to be at the bottom
        if (locationPermissionState.allPermissionsGranted) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.7f)  // Adjust the height as needed
            ) {
                MapScreen()
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.7f)  // Adjust the height as needed
            ) {
                Text(
                    text = stringResource(id = R.string.location_required),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.Black,  // Text color
                        fontSize = 24.sp,     // Font size
                        textAlign = TextAlign.Center  // Center the text
                    )
                )
            }
        }

        //Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(16.dp))

        // Use a Row to place the buttons side by side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly  // Space evenly between buttons
        ) {
            // First button
            Button(
                onClick = {
                    val intent = Intent(context, AddReminderActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .weight(1f)  // Equal width
                    .height(56.dp)  // Set fixed height for both buttons
            ) {
                Row {
                    Image(
                        painter = painterResource(id = R.drawable.plus),  // Add your icon here
                        contentDescription = "Add Reminder Icon",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(id = R.string.add_reminder_button))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))  // Space between the two buttons

            // Second button
            Button(
                onClick = {
                    val intent = Intent(context, TaskListActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .weight(1f)  // Equal width
                    .height(56.dp)  // Set fixed height for both buttons
            ) {
                Row {
                    Image(
                        painter = painterResource(id = R.drawable.view),  // Add your icon here
                        contentDescription = "View Reminders Icon",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(id = R.string.view_reminders_button))
                }
            }
        }
    }
}

//@Composable
//fun MapScreen() {
//    val context = LocalContext.current
//    val activity = context as MainActivity
//
//    // Default position (0,0) as a placeholder
//    val cameraPositionState = rememberCameraPositionState()
//
//    // Fetch the user's location and update the camera position
//    LaunchedEffect(Unit) {
//        activity.getCurrentLocation { latLng ->
//            cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 15f)
//        }
//    }
//
//    GoogleMap(
//        modifier = Modifier.fillMaxSize(),
//        cameraPositionState = cameraPositionState
//    )
//}

@Composable
fun MapScreen() {
    val context = LocalContext.current
    val activity = context as MainActivity

    // Default position (0,0) as a placeholder
    val cameraPositionState = rememberCameraPositionState()

    // Initialize FusedLocationProviderClient
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    var isMyLocationEnabled by remember { mutableStateOf(false) }

    // Fetch the user's location and update the camera position
    LaunchedEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            isMyLocationEnabled = true // Trigger the display of the My Location layer
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 15f)
                }
            }
        }
    }

    // Display the Google Map
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        uiSettings = MapUiSettings(
            zoomControlsEnabled = true
        ),
        // Enable the My Location layer if permissions are granted
        properties = MapProperties(isMyLocationEnabled = isMyLocationEnabled)
    )
}
