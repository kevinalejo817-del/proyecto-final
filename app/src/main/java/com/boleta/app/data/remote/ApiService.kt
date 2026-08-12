package com.boleta.app.data.remote

import com.boleta.app.data.remote.dto.GradesResponse
import com.boleta.app.data.remote.dto.LoginRequest
import com.boleta.app.data.remote.dto.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<Unit>

    @GET("api/v1/grades")
    suspend fun getGrades(): Response<GradesResponse>
}
