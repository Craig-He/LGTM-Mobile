package com.example.acebook

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.datetime.FixedOffsetTimeZone
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.LocalDate
import kotlin.time.Clock
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimePickerState
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.todayIn
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostPage(
    tokenViewModel: TokenViewModel,
    onPostCreated: () -> Unit = {}
) {
    val viewModel: CreatePostViewModel = viewModel()
    var showPoll by remember { mutableStateOf(false ) }
    var showClock by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    var dateObject by remember { mutableStateOf<LocalDate>(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date) }
    var timeObject by remember { mutableStateOf<LocalTime>(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time) }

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
        },
            enabled = viewModel.errorMessage == null) {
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
                Button(onClick = {showClock = !showClock}) { Text("Show Clock")}
                Button(onClick = {showDate = !showDate}) {Text("Show Date") }
                if (showClock) {
                    ExpireTime(
                        onConfirm = {timePickerState ->
                            timeObject = LocalTime(hour = timePickerState.hour, minute =  timePickerState.minute)
                            viewModel.updateExpireDateTime(dateObject, timeObject)
                            showClock = !showClock
                        },
                        onDismiss = { showClock = !showClock })
                }
                if (showDate) {
                    ExpireDate(onDateSelected = {selectedDateMillis->
                        if(selectedDateMillis != null) {
                            dateObject = Instant.fromEpochMilliseconds(selectedDateMillis) .toLocalDateTime(TimeZone.UTC).date
                            viewModel.updateExpireDateTime(dateObject, timeObject)
                        }
                    } ,onDismiss = ({showDate = !showDate}))
                }
            }
        }

        viewModel.errorMessage?.let {
            Text(it)
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpireTime(
    onConfirm: (timePickerState: TimePickerState) -> Unit,
    onDismiss: () -> Unit,
    initialTime: LocalTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true,
    )

    BasicAlertDialog(onDismiss, Modifier) {
            Column {
                TimePicker(
                    state = timePickerState,
                )
                Button(onClick = onDismiss) {
                    Text("Dismiss picker")
                }
                Button(onClick = {onConfirm(timePickerState)}) {
                    Text("Confirm selection")
                }
            }
        }
}

@Composable
fun ExpireDate(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit,
    datePickerState: DatePickerState = rememberDatePickerState(selectableDates = object : SelectableDates {
        override fun isSelectableYear(year: Int): Boolean {
            return year >= Clock.System.todayIn(TimeZone.currentSystemDefault()).year
        }
        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            val todayUtcMillis = Clock.System.todayIn(TimeZone.currentSystemDefault()).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

            return utcTimeMillis >= todayUtcMillis
        }
    }),
) {

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
