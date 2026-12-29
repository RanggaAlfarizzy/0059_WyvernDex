package com.example.wyverndex.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wyverndex.local.SessionManager
import com.example.wyverndex.model.LoginRequest
import com.example.wyverndex.model.RegisterRequest
import com.example.wyverndex.remote.ApiClient
import com.example.wyverndex.repository.WyvernDexRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val userRole: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val apiService = ApiClient.provideApiService(application)
    private val repository = WyvernDexRepository(apiService)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val accessTokenFlow: Flow<String?> = sessionManager.accessTokenFlow
    val roleFlow: Flow<String?> = sessionManager.roleFlow

    fun login(email: String, pass: String) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedEmail.isEmpty() || trimmedPass.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan password tidak boleh kosong") }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.login(LoginRequest(trimmedEmail, trimmedPass))
            result.fold(
                onSuccess = { authResponse ->
                    sessionManager.saveSession(
                        accessToken = authResponse.accessToken,
                        refreshToken = authResponse.refreshToken,
                        userId = authResponse.user.id,
                        role = authResponse.user.role
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccess = true,
                            userRole = authResponse.user.role,
                            successMessage = authResponse.message ?: "Login berhasil"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Terjadi kesalahan saat login"
                        )
                    }
                }
            )
        }
    }

    fun register(username: String, email: String, pass: String, favoriteWeapon: String) {
        val trimmedUsername = username.trim()
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()
        val trimmedWeapon = favoriteWeapon.trim()

        if (trimmedUsername.isEmpty() || trimmedEmail.isEmpty() || trimmedPass.isEmpty() || trimmedWeapon.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom harus diisi") }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }

        if (trimmedPass.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password minimal 6 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.register(RegisterRequest(trimmedUsername, trimmedEmail, trimmedPass, trimmedWeapon))
            result.fold(
                onSuccess = { basicResponse ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRegisterSuccess = true,
                            successMessage = basicResponse.message ?: "Registrasi berhasil"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Terjadi kesalahan saat registrasi"
                        )
                    }
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.logout()
            } catch (_: Exception) {
            }
            sessionManager.clearSession()
            _uiState.value = AuthUiState()
            onLoggedOut()
        }
    }

    fun clearState() {
        _uiState.value = AuthUiState()
    }
}
