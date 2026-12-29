package com.example.wyverndex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wyverndex.model.HuntLogDto
import com.example.wyverndex.model.HuntLogRequest
import com.example.wyverndex.model.MonsterDto
import com.example.wyverndex.remote.ApiClient
import com.example.wyverndex.repository.WyvernDexRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HuntLogUiState(
    val isLoading: Boolean = false,
    val huntLogs: List<HuntLogDto> = emptyList(),
    val monsters: List<MonsterDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@OptIn(FlowPreview::class)
class HuntLogViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.provideApiService(application)
    private val repository = WyvernDexRepository(apiService)

    private val _uiState = MutableStateFlow(HuntLogUiState())
    val uiState: StateFlow<HuntLogUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private val timeRegex = Regex("^\\d{2}:\\d{2}$")

    init {
        loadInitialData()
        viewModelScope.launch {
            searchQueryFlow
                .debounce(350)
                .collectLatest { query ->
                    loadHuntLogs(query.ifBlank { null })
                }
        }
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val monstersRes = repository.getMonsters()
            val logsRes = repository.getHuntLogs()

            val monsters = monstersRes.getOrNull() ?: emptyList()
            val logs = logsRes.getOrNull() ?: emptyList()
            val error = monstersRes.exceptionOrNull()?.localizedMessage ?: logsRes.exceptionOrNull()?.localizedMessage

            _uiState.update {
                it.copy(
                    isLoading = false,
                    monsters = monsters,
                    huntLogs = logs,
                    errorMessage = error
                )
            }
        }
    }

    fun loadHuntLogs(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getHuntLogs(search)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, huntLogs = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memuat jurnal berburu") }
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun createHuntLog(request: HuntLogRequest) {
        if (request.weapon_used.isBlank() || request.clear_time.isBlank() || request.hunt_status.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Weapon used, clear time, dan status wajib diisi") }
            return
        }
        if (!timeRegex.matches(request.clear_time)) {
            _uiState.update { it.copy(errorMessage = "Format waktu berburu (clear time) harus MM:SS (Cth: 15:30)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.createHuntLog(request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Jurnal berburu berhasil ditambahkan") }
                    loadHuntLogs(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menambah jurnal berburu") }
                }
            )
        }
    }

    fun updateHuntLog(id: Int, request: HuntLogRequest) {
        if (request.weapon_used.isBlank() || request.clear_time.isBlank() || request.hunt_status.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Weapon used, clear time, dan status wajib diisi") }
            return
        }
        if (!timeRegex.matches(request.clear_time)) {
            _uiState.update { it.copy(errorMessage = "Format waktu berburu (clear time) harus MM:SS (Cth: 15:30)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateHuntLog(id, request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Jurnal berburu berhasil diperbarui") }
                    loadHuntLogs(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memperbarui jurnal berburu") }
                }
            )
        }
    }

    fun deleteHuntLog(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteHuntLog(id)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Jurnal berburu berhasil dihapus") }
                    loadHuntLogs(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menghapus jurnal berburu") }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
