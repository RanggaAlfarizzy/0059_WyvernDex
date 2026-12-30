package com.example.wyverndex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wyverndex.model.GameSeriesDto
import com.example.wyverndex.model.MonsterDto
import com.example.wyverndex.model.MonsterRequest
import com.example.wyverndex.remote.ApiClient
import com.example.wyverndex.repository.WyvernDexRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MonsterUiState(
    val isLoading: Boolean = false,
    val monsters: List<MonsterDto> = emptyList(),
    val seriesList: List<GameSeriesDto> = emptyList(),
    val selectedMonster: MonsterDto? = null,
    val selectedSeriesId: Int? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@OptIn(FlowPreview::class)
class MonsterViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.provideApiService(application)
    private val repository = WyvernDexRepository(apiService)

    private val _uiState = MutableStateFlow(MonsterUiState())
    val uiState: StateFlow<MonsterUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadInitialData()
        viewModelScope.launch {
            searchQueryFlow
                .debounce(350)
                .collectLatest { query ->
                    loadMonsters(query.ifBlank { null }, _uiState.value.selectedSeriesId)
                }
        }
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val seriesResult = repository.getSeries()
            val monstersResult = repository.getMonsters(
                search = _uiState.value.searchQuery.ifBlank { null },
                seriesId = _uiState.value.selectedSeriesId
            )

            val series = seriesResult.getOrNull() ?: emptyList()
            val monsters = monstersResult.getOrNull() ?: emptyList()

            val error = seriesResult.exceptionOrNull()?.localizedMessage ?: monstersResult.exceptionOrNull()?.localizedMessage

            _uiState.update {
                it.copy(
                    isLoading = false,
                    seriesList = series,
                    monsters = monsters,
                    errorMessage = error
                )
            }
        }
    }

    fun loadMonsters(search: String? = null, seriesId: Int? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getMonsters(search, seriesId)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, monsters = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memuat monster") }
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun onSeriesFilterChange(seriesId: Int?) {
        _uiState.update { it.copy(selectedSeriesId = seriesId) }
        loadMonsters(_uiState.value.searchQuery.ifBlank { null }, seriesId)
    }

    fun loadMonsterDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getMonsterDetail(id)
            result.fold(
                onSuccess = { monster ->
                    _uiState.update { it.copy(isLoading = false, selectedMonster = monster) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memuat detail monster") }
                }
            )
        }
    }

    fun createMonster(request: MonsterRequest) {
        if (request.name.isBlank() || request.species_type.isBlank() || request.element_weakness.isBlank() ||
            request.ailment_weakness.isBlank() || request.habitat.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua field wajib diisi") }
            return
        }
        if (request.danger_level !in 1..10) {
            _uiState.update { it.copy(errorMessage = "Danger level harus di antara 1 sampai 10") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.createMonster(request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Monster berhasil ditambahkan") }
                    loadMonsters(_uiState.value.searchQuery.ifBlank { null }, _uiState.value.selectedSeriesId)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menambah monster") }
                }
            )
        }
    }

    fun updateMonster(id: Int, request: MonsterRequest) {
        if (request.name.isBlank() || request.species_type.isBlank() || request.element_weakness.isBlank() ||
            request.ailment_weakness.isBlank() || request.habitat.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua field wajib diisi") }
            return
        }
        if (request.danger_level !in 1..10) {
            _uiState.update { it.copy(errorMessage = "Danger level harus di antara 1 sampai 10") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateMonster(id, request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Monster berhasil diperbarui") }
                    loadMonsters(_uiState.value.searchQuery.ifBlank { null }, _uiState.value.selectedSeriesId)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memperbarui monster") }
                }
            )
        }
    }

    fun deleteMonster(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteMonster(id)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Monster berhasil dihapus") }
                    loadMonsters(_uiState.value.searchQuery.ifBlank { null }, _uiState.value.selectedSeriesId)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal menghapus monster") }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
