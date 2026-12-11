package com.example.acebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.acebook.ui.theme.AceBookTheme
import kotlinx.serialization.Serializable

@Serializable
data object Login : NavKey

@Serializable
data object FeedPage : NavKey

@Serializable
data object CreatePostPage : NavKey

@Serializable
data class ProfilePage(val username: String) : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AceBookTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        App()
                    }
                }
            }
        }
    }
}


@Composable
fun App() {
    val backStack = rememberNavBackStack(Login)
    val tokenViewModel: TokenViewModel = viewModel()

    NavDisplay(
        backStack = backStack,
        // Called when the user presses the system back button or swipes back.
        onBack = { backStack.removeLastOrNull() },
        transitionSpec = {
            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
        },
        popTransitionSpec = {
            slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
        },
        predictivePopTransitionSpec = {
            slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
        },
        entryProvider = entryProvider {
            // One entry for each type of key.
            entry<Login> {
                LoginPage(tokenViewModel, onNextScreen = {
                    backStack.add(FeedPage)
                })
            }
            entry<FeedPage> {
                FeedPage(
                    tokenViewModel = tokenViewModel,
                    goCreatePost = { backStack.add(CreatePostPage) },
                    goProfilePage = { username -> backStack.add(ProfilePage(username)) }
                )
            }
            entry<CreatePostPage> {
                CreatePostPage(
                    tokenViewModel, onPostCreated = {
                        backStack.add(FeedPage)
                    },
                    goFeedPage = { backStack.removeLastOrNull() }
                )
            }
            entry<ProfilePage> { key ->
                ProfilePage(
                    username = key.username,
                    tokenViewModel = tokenViewModel,
                    goFeedPage = { backStack.removeLastOrNull() },
                    goProfilePage = { username -> backStack.add(ProfilePage(username)) }
                )
            }
        }
    )
}

