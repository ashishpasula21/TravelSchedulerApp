package com.example.travelschedulerappdemo

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import coil.compose.rememberAsyncImagePainter
import com.example.travelschedulerappdemo.ui.theme.TravelSchedulerAppDemoTheme

// Dummy data to display (this will later be populated from real saved reminders)
var savedReminders = mutableListOf<Triple<String, String, Any?>>()

class TaskListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Retrieve the passed data (reminderText, locationText, and imageUri or imageBitmap)
        val reminderText = intent.getStringExtra("reminderText") ?: ""
        val locationText = intent.getStringExtra("locationText") ?: ""
        val imageUriString = intent.getStringExtra("imageUri")

        // Use the correct method for Bitmap based on SDK version
        val imageBitmap: Bitmap? = if (android.os.Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra("imageBitmap", Bitmap::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Bitmap>("imageBitmap")
        }

        // Parse the Uri if it's passed as a string, else use the Bitmap
        val image: Any? = imageUriString?.let { Uri.parse(it) } ?: imageBitmap

        // Store the retrieved data in savedReminders list
        if (reminderText.isNotEmpty() && locationText.isNotEmpty()) {
            savedReminders.add(Triple(reminderText, locationText, image))
        }

        setContent {
            TravelSchedulerAppDemoTheme {
                // UI for displaying saved tasks
                TaskListScreen(onBackClick = { finish() })
            }
        }
    }
}

@Composable
fun TaskListScreen(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = stringResource(id = R.string.task_list_title), style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        if (savedReminders.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)  // Let the LazyColumn take only the available space
            ) {
                items(savedReminders) { reminder ->
                    ReminderItem(reminder.first, reminder.second, reminder.third)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else {
            Text(
                text = stringResource(id = R.string.no_saved_reminders),
                modifier = Modifier.weight(1f)  // Take up available space
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add the "Back" button
        Button(onClick = onBackClick) {
            Text(stringResource(id = R.string.back_button))
        }
    }
}

@Composable
fun ReminderItem(reminderText: String, locationText: String, image: Any?) {
    Column {
        Text(text = stringResource(id = R.string.reminder_text, reminderText))
        Text(text = stringResource(id = R.string.location_text, locationText))

        // Display the image based on its type (Uri or Bitmap)
        when (image) {
            is Uri -> {
                Image(
                    painter = rememberAsyncImagePainter(image),
                    contentDescription = "Selected Image",
                    modifier = Modifier
                        .height(200.dp)
                        .fillMaxWidth()
                )
            }
            is Bitmap -> {
                Image(
                    bitmap = image.asImageBitmap(),
                    contentDescription = "Captured Photo",
                    modifier = Modifier
                        .height(200.dp)
                        .fillMaxWidth()
                )
            }
        }
    }
}