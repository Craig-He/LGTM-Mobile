package com.example.acebook

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginPage(tokenViewModel: TokenViewModel, onNextScreen: () -> Unit) {
    val viewModel: LoginViewModel = viewModel()


    fun setToken(token: String, username: String, userId: String) {
        tokenViewModel.token = token
        tokenViewModel.username = username
        tokenViewModel.userId = userId
        onNextScreen()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.lgtm_dark),
            contentDescription = null,
            modifier = Modifier
                .width(250.dp)
                .padding(16.dp)
        )
        TextField(
            label = { Text("Email", ) },
            value = viewModel.email,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color(0xFF00FF88),
                unfocusedIndicatorColor = Color.Gray,

                focusedLabelColor = Color(0xFF00FF88),
                cursorColor = Color(0xFF00FF88)
            ),
            onValueChange = { viewModel.changeEmail(it)
            }
        )
        SecureTextField(
            state = viewModel.passwordState,
            label = { Text("Password") },
            textObfuscationMode = TextObfuscationMode.Hidden,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color(0xFF00FF88),
                unfocusedIndicatorColor = Color.Gray,

                focusedLabelColor = Color(0xFF00FF88),
                cursorColor = Color(0xFF00FF88)
            ),
        )

        Button(onClick = {
            viewModel.login(
                email = viewModel.email,
                passwordState = viewModel.passwordState,
                onSuccess = ::setToken,
            )
        }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88))) {
            Text("Login")
        }
        viewModel.errorMessage?.let {
            Text(
                it
            )
        }
    }

}

