package com.example.acebook
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.http4k.client.OkHttp
import org.http4k.core.HttpHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable
import org.http4k.core.Method
import org.http4k.core.Request
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


@Serializable
data class CreatePost(val content: String, val poll: String? = null)

@Serializable
data class PollInput(val options: List<String>, val expires: String)





class CreatePostViewModel(
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
    ): ViewModel() {


    var postContent by mutableStateOf<String>("")
        private set

    var optionsContent by mutableStateOf(listOf("", "", "", ""))
        private set

    var pollExpireDateTime by mutableStateOf((Clock.System.now() + 24.hours).toString())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set



    fun createPost(postContent: String, token: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val validOptions = optionsContent.filter { it.isNotBlank() }
                val pollBody = if (validOptions.isNotEmpty()) {
                    json.encodeToString(PollInput(validOptions, pollExpireDateTime))
                } else {
                    null
                }
                val body = json.encodeToString(CreatePost(postContent, pollBody))
                val response = withContext(ioDispatcher) {
                    client(
                        Request(Method.POST, "https://acebook-staging.orbitix.dev/api/posts")
                            .header("Content-Type","application/json")
                            .header("Authorization", "Bearer $token")
                            .body(body)
                    )
                }
                if (!response.status.successful) {
                    errorMessage = "Create post failed. Status: ${response.status}"
                    return@launch
                }
                onSuccess()
            } catch (e: Exception) {
                Log.e("CreatePostViewModel", "failed to create post", e)
                errorMessage = "Create post failed. Check Logcat for details."
            } finally {
                isLoading = false
                updateContent("")
            }
        }
    }

    fun updateContent(newContent: String) {
        postContent = newContent

    }
    fun updatePollOptions(newContent: String, index: Int) {
        val list = optionsContent.toMutableList()
        list[index] = newContent
        optionsContent = list
    }

    fun updateExpireDateTime(newDate: LocalDate, newTime: LocalTime) {
        errorMessage = null
        val checkPollExpireDateTime = LocalDateTime(date = newDate, time = newTime)
        if (Clock.System.now() < checkPollExpireDateTime.toInstant(TimeZone.currentSystemDefault())) {
            pollExpireDateTime = checkPollExpireDateTime.toString()
        }
        else {
            errorMessage= "Expire Time must be in the future"
        }
    }




}