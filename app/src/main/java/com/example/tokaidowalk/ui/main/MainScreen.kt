package com.example.tokaidowalk.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tokaidowalk.data.database.UserProgress
import com.example.tokaidowalk.data.models.TokaidoData
import com.example.tokaidowalk.utils.DistanceCalculator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onStartWalking: () -> Unit,
    onViewReplay: (Long) -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("東海道ウォーキング") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 進捗カード
            item {
                ProgressCard(progress = uiState.progress)
            }

            // ウォーキング開始ボタン
            item {
                Button(
                    onClick = onStartWalking,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.hasPermissions
                ) {
                    if (!uiState.hasPermissions) {
                        Text("権限を許可してください")
                    } else {
                        Text("ウォーキングを開始")
                    }
                }
            }

            // 過去のセッション
            item {
                Text(
                    text = "過去のウォーキング",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.sessions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "まだウォーキング記録がありません",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(uiState.sessions) { session ->
                    SessionCard(
                        session = session,
                        onClick = { onViewReplay(session.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressCard(progress: UserProgress?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "進捗状況",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            val currentStation = progress?.let {
                TokaidoData.getAllStations().find { station ->
                    station.number == it.currentStationNumber
                } ?: TokaidoData.nihonbashi
            } ?: TokaidoData.nihonbashi

            Text(
                text = "現在地: ${currentStation.name}",
                style = MaterialTheme.typography.bodyLarge
            )

            val progressPercentage = progress?.let {
                TokaidoData.getProgressPercentage(it.totalVirtualDistance)
            } ?: 0.0

            Text(
                text = "進捗: ${String.format("%.1f", progressPercentage)}%",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "総距離: ${DistanceCalculator.formatDistance((progress?.totalDistance ?: 0.0) * 1000)}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "東海道の距離: ${String.format("%.2f", progress?.totalVirtualDistance ?: 0.0)}km",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "総セッション数: ${progress?.totalSessions ?: 0}回",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun SessionCard(
    session: com.example.tokaidowalk.data.database.WalkingSession,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val dateFormat = SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.JAPANESE)
            Text(
                text = dateFormat.format(Date(session.startTime)),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "距離: ${DistanceCalculator.formatDistance(session.totalDistance * 1000)}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "東海道の距離: ${String.format("%.2f", session.virtualDistance)}km",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "時間: ${DistanceCalculator.formatDuration(session.totalDuration)}",
                style = MaterialTheme.typography.bodyMedium
            )

            val startStation = TokaidoData.getAllStations().find {
                it.number == session.startStationNumber
            } ?: TokaidoData.nihonbashi
            val endStation = TokaidoData.getAllStations().find {
                it.number == session.endStationNumber
            } ?: TokaidoData.nihonbashi

            Text(
                text = "${startStation.name} → ${endStation.name}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

