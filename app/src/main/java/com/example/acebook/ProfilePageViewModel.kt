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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Method
import org.http4k.core.Request



@Serializable
data class ProfilePageResponse(@SerialName("_id") val id: String,
                val username: String,
                val avatar: String,
                val createdAt: String,
                val followerCount: Int,
                val followingCount: Int,
                val displayName: String? = null,
                val bio: String? = null,
                val posts: List<Post>
)

class ProfilePageViewModel (
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
): ViewModel() {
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

    fun getUserInfo(token: String, username: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = withContext(ioDispatcher) {
                    client(
                        Request(Method.GET, "https://acebook-staging.orbitix.dev/api/users/${username}")
                            .header("Authorization", "Bearer $token")
                    )
                }
                if (!response.status.successful) {
                    errorMessage = "getting user details failed"
                    return@launch
                }
                Log.d("ProfilePageModel", "Profile Page Response: ${response.bodyString()}")
                val profilePageResponse = json.decodeFromString<ProfilePageResponse>(response.bodyString())
                this@ProfilePageViewModel.username = profilePageResponse.username
                avatar = profilePageResponse.avatar
                createdAt = profilePageResponse.createdAt
                followerCount = profilePageResponse.followerCount
                followingCount = profilePageResponse.followingCount
                displayName = profilePageResponse.displayName
                bio = profilePageResponse.bio
                posts = profilePageResponse.posts

            } catch (e: Exception) {
                Log.e("ProfilePageModel", "Profile page loading failed", e)
                errorMessage = "Profile page loading failed. Check Logcat for details."
            } finally {
                isLoading = false
            }
        }
    }
}