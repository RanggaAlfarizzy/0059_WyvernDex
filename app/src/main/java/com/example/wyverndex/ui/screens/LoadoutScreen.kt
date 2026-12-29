package com.example.wyverndex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wyverndex.model.HuntLoadoutDto
import com.example.wyverndex.model.HuntLoadoutRequest
import com.example.wyverndex.model.MonsterDto
import com.example.wyverndex.ui.components.*
import com.example.wyverndex.ui.theme.*
import com.example.wyverndex.viewmodel.LoadoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoadoutScreen(
    viewModel: LoadoutViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var showFormSheet by remember { mutableStateOf(false) }
    var editingLoadout by remember { mutableStateOf<HuntLoadoutDto?>(null) }
    var loadoutToDelete by remember { mutableStateOf<HuntLoadoutDto?>(null) }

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
            SearchTopBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                placeholder = "Cari loadout atau nama monster..."
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingLoadout = null
                    showFormSheet = true
                },
                containerColor = WyvernGold,
                contentColor = DarkSlateSurface
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Loadout")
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
                uiState.isLoading && uiState.loadouts.isEmpty() -> {
                    LoadingView()
                }
                uiState.loadouts.isEmpty() && !uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Belum ada preset loadout", color = TextMuted)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.loadouts) { loadout ->
                            LoadoutCard(
                                loadout = loadout,
                                onEdit = {
                                    editingLoadout = loadout
                                    showFormSheet = true
                                },
                                onDelete = {
                                    loadoutToDelete = loadout
                                }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading && uiState.loadouts.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = WyvernGold
                )
            }
        }
    }

    if (showFormSheet) {
        LoadoutFormSheet(
            loadout = editingLoadout,
            monsters = uiState.monsters,
            onDismiss = { showFormSheet = false },
            onSubmit = { request ->
                if (editingLoadout == null) {
                    viewModel.createLoadout(request)
                } else {
                    viewModel.updateLoadout(editingLoadout!!.id, request)
                }
                showFormSheet = false
            }
        )
    }

    loadoutToDelete?.let { loadout ->
        DeleteConfirmDialog(
            title = "Hapus Loadout",
            message = "Apakah Anda yakin ingin menghapus loadout \"${loadout.loadout_name}\"?",
            onConfirm = {
                viewModel.deleteLoadout(loadout.id)
                loadoutToDelete = null
            },
            onDismiss = {
                loadoutToDelete = null
            }
        )
    }
}

@Composable
fun LoadoutCard(
    loadout: HuntLoadoutDto,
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
                    text = loadout.loadout_name,
                    style = MaterialTheme.typography.titleLarge,
                    color = WyvernGold,
                    modifier = Modifier.weight(1f)
                )
                if (!loadout.monster_name.isNullOrBlank()) {
                    Surface(
                        color = WyvernGold.copy(alpha = 0.2f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "Target: ${loadout.monster_name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = WyvernGoldLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = "Senjata: ${loadout.recommended_weapon}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextWhite
            )
            Text(
                text = "Pouch Item: ${loadout.item_pouch_list}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            Text(
                text = "Buff Makanan: ${loadout.canteen_food_buff}",
                style = MaterialTheme.typography.bodyMedium,
                color = WyvernGoldLight
            )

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoadoutFormSheet(
    loadout: HuntLoadoutDto?,
    monsters: List<MonsterDto>,
    onDismiss: () -> Unit,
    onSubmit: (HuntLoadoutRequest) -> Unit
) {
    var selectedMonsterId by remember { mutableStateOf(loadout?.monster_id ?: monsters.firstOrNull()?.id ?: 1) }
    var loadoutName by remember { mutableStateOf(loadout?.loadout_name ?: "") }
    var recommendedWeapon by remember { mutableStateOf(loadout?.recommended_weapon ?: "") }
    var itemPouchList by remember { mutableStateOf(loadout?.item_pouch_list ?: "") }
    var canteenFoodBuff by remember { mutableStateOf(loadout?.canteen_food_buff ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var expandedMonsterDropdown by remember { mutableStateOf(false) }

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
                text = if (loadout == null) "Tambah Preset Loadout" else "Edit Preset Loadout",
                style = MaterialTheme.typography.titleLarge,
                color = WyvernGold
            )

            if (!validationError.isNullOrBlank()) {
                Text(text = validationError!!, color = WyvernCrimson)
            }

            ExposedDropdownMenuBox(
                expanded = expandedMonsterDropdown,
                onExpandedChange = { expandedMonsterDropdown = !expandedMonsterDropdown }
            ) {
                OutlinedTextField(
                    value = monsters.find { it.id == selectedMonsterId }?.name ?: "Pilih Target Monster",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Target Monster") },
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
                    expanded = expandedMonsterDropdown,
                    onDismissRequest = { expandedMonsterDropdown = false }
                ) {
                    monsters.forEach { monster ->
                        DropdownMenuItem(
                            text = { Text(monster.name) },
                            onClick = {
                                selectedMonsterId = monster.id
                                expandedMonsterDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = loadoutName,
                onValueChange = { loadoutName = it },
                label = { Text("Nama Loadout (Cth: Anti-Teostra Blast)") },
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
                value = recommendedWeapon,
                onValueChange = { recommendedWeapon = it },
                label = { Text("Senjata yang Direkomendasikan") },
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
                value = itemPouchList,
                onValueChange = { itemPouchList = it },
                label = { Text("Daftar Pouch Item") },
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

            OutlinedTextField(
                value = canteenFoodBuff,
                onValueChange = { canteenFoodBuff = it },
                label = { Text("Buff Makanan Kantin") },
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
                    if (loadoutName.isBlank() || recommendedWeapon.isBlank() ||
                        itemPouchList.isBlank() || canteenFoodBuff.isBlank()) {
                        validationError = "Semua field wajib diisi"
                        return@Button
                    }

                    onSubmit(
                        HuntLoadoutRequest(
                            monster_id = selectedMonsterId,
                            loadout_name = loadoutName.trim(),
                            recommended_weapon = recommendedWeapon.trim(),
                            item_pouch_list = itemPouchList.trim(),
                            canteen_food_buff = canteenFoodBuff.trim()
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
