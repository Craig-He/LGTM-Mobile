package com.example.acebook

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Button
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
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
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(250.dp)
        )
        TextField(
            label = { Text("Email") },
            value = viewModel.email,
            onValueChange = { viewModel.changeEmail(it) }
        )
        SecureTextField(
            state = viewModel.passwordState,
            label = { Text("Password") },
            textObfuscationMode = TextObfuscationMode.Hidden
        )

        Button(onClick = {
            viewModel.login(
                email = viewModel.email,
                passwordState = viewModel.passwordState,
                onSuccess = ::setToken
            )
        }) {
            Text("Login")
        }
        viewModel.errorMessage?.let {
            Text(
                it
            )
        }
    }

}

