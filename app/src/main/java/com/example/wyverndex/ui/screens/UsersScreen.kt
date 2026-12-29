package com.example.wyverndex.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.wyverndex.model.*
import com.example.wyverndex.ui.components.*
import com.example.wyverndex.ui.theme.*
import com.example.wyverndex.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    viewModel: UserViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var showFormSheet by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserDto?>(null) }
    var userToDelete by remember { mutableStateOf<UserDto?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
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
                placeholder = "Cari pengguna..."
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingUser = null
                    showFormSheet = true
                },
                containerColor = WyvernGold,
                contentColor = DarkSlateSurface
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Pengguna")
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
                uiState.isLoading && uiState.users.isEmpty() -> {
                    LoadingView()
                }
                uiState.users.isEmpty() && !uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Tidak ada pengguna ditemukan", color = TextMuted)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.users) { user ->
                            UserCard(
                                user = user,
                                onEdit = {
                                    editingUser = user
                                    showFormSheet = true
                                },
                                onDelete = {
                                    userToDelete = user
                                }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading && uiState.users.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = WyvernGold
                )
            }
        }
    }

    if (showFormSheet) {
        UserFormSheet(
            user = editingUser,
            onDismiss = { showFormSheet = false },
            onSubmitCreate = { request ->
                viewModel.createUser(request)
                showFormSheet = false
            },
            onSubmitUpdate = { id, request ->
                viewModel.updateUser(id, request)
                showFormSheet = false
            }
        )
    }

    userToDelete?.let { user ->
        DeleteConfirmDialog(
            title = "Hapus Pengguna",
            message = "Apakah Anda yakin ingin menghapus pengguna \"${user.username}\"?",
            onConfirm = {
                viewModel.deleteUser(user.id)
                userToDelete = null
            },
            onDismiss = {
                userToDelete = null
            }
        )
    }
}

@Composable
fun UserCard(
    user: UserDto,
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
                    text = user.username,
                    style = MaterialTheme.typography.titleLarge,
                    color = WyvernGold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (user.role == "ADMIN") WyvernCrimson.copy(alpha = 0.2f) else WyvernGold.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = user.role,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (user.role == "ADMIN") WyvernCrimsonLight else WyvernGoldLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Email: ${user.email}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextWhite
            )
            Text(
                text = "Senjata Favorit: ${user.favorite_weapon ?: "Great Sword"}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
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
fun UserFormSheet(
    user: UserDto?,
    onDismiss: () -> Unit,
    onSubmitCreate: (CreateUserRequest) -> Unit,
    onSubmitUpdate: (Int, UpdateUserRequest) -> Unit
) {
    var username by remember { mutableStateOf(user?.username ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(user?.role ?: "HUNTER") }
    var favoriteWeapon by remember { mutableStateOf(user?.favorite_weapon ?: "Great Sword") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var expandedRoleDropdown by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState()
    val emailRegex = Patterns.EMAIL_ADDRESS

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
                text = if (user == null) "Tambah Pengguna Baru" else "Edit Pengguna",
                style = MaterialTheme.typography.titleLarge,
                color = WyvernGold
            )

            if (!validationError.isNullOrBlank()) {
                Text(text = validationError!!, color = WyvernCrimson)
            }

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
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

            if (user == null) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password (min 6 karakter)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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
            }

            ExposedDropdownMenuBox(
                expanded = expandedRoleDropdown,
                onExpandedChange = { expandedRoleDropdown = !expandedRoleDropdown }
            ) {
                OutlinedTextField(
                    value = role,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Role Pengguna") },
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
                    expanded = expandedRoleDropdown,
                    onDismissRequest = { expandedRoleDropdown = false }
                ) {
                    listOf("ADMIN", "HUNTER").forEach { r ->
                        DropdownMenuItem(
                            text = { Text(r) },
                            onClick = {
                                role = r
                                expandedRoleDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = favoriteWeapon,
                onValueChange = { favoriteWeapon = it },
                label = { Text("Senjata Favorit") },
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
                    if (username.isBlank() || role.isBlank() || favoriteWeapon.isBlank()) {
                        validationError = "Semua field wajib diisi"
                        return@Button
                    }
                    if (user == null) {
                        if (email.isBlank() || password.isBlank()) {
                            validationError = "Email dan password wajib diisi"
                            return@Button
                        }
                        if (!emailRegex.matcher(email.trim()).matches()) {
                            validationError = "Format email tidak valid"
                            return@Button
                        }
                        if (password.length < 6) {
                            validationError = "Password minimal 6 karakter"
                            return@Button
                        }

                        onSubmitCreate(
                            CreateUserRequest(
                                username = username.trim(),
                                email = email.trim(),
                                password = password,
                                role = role,
                                favorite_weapon = favoriteWeapon.trim()
                            )
                        )
                    } else {
                        onSubmitUpdate(
                            user.id,
                            UpdateUserRequest(
                                username = username.trim(),
                                role = role,
                                favorite_weapon = favoriteWeapon.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WyvernGold),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(text = "Simpan", color = DarkSlateSurface, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
