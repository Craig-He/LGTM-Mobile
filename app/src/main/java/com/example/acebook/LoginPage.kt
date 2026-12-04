package com.example.acebook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginPage(viewModel: LoginViewModel = viewModel()) {
    Column(modifier = Modifier.fillMaxSize(),horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        TextField(
            value= viewModel.email,
            onValueChange = {viewModel.changeEmail(it)}
        )
        TextField(
            value= viewModel.password,
            onValueChange = {viewModel.changePassword(it)}
        )

        Button(onClick = { viewModel.login(email = viewModel.email, password = viewModel.password, onSuccess= ::printToken ) }) {
            Text("Login")
        }
    }
}

fun printToken(token: String) {
    println(token)
}