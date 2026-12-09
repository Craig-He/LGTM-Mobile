package com.example.acebook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kotlin.time.Instant
import kotlin.time.Clock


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
    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("feed page")
                Button(onClick = goProfilePage) {
                    Text(tokenViewModel.username.ifEmpty { "Profile" })
                }
            }
            PostList(
                posts = viewModel.posts,
                tokenViewModel,
                modifier = Modifier.weight(1f),
                onVote = { id, v -> viewModel.voteOnPost(id, v, tokenViewModel.token, tokenViewModel.userId) },
                onVotePoll = { postId, optionId -> viewModel.voteOnPoll(postId, optionId, tokenViewModel.token) }
            )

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
fun PostList(
    posts: List<Post>,
    tokenViewModel: TokenViewModel,
    modifier: Modifier = Modifier,
    onVote: (postId: String, vote: Int) -> Unit,
    onVotePoll: (postId: String, optionId: String) -> Unit,
) {
    LazyColumn(modifier = modifier) {
        items(posts) { post ->
            PostContainer(post, tokenViewModel, onVote, onVotePoll)
        }
    }
}

fun hasUserVoted(userId: String, voteList: List<String>): Boolean {
    return voteList.contains(userId)
}

@Composable
fun PostContainer(
    post: Post,
    tokenViewModel: TokenViewModel,
    onVote: (postId: String, vote: Int) -> Unit,
    onVotePoll: (postId: String, optionId: String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                PostAuthorImage(post.author.avatar)
                Spacer(Modifier.width(8.dp))
                Text(text = post.author.username)

            }

            Spacer(Modifier.height(8.dp))

            Text(text = post.content)
            post.imageUrl?.let { PostImage(it) }
            Spacer(Modifier.height(8.dp))
            post.poll?.let { Poll(post.id, it, onVotePoll) }
            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onVote( post.id, 1)
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = if (hasUserVoted(
                                tokenViewModel.userId,
                                post.upvotes
                            )
                        ) Color(red = 255, green = 69, blue = 0) else Color.LightGray
                    ),
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ThumbUp,
                        contentDescription = "Upvote",
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(text = "${post.score}")
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onVote(post.id, -1)
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = if (hasUserVoted(
                                tokenViewModel.userId,
                                post.downvotes
                            )
                        ) Color(red = 113, green = 147, blue = 255) else Color.LightGray
                    ),
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ThumbDown,
                        contentDescription = "Downvote",
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                var showComments by remember { mutableStateOf(false) }
                if (showComments) {
                    CommentSheet(post.comments, onDismiss= { showComments = false })
                }
                Button(
                    onClick = { showComments = true },
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(text = "Comments", style = MaterialTheme.typography.labelSmall)
                }
            }

        }
    }
}

@Composable
fun PostImage(imageURL: String?) {
    AsyncImage(
        model = "https://acebook-staging.orbitix.dev/api$imageURL",
        contentDescription = "post image",
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(0.dp, 240.dp)
            .clip(RoundedCornerShape(8.dp)),
        onError = {
            android.util.Log.e(
                "PostImage",
                "Failed to load $imageURL",
                it.result.throwable
            )
        }
    )
}

@Composable
fun PostAuthorImage(imageSource: String) {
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
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(50)),
        onError = {
            android.util.Log.e(
                "PostAuthorImage",
                "Failed to load $imageSource",
                it.result.throwable
            )
        }
    )
}
@Composable
fun Poll(
    postId: String,
    poll: Poll,
    onVotePoll: (postId: String, optionId: String) -> Unit
) {
    val hasVoted = !poll.userVote.isNullOrEmpty()
    val hasExpired = Instant.parse(poll.expires) < Clock.System.now()
    Column() {
        poll.options.forEach { option ->
            OptionButton(
                option = option,
                hasVoted = hasVoted,
                hasExpired = hasExpired,
                onVotePoll = { optionId ->
                    if (optionId != null) {
                        onVotePoll(postId, optionId)
                    }
                }
            )
        }
    }
}

@Composable
fun OptionButton(
    option: PollOption,
    hasVoted: Boolean,
    hasExpired: Boolean,
    onVotePoll: (String?) -> Unit
) {
    Button(
        onClick = {
            onVotePoll(option.id)
        },
        enabled = !hasVoted && !hasExpired,
    ) {
        Text(text = "${option.text} (${option.voteCount} votes)")
    }
}
