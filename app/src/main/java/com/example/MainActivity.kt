package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.LobbyBgDark
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LobbyViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LobbyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Initialize real SoundPool and Lobby Music audio engines
        com.example.audio.SoundManager.init(applicationContext)
        com.example.audio.LobbyMusicManager.init(applicationContext)

        // Hide system status and navigation bars safely for immersive full screen landscape game feel
        runCatching {
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        }

        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LobbyBgDark
                ) {
                    LobbyScreen(
                        uiState = uiState,
                        onToggleMusic = viewModel::toggleMusic,
                        onToggleSfx = viewModel::toggleSfx,
                        onToggleVibration = viewModel::toggleVibration,
                        onOpenDialog = viewModel::openDialog,
                        onDismissDialog = viewModel::dismissDialog,
                        onStartGame = viewModel::startGameLevel,
                        onStartChallengeMode = viewModel::startChallengeMode,
                        onExitGame = viewModel::exitGameToLobby,
                        onRedeemCode = viewModel::redeemCode,
                        onSelectGun = viewModel::selectGun,
                        onEquipWeapon = viewModel::equipWeapon,
                        onSelectEvoGun = viewModel::selectEvoGun,
                        onClearNotificationBadge = viewModel::clearNotificationBadge,
                        onFireWeapon = { viewModel.fireWeapon(this@MainActivity) },
                        onReloadWeapon = { viewModel.reloadWeapon(this@MainActivity) },
                        onDashWeapon = { viewModel.dashWeapon(this@MainActivity) },
                        onJoystickMove = viewModel::updateJoystickAim,
                        onStartNextLevel = viewModel::startNextLevel,
                        onRestartLevel = viewModel::restartCurrentLevel,
                        onTogglePause = viewModel::togglePause,
                        onCreateRoom = viewModel::createCustomRoom,
                        onJoinRoom = viewModel::joinCustomRoom,
                        onStartCustomMatch = viewModel::startCustomRoomMatch,
                        onUpdateSensitivity = viewModel::updateSensitivity,
                        onResetSensitivity = viewModel::resetSensitivity,
                        onOpenCustomHud = viewModel::openCustomHudEditor,
                        onSelectHudSlot = viewModel::setActiveHudSlot,
                        onUpdateVisibility = viewModel::updateHudVisibility,
                        onUpdateSize = viewModel::updateHudSize,
                        onUpdateControlPos = viewModel::updateControlPosition,
                        onResetHudDefault = viewModel::resetHudToDefault,
                        onCloseCustomHud = viewModel::closeCustomHudEditor,
                        onDismissError = viewModel::dismissError
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        com.example.audio.LobbyMusicManager.onActivityPause()
        com.example.audio.SoundManager.onActivityPause()
    }

    override fun onResume() {
        super.onResume()
        com.example.audio.LobbyMusicManager.onActivityResume()
        com.example.audio.SoundManager.onActivityResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        com.example.audio.LobbyMusicManager.onDestroy()
    }
}
