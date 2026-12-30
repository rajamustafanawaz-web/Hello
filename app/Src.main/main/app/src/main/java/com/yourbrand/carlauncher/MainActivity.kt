package com.yourbrand.carlauncher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Immersive full-screen mode for car panels
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val prefs = LauncherPrefs(this)

        setContent {
            var currentTheme by remember { mutableStateOf(CarThemePreset.fromId(prefs.themeId)) }
            var driverName by remember { mutableStateOf(prefs.driverName) }
            var showSettings by remember { mutableStateOf(false) }
            var showQrDialog by remember { mutableStateOf(false) }
            var imageVersion by remember { mutableIntStateOf(0) }

            CarLauncherTheme(preset = currentTheme) {
                if (showQrDialog) {
                    QrUploadDialog(
                        theme = currentTheme,
                        onDismiss = { showQrDialog = false },
                        onImageDownloaded = {
                            imageVersion += 1
                            showQrDialog = false
                            showSettings = false
                        }
                    )
                } else if (showSettings) {
                    SettingsScreen(
                        currentTheme = currentTheme,
                        driverName = driverName,
                        onSelectTheme = { preset ->
                            currentTheme = preset
                            prefs.themeId = preset.id
                        },
                        onSaveDriverName = { newName ->
                            driverName = newName.ifBlank { "Driver" }
                            prefs.driverName = driverName
                        },
                        onOpenHomePicker = {
                            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                        },
                        onOpenQrUpload = { showQrDialog = true },
                        onResetCarImage = {
                            CarImageLoader.file(this).delete()
                            imageVersion += 1
                        },
                        onBack = { showSettings = false }
                    )
                } else {
                    DashboardScreen(
                        theme = currentTheme,
                        driverName = driverName,
                        imageVersion = imageVersion,
                        onOpenSettings = { showSettings = true },
                        onOpenSystemApps = {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                    )
                }
            }
        }
    }
}
