package com.example.wyverndex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wyverndex.model.HuntLoadoutDto
import com.example.wyverndex.model.HuntLoadoutRequest
import com.example.wyverndex.model.MonsterDto
import com.example.wyverndex.remote.ApiClient
import com.example.wyverndex.repository.WyvernDexRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LoadoutUiState(
    val isLoading: Boolean = false,
    val loadouts: List<HuntLoadoutDto> = emptyList(),
    val monsters: List<MonsterDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@OptIn(FlowPreview::class)
class LoadoutViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.provideApiService(application)
    private val repository = WyvernDexRepository(apiService)

    private val _uiState = MutableStateFlow(LoadoutUiState())
    val uiState: StateFlow<LoadoutUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadInitialData()
        viewModelScope.launch {
            searchQueryFlow
                .debounce(350)
                .collectLatest { query ->
                    loadLoadouts(query.ifBlank { null })
                }
        }
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val monstersRes = repository.getMonsters()
            val loadoutsRes = repository.getLoadouts()

            val monsters = monstersRes.getOrNull() ?: emptyList()
            val loadouts = loadoutsRes.getOrNull() ?: emptyList()
            val error = monstersRes.exceptionOrNull()?.localizedMessage ?: loadoutsRes.exceptionOrNull()?.localizedMessage

            _uiState.update {
                it.copy(
                    isLoading = false,
                    monsters = monsters,
                    loadouts = loadouts,
                    errorMessage = error
                )
            }
        }
    }

    fun loadLoadouts(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getLoadouts(search)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, loadouts = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memuat loadout") }
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun createLoadout(request: HuntLoadoutRequest) {
        if (request.loadout_name.isBlank() || request.recommended_weapon.isBlank() ||
            request.item_pouch_list.isBlank() || request.canteen_food_buff.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua field wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.createLoadout(request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Loadout berhasil ditambahkan") }
                    loadLoadouts(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menambah loadout") }
                }
            )
        }
    }

    fun updateLoadout(id: Int, request: HuntLoadoutRequest) {
        if (request.loadout_name.isBlank() || request.recommended_weapon.isBlank() ||
            request.item_pouch_list.isBlank() || request.canteen_food_buff.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua field wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateLoadout(id, request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Loadout berhasil diperbarui") }
                    loadLoadouts(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memperbarui loadout") }
                }
            )
        }
    }

    fun deleteLoadout(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteLoadout(id)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Loadout berhasil dihapus") }
                    loadLoadouts(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menghapus loadout") }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
