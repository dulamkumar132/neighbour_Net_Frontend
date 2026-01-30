package com.example.neighbournet.data.repository

import com.example.neighbournet.data.model.User
import com.example.neighbournet.data.remote.ApiResponse
import com.example.neighbournet.data.remote.ApiService

class AuthRepository(private val apiService: ApiService) {
    suspend fun login(credentials: Map<String, String>): ApiResponse<User> {
        return try {
            apiService.login(credentials)
        } catch (e: Exception) {
            ApiResponse.Error(e.message ?: "An unknown error occurred")
        }
    }

    suspend fun register(userData: Map<String, String>): ApiResponse<User> {
        return try {
            apiService.register(userData)
        } catch (e: Exception) {
            ApiResponse.Error(e.message ?: "An unknown error occurred")
        }
    }
}
