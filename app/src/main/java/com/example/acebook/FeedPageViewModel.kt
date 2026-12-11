package com.example.acebook

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.http4k.client.OkHttp
import org.http4k.core.HttpHandler
import org.http4k.core.Method
import org.http4k.core.Request
import kotlin.collections.copy
import kotlin.plus


@Serializable
data class Comment(
    val content: String,
    val author: Author,
)



class FeedPageViewModel(
    private val postRepository: PostRepository = PostRepository()
) : ViewModel() {

    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    var posts by mutableStateOf<List<Post>>(listOf())
        private set

    fun getPosts(token: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                posts = postRepository.getPosts(token)
            } catch (e: Exception) {
                Log.e("FeedPageViewModel", "Post loading failed", e)
                errorMessage = "Post loading failed. Check Logcat for details."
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
                Log.e("FeedPageViewModel", "Post voting failed", e)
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
                Log.e("ViewModel", "Poll vote failed", e)
                errorMessage = "Poll voting failed. Check Logcat for details."
            }
        }
    }
    fun addComment(postId: String, comment: Comment) {
        posts = posts.map { post ->
            if (post.id == postId) post.copy(comments = post.comments + comment) else post
        }
    }
}
