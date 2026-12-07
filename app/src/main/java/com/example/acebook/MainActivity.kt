package com.example.acebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.acebook.ui.theme.AceBookTheme
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

@Serializable
data object Login : NavKey

@Serializable
data object FeedPage : NavKey

@Serializable
data object CreatePostPage : NavKey

@Serializable
data object ProfilePage : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AceBookTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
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
                    goProfilePage = { backStack.add(ProfilePage) }
                )
            }
            entry<CreatePostPage> {
                CreatePostPage(tokenViewModel, onPostCreated = {
                    backStack.add(FeedPage)
                })
            }
            entry<ProfilePage> {
                ProfilePage(tokenViewModel, goFeedPage = {
                    backStack.add(FeedPage)
                })
            }
        }
    )
}

