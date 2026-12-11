package com.example.acebook

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Instant


@Composable
fun FeedPage(
    tokenViewModel: TokenViewModel,
    goCreatePost: () -> Unit,
    goProfilePage: (String) -> Unit = {},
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
                Image(
                    painter = painterResource(R.drawable.lgtm_dark),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp),
                    alignment = Alignment.Center
                )

                Button(onClick = { goProfilePage(tokenViewModel.username) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88))) {
                    Text(tokenViewModel.username.ifEmpty { "Profile" })
                }
            }
            PostList(
                posts = viewModel.posts,
                tokenViewModel = tokenViewModel,
                modifier = Modifier.weight(1f),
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
                onCommentAdded = { postId, comment -> viewModel.addComment(postId, comment) },
                onAuthorClick = goProfilePage
            )

        }

        ExtendedFloatingActionButton(
            onClick = goCreatePost,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = Color(0xFF0A9A57),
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
    onCommentAdded: (postId: String, comment: Comment) -> Unit,
    onAuthorClick: (String) -> Unit = {}
) {
    if (posts.size > 0) {
        LazyColumn(modifier = modifier) {
            items(posts) { post ->
                PostContainer(
                    post,
                    tokenViewModel,
                    onVote,
                    onVotePoll,
                    onCommentAdded,
                    onAuthorClick
                )
            }
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No posts yet!")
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
    onCommentAdded: (postId: String, comment: Comment) -> Unit,
    onAuthorClick: (String) -> Unit = {}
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
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onAuthorClick(post.author.username) }
            ) {
                UserAvatar(
                    post.author.avatar,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(50)),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = post.author.username)

            }


            Spacer(Modifier.height(8.dp))

            Text(text = post.content)
            Spacer(Modifier.height(8.dp))

            post.imageUrl?.let {
                PostImage(it)
                Spacer(Modifier.height(8.dp))
            }

            post.poll?.let {
                Poll(post.id, it, onVotePoll)
                Spacer(Modifier.height(8.dp))
            }

            Text(
                formatRelativeTime(post.createdAt),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onVote(post.id, 1)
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
                    CommentSheet(
                        postId = post.id,
                        comments = post.comments,
                        tokenViewModel = tokenViewModel,
                        onCommentAdded = { comment -> onCommentAdded(post.id, comment) },
                        onDismiss = { showComments = false },
                        onAuthorClick = onAuthorClick
                    )
                }
                Button(
                    onClick = { showComments = true },
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88))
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
    val showResults = hasVoted || hasExpired
    val totalVotes = poll.options.sumOf { it.voteCount }

    Box(
        modifier = Modifier.background(
            MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(16.dp)
        )
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(8.dp)

        ) {
            poll.options.forEach { option ->
                val percentage = if (totalVotes > 0) {
                    option.voteCount.toFloat() / totalVotes
                } else {
                    0f
                }

                OptionButton(
                    option = option,
                    percentage = percentage,
                    isSelected = poll.userVote == option.id,
                    showResults = showResults,
                    enabled = !hasVoted && !hasExpired,
                    onVotePoll = { onVotePoll(postId, option.id) }
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Poll expires ${formatRelativeTime(poll.expires)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "$totalVotes votes",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        }
    }
}

@Composable
fun OptionButton(
    option: PollOption,
    percentage: Float,
    isSelected: Boolean,
    showResults: Boolean,
    enabled: Boolean,
    onVotePoll: () -> Unit
) {
    val animatedFill by animateFloatAsState(
        targetValue = if (showResults) percentage else 0f,
        label = "pollFill"
    )

    val fillColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        onClick = onVotePoll,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFill)
                    .background(fillColor)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = option.text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )

                if (showResults) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${(percentage * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
