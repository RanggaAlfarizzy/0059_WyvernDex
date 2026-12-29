package com.example.wyverndex.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wyverndex.model.*
import com.example.wyverndex.remote.ApiClient
import com.example.wyverndex.repository.WyvernDexRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UserUiState(
    val isLoading: Boolean = false,
    val profile: UserDto? = null,
    val users: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@OptIn(FlowPreview::class)
class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.provideApiService(application)
    private val repository = WyvernDexRepository(apiService)

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadProfile()
        viewModelScope.launch {
            searchQueryFlow
                .debounce(350)
                .collectLatest { query ->
                    loadUsers(query.ifBlank { null })
                }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getProfile()
            result.fold(
                onSuccess = { user ->
                    _uiState.update { it.copy(isLoading = false, profile = user) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memuat profil") }
                }
            )
        }
    }

    fun updateProfile(username: String, favoriteWeapon: String) {
        val trimmedName = username.trim()
        val trimmedWeapon = favoriteWeapon.trim()

        if (trimmedName.isEmpty() || trimmedWeapon.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Username dan senjata favorit tidak boleh kosong") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = UpdateProfileRequest(username = trimmedName, favorite_weapon = trimmedWeapon)
            val result = repository.updateProfile(request)
            result.fold(
                onSuccess = { updatedUser ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = updatedUser,
                            successMessage = "Profil berhasil diperbarui"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memperbarui profil") }
                }
            )
        }
    }

    fun loadUsers(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getUsers(search)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, users = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memuat daftar pengguna") }
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun createUser(request: CreateUserRequest) {
        if (request.username.isBlank() || request.email.isBlank() || request.password.isBlank() || request.role.isBlank() || request.favorite_weapon.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(request.email.trim()).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }
        if (request.password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password minimal 6 karakter") }
            return
        }
        if (request.role !in listOf("ADMIN", "HUNTER")) {
            _uiState.update { it.copy(errorMessage = "Role harus ADMIN atau HUNTER") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.createUser(request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Pengguna berhasil ditambahkan") }
                    loadUsers(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menambah pengguna") }
                }
            )
        }
    }

    fun updateUser(id: Int, request: UpdateUserRequest) {
        if (request.username.isBlank() || request.role.isBlank() || request.favorite_weapon.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi") }
            return
        }
        if (request.role !in listOf("ADMIN", "HUNTER")) {
            _uiState.update { it.copy(errorMessage = "Role harus ADMIN atau HUNTER") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateUser(id, request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Pengguna berhasil diperbarui") }
                    loadUsers(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memperbarui pengguna") }
                }
            )
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteUser(id)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Pengguna berhasil dihapus") }
                    loadUsers(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menghapus pengguna") }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
