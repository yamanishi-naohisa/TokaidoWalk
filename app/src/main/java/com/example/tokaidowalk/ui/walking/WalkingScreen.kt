package com.example.tokaidowalk.ui.walking

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.Context
import androidx.compose.ui.viewinterop.AndroidView
import com.example.tokaidowalk.data.models.TokaidoData
import com.example.tokaidowalk.service.LocationTrackingService
import com.example.tokaidowalk.service.LocationUpdateListener
import com.example.tokaidowalk.utils.DistanceCalculator
import com.example.tokaidowalk.utils.LocationUpdate
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.MapView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkingScreen(
    locationService: LocationTrackingService?,
    onStopWalking: () -> Unit
) {
    var stats by remember { mutableStateOf<LocationTrackingService.WalkingStats?>(null) }

    LaunchedEffect(locationService) {
        locationService?.setLocationUpdateListener(object : LocationUpdateListener {
            override fun onLocationUpdate(
                update: LocationUpdate,
                virtualDistance: Double,
                stationName: String
            ) {
                stats = locationService.getCurrentStats()
            }
        })
    }

    DisposableEffect(locationService) {
        onDispose {
            locationService?.removeLocationUpdateListener()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ウォーキング中") },
                actions = {
                    TextButton(onClick = onStopWalking) {
                        Text("停止")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 統計情報カード
            StatsCard(stats = stats)

            // 地図
            MapViewContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@Composable
fun StatsCard(stats: LocationTrackingService.WalkingStats?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "統計情報",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            stats?.let { s ->
                val station = TokaidoData.getStationByDistance(s.virtualDistance)
                val progress = TokaidoData.getProgressPercentage(s.virtualDistance)

                Text(
                    text = "現在地: ${station.name}",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "進捗: ${String.format("%.1f", progress)}%",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "距離: ${DistanceCalculator.formatDistance(s.distance * 1000)}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "東海道の距離: ${String.format("%.2f", s.virtualDistance)}km",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "時間: ${DistanceCalculator.formatDuration(s.duration)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            } ?: run {
                Text(
                    text = "位置情報を取得中...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun MapViewContainer(modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            MapView(context).apply {
                Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                minZoomLevel = 5.0
                maxZoomLevel = 19.0
            }
        },
        modifier = modifier
    )
}

