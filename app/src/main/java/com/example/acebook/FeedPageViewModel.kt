package com.example.acebook

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
data class Comment(
    val content: String,
    val author: Author,
)

@Serializable
data class Post(
    @SerialName("_Id") val id: String? = null,
    val content: String,
    val author: Author,
    val imageUrl: String?,
    val upvotes: List<String>,
    val downvotes: List<String>,
    val score: Int,
    val comments: List<Comment>
)

@Serializable
data class PostsResponse(val posts: List<Post>, val token: String)

class FeedPageViewModel(
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    var posts by mutableStateOf<List<Post>>(listOf())

    fun getPosts(token: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = withContext(ioDispatcher) {
                    client(
                        Request(Method.GET, "https://acebook-staging.orbitix.dev/api/posts")
                            .header("Authorization", "Bearer $token")
                    )
                }
                if (!response.status.successful) {
                    errorMessage = "getting posts failed"
                    return@launch
                }
                Log.d("FeedPageViewModel", "Posts response: ${response.bodyString()}")
                val postsResponse = json.decodeFromString<PostsResponse>(response.bodyString())
                posts = postsResponse.posts
            } catch (e: Exception) {
                Log.e("FeedPageViewModel", "Post loading failed", e)
                errorMessage = "Post loading failed. Check Logcat for details."
            } finally {
                isLoading = false
            }
        }
    }
}