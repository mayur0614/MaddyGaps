package com.example.maddygaps

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

data class RegisteredUser(
    val username: String,
    val imageUri: Uri,
    val passwordPoints: List<Offset> // Normalized points
)

@Composable
fun RegistrationScreen(onRegisterComplete: (RegisteredUser) -> Unit) {
    val context = LocalContext.current
    var username by remember { mutableStateOf(TextFieldValue("")) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var clickPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var attempts by remember { mutableStateOf(1) }
    var allAttempts by remember { mutableStateOf(mutableListOf<List<Offset>>()) }
    var imageSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize(0, 0)) }
    var verificationProgress by remember { mutableStateOf(0f) }

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
        clickPoints = emptyList()
        allAttempts.clear()
        attempts = 1
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Register", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Username input
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { imagePickerLauncher.launch("image/*") }) {
            Text("Choose Image for Password")
        }

        Spacer(modifier = Modifier.height(16.dp))

        imageUri?.let { uri ->
            val bitmap = remember(uri) {
                val inputStream = context.contentResolver.openInputStream(uri)
                BitmapFactory.decodeStream(inputStream)
            }

            bitmap?.let {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(Color.Gray)
                        .onSizeChanged { size -> imageSize = size } // Update the image size
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                if (clickPoints.size < 4) {
                                    clickPoints = clickPoints + offset
                                    verificationProgress = (clickPoints.size / 4f) * 100f
                                }
                            }
                        }
                ) {
                    // Show the selected image
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Draw red circles on tapped points
                    // Convert pixel coordinates to dp for offset
                    val density = LocalContext.current.resources.displayMetrics.density

                    clickPoints.forEach { point ->
                        Box(
                            modifier = Modifier
                                .absoluteOffset(
                                    x = (point.x / density).dp - 10.dp,
                                    y = (point.y / density).dp - 10.dp
                                ) // Center the circle
                                .size(20.dp)
                                .background(Color.LightGray, shape = CircleShape)
                        )
                    }

                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar showing how much password verification is done
                LinearProgressIndicator(
                    progress = verificationProgress / 100f,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (clickPoints.size == 4) {
                    Button(onClick = {
                        // Normalize the points (convert to a range between 0 and 1)
                        val normalizedPoints = clickPoints.map {
                            Offset(
                                it.x / imageSize.width.toFloat(),
                                it.y / imageSize.height.toFloat()
                            )
                        }

                        allAttempts.add(normalizedPoints)

                        if (attempts < 3) {
                            attempts += 1
                            clickPoints = emptyList()
                            verificationProgress = 0f // Reset progress after each attempt
                        } else {
                            // Validate if all attempts are matching
                            val first = allAttempts[0]
                            val allMatch = allAttempts.all { attempt ->
                                attempt.size == 4 && attempt.zip(first).all { (a, b) ->
                                    (a - b).getDistance() < 0.1f // Normalized tolerance, ~10% of image size
                                }
                            }

                            if (allMatch) {
                                // If all attempts are valid, register the user
                                onRegisterComplete(
                                    RegisteredUser(username.text, uri, first)
                                )
                            } else {
                                // Reset and notify the user
                                clickPoints = emptyList()
                                allAttempts.clear()
                                attempts = 1
                                verificationProgress = 0f
                            }
                        }
                    }) {
                        Text("Confirm Attempt $attempts")
                    }
                }
            }
        }
    }
}

fun Offset.getDistance(): Float {
    return hypot(this.x, this.y)
}
