package com.boleta.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.boleta.app.AppContainer
import com.boleta.app.ui.grades.GradesViewModel
import com.boleta.app.ui.login.LoginViewModel
import com.boleta.app.ui.profile.ProfileViewModel

/**
 * Factory sencilla que construye cada ViewModel pasándole sus repositorios
 * desde el AppContainer. Evita añadir un framework de DI a un proyecto de curso.
 */
class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(container.authRepository) as T

            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(container.authRepository, container.tokenManager) as T

            modelClass.isAssignableFrom(GradesViewModel::class.java) ->
                GradesViewModel(container.gradesRepository) as T

            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
