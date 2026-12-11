package com.example.acebook

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.http4k.client.OkHttp
import org.http4k.core.HttpHandler
import org.http4k.core.Method
import org.http4k.core.Request

@Serializable
data class Author(val username: String, val avatar: String)

@Serializable
data class Post(
    val id: String,
    val content: String,
    val author: Author,
    val imageUrl: String?,
    val upvotes: List<String>,
    val downvotes: List<String>,
    val score: Int,
    val comments: List<Comment>,
    val poll: Poll? = null,
    val createdAt: String,
)

@Serializable
data class PollOption(
    @SerialName("_id") val id: String,
    val text: String,
    val voteCount: Int = 0
)

@Serializable
data class Poll(
    val id: String? = null,
    val options: List<PollOption>,
    val expires: String,
    val userVote: String? = null
)

@Serializable
data class PostsResponse(val posts: List<Post>, val token: String)

@Serializable
data class PostVoteRequest(val value: Int)

@Serializable
data class PostVoteResponse(val score: Int, val userVote: Int, val token: String)


@Serializable
data class PollVotePost(val poll: Poll)

@Serializable
data class PollVoteResponse(val post: PollVotePost)

@Serializable
data class PollVoteRequest(val optionId: String)

class PostRepository(
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val baseUrl: String = "https://acebook-staging.orbitix.dev/api"
) {
    suspend fun getPosts(token: String): List<Post> {
        val response = withContext(ioDispatcher) {
            client(
                Request(Method.GET, "$baseUrl/posts")
                    .header("Authorization", "Bearer $token")
            )
        }
        check(response.status.successful) { "Getting posts failed: ${response.status}" }
        Log.d("PostRepository", "Posts response: ${response.bodyString()}")
        return json.decodeFromString<PostsResponse>(response.bodyString()).posts
    }

    suspend fun voteOnPost(postId: String, vote: Int, token: String): PostVoteResponse {
        val body = json.encodeToString(PostVoteRequest(vote))
        val response = withContext(ioDispatcher) {
            client(
                Request(Method.POST, "$baseUrl/posts/$postId/vote")
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer $token")
                    .body(body)
            )
        }
        check(response.status.successful) {
            "Voting failed: ${response.status} ${response.bodyString()}"
        }
        Log.d("PostRepository", "Post vote response: ${response.bodyString()}")
        return json.decodeFromString<PostVoteResponse>(response.bodyString())
    }

    suspend fun voteOnPoll(postId: String, optionId: String, token: String): PollVoteResponse {
        Log.d("Post Repo", optionId)
        val body = json.encodeToString(PollVoteRequest(optionId))
        val response = withContext(ioDispatcher) {
            client(
                Request(Method.POST, "$baseUrl/posts/$postId/poll/vote")
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer $token")
                    .body(body)
            )
        }
        check(response.status.successful) {
            "Poll voting failed: ${response.status} ${response.bodyString()}"
        }
        Log.d("PostRepository", "Poll vote response: ${response.bodyString()}")
        return json.decodeFromString<PollVoteResponse>(response.bodyString())
    }
}

/** returns a copy of posts with the vote result applied to the matching post. */
fun List<Post>.withVote(postId: String, userId: String, result: PostVoteResponse): List<Post> =
    map { post ->
        if (post.id != postId) return@map post
        val up = post.upvotes - userId
        val down = post.downvotes - userId
        post.copy(
            score = result.score,
            upvotes = if (result.userVote == 1) up + userId else up,
            downvotes = if (result.userVote == -1) down + userId else down,
        )
    }

/** returns a copy of posts with the poll vote result applied to the matching post. */
fun List<Post>.withPoll(postId: String, optionId: String, result: PollVoteResponse): List<Post> =
    map { post ->
        if (post.id != postId) return@map post
        val updatedPoll = result.post.poll.copy(userVote = optionId)
        post.copy(poll = updatedPoll)
    }
