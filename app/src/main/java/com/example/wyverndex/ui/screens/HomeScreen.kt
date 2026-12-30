package com.example.wyverndex.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.wyverndex.model.GameSeriesDto
import com.example.wyverndex.model.MonsterDto
import com.example.wyverndex.model.MonsterRequest
import com.example.wyverndex.ui.components.*
import com.example.wyverndex.ui.theme.*
import com.example.wyverndex.viewmodel.MonsterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MonsterViewModel,
    role: String?,
    onMonsterClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var showFormSheet by remember { mutableStateOf(false) }
    var editingMonster by remember { mutableStateOf<MonsterDto?>(null) }
    var monsterToDelete by remember { mutableStateOf<MonsterDto?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadInitialData()
    }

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
            Column(modifier = Modifier.fillMaxWidth()) {
                SearchTopBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = "Cari monster atau kelemahan..."
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedSeriesId == null,
                            onClick = { viewModel.onSeriesFilterChange(null) },
                            label = { Text("Semua") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WyvernGold,
                                selectedLabelColor = DarkSlateSurface,
                                containerColor = DarkSlateCard,
                                labelColor = Color.LightGray
                            )
                        )
                    }
                    items(uiState.seriesList) { series ->
                        FilterChip(
                            selected = uiState.selectedSeriesId == series.id,
                            onClick = { viewModel.onSeriesFilterChange(series.id) },
                            label = { Text(series.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WyvernGold,
                                selectedLabelColor = DarkSlateSurface,
                                containerColor = DarkSlateCard,
                                labelColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (role == "ADMIN") {
                FloatingActionButton(
                    onClick = {
                        editingMonster = null
                        showFormSheet = true
                    },
                    containerColor = WyvernGold,
                    contentColor = DarkSlateSurface
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Monster")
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
                uiState.isLoading && uiState.monsters.isEmpty() -> {
                    LoadingView()
                }
                uiState.monsters.isEmpty() && !uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Tidak ada monster ditemukan", color = TextMuted)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.monsters) { monster ->
                            MonsterCard(
                                monster = monster,
                                isAdmin = role == "ADMIN",
                                onClick = { onMonsterClick(monster.id) },
                                onEdit = {
                                    editingMonster = monster
                                    showFormSheet = true
                                },
                                onDelete = {
                                    monsterToDelete = monster
                                }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading && uiState.monsters.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = WyvernGold
                )
            }
        }
    }

    if (showFormSheet) {
        MonsterFormSheet(
            monster = editingMonster,
            seriesList = uiState.seriesList,
            onDismiss = { showFormSheet = false },
            onSubmit = { request ->
                if (editingMonster == null) {
                    viewModel.createMonster(request)
                } else {
                    viewModel.updateMonster(editingMonster!!.id, request)
                }
                showFormSheet = false
            }
        )
    }

    monsterToDelete?.let { monster ->
        DeleteConfirmDialog(
            title = "Hapus Monster",
            message = "Apakah Anda yakin ingin menghapus monster \"${monster.name}\"?",
            onConfirm = {
                viewModel.deleteMonster(monster.id)
                monsterToDelete = null
            },
            onDismiss = {
                monsterToDelete = null
            }
        )
    }
}

@Composable
fun MonsterCard(
    monster: MonsterDto,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = monster.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = WyvernGold
                    )
                    if (!monster.series_title.isNullOrBlank()) {
                        Text(
                            text = monster.series_title,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
                Surface(
                    color = WyvernCrimson.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Danger",
                            tint = WyvernCrimsonLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Lv. ${monster.danger_level}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WyvernCrimsonLight
                        )
                    }
                }
            }

            Text(
                text = "Spesies: ${monster.species_type} | Habitat: ${monster.habitat}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextWhite
            )

            Text(
                text = "Kelemahan Elemen: ${monster.element_weakness}",
                style = MaterialTheme.typography.bodyMedium,
                color = WyvernGoldLight
            )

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
fun MonsterFormSheet(
    monster: MonsterDto?,
    seriesList: List<GameSeriesDto>,
    onDismiss: () -> Unit,
    onSubmit: (MonsterRequest) -> Unit
) {
    var selectedSeriesId by remember { mutableStateOf(monster?.series_id ?: seriesList.firstOrNull()?.id ?: 1) }
    var name by remember { mutableStateOf(monster?.name ?: "") }
    var speciesType by remember { mutableStateOf(monster?.species_type ?: "") }
    var elementWeakness by remember { mutableStateOf(monster?.element_weakness ?: "") }
    var ailmentWeakness by remember { mutableStateOf(monster?.ailment_weakness ?: "") }
    var habitat by remember { mutableStateOf(monster?.habitat ?: "") }
    var dangerLevel by remember { mutableStateOf(monster?.danger_level?.toString() ?: "5") }
    var imageUrl by remember { mutableStateOf(monster?.image_url ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var expandedSeriesDropdown by remember { mutableStateOf(false) }
    var expandedSpeciesDropdown by remember { mutableStateOf(false) }
    var expandedHabitatDropdown by remember { mutableStateOf(false) }

    val selectedSeriesTitle = seriesList.find { it.id == selectedSeriesId }?.title.orEmpty()
    val habitatOptions = remember(selectedSeriesTitle) {
        when {
            selectedSeriesTitle.contains("World", ignoreCase = true) -> listOf("Ancient Forest", "Wildspire Waste", "Coral Highlands", "Rotten Vale", "Elder's Recess", "Hoarfrost Reach", "Guiding Lands", "Castle Schrade", "Secluded Valley", "Origin Isle", "El Dorado", "Special Arena", "Arena Khusus / Lainnya")
            selectedSeriesTitle.contains("Rise", ignoreCase = true) -> listOf("Shrine Ruins", "Frost Islands", "Sandy Plains", "Flooded Forest", "Lava Caverns", "Citadel", "Jungle", "Coral Palace", "Infernal Springs", "Yawning Abyss", "Forlorn Arena", "Arena Khusus / Lainnya")
            selectedSeriesTitle.contains("Wilds", ignoreCase = true) -> listOf("Windward Plains", "Scarlet Forest", "Oilwell Basin", "Iceshard Cliffs", "Wyveria", "Arena Khusus / Lainnya")
            else -> listOf(
                "Ancient Forest", "Wildspire Waste", "Coral Highlands", "Rotten Vale", "Elder's Recess", "Hoarfrost Reach", "Guiding Lands",
                "Shrine Ruins", "Frost Islands", "Sandy Plains", "Flooded Forest", "Lava Caverns", "Citadel", "Jungle",
                "Windward Plains", "Scarlet Forest", "Oilwell Basin", "Iceshard Cliffs", "Wyveria",
                "Castle Schrade", "Secluded Valley", "Origin Isle", "El Dorado", "Special Arena",
                "Coral Palace", "Infernal Springs", "Yawning Abyss", "Forlorn Arena",
                "Arena Khusus / Lainnya"
            )
        }
    }

    LaunchedEffect(selectedSeriesId) {
        val currentTitle = seriesList.find { it.id == selectedSeriesId }?.title.orEmpty()
        val newOptions = when {
            currentTitle.contains("World", ignoreCase = true) -> listOf("Ancient Forest", "Wildspire Waste", "Coral Highlands", "Rotten Vale", "Elder's Recess", "Hoarfrost Reach", "Guiding Lands", "Castle Schrade", "Secluded Valley", "Origin Isle", "El Dorado", "Special Arena", "Arena Khusus / Lainnya")
            currentTitle.contains("Rise", ignoreCase = true) -> listOf("Shrine Ruins", "Frost Islands", "Sandy Plains", "Flooded Forest", "Lava Caverns", "Citadel", "Jungle", "Coral Palace", "Infernal Springs", "Yawning Abyss", "Forlorn Arena", "Arena Khusus / Lainnya")
            currentTitle.contains("Wilds", ignoreCase = true) -> listOf("Windward Plains", "Scarlet Forest", "Oilwell Basin", "Iceshard Cliffs", "Wyveria", "Arena Khusus / Lainnya")
            else -> listOf(
                "Ancient Forest", "Wildspire Waste", "Coral Highlands", "Rotten Vale", "Elder's Recess", "Hoarfrost Reach", "Guiding Lands",
                "Shrine Ruins", "Frost Islands", "Sandy Plains", "Flooded Forest", "Lava Caverns", "Citadel", "Jungle",
                "Windward Plains", "Scarlet Forest", "Oilwell Basin", "Iceshard Cliffs", "Wyveria",
                "Castle Schrade", "Secluded Valley", "Origin Isle", "El Dorado", "Special Arena",
                "Coral Palace", "Infernal Springs", "Yawning Abyss", "Forlorn Arena",
                "Arena Khusus / Lainnya"
            )
        }
        if (habitat !in newOptions) {
            habitat = newOptions.firstOrNull() ?: ""
        }
    }

    val speciesOptions = listOf(
        "Flying Wyvern", "Fanged Wyvern", "Brute Wyvern", "Bird Wyvern",
        "Piscine Wyvern", "Leviathan", "Fanged Beast", "Elder Dragon",
        "Carapaceon", "Temnoceran", "Amphibian", "Snake Wyvern",
        "Cephalopod", "Construct"
    )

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
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (monster == null) "Tambah Monster" else "Edit Monster",
                style = MaterialTheme.typography.titleLarge,
                color = WyvernGold
            )

            if (!validationError.isNullOrBlank()) {
                Text(text = validationError!!, color = WyvernCrimson)
            }

            ExposedDropdownMenuBox(
                expanded = expandedSeriesDropdown,
                onExpandedChange = { expandedSeriesDropdown = !expandedSeriesDropdown }
            ) {
                OutlinedTextField(
                    value = seriesList.find { it.id == selectedSeriesId }?.title ?: "Pilih Seri Game",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seri Game") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WyvernGold,
                        unfocusedBorderColor = TextMuted,
                        focusedLabelColor = WyvernGold,
                        unfocusedLabelColor = TextMuted,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                )
                ExposedDropdownMenu(
                    expanded = expandedSeriesDropdown,
                    onDismissRequest = { expandedSeriesDropdown = false }
                ) {
                    seriesList.forEach { series ->
                        DropdownMenuItem(
                            text = { Text(series.title) },
                            onClick = {
                                selectedSeriesId = series.id
                                expandedSeriesDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Monster") },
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

            ExposedDropdownMenuBox(
                expanded = expandedSpeciesDropdown,
                onExpandedChange = { expandedSpeciesDropdown = !expandedSpeciesDropdown }
            ) {
                OutlinedTextField(
                    value = speciesType.ifBlank { "Pilih Tipe Spesies" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipe Spesies") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WyvernGold,
                        unfocusedBorderColor = TextMuted,
                        focusedLabelColor = WyvernGold,
                        unfocusedLabelColor = TextMuted,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                )
                ExposedDropdownMenu(
                    expanded = expandedSpeciesDropdown,
                    onDismissRequest = { expandedSpeciesDropdown = false }
                ) {
                    speciesOptions.forEach { species ->
                        DropdownMenuItem(
                            text = { Text(species) },
                            onClick = {
                                speciesType = species
                                expandedSpeciesDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = elementWeakness,
                onValueChange = { elementWeakness = it },
                label = { Text("Kelemahan Elemen (Cth: Fire, Ice)") },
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
                value = ailmentWeakness,
                onValueChange = { ailmentWeakness = it },
                label = { Text("Kelemahan Status/Ailment (Cth: Poison, Stun)") },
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

            ExposedDropdownMenuBox(
                expanded = expandedHabitatDropdown,
                onExpandedChange = { expandedHabitatDropdown = !expandedHabitatDropdown }
            ) {
                OutlinedTextField(
                    value = habitat.ifBlank { "Pilih Habitat" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Habitat") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WyvernGold,
                        unfocusedBorderColor = TextMuted,
                        focusedLabelColor = WyvernGold,
                        unfocusedLabelColor = TextMuted,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                )
                ExposedDropdownMenu(
                    expanded = expandedHabitatDropdown,
                    onDismissRequest = { expandedHabitatDropdown = false }
                ) {
                    habitatOptions.forEach { mapName ->
                        DropdownMenuItem(
                            text = { Text(mapName) },
                            onClick = {
                                habitat = mapName
                                expandedHabitatDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = dangerLevel,
                onValueChange = { dangerLevel = it.filter { ch -> ch.isDigit() }.take(2) },
                label = { Text("Danger Level (1 - 10)") },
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
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Image URL (Opsional)") },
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

            Button(
                onClick = {
                    if (name.isBlank() || speciesType.isBlank() || elementWeakness.isBlank() ||
                        ailmentWeakness.isBlank() || habitat.isBlank()) {
                        validationError = "Semua field wajib diisi"
                        return@Button
                    }
                    val dangerInt = dangerLevel.trim().toIntOrNull()
                    if (dangerInt == null || dangerInt !in 1..10) {
                        validationError = "Danger level harus bernilai 1 sampai 10"
                        return@Button
                    }

                    onSubmit(
                        MonsterRequest(
                            series_id = selectedSeriesId,
                            name = name.trim(),
                            species_type = speciesType.trim(),
                            element_weakness = elementWeakness.trim(),
                            ailment_weakness = ailmentWeakness.trim(),
                            habitat = habitat.trim(),
                            danger_level = dangerInt,
                            image_url = imageUrl.trim().ifBlank { null }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = WyvernGold),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(text = "Simpan", color = DarkSlateSurface, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
