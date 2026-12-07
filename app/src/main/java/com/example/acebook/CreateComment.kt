package com.example.acebook

import android.util.Log.v
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CreateCommentArea(postId: String, tokenViewModel: TokenViewModel) {
    val viewModel: CreateCommentViewModel = viewModel()

    Row(Modifier.fillMaxWidth()) {
        TextField(value = viewModel.commentContent, onValueChange = {viewModel.updateCommentContent(it)}, label = { Text("Comment") })
    }
    Spacer(Modifier.width(2.dp))
    Button(onClick = {
        viewModel.createComment(viewModel.commentContent, tokenViewModel.token, postId)
    }) {
        Text("Add Comment")
    }
}