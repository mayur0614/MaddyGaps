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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    // Gradient background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Register",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A00E0)
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E2DE2))
                ) {
                    Text("Choose Image for Password", color = Color.White)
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
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.LightGray)
                                .onSizeChanged { size -> imageSize = size }
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        if (clickPoints.size < 4) {
                                            clickPoints = clickPoints + offset
                                            verificationProgress = (clickPoints.size / 4f) * 100f
                                        }
                                    }
                                }
                        ) {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Graphical Password Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            val density = LocalContext.current.resources.displayMetrics.density

                            clickPoints.forEach { point ->
                                Box(
                                    modifier = Modifier
                                        .absoluteOffset(
                                            x = (point.x / density).dp - 10.dp,
                                            y = (point.y / density).dp - 10.dp
                                        )
                                        .size(20.dp)
                                        .background(Color(0xFFA09BA9), shape = CircleShape)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = verificationProgress / 100f,
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF8E2DE2)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (clickPoints.size == 4) {
                            Button(
                                onClick = {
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
                                        verificationProgress = 0f
                                    } else {
                                        val first = allAttempts[0]
                                        val allMatch = allAttempts.all { attempt ->
                                            attempt.size == 4 && attempt.zip(first).all { (a, b) ->
                                                (a - b).getDistance() < 0.1f
                                            }
                                        }

                                        if (allMatch) {
                                            onRegisterComplete(
                                                RegisteredUser(username.text, uri, first)
                                            )
                                        } else {
                                            clickPoints = emptyList()
                                            allAttempts.clear()
                                            attempts = 1
                                            verificationProgress = 0f
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E2DE2))
                            ) {
                                Text("Confirm Attempt $attempts", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun Offset.getDistance(): Float {
    return hypot(this.x, this.y)
}
