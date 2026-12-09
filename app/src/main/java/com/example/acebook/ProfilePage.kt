package com.example.acebook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProfilePage(
    tokenViewModel: TokenViewModel,
    goFeedPage: () -> Unit,
) {
    val viewModel: ProfilePageViewModel = viewModel()

    LaunchedEffect(tokenViewModel.token) {
        viewModel.getUserInfo(tokenViewModel.token, tokenViewModel.username)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Button(
                onClick = goFeedPage,
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text("Back to Feed")
            }

            Text("Username: ${viewModel.username}")
            viewModel.displayName?.let { Text("Display Name: $it") }
            viewModel.bio?.let { Text("Bio: $it") }
            Text("Followers: ${viewModel.followerCount} | Following: ${viewModel.followingCount}")

            viewModel.errorMessage?.let {
                Text(it)
            }

            PostList(
                posts = viewModel.posts,
                tokenViewModel = tokenViewModel,
                onVote = { id, v ->
                    viewModel.voteOnPost(
                        id,
                        v,
                        tokenViewModel.token,
                        tokenViewModel.userId
                    )
                },
                onVotePoll = { postId, optionId ->
                    viewModel.voteOnPoll(
                        postId,
                        optionId,
                        tokenViewModel.token
                    )
                }
            )
        }
    }
}
