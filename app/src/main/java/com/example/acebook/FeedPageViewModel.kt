package com.example.acebook

import android.util.Log
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.http4k.client.OkHttp
import org.http4k.client.OkHttp.invoke
import org.http4k.core.HttpHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Method
import org.http4k.core.Request

import androidx.compose.runtime.mutableStateOf

@Serializable
data class Author(val username: String, val avatar: String)

@Serializable
data class Post(val content: String, val author: Author, val imageUrl: String?)
@Serializable
data class PostsResponse(val posts: List<Post>, val token:String)

class FeedPageViewModel(
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
): ViewModel() {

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