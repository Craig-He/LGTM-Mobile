package com.example.acebook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import coil3.compose.AsyncImage

@Composable
fun UserAvatar(imageSource: String, modifier: Modifier) {
    val model = remember(imageSource) {
        val trimmed = imageSource.trim()
        when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                    trimmed.startsWith("https://", ignoreCase = true) ||
                    trimmed.startsWith("data:image", ignoreCase = true) -> trimmed

            else -> "data:image/png;base64,$trimmed"
        }
    }
    AsyncImage(
        model = model,
        contentDescription = "author profile image",
        modifier = modifier,
        onError = {
            android.util.Log.e(
                "PostAuthorImage",
                "Failed to load $imageSource",
                it.result.throwable
            )
        }
    )
}