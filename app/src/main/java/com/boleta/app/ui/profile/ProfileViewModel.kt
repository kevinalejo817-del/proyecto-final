package com.boleta.app.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boleta.app.data.local.TokenManager
import com.boleta.app.data.remote.dto.UserDto
import com.boleta.app.data.repository.ApiResult
import com.boleta.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserDto? = null,
    val isLoggingOut: Boolean = false,
    val logoutError: String? = null,
    val loggedOut: Boolean = false
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    var uiState by mutableStateOf(ProfileUiState())
        private set

    /**
     * El perfil se recibe directamente en la respuesta de /auth/login y se
     * pasa a esta pantalla; si tu API expone un endpoint dedicado de perfil
     * (por ejemplo GET /api/v1/profile), este es el lugar para llamarlo.
     */
    fun setUser(user: UserDto) {
        uiState = uiState.copy(user = user)
    }

    fun logout() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoggingOut = true, logoutError = null)
            when (val result = authRepository.logout()) {
                is ApiResult.Success -> {
                    uiState = uiState.copy(isLoggingOut = false, loggedOut = true)
                }
                else -> {
                    // Aunque el servidor falle, AuthRepository.logout() ya limpió
                    // el token local, así que igual mandamos al usuario al login.
                    uiState = uiState.copy(isLoggingOut = false, loggedOut = true)
                }
            }
        }
    }
}
