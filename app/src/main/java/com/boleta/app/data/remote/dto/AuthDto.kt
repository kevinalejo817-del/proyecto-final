package com.boleta.app.data.remote.dto

/**
 * Cuerpo enviado a POST /api/v1/auth/login
 * Contrato oficial de la API (documento del proyecto):
 * { "username": string, "password": string }
 */
data class LoginRequest(
    val username: String,
    val password: String
)

/**
 * Respuesta de POST /api/v1/auth/login
 * 200 OK: { "token": string, "user": { "id", "name", "username" } }
 * 401:    { "error": "Credenciales inválidas." }
 */
data class LoginResponse(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val name: String,
    val username: String
)

/**
 * Cuerpo del error 401 que devuelve la API: { "error": "Credenciales inválidas." }
 */
data class ApiErrorResponse(
    val error: String? = null
)
