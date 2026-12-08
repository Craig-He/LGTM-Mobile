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
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.internal.dns.DnsMessage.Companion.response
import org.http4k.core.Method
import org.http4k.core.Request
import org.http4k.routing.body

@Serializable
data class CreateComment(val content: String)

@Serializable
data class CreateCommentResponse(val comment: Comment, val token: String? = null)

class CreateCommentViewModel(
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    var commentContent by mutableStateOf<String>("")
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun createComment(commentContent: String, token: String, postId: String, onSuccess: (Comment) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val body = json.encodeToString(CreateComment(commentContent))
                val response = withContext(ioDispatcher) {
                    client(
                        Request(Method.POST, "https://acebook-staging.orbitix.dev/api/posts/${postId}/comments")
                            .header("Content-Type","application/json")
                            .header("Authorization", "Bearer $token")
                            .body(body)
                    )
                }
                if (!response.status.successful) {
                    errorMessage = "Create comment failed. Status: ${response.status}"
                    return@launch
                }
                val newComment = json.decodeFromString<CreateCommentResponse>(response.bodyString()).comment
                updateCommentContent("")
                onSuccess(newComment)
            } catch (e: Exception) {
                Log.e("CreateCommentViewModel", "failed to create comment", e)
                errorMessage = "Create comment failed. Check Logcat for details."
            } finally {
                isLoading = false

            }
        }
    }
    fun updateCommentContent(newContent: String) {
        commentContent = newContent
    }

}