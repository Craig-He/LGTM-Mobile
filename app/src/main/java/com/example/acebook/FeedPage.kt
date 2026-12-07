package com.example.acebook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage

@Composable
fun FeedPage(tokenViewModel: TokenViewModel, goCreatePost: () -> Unit) {
    val viewModel: FeedPageViewModel = viewModel()

    LaunchedEffect(tokenViewModel.token) {
        viewModel.getPosts(tokenViewModel.token)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("feed page", color = MaterialTheme.colorScheme.onSurface)
            PostList(viewModel.posts)
        }
        ExtendedFloatingActionButton(
            onClick = goCreatePost,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(painter = rememberVectorPainter(Icons.Rounded.Create), "New Post") },
            text = { Text("New Post") }
        )
    }
}

@Composable
fun PostList(posts: List<Post>) {
    LazyColumn {
        items(posts) { post ->
            PostContainer(post)
        }
    }
}

@Composable
fun PostContainer(post: Post) {
    Surface(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(text = post.content)
            Text(text = post.author.username)
            post.imageUrl?.let { PostImage(it) }
        }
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
        onError = {
            android.util.Log.e(
                "PostImage",
                "Failed to load $imageURL",
                it.result.throwable
            )
        }
    )
}

