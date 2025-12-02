package com.example.tokaidowalk

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tokaidowalk.ui.main.MainScreen
import com.example.tokaidowalk.ui.main.MainViewModel
import com.example.tokaidowalk.ui.theme.TokaidoWalkTheme
import com.example.tokaidowalk.ui.walking.WalkingActivity

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        viewModel.checkPermissions()
        if (allGranted) {
            // 権限が許可されたらバッテリー最適化の除外も確認
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                com.example.tokaidowalk.service.BatteryOptimizationHelper.requestIgnoreBatteryOptimizations(this)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 権限チェック
        checkPermissions()

        setContent {
            TokaidoWalkTheme {
                MainScreen(
                    onStartWalking = {
                        if (viewModel.uiState.value.hasPermissions) {
                            startWalking()
                        } else {
                            requestPermissions()
                        }
                    },
                    onViewReplay = { sessionId ->
                        // TODO: リプレイ画面への遷移
                    },
                    viewModel = viewModel
                )
            }
        }
    }

    private fun checkPermissions() {
        viewModel.checkPermissions()
    }

    private fun requestPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
        requestPermissionLauncher.launch(permissions)
    }

    private fun startWalking() {
        val intent = Intent(this, WalkingActivity::class.java)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}