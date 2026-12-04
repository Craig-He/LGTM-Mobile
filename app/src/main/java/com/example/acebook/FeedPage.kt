package com.example.acebook

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage

@Composable
fun FeedPage(tokenViewModel: TokenViewModel) {
    val viewModel: FeedPageViewModel = viewModel()

    viewModel.getPosts(tokenViewModel.token)

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("feed page")
        PostList(viewModel.posts)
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
    Column(modifier = Modifier.padding(8.dp).background(color=Color.DarkGray)) {
        Text(post.content)
        Text(post.author.username)
        post.imageUrl?.let { PostImage(it) }
    }
}

@Composable
fun PostImage(imageURL: String?) {
    AsyncImage(
        model = imageURL,
        contentDescription = null,
        modifier = Modifier.size(80.dp)
    )
}

