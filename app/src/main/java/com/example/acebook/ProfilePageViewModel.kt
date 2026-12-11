package com.example.acebook

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import org.http4k.client.OkHttp
import org.http4k.core.HttpHandler
import org.http4k.core.Method
import org.http4k.core.Request


@Serializable
data class User(
    val id: String? = null,
    val username: String = "",
    val avatar: String = "",
    val createdAt: String = "",
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val displayName: String? = null,
    val bio: String? = null
)

@Serializable
data class ProfilePageResponse(
    val user: User,
    val posts: List<Post> = emptyList()
)

class ProfilePageViewModel(
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val postRepository: PostRepository = PostRepository(client, ioDispatcher)
) : ViewModel() {
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set


    var username by mutableStateOf("")
    var avatar by mutableStateOf("")
    var createdAt by mutableStateOf("")
    var followerCount by mutableIntStateOf(0)
    var followingCount by mutableIntStateOf(0)
    var displayName by mutableStateOf<String?>(null)
    var bio by mutableStateOf<String?>(null)
    var posts by mutableStateOf<List<Post>>(listOf())
        private set

    fun getUserInfo(token: String, username: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = withContext(ioDispatcher) {
                    client(
                        Request(
                            Method.GET,
                            "https://acebook-staging.orbitix.dev/api/users/${username}"
                        )
                            .header("Authorization", "Bearer $token")
                    )
                }
                if (!response.status.successful) {
                    errorMessage = "getting user details failed"
                    return@launch
                }
                Log.d("ProfilePageModel", "Profile Page Response: ${response.bodyString()}")
                val profilePageResponse =
                    json.decodeFromString<ProfilePageResponse>(response.bodyString())
                this@ProfilePageViewModel.username = profilePageResponse.user.username
                avatar = profilePageResponse.user.avatar
                createdAt = profilePageResponse.user.createdAt
                followerCount = profilePageResponse.user.followerCount
                followingCount = profilePageResponse.user.followingCount
                displayName = profilePageResponse.user.displayName
                bio = profilePageResponse.user.bio
                posts = profilePageResponse.posts

            } catch (e: Exception) {
                Log.e("ProfilePageModel", "Profile page loading failed", e)
                errorMessage = "Profile page loading failed. Check Logcat for details."
            } finally {
                isLoading = false
            }
        }
    }

    fun voteOnPost(postId: String, vote: Int, token: String, userId: String) {
        viewModelScope.launch {
            errorMessage = null
            try {
                val result = postRepository.voteOnPost(postId, vote, token)
                posts = posts.withVote(postId, userId, result)
            } catch (e: Exception) {
                Log.e("ProfilePageModel", "Post voting failed", e)
                errorMessage = "Post voting failed. Check Logcat for details."
            }
        }
    }

    fun voteOnPoll(postId: String, optionId: String, token: String) {
        viewModelScope.launch {
            try {
                val result = postRepository.voteOnPoll(postId, optionId, token)
                posts = posts.withPoll(postId, optionId, result)
            } catch (e: Exception) {
                Log.e("ProfilePageViewModel", "Poll vote failed", e)
            }
        }
    }

    fun addComment(postId: String, comment: Comment) {
        posts = posts.map { post ->
            if (post.id == postId) post.copy(comments = post.comments + comment) else post
        }
    }
}
