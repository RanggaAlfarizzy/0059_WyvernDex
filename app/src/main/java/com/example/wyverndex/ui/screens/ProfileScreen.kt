package com.example.wyverndex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wyverndex.model.UserDto
import com.example.wyverndex.ui.components.*
import com.example.wyverndex.ui.theme.*
import com.example.wyverndex.viewmodel.AuthViewModel
import com.example.wyverndex.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
    onNavigateToHuntLog: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val uiState by userViewModel.uiState.collectAsState()
    var showEditSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        userViewModel.loadProfile()
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            userViewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            userViewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Profil Hunter", color = WyvernGold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateSurface)
            )
        },
        containerColor = DarkSlateSurface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.profile == null -> {
                    LoadingView()
                }
                uiState.errorMessage != null && uiState.profile == null -> {
                    ErrorView(
                        message = uiState.errorMessage!!,
                        onRetry = { userViewModel.loadProfile() }
                    )
                }
                uiState.profile != null -> {
                    val user = uiState.profile!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = user.username,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = WyvernGold
                                    )
                                    Surface(
                                        color = if (user.role == "ADMIN") WyvernCrimson.copy(alpha = 0.2f) else WyvernGold.copy(alpha = 0.2f),
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = user.role,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (user.role == "ADMIN") WyvernCrimsonLight else WyvernGoldLight,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                ProfileItemRow(label = "Email", value = user.email)
                                ProfileItemRow(label = "Senjata Favorit", value = user.favorite_weapon ?: "Great Sword")
                                if (!user.created_at.isNullOrBlank()) {
                                    ProfileItemRow(label = "Terdaftar Sejak", value = user.created_at)
                                }
                            }
                        }

                        Button(
                            onClick = { showEditSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = WyvernGold),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = DarkSlateSurface)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Edit Profil", color = DarkSlateSurface, style = MaterialTheme.typography.titleMedium)
                        }

                        if (user.role == "ADMIN") {
                            Button(
                                onClick = onNavigateToHuntLog,
                                colors = ButtonDefaults.buttonColors(containerColor = WyvernGold),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Book, contentDescription = "Pantau Jurnal Berburu", tint = DarkSlateSurface)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Pantau Jurnal Berburu", color = DarkSlateSurface, style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        Button(
                            onClick = { authViewModel.logout(onLoggedOut) },
                            colors = ButtonDefaults.buttonColors(containerColor = WyvernCrimson),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = TextWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Keluar (Logout)", color = TextWhite, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet && uiState.profile != null) {
        ProfileEditSheet(
            user = uiState.profile!!,
            onDismiss = { showEditSheet = false },
            onSubmit = { name, weapon ->
                userViewModel.updateProfile(name, weapon)
                showEditSheet = false
            }
        )
    }
}

@Composable
fun ProfileItemRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = TextWhite)
        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = TextMuted.copy(alpha = 0.2f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(
    user: UserDto,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var username by remember { mutableStateOf(user.username) }
    var favoriteWeapon by remember { mutableStateOf(user.favorite_weapon ?: "Great Sword") }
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
                text = "Edit Profil",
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

            WeaponDropdown(
                selectedWeapon = favoriteWeapon,
                onWeaponSelected = { favoriteWeapon = it },
                label = "Senjata Favorit",
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (username.isBlank() || favoriteWeapon.isBlank()) {
                        validationError = "Username dan senjata favorit wajib diisi"
                        return@Button
                    }
                    onSubmit(username.trim(), favoriteWeapon.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = WyvernGold),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(text = "Simpan", color = DarkSlateSurface, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
