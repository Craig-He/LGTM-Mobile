package com.example.acebook

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.date_time.DateTimeDialog
import com.maxkeppeler.sheets.date_time.models.DateTimeConfig
import com.maxkeppeler.sheets.date_time.models.DateTimeSelection
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Instant

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CreatePostPage(
    tokenViewModel: TokenViewModel,
    onPostCreated: () -> Unit = {}
) {
    val viewModel: CreatePostViewModel = viewModel()
    var showPoll by remember { mutableStateOf(false ) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            label = { Text("What's up") },
            value = viewModel.postContent,
            onValueChange = { viewModel.updateContent(it) }
        )

        Button(onClick = {
            viewModel.createPost(
                postContent = viewModel.postContent,
                token = tokenViewModel.token,
                onSuccess = { onPostCreated() }
            )
        }) {
            Text("Create Post")
        }
        Button(onClick = {
            if (showPoll) {
                viewModel.optionsContent.forEachIndexed { index, _ ->
                    viewModel.updatePollOptions("", index)
                }
            }
            showPoll = !showPoll
        }) {
            Text(text = if (!showPoll) "Add a Poll" else "Remove poll")

        }

        if (showPoll) {
            Column {
                viewModel.optionsContent.forEachIndexed { index, text ->
                    TextField(
                        value = text,
                        onValueChange = { newContent ->
                            viewModel.updatePollOptions(newContent, index)
                        },
                        label = { Text("Option ${index + 1}") }
                    )

                }
                Spacer(Modifier.height(16.dp))
                DateAndTime(viewModel)
            }

        }

        viewModel.errorMessage?.let {
            Text(it)
        }
    }
}
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateAndTime(viewModel: CreatePostViewModel) {
    val expiry = java.time.Instant.parse(viewModel.pollExpireTime)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()


    var selectedDateTime by remember { mutableStateOf<LocalDateTime?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val dateTimeState = rememberUseCaseState(
        visible = false
    )

    Column {
        Button(onClick = {
            errorMessage = null
            dateTimeState.show()
        }) {
            Text("Open Date & Time")
        }


        errorMessage?.let { message ->
            Text(text = message)
        }
    }

    DateTimeDialog(
        state = dateTimeState,
        selection = DateTimeSelection.DateTime(
            selectedDate = expiry.toLocalDate(),
            selectedTime = expiry.toLocalTime().withSecond(0).withNano(0)
        ) { newDateTime ->
            selectedDateTime = newDateTime
            viewModel.updateExpireDate(newDateTime)
            dateTimeState.hide()
        },
        config = DateTimeConfig(
            minYear = LocalDate.now().year,
            maxYear = LocalDate.now().year + 1
        )
    )
}

