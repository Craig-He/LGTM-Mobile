package com.example.acebook

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheet(
    postId: String,
    comments: List<Comment>,
    tokenViewModel: TokenViewModel,
    onCommentAdded: (Comment) -> Unit,
    onDismiss: () -> Unit,
    onAuthorClick: (String) -> Unit = {},
) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Comments", style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88))
            ) {
                Text("Close")
            }
        }

        Spacer(Modifier.height(8.dp))
        CreateCommentArea(postId, tokenViewModel, onCommentAdded)
        Spacer(Modifier.height(8.dp))

        if (comments.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(comments) { comment ->
                    Comment(comment, onAuthorClick = onAuthorClick)
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(500.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text("There are no comments on this post")
            }
        }
    }
}

@Composable
fun Comment(comment: Comment, onAuthorClick: (String) -> Unit = {}) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onAuthorClick(comment.author.username) })
    {
        UserAvatar(
            comment.author.avatar,
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(50)),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = comment.author.username, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.width(8.dp))
        Text(text = comment.content)

    }
}