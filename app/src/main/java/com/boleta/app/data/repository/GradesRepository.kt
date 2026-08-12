package com.boleta.app.data.repository

import com.boleta.app.data.remote.ApiService
import com.boleta.app.data.remote.dto.GradesResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class GradesRepository(private val api: ApiService) {

    suspend fun getGrades(): ApiResult<GradesResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.getGrades()
            when {
                response.isSuccessful && response.body() != null -> ApiResult.Success(response.body()!!)
                response.code() == 401 -> ApiResult.Unauthorized
                response.code() == 403 -> ApiResult.Forbidden
                else -> ApiResult.Error("No se pudo cargar la boleta (código ${response.code()}).")
            }
        } catch (e: IOException) {
            ApiResult.Error("Sin conexión al servidor. Verifica tu internet.")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Error inesperado al cargar la boleta.")
        }
    }
}
