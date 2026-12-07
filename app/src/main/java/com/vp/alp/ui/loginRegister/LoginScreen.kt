package com.vp.alp.ui.loginRegister


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vp.alp.R.drawable.loginmascot

@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit,
    onSignUpClick: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    // 1. Tentukan posisi awal gambar di bawah layar (misal: 300.dp di bawah posisi normal)
    val offsetY = remember { Animatable(50f) }

    // 2. Jalankan animasi naik ke posisi normal (0f) saat layar pertama kali muncul
    LaunchedEffect(Unit) {
        offsetY.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = 1300,
                easing = FastOutSlowInEasing // Mulai cepat lalu melambat halus di akhir
            )
        )
    }

    Box(
        Modifier.fillMaxSize()
            .background(color = Color(146,208,80)),
    ) {
        Image(painterResource(loginmascot), "Image",
            modifier = Modifier
                .offset(y = offsetY.value.dp))

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(30.dp).padding(bottom = 30.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Column (
                modifier = Modifier
                    .background(color = Color.White, shape = RoundedCornerShape(30.dp))
                    .padding(6.dp).padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "WELCOME BACK!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(146,208,80),
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "Login untuk melanjutkan pembelajaran anda",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    placeholder = { Text("Masukkan email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    enabled = !isLoading
                )


                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    placeholder = { Text("Masukkan password") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Text(if (passwordVisible) "Hide" else "Show")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    enabled = !isLoading
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = {
                        onLoginClick(email.trim(), password)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading &&
                            email.isNotBlank() &&
                            password.isNotBlank()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Login")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Belum punya akun? ",
                        color = Color.Gray,)

                    TextButton(
                        onClick = onSignUpClick,
                        enabled = !isLoading
                    ) {
                        Text("Sign Up")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
fun PreViewLoginScreen(){
    LoginScreen(
        onLoginClick = {_,_ ->{}},
        onSignUpClick = {},
        isLoading= false,
        errorMessage=""
    )
}