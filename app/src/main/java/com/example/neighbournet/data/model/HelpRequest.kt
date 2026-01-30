package com.example.neighbournet.data.model

data class HelpRequest(
    val id: String,
    val title: String,
    val description: String,
    val userName: String,
    val location: String,
    val timeLimit: String,
    val priority: String
)
