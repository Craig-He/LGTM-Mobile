package com.example.acebook

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class TokenViewModel : ViewModel() {
    var token by mutableStateOf("")
    var username by mutableStateOf("")
    var userId by mutableStateOf("")
}