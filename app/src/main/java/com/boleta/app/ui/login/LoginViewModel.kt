package com.boleta.app.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boleta.app.data.remote.dto.UserDto
import com.boleta.app.data.repository.ApiResult
import com.boleta.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class LoginUiState(
    val matricula: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false,
    val loggedInUser: UserDto? = null
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onMatriculaChange(value: String) {
        uiState = uiState.copy(matricula = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun login() {
        val matricula = uiState.matricula.trim()
        val password = uiState.password

        if (matricula.isEmpty() || password.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Ingresa tu matrícula y tu contraseña.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.login(matricula, password)) {
                is ApiResult.Success -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        loginSuccess = true,
                        loggedInUser = result.data
                    )
                }
                ApiResult.Unauthorized -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Matrícula o contraseña incorrectas."
                    )
                }
                ApiResult.Forbidden -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Esta cuenta no tiene un perfil de estudiante."
                    )
                }
                is ApiResult.Error -> {
                    uiState = uiState.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }
}
