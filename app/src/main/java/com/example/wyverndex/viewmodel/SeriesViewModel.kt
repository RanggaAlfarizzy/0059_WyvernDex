package com.example.wyverndex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wyverndex.model.GameSeriesDto
import com.example.wyverndex.model.GameSeriesRequest
import com.example.wyverndex.remote.ApiClient
import com.example.wyverndex.repository.WyvernDexRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SeriesUiState(
    val isLoading: Boolean = false,
    val seriesList: List<GameSeriesDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val searchQuery: String = ""
)

@OptIn(FlowPreview::class)
class SeriesViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.provideApiService(application)
    private val repository = WyvernDexRepository(apiService)

    private val _uiState = MutableStateFlow(SeriesUiState())
    val uiState: StateFlow<SeriesUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadSeries()
        viewModelScope.launch {
            searchQueryFlow
                .debounce(350)
                .collectLatest { query ->
                    loadSeries(query.ifBlank { null })
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun loadSeries(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getSeries(search)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, seriesList = list) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Gagal memuat seri game") }
                }
            )
        }
    }

    fun createSeries(title: String, releaseYearStr: String, description: String?) {
        val trimmedTitle = title.trim()
        val year = releaseYearStr.trim().toIntOrNull()

        if (trimmedTitle.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Judul seri wajib diisi") }
            return
        }
        if (year == null || year !in 1990..2100) {
            _uiState.update { it.copy(errorMessage = "Tahun rilis tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = GameSeriesRequest(title = trimmedTitle, release_year = year, description = description?.trim())
            val result = repository.createSeries(request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Seri berhasil ditambahkan") }
                    loadSeries(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Gagal menambah seri") }
                }
            )
        }
    }

    fun updateSeries(id: Int, title: String, releaseYearStr: String, description: String?) {
        val trimmedTitle = title.trim()
        val year = releaseYearStr.trim().toIntOrNull()

        if (trimmedTitle.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Judul seri wajib diisi") }
            return
        }
        if (year == null || year !in 1990..2100) {
            _uiState.update { it.copy(errorMessage = "Tahun rilis tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = GameSeriesRequest(title = trimmedTitle, release_year = year, description = description?.trim())
            val result = repository.updateSeries(id, request)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Seri berhasil diperbarui") }
                    loadSeries(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Gagal memperbarui seri") }
                }
            )
        }
    }

    fun deleteSeries(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteSeries(id)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Seri berhasil dihapus") }
                    loadSeries(_uiState.value.searchQuery.ifBlank { null })
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Gagal menghapus seri") }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
