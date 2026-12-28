package com.example.travelschedulerappdemo

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.example.travelschedulerappdemo.ui.theme.TravelSchedulerAppDemoTheme
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.sp
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.launch
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter

class AddReminderActivity : ComponentActivity() {
    private lateinit var requestCameraPermissionLauncher: ActivityResultLauncher<String>
    private var showPermissionDeniedDialog by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Register for camera permission
        requestCameraPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (!isGranted) {
                    // Handle permission denied, inform the user
                    showPermissionDeniedDialog = true
                }
            }

        setContent {
            AddReminderScreen(
                activity = this,
                showPermissionDeniedDialog = showPermissionDeniedDialog,
                onDismissDialog = { showPermissionDeniedDialog = false }
            )
        }
    }

    // Helper function to check permissions
    fun checkCameraPermission(context: Context): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Function to request camera permission if not granted
    fun requestCameraPermission() {
        requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
}

@Composable
fun AddReminderScreen(
    activity: AddReminderActivity,
    showPermissionDeniedDialog: Boolean,
    onDismissDialog: () -> Unit
) {
    var reminderText by remember { mutableStateOf(TextFieldValue("")) }
    var locationText by remember { mutableStateOf(TextFieldValue("")) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = LocalContext.current

    // Launchers for picking image and taking a picture
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? -> selectedImageUri = uri }
    )

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap: Bitmap? -> imageBitmap = bitmap }
    )

    if (showPermissionDeniedDialog) {
        PermissionDeniedDialog(onDismiss = onDismissDialog)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Add a Reminder", fontSize = 24.sp, color = Color.Black)

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = reminderText,
            onValueChange = { reminderText = it },
            label = { Text("Enter Reminder") }
        )
        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = locationText,
            onValueChange = { locationText = it },
            label = { Text("Enter Location") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Buttons to pick image or take photo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = {
                imageBitmap = null
                pickImageLauncher.launch("image/*")
            }) {
                Text("Pick Image")
            }
            Button(onClick = {
                selectedImageUri = null
                if (activity.checkCameraPermission(context)) {
                    takePictureLauncher.launch()  // No arguments needed here
                } else {
                    activity.requestCameraPermission()
                }
            }) {
                Text("Take Photo")
            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        // Show the selected image or taken photo
        if (selectedImageUri != null) {
            Image(
                painter = rememberAsyncImagePainter(selectedImageUri),
                contentDescription = "Selected Image",
                modifier = Modifier.height(200.dp).fillMaxWidth()
            )
        } else if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap!!.asImageBitmap(),
                contentDescription = "Captured Photo",
                modifier = Modifier.height(200.dp).fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = {
            if (reminderText.text.isNotEmpty() && locationText.text.isNotEmpty()) {
                // Create an Intent to pass data to TaskListActivity
                val intent = Intent(context, TaskListActivity::class.java).apply {
                    putExtra("reminderText", reminderText.text)
                    putExtra("locationText", locationText.text)

                    // Check if an image was selected from gallery or taken by camera
                    selectedImageUri?.let {
                        putExtra("imageUri", it.toString()) // Pass the Uri as a string
                    } ?: imageBitmap?.let {
                        putExtra("imageBitmap", it) // Pass the Bitmap if there's no Uri
                    }
                }

                // Start TaskListActivity and finish the current activity
                context.startActivity(intent)
                (context as? Activity)?.finish()
            }
        }) {
            Text("Save Reminder")
        }
    }
}

@Composable
fun PermissionDeniedDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Permission Denied") },
        text = { Text("Camera permission is required to take a photo. Please enable it in the app settings.") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}