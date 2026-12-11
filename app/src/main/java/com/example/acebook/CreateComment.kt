package com.example.acebook

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CreateCommentArea(
    postId: String,
    tokenViewModel: TokenViewModel,
    onCommentAdded: (Comment) -> Unit,
) {
    val viewModel: CreateCommentViewModel = viewModel()

    Row(Modifier.fillMaxWidth()) {
        TextField(
            value = viewModel.commentContent,
            onValueChange = { viewModel.updateCommentContent(it) },
            label = { Text("Comment") },
            modifier = Modifier.weight(1f),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color(0xFF00FF88),
                unfocusedIndicatorColor = Color.Gray,

                focusedLabelColor = Color(0xFF00FF88),
                cursorColor = Color(0xFF00FF88)
            )
        )
        Spacer(Modifier.width(2.dp))
        Button(onClick = {
            viewModel.createComment(
                viewModel.commentContent,
                tokenViewModel.token,
                postId,
                onCommentAdded,

            )
        }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88))) {
            Icon(Icons.Rounded.AddComment, contentDescription = "add comment button")
        }
    }

}