package com.boleta.app.data.remote

import com.boleta.app.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega "Authorization: Bearer <token>" a toda petición saliente (si hay sesión).
 * Si el servidor responde 401, significa que el token ya no es válido:
 * limpiamos la sesión local para que la app regrese al login automáticamente.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        val token = tokenManager.getToken()
        val requestBuilder = original.newBuilder()
        if (!token.isNullOrEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        if (response.code == 401) {
            tokenManager.clearToken()
        }

        return response
    }
}
