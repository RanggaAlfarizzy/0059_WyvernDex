package com.example.wyverndex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.wyverndex.ui.components.*
import com.example.wyverndex.ui.theme.*
import com.example.wyverndex.viewmodel.MonsterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonsterDetailScreen(
    monsterId: Int,
    viewModel: MonsterViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(monsterId) {
        viewModel.loadMonsterDetail(monsterId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = uiState.selectedMonster?.name ?: "Detail Monster", color = WyvernGold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = WyvernGold
                        )
                    }
                },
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
                uiState.isLoading && uiState.selectedMonster == null -> {
                    LoadingView()
                }
                uiState.errorMessage != null && uiState.selectedMonster == null -> {
                    ErrorView(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.loadMonsterDetail(monsterId) }
                    )
                }
                uiState.selectedMonster != null -> {
                    val monster = uiState.selectedMonster!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (!monster.image_url.isNullOrBlank()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = DarkSlateCard)
                            ) {
                                AsyncImage(
                                    model = monster.image_url,
                                    contentDescription = monster.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = monster.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = WyvernGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = WyvernCrimson.copy(alpha = 0.2f),
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = "Danger",
                                                tint = WyvernCrimsonLight,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Level ${monster.danger_level}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = WyvernCrimsonLight
                                            )
                                        }
                                    }
                                }

                                if (!monster.series_title.isNullOrBlank()) {
                                    DetailItemRow(label = "Seri Game", value = monster.series_title)
                                }
                                DetailItemRow(label = "Tipe Spesies", value = monster.species_type)
                                DetailItemRow(label = "Habitat", value = monster.habitat)
                                DetailItemRow(label = "Kelemahan Elemen", value = monster.element_weakness)
                                DetailItemRow(label = "Kelemahan Ailment", value = monster.ailment_weakness)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailItemRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = TextWhite)
        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = TextMuted.copy(alpha = 0.2f))
    }
}
