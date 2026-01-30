package com.example.neighbournet.data.remote

import com.example.neighbournet.data.model.User
import com.example.neighbournet.data.model.Skill
import com.example.neighbournet.data.model.HelpRequest
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body credentials: Map<String, String>): ApiResponse<User>

    @POST("auth/register")
    suspend fun register(@Body userData: Map<String, String>): ApiResponse<User>

    @GET("skills")
    suspend fun getSkills(): ApiResponse<List<Skill>>

    @GET("help-requests")
    suspend fun getHelpRequests(): ApiResponse<List<HelpRequest>>
}
