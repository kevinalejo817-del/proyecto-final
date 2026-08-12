package com.boleta.app.data.repository

import com.boleta.app.data.local.TokenManager
import com.boleta.app.data.remote.ApiService
import com.boleta.app.data.remote.dto.ApiErrorResponse
import com.boleta.app.data.remote.dto.LoginRequest
import com.boleta.app.data.remote.dto.UserDto
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()

    suspend fun login(username: String, password: String): ApiResult<UserDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.login(LoginRequest(username, password))
                when {
                    response.isSuccessful && response.body() != null -> {
                        val body = response.body()!!
                        tokenManager.saveToken(body.token)
                        ApiResult.Success(body.user)
                    }
                    response.code() == 401 -> ApiResult.Unauthorized
                    response.code() == 403 -> ApiResult.Forbidden
                    else -> ApiResult.Error(extractErrorMessage(response.errorBody()?.string(), response.code()))
                }
            } catch (e: IOException) {
                ApiResult.Error("Sin conexión al servidor. Verifica tu internet.")
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Error inesperado al iniciar sesión.")
            }
        }

    /**
     * Cierra la sesión contra el servidor y, pase lo que pase con la
     * respuesta de red, siempre limpia el token local: el usuario no debe
     * quedar atrapado dentro de la app si el servidor no responde.
     */
    suspend fun logout(): ApiResult<Unit> = withContext(Dispatchers.IO) {
        val result = try {
            val response = api.logout()
            if (response.isSuccessful) {
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error("El servidor no confirmó el cierre de sesión (código ${response.code()}).")
            }
        } catch (e: IOException) {
            ApiResult.Error("Sin conexión al servidor.")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Error inesperado al cerrar sesión.")
        }
        tokenManager.clearToken()
        result
    }

    fun isLoggedIn(): Boolean = tokenManager.getToken() != null

    /**
     * La API devuelve errores como { "error": "mensaje" }. Si el body no
     * se puede parsear (por ejemplo si el servidor devuelve HTML de error),
     * caemos a un mensaje genérico con el código HTTP.
     */
    private fun extractErrorMessage(rawBody: String?, code: Int): String {
        if (!rawBody.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(rawBody, ApiErrorResponse::class.java)
                if (!parsed?.error.isNullOrBlank()) return parsed!!.error!!
            } catch (_: Exception) {
                // El body no era el JSON esperado; seguimos al mensaje genérico.
            }
        }
        return "No se pudo iniciar sesión (código $code)."
    }
}
