package com.example.maddygaps

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.math.hypot

@Composable
fun LoginScreen(
    navController: NavController,
    registeredUser: RegisteredUser?
) {
    var phoneNumber by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var tapPoints by remember { mutableStateOf(listOf<Offset>()) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }
    var isVerifying by remember { mutableStateOf(false) } // Track verification progress
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Graphical Login",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Phone number input
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {
                phoneNumber = it
                errorMessage = ""
                tapPoints = emptyList()
            },
            label = { Text("Phone Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Phone // Use this instead of manually referencing it
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Check if registered user exists and phone number matches
        if (registeredUser != null && phoneNumber == registeredUser.username) {
            val imageBitmap = remember {
                val inputStream = context.contentResolver.openInputStream(registeredUser.imageUri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bitmap?.asImageBitmap()
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .onSizeChanged { imageSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            if (tapPoints.size < 4) {
                                tapPoints = tapPoints + offset
                            }
                        }
                    }
            ) {
                imageBitmap?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Login Image",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Display progress indicator for selected points
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(8.dp)
                ) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .padding(2.dp)
                                .background(
                                    color = if (tapPoints.size > index) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Show progress indicator while verifying password
            if (isVerifying) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        isVerifying = true
                        val correct = isPasswordCorrect(
                            tapPoints,
                            registeredUser.passwordPoints,
                            imageSize
                        )
                        if (tapPoints.size == 4 && correct) {
                            navController.navigate("home")
                        } else {
                            errorMessage = "Incorrect graphical password"
                            tapPoints = emptyList()
                        }
                        isVerifying = false // Reset after verification attempt
                    },
                    enabled = tapPoints.size == 4,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Login")
                }
            }
        } else if (phoneNumber.isNotEmpty()) {
            Text(
                text = "Invalid or unregistered phone number",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Don't have an account? Register",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                navController.navigate("register")
            }
        )
    }
}

fun isPasswordCorrect(
    tapped: List<Offset>,
    stored: List<Offset>,
    imageSize: IntSize,
    threshold: Float = 0.05f // 5% margin
): Boolean {
    if (tapped.size != stored.size || imageSize.width == 0 || imageSize.height == 0) return false

    val normalizedTapped = tapped.map {
        Offset(it.x / imageSize.width, it.y / imageSize.height)
    }

    return normalizedTapped.zip(stored).all { (t, s) ->
        hypot(t.x - s.x, t.y - s.y) <= threshold
    }
}

fun isPasswordCorrect(tapped: List<Offset>, stored: List<Offset>, threshold: Float = 50f): Boolean {
    if (tapped.size != stored.size) return false
    return tapped.zip(stored).all { (t, s) ->
        hypot((t.x - s.x), (t.y - s.y)) <= threshold
    }
}
