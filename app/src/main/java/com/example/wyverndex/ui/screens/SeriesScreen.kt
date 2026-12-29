package com.example.wyverndex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.wyverndex.model.GameSeriesDto
import com.example.wyverndex.ui.components.*
import com.example.wyverndex.ui.theme.*
import com.example.wyverndex.viewmodel.SeriesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesScreen(
    viewModel: SeriesViewModel,
    role: String?
) {
    val uiState by viewModel.uiState.collectAsState()

    var showFormSheet by remember { mutableStateOf(false) }
    var editingSeries by remember { mutableStateOf<GameSeriesDto?>(null) }
    var seriesToDelete by remember { mutableStateOf<GameSeriesDto?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SearchTopBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                placeholder = "Cari seri game..."
            )
        },
        floatingActionButton = {
            if (role == "ADMIN") {
                FloatingActionButton(
                    onClick = {
                        editingSeries = null
                        showFormSheet = true
                    },
                    containerColor = WyvernGold,
                    contentColor = DarkSlateSurface
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Seri")
                }
            }
        },
        containerColor = DarkSlateSurface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.seriesList.isEmpty() -> {
                    LoadingView()
                }
                uiState.seriesList.isEmpty() && !uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Tidak ada seri game ditemukan", color = TextMuted)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.seriesList) { series ->
                            SeriesCard(
                                series = series,
                                isAdmin = role == "ADMIN",
                                onEdit = {
                                    editingSeries = series
                                    showFormSheet = true
                                },
                                onDelete = {
                                    seriesToDelete = series
                                }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading && uiState.seriesList.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = WyvernGold
                )
            }
        }
    }

    if (showFormSheet) {
        SeriesFormSheet(
            series = editingSeries,
            onDismiss = { showFormSheet = false },
            onSubmit = { title, year, desc ->
                if (editingSeries == null) {
                    viewModel.createSeries(title, year, desc)
                } else {
                    viewModel.updateSeries(editingSeries!!.id, title, year, desc)
                }
                showFormSheet = false
            }
        )
    }

    seriesToDelete?.let { series ->
        DeleteConfirmDialog(
            title = "Hapus Seri Game",
            message = "Apakah Anda yakin ingin menghapus seri \"${series.title}\"?",
            onConfirm = {
                viewModel.deleteSeries(series.id)
                seriesToDelete = null
            },
            onDismiss = {
                seriesToDelete = null
            }
        )
    }
}

@Composable
fun SeriesCard(
    series: GameSeriesDto,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = series.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = WyvernGold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = WyvernGold.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "${series.release_year}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WyvernGoldLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (!series.description.isNullOrBlank()) {
                Text(
                    text = series.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextWhite
                )
            }

            if (isAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = WyvernGold)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Hapus", tint = WyvernCrimson)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesFormSheet(
    series: GameSeriesDto?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String?) -> Unit
) {
    var title by remember { mutableStateOf(series?.title ?: "") }
    var releaseYear by remember { mutableStateOf(series?.release_year?.toString() ?: "") }
    var description by remember { mutableStateOf(series?.description ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSlateSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (series == null) "Tambah Seri Game" else "Edit Seri Game",
                style = MaterialTheme.typography.titleLarge,
                color = WyvernGold
            )

            if (!validationError.isNullOrBlank()) {
                Text(text = validationError!!, color = WyvernCrimson)
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Seri") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WyvernGold,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = WyvernGold,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = releaseYear,
                onValueChange = { releaseYear = it },
                label = { Text("Tahun Rilis (Cth: 2023)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WyvernGold,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = WyvernGold,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi (Opsional)") },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WyvernGold,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = WyvernGold,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (title.isBlank()) {
                        validationError = "Judul seri wajib diisi"
                        return@Button
                    }
                    val yearInt = releaseYear.trim().toIntOrNull()
                    if (yearInt == null || yearInt !in 1990..2100) {
                        validationError = "Tahun rilis tidak valid (1990 - 2100)"
                        return@Button
                    }
                    onSubmit(title, releaseYear, description.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = WyvernGold),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(text = "Simpan", color = DarkSlateSurface, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
