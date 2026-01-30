package com.example.neighbournet.data.model

data class User(
    val id: String,
    val name: String,
    val mobile: String,
    val email: String,
    val flatNo: String,
    val residentSince: String? = null
)
