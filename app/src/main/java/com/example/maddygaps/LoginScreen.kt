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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.math.hypot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    registeredUser: RegisteredUser?
) {
    var phoneNumber by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var tapPoints by remember { mutableStateOf(listOf<Offset>()) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }
    var isVerifying by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF7F00FF), Color(0xFFE100FF))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .background(Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(24.dp))
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // User avatar icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Color.White.copy(alpha = 0.2f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Sign In",
                style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {
                    phoneNumber = it
                    errorMessage = ""
                    tapPoints = emptyList()
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null)
                },
                label = { Text("Username") },
                singleLine = true,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                    //textColor = Color.White,
                    cursorColor = Color.White,
                    //leadingIconColor = Color.White,
                    focusedLabelColor = Color.White,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (registeredUser != null && phoneNumber == registeredUser.username) {

                val imageBitmap = remember(registeredUser.imageUri) {
                    val inputStream = context.contentResolver.openInputStream(registeredUser.imageUri)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()
                    bitmap?.asImageBitmap()
                }

                val density = LocalContext.current.resources.displayMetrics.density

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp) // MATCHED height with registration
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

                        tapPoints.forEach { point ->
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
                }


                Spacer(modifier = Modifier.height(16.dp))

                if (isVerifying) {
                    CircularProgressIndicator(color = Color.White)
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
                            isVerifying = false
                        },
                        enabled = tapPoints.size == 4,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Login", color = Color(0xFF7F00FF))
                    }
                }
            } else if (phoneNumber.isNotEmpty()) {
                Text(
                    text = "Invalid or unregistered phone number",
                    color = Color.Yellow,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Don't have an account? Sign up!",
                color = Color.Cyan,
                modifier = Modifier.clickable {
                    navController.navigate("register")
                }
            )
        }
    }
}

@Composable
fun LoginScreen1(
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
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Check if registered user exists and phone number matches
        if (registeredUser != null && phoneNumber == registeredUser.username) {


            val imageBitmap = remember(registeredUser.imageUri) {
                val inputStream = context.contentResolver.openInputStream(registeredUser.imageUri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bitmap?.asImageBitmap()
            }

            val density = LocalContext.current.resources.displayMetrics.density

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
                imageBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Login Image",
                        modifier = Modifier
                            .fillMaxSize()
                    )

                    // ✅ Light grey circular tap feedback
                    tapPoints.forEach { point ->
                        Box(
                            modifier = Modifier
                                .absoluteOffset(
                                    x = (point.x / density).dp - 10.dp,
                                    y = (point.y / density).dp - 10.dp
                                )
                                .size(20.dp)
                                .background(Color.LightGray, shape = CircleShape)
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
