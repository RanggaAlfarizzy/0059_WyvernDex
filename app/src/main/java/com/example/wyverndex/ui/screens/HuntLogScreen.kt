package com.example.wyverndex.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.wyverndex.local.LocalFileHelper
import com.example.wyverndex.model.HuntLogDto
import com.example.wyverndex.model.HuntLogRequest
import com.example.wyverndex.model.MonsterDto
import com.example.wyverndex.ui.components.*
import com.example.wyverndex.ui.theme.*
import com.example.wyverndex.viewmodel.HuntLogViewModel
import java.io.File
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HuntLogScreen(
    viewModel: HuntLogViewModel,
    role: String?,
    onBack: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showFormSheet by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<HuntLogDto?>(null) }
    var logToDelete by remember { mutableStateOf<HuntLogDto?>(null) }

    var reportDialogContent by remember { mutableStateOf<String?>(null) }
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
                if (role == "ADMIN") {
                    TopAppBar(
                        title = { Text(text = "Pantau Jurnal Berburu", color = WyvernGold) },
                        navigationIcon = {
                            if (onBack != null) {
                                IconButton(onClick = onBack) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Kembali",
                                        tint = WyvernGold
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateSurface)
                    )
                }
                SearchTopBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = "Cari jurnal berburu..."
                )
                if (role == "HUNTER") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (uiState.huntLogs.isNotEmpty()) {
                                    LocalFileHelper.exportHuntLogsToTxt(context, uiState.huntLogs)
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WyvernGold),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Ekspor", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ekspor Rekap (.txt)")
                        }

                        OutlinedButton(
                            onClick = {
                                val text = LocalFileHelper.readHuntReportTxt(context)
                                reportDialogContent = text ?: "File rekap belum tersedia. Silakan ekspor terlebih dahulu."
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WyvernGold),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Baca", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Baca File Rekap")
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (role == "HUNTER") {
                FloatingActionButton(
                    onClick = {
                        editingLog = null
                        showFormSheet = true
                    },
                    containerColor = WyvernGold,
                    contentColor = DarkSlateSurface
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Jurnal")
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
                uiState.isLoading && uiState.huntLogs.isEmpty() -> {
                    LoadingView()
                }
                uiState.huntLogs.isEmpty() && !uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Belum ada rekor jurnal berburu", color = TextMuted)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.huntLogs) { log ->
                            HuntLogCard(
                                log = log,
                                isHunter = role == "HUNTER",
                                onEdit = {
                                    editingLog = log
                                    showFormSheet = true
                                },
                                onDelete = {
                                    logToDelete = log
                                }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading && uiState.huntLogs.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = WyvernGold
                )
            }
        }
    }

    if (showFormSheet) {
        HuntLogFormSheet(
            log = editingLog,
            monsters = uiState.monsters,
            onDismiss = { showFormSheet = false },
            onSubmit = { request ->
                if (editingLog == null) {
                    viewModel.createHuntLog(request)
                } else {
                    viewModel.updateHuntLog(editingLog!!.id, request)
                }
                showFormSheet = false
            }
        )
    }

    logToDelete?.let { log ->
        DeleteConfirmDialog(
            title = "Hapus Jurnal Berburu",
            message = "Apakah Anda yakin ingin menghapus jurnal berburu ini?",
            onConfirm = {
                viewModel.deleteHuntLog(log.id)
                logToDelete = null
            },
            onDismiss = {
                logToDelete = null
            }
        )
    }

    reportDialogContent?.let { content ->
        AlertDialog(
            onDismissRequest = { reportDialogContent = null },
            title = { Text("Isi File Rekap (.txt)", color = WyvernGold) },
            text = {
                Box(modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                    Text(text = content, color = TextWhite, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = { reportDialogContent = null },
                    colors = ButtonDefaults.buttonColors(containerColor = WyvernGold)
                ) {
                    Text("Tutup", color = DarkSlateSurface)
                }
            },
            containerColor = DarkSlateCard
        )
    }
}

@Composable
fun HuntLogCard(
    log: HuntLogDto,
    isHunter: Boolean,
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
                    text = log.monster_name ?: "Monster #${log.monster_id}",
                    style = MaterialTheme.typography.titleLarge,
                    color = WyvernGold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (log.hunt_status == "SLAYED") WyvernCrimson.copy(alpha = 0.2f) else WyvernGold.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = log.hunt_status,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (log.hunt_status == "SLAYED") WyvernCrimsonLight else WyvernGoldLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Senjata: ${log.weapon_used} | Waktu: ${log.clear_time}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextWhite
            )

            if (!log.username.isNullOrBlank()) {
                Text(
                    text = "Hunter: ${log.username}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            if (!log.strategy_notes.isNullOrBlank()) {
                Text(
                    text = "Catatan: ${log.strategy_notes}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }

            if (!log.local_proof_image_path.isNullOrBlank()) {
                val imageFile = File(log.local_proof_image_path)
                if (imageFile.exists()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        AsyncImage(
                            model = imageFile,
                            contentDescription = "Bukti Berburu",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            if (isHunter) {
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
fun HuntLogFormSheet(
    log: HuntLogDto?,
    monsters: List<MonsterDto>,
    onDismiss: () -> Unit,
    onSubmit: (HuntLogRequest) -> Unit
) {
    val context = LocalContext.current

    var selectedMonsterId by remember { mutableStateOf(log?.monster_id ?: monsters.firstOrNull()?.id ?: 1) }
    var weaponUsed by remember { mutableStateOf(log?.weapon_used ?: "Great Sword") }
    var clearTime by remember { mutableStateOf(log?.clear_time ?: "") }
    var huntStatus by remember { mutableStateOf(log?.hunt_status ?: "SLAYED") }
    var strategyNotes by remember { mutableStateOf(log?.strategy_notes ?: "") }
    var localProofImagePath by remember { mutableStateOf(log?.local_proof_image_path ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var expandedMonsterDropdown by remember { mutableStateOf(false) }
    var expandedStatusDropdown by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = LocalFileHelper.saveHuntProofImage(context, it)
            if (savedPath != null) {
                localProofImagePath = savedPath
            }
        }
    }

    val sheetState = rememberModalBottomSheetState()
    val timeRegex = Regex("^(?:[0-4]\\d:[0-5]\\d|50:00)$")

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
                text = if (log == null) "Tambah Jurnal Berburu" else "Edit Jurnal Berburu",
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
                    value = monsters.find { it.id == selectedMonsterId }?.name ?: "Pilih Monster",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Monster") },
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

            WeaponDropdown(
                selectedWeapon = weaponUsed,
                onWeaponSelected = { weaponUsed = it },
                label = "Senjata yang Digunakan",
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clearTime,
                onValueChange = { input ->
                    // Ambil angka saja, maksimal 4 digit (MMSS)
                    val digits = input.filter { it.isDigit() }.take(4)
                    // Otomatis format menjadi MM:SS jika digit lebih dari 2
                    clearTime = if (digits.length > 2) {
                        "${digits.substring(0, 2)}:${digits.substring(2)}"
                    } else {
                        digits
                    }
                },
                label = { Text("Waktu Berburu / Clear Time (MM:SS)") },
                placeholder = { Text("00:00 (maks. 50:00)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WyvernGold,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = WyvernGold,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedPlaceholderColor = TextMuted,
                    unfocusedPlaceholderColor = TextMuted,
                    cursorColor = WyvernGold
                ),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = expandedStatusDropdown,
                onExpandedChange = { expandedStatusDropdown = !expandedStatusDropdown }
            ) {
                OutlinedTextField(
                    value = huntStatus,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status Berburu") },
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
                    expanded = expandedStatusDropdown,
                    onDismissRequest = { expandedStatusDropdown = false }
                ) {
                    listOf("SLAYED", "CAPTURED").forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status) },
                            onClick = {
                                huntStatus = status
                                expandedStatusDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = strategyNotes,
                onValueChange = { strategyNotes = it },
                label = { Text("Catatan Strategi (Opsional)") },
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

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSlateCard, contentColor = WyvernGold)
                ) {
                    Text("Pilih Foto Bukti Berburu")
                }

                if (!localProofImagePath.isBlank()) {
                    val file = File(localProofImagePath)
                    if (file.exists()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            AsyncImage(
                                model = file,
                                contentDescription = "Pratinjau Bukti",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val trimmedTime = clearTime.trim()
                    if (weaponUsed.isBlank() || trimmedTime.isBlank() || huntStatus.isBlank()) {
                        validationError = "Semua field wajib diisi"
                        return@Button
                    }
                    if (!timeRegex.matches(trimmedTime)) {
                        validationError = "Format waktu harus MM:SS (maksimal 50:00)"
                        return@Button
                    }

                    onSubmit(
                        HuntLogRequest(
                            monster_id = selectedMonsterId,
                            weapon_used = weaponUsed.trim(),
                            clear_time = trimmedTime,
                            hunt_status = huntStatus.trim(),
                            strategy_notes = strategyNotes.trim().ifBlank { null },
                            local_proof_image_path = localProofImagePath.trim().ifBlank { null }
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