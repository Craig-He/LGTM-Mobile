package com.example.acebook

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProfilePage(
    username: String,
    tokenViewModel: TokenViewModel,
    goFeedPage: () -> Unit,
    goProfilePage: (String) -> Unit,
) {
    val viewModel: ProfilePageViewModel = viewModel(key = "profile-$username")

    LaunchedEffect(tokenViewModel.token) {
        viewModel.getUserInfo(tokenViewModel.token, username)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.lgtm_dark),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp),
                    alignment = Alignment.Center
                )
                Button(
                    onClick = goFeedPage,
                    modifier = Modifier
                        .padding(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88))
                ) {
                    Text("Back to Feed")
                }
            }


            Spacer(Modifier.height(8.dp))


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp, end = 32.dp, bottom = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserAvatar(
                        viewModel.avatar,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (!viewModel.displayName.isNullOrBlank()) {
                            Text(viewModel.displayName!!)
                        }
                        Text("@${viewModel.username}")
                    }
                }

                if (!viewModel.bio.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(viewModel.bio!!)
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Followers: ${viewModel.followerCount}")
                    Text("Following: ${viewModel.followingCount}")
                }
            }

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
                },
                onCommentAdded = { id, c -> viewModel.addComment(id, c) },
                onAuthorClick = { if (it != username) goProfilePage(it) }
            )
        }
    }
}
