package com.boleta.app

import android.content.Context
import com.boleta.app.data.local.TokenManager
import com.boleta.app.data.remote.ApiService
import com.boleta.app.data.remote.NetworkModule
import com.boleta.app.data.repository.AuthRepository
import com.boleta.app.data.repository.GradesRepository

/**
 * Contenedor manual y muy simple de dependencias. Cada repositorio se
 * construye una sola vez y se reutiliza durante toda la vida de la app.
 * Es intencionalmente sencillo (sin Hilt/Koin) para que sea fácil de
 * seguir en un proyecto de curso.
 */
class AppContainer(context: Context) {

    val tokenManager: TokenManager = TokenManager(context.applicationContext)

    private val apiService: ApiService = NetworkModule.provideApiService(tokenManager)

    val authRepository: AuthRepository = AuthRepository(apiService, tokenManager)
    val gradesRepository: GradesRepository = GradesRepository(apiService)
}
