package com.example.neighbournet.data.repository

import com.example.neighbournet.data.model.Skill
import com.example.neighbournet.data.remote.ApiResponse
import com.example.neighbournet.data.remote.ApiService

class SkillRepository(private val apiService: ApiService) {
    suspend fun getSkills(): ApiResponse<List<Skill>> {
        return try {
            apiService.getSkills()
        } catch (e: Exception) {
            ApiResponse.Error(e.message ?: "An unknown error occurred")
        }
    }
}
