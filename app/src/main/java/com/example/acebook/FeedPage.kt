package com.example.acebook

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage

import androidx.compose.foundation.layout.Row

@Composable
fun FeedPage(
    tokenViewModel: TokenViewModel,
    goCreatePost: () -> Unit,
    goProfilePage: () -> Unit = {}
) {
    val viewModel: FeedPageViewModel = viewModel()

    LaunchedEffect(tokenViewModel.token) {
        viewModel.getPosts(tokenViewModel.token)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("feed page")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = goProfilePage) {
                    Text(tokenViewModel.username.ifEmpty { "Profile" })
                }
                Button(onClick = goCreatePost) {
                    Text("Create Post")
                }
            }
        }

        PostList(posts = viewModel.posts, modifier = Modifier.weight(1f))
    }
}

@Composable
fun PostList(posts: List<Post>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        items(posts) { post ->
            PostContainer(post)
        }
    }
}

@Composable
fun PostContainer(post: Post) {
    Column(modifier = Modifier
        .padding(8.dp)
        .background(color = Color.DarkGray)) {
        Text(post.content)
        Text(post.author.username)
        post.imageUrl?.let { PostImage(it) }
    }
}

@Composable
fun PostImage(imageURL: String?) {
    AsyncImage(
        model = "https://acebook-staging.orbitix.dev/api$imageURL",
        contentDescription = null,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(0.dp, 240.dp),
        onError = { android.util.Log.e("PostImage", "Failed to load $imageURL", it.result.throwable) }
    )
}

