package com.example.acebook

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostPage(
    tokenViewModel: TokenViewModel,
    onPostCreated: () -> Unit = {},
    goFeedPage: () -> Unit = {},
) {
    val viewModel: CreatePostViewModel = viewModel()
    var showPoll by remember { mutableStateOf(false) }
    var showClock by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    var dateObject by remember {
        mutableStateOf(
            (Clock.System.now() + 24.hours)
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
        )
    }
    var timeObject by remember {
        mutableStateOf(
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.lgtm_dark),
                contentDescription = null,
                modifier = Modifier.width(120.dp),
                alignment = Alignment.Center
            )

            Button(
                onClick = goFeedPage
            ) {
                Text("Back to Feed")
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            TextField(
                label = { Text("What's up") },
                value = viewModel.postContent,
                onValueChange = { viewModel.updateContent(it) },
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                )
            )

            Button(
                onClick = {
                    if (showPoll) {
                        viewModel.optionsContent.forEachIndexed { index, _ ->
                            viewModel.updatePollOptions("", index)
                        }
                    }
                    showPoll = !showPoll
                },
                modifier = Modifier.padding(8.dp)
            ) {
                Text(text = if (!showPoll) "Add a Poll" else "Remove poll")

            }

            if (showPoll) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    viewModel.optionsContent.forEachIndexed { index, text ->
                        TextField(
                            value = text,
                            onValueChange = { newContent ->
                                viewModel.updatePollOptions(newContent, index)
                            },
                            label = { Text("Option ${index + 1}") },
                            shape = RoundedCornerShape(12.dp),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Text("Poll expiry:")
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedCard(
                            onClick = { showDate = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.DateRange, contentDescription = "Select date")
                                Column {
                                    Text("Date", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "${dateObject.day}/${dateObject.month.number}/${dateObject.year}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        OutlinedCard(
                            onClick = { showClock = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = "Select time")
                                Column {
                                    Text("Time", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "%02d:%02d".format(
                                            timeObject.hour,
                                            timeObject.minute
                                        ),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        if (showClock) {
                            ExpireTime(
                                onConfirm = { timePickerState ->
                                    timeObject = LocalTime(
                                        hour = timePickerState.hour,
                                        minute = timePickerState.minute
                                    )
                                    viewModel.updateExpireDateTime(dateObject, timeObject)
                                    showClock = !showClock
                                },
                                onDismiss = { showClock = !showClock })
                        }

                        if (showDate) {
                            ExpireDate(onDateSelected = { selectedDateMillis ->
                                if (selectedDateMillis != null) {
                                    dateObject = Instant.fromEpochMilliseconds(selectedDateMillis)
                                        .toLocalDateTime(TimeZone.UTC).date
                                    viewModel.updateExpireDateTime(dateObject, timeObject)
                                }
                            }, onDismiss = ({ showDate = !showDate }))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    viewModel.createPost(
                        postContent = viewModel.postContent,
                        token = tokenViewModel.token,
                        onSuccess = { onPostCreated() }
                    )
                },
                enabled = viewModel.errorMessage == null
            ) {
                Text("Create Post")
            }

            viewModel.errorMessage?.let {
                Text(it)
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpireTime(
    onConfirm: (timePickerState: TimePickerState) -> Unit,
    onDismiss: () -> Unit,
    initialTime: LocalTime = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).time,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(timePickerState) }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        },
        text = {
            TimePicker(state = timePickerState)
        }
    )
}

@Composable
fun ExpireDate(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit,
    datePickerState: DatePickerState = rememberDatePickerState(selectableDates = object :
        SelectableDates {
        override fun isSelectableYear(year: Int): Boolean {
            return year >= Clock.System.todayIn(TimeZone.currentSystemDefault()).year
        }

        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            val todayUtcMillis =
                Clock.System.todayIn(TimeZone.currentSystemDefault()).atStartOfDayIn(TimeZone.UTC)
                    .toEpochMilliseconds()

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
