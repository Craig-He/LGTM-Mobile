package com.example.acebook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CreatePostPage(
    tokenViewModel: TokenViewModel,
    onPostCreated: () -> Unit = {}
) {
    val viewModel: CreatePostViewModel = viewModel()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            label = { Text("What's up") },
            value = viewModel.postContent,
            onValueChange = { viewModel.updateContent(it) }
        )

        Button(onClick = {
            viewModel.createPost(
                postContent = viewModel.postContent,
                token = tokenViewModel.token,
                onSuccess = { onPostCreated() }
            )
        }) {
            Text("Create Post")
        }

        viewModel.errorMessage?.let {
            Text(it)
        }
    }
}
