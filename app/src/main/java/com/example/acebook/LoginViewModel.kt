package com.example.acebook

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.http4k.client.OkHttp
import org.http4k.client.OkHttp.invoke
import org.http4k.core.HttpHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.http4k.core.Method
import org.http4k.core.Request

val json = Json { ignoreUnknownKeys = true }

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class LoginResponse(val token: String)

class LoginViewModel(
    private val client: HttpHandler = OkHttp(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
): ViewModel() {
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val body = json.encodeToString(LoginRequest(email,password))
                val response = withContext(ioDispatcher) {
                    client(
                        Request(Method.POST, "http://10.0.2.2:3000/tokens")
                            .header("Content-Type","application/json")
                            .body(body)
                    )
                }
                if (!response.status.successful) {
                    errorMessage = "Login failed. Check your email and password"
                    return@launch
                }
                val loginResponse = json.decodeFromString<LoginResponse>(response.bodyString())
                onSuccess(loginResponse.token)
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Login request failed", e)
                errorMessage = "Login failed. Check Logcat for details."
            } finally {
                isLoading = false
            }
        }
    }
}