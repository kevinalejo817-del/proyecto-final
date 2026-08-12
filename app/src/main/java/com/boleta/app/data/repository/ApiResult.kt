package com.boleta.app.data.repository

/**
 * Resultado tipado de una llamada a la API. Se distingue explícitamente
 * Unauthorized (401 -> sin sesión válida) de Forbidden (403 -> la cuenta
 * no es de estudiante), tal como especifica el contrato de la API.
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    object Unauthorized : ApiResult<Nothing>()      // 401
    object Forbidden : ApiResult<Nothing>()          // 403
    data class Error(val message: String) : ApiResult<Nothing>()
}
