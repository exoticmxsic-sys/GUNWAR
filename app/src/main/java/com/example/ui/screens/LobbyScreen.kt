package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.game.GunType
import com.example.ui.components.HexagonShape
import com.example.ui.components.ParallelogramShape
import com.example.ui.components.ProceduralGridBackground
import com.example.ui.components.TrapezoidPillShape
import com.example.ui.dialogs.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.LobbyDialogType
import com.example.ui.viewmodel.LobbyUiState
import kotlinx.coroutines.launch

@Composable
fun LobbyScreen(
    uiState: LobbyUiState,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleVibration: () -> Unit = {},
    onOpenDialog: (LobbyDialogType) -> Unit,
    onDismissDialog: () -> Unit,
    onStartGame: () -> Unit,
    onStartChallengeMode: () -> Unit = {},
    onExitGame: () -> Unit,
    onRedeemCode: (String) -> Unit,
    onSelectGun: (Int) -> Unit,
    onEquipWeapon: (GunType) -> Unit = {},
    onSelectEvoGun: (Int) -> Unit,
    onClearNotificationBadge: () -> Unit,
    onFireWeapon: () -> Unit,
    onReloadWeapon: () -> Unit,
    onDashWeapon: () -> Unit,
    onJoystickMove: (angle: Float, intensity: Float) -> Unit,
    onStartNextLevel: () -> Unit = {},
    onRestartLevel: () -> Unit = {},
    onTogglePause: () -> Unit = {},
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onStartCustomMatch: () -> Unit,
    onUpdateSensitivity: (Float) -> Unit,
    onResetSensitivity: () -> Unit,
    onOpenCustomHud: (slot: Int) -> Unit,
    onSelectHudSlot: (Int) -> Unit,
    onUpdateVisibility: (Int) -> Unit,
    onUpdateSize: (Int) -> Unit,
    onUpdateControlPos: (String, Float, Float) -> Unit,
    onResetHudDefault: () -> Unit,
    onCloseCustomHud: () -> Unit,
    onDismissError: () -> Unit = {}
) {
    if (uiState.isCustomHudEditorOpen) {
        CustomHudEditorScreen(
            uiState = uiState,
            onSelectHudSlot = onSelectHudSlot,
            onUpdateVisibility = onUpdateVisibility,
            onUpdateSize = onUpdateSize,
            onUpdateControlPos = onUpdateControlPos,
            onResetDefault = onResetHudDefault,
            onSaveAndExit = onCloseCustomHud,
            onExit = onCloseCustomHud
        )
        return
    }

    if (uiState.isPlayingGame) {
        LevelGameplayScreen(
            uiState = uiState,
            onFireWeapon = onFireWeapon,
            onReloadWeapon = onReloadWeapon,
            onDashWeapon = onDashWeapon,
            onJoystickMove = onJoystickMove,
            onStartNextLevel = onStartNextLevel,
            onRestartLevel = onRestartLevel,
            onExitToLobby = onExitGame,
            onTogglePause = onTogglePause
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lobby_root_screen")
    ) {
        ProceduralGridBackground(
            targetColor = uiState.screenBaseColor,
            heatLevel = 0f,
            gridSizeDp = 44f,
            subdivisions = 4,
            gridOpacity = 0.35f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP HEADER BAR
            LobbyTopHeader(
                currentLevel = uiState.currentLevel,
                isMusicOn = uiState.isMusicOn,
                isSfxOn = uiState.isSfxOn,
                isVibrationOn = uiState.isVibrationOn,
                onToggleMusic = onToggleMusic,
                onToggleSfx = onToggleSfx,
                onToggleVibration = onToggleVibration,
                onOpenSettings = { onOpenDialog(LobbyDialogType.SETTINGS) }
            )

            // 2. MAIN CENTER CONTENT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LobbyLeftSidebar(
                    unreadNotifications = uiState.unreadNotifications,
                    onOpenNotification = {
                        onClearNotificationBadge()
                        onOpenDialog(LobbyDialogType.NOTIFICATIONS)
                    },
                    onOpenShop = { onOpenDialog(LobbyDialogType.SHOP) },
                    onOpenEnterCode = { onOpenDialog(LobbyDialogType.ENTER_CODE) },
                    onOpenYoutube = { onOpenDialog(LobbyDialogType.YOUTUBE) },
                    onOpenDiscord = { onOpenDialog(LobbyDialogType.DISCORD) }
                )

                Spacer(modifier = Modifier.width(16.dp))

                // CENTER SLIDING MODE CAROUSEL (CUSTOM, LEVELS, CHALLENGES)
                ModeCardsCarousel(
                    currentLevel = uiState.currentLevel,
                    levelsClearedCount = uiState.levelsClearedCount,
                    highscore = uiState.highscore,
                    onStartGame = onStartGame,
                    onStartChallengeMode = onStartChallengeMode,
                    onOpenDialog = onOpenDialog,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            // 3. BOTTOM ROW
            LobbyBottomRow(
                selectedGunType = uiState.playerGunType,
                selectedGunIndex = uiState.selectedGunIndex,
                selectedEvoGunIndex = uiState.selectedEvoGunIndex,
                onOpenGuns = { onOpenDialog(LobbyDialogType.GUNS_SELECTOR) },
                onOpenEvoGuns = { onOpenDialog(LobbyDialogType.EVO_GUNS_SELECTOR) },
                onStartClick = onStartGame
            )
        }

        // Active Dialog Handler
        when (uiState.activeDialog) {
            LobbyDialogType.CUSTOM_ROOM_P2P -> CustomRoomDialog(
                roomCode = uiState.roomCode,
                isRoomConnected = uiState.isRoomConnected,
                connectedPlayerName = uiState.connectedPlayerName,
                onCreateRoom = onCreateRoom,
                onJoinRoom = onJoinRoom,
                onStartCustomMatch = onStartCustomMatch,
                onDismiss = onDismissDialog
            )
            LobbyDialogType.SHOP -> ShopScreen(
                gemsCount = uiState.gemsCount,
                coinsCount = uiState.coinsCount,
                onEquipWeapon = { onEquipWeapon(it) },
                onDismiss = onDismissDialog
            )
            LobbyDialogType.ENTER_CODE -> CodeRedeemDialog(
                message = uiState.codeRedeemMessage,
                onRedeem = onRedeemCode,
                onDismiss = onDismissDialog
            )
            LobbyDialogType.SETTINGS -> SettingsDialog(
                sensitivity = uiState.sensitivity,
                onUpdateSensitivity = onUpdateSensitivity,
                onResetSensitivity = onResetSensitivity,
                onOpenCustomHud = onOpenCustomHud,
                onDismiss = onDismissDialog
            )
            LobbyDialogType.GUNS_SELECTOR -> WeaponsArsenalScreen(
                selectedIndex = uiState.selectedGunIndex,
                equippedGunType = uiState.playerGunType,
                isMusicOn = uiState.isMusicOn,
                isVibrationOn = uiState.isVibrationOn,
                onToggleMusic = onToggleMusic,
                onToggleVibration = onToggleVibration,
                onSelectWeapon = { onSelectGun(it) },
                onEquipWeapon = { onEquipWeapon(it) },
                onDismiss = onDismissDialog
            )
            LobbyDialogType.EVO_GUNS_SELECTOR -> EvoGunsScreen(
                onDismiss = onDismissDialog
            )
            LobbyDialogType.NOTIFICATIONS -> SimpleInfoDialog(
                title = "NOTIFICATIONS",
                message = "Daily Login Reward Available!\nClaim 100 Free Gems in the Shop.",
                onDismiss = onDismissDialog
            )
            LobbyDialogType.YOUTUBE -> SimpleInfoDialog(
                title = "YOUTUBE CHANNEL",
                message = "Subscribe to our Official Channel for game tips & promo codes!",
                onDismiss = onDismissDialog
            )
            LobbyDialogType.DISCORD -> SimpleInfoDialog(
                title = "DISCORD COMMUNITY",
                message = "Join 50,000+ players on Discord for tournaments & custom rooms!",
                onDismiss = onDismissDialog
            )
            LobbyDialogType.CUSTOM_MATCH -> SimpleInfoDialog(
                title = "CUSTOM MATCH",
                message = "Create custom rooms with friends & custom gun loadouts!",
                onDismiss = onDismissDialog
            )
            LobbyDialogType.CHALLENGES_MODE -> SimpleInfoDialog(
                title = "CHALLENGES MODE",
                message = "Current Highscore: ${uiState.highscore}\nSurvival wave challenge starting soon!",
                onDismiss = onDismissDialog
            )
            LobbyDialogType.LEVEL_PREVIEW -> SimpleInfoDialog(
                title = "LEVEL 100",
                message = "Target Elimination Mission\nRewards: 50 Gems, 250 XP",
                onDismiss = onDismissDialog
            )
            null -> {}
        }

        // Global Error Dialog Handler (Screenshot 1 Match)
        if (uiState.errorMessage != null) {
            ErrorDialog(
                errorMessage = uiState.errorMessage,
                onDismiss = onDismissError
            )
        }
    }
}

// ---------------------------------------------------------------------------
// TOP HEADER COMPONENT
// ---------------------------------------------------------------------------
@Composable
private fun LobbyTopHeader(
    currentLevel: Int,
    isMusicOn: Boolean,
    isSfxOn: Boolean,
    isVibrationOn: Boolean = true,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleVibration: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(190.dp)
                .height(42.dp)
                .background(
                    Brush.horizontalGradient(listOf(LevelBadgeBgStart, LevelBadgeBgEnd)),
                    shape = ParallelogramShape(skewWidth = 20f)
                )
                .border(
                    2.dp,
                    Brush.horizontalGradient(listOf(LevelBadgeBorder, LevelBadgeBorder.copy(alpha = 0.5f))),
                    shape = ParallelogramShape(skewWidth = 20f)
                )
                .testTag("level_badge"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "LEVEL $currentLevel",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 22.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black
                ),
                color = LevelTextGold
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopSquareActionButton(
                icon = if (isMusicOn) Icons.Default.MusicNote else Icons.Default.MusicOff,
                testTag = "music_toggle_button",
                onClick = onToggleMusic
            )
            TopSquareActionButton(
                icon = if (isSfxOn) Icons.Default.GraphicEq else Icons.Default.VolumeOff,
                testTag = "sfx_toggle_button",
                onClick = onToggleSfx
            )
            TopSquareActionButton(
                icon = if (isVibrationOn) Icons.Default.Vibration else Icons.Default.Smartphone,
                testTag = "vibration_toggle_button",
                onClick = onToggleVibration
            )
            TopSquareActionButton(
                icon = Icons.Default.Settings,
                testTag = "settings_button",
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun TopSquareActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .shadow(4.dp, RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF135061), Color(0xFF09313D))),
                shape = RoundedCornerShape(10.dp)
            )
            .border(1.5.dp, LevelBadgeBorder.copy(alpha = 0.7f), shape = RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// LEFT SIDEBAR MENU
// ---------------------------------------------------------------------------
@Composable
private fun LobbyLeftSidebar(
    unreadNotifications: Int,
    onOpenNotification: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenEnterCode: () -> Unit,
    onOpenYoutube: () -> Unit,
    onOpenDiscord: () -> Unit
) {
    Box(
        modifier = Modifier
            .wrapContentWidth()
            .fillMaxHeight()
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .background(Color(0x88082A34), RoundedCornerShape(14.dp))
            .border(1.dp, CardPanelBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Notification (No red dot, no number 1)
            SidebarMenuButton(
                icon = {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                },
                label = "Notification",
                bgGradient = listOf(Color(0xFF1E88E5), Color(0xFF1565C0)),
                testTag = "notification_button",
                onClick = onOpenNotification
            )

            // 2. Shop (Cart icon only)
            SidebarMenuButton(
                icon = {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                },
                label = "Shop",
                bgGradient = listOf(ShopGradientStart, ShopGradientEnd),
                testTag = "shop_button",
                onClick = onOpenShop
            )

            // 3. Enter Code (Key icon only)
            SidebarMenuButton(
                icon = {
                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                },
                label = "ENTER CODE",
                bgGradient = listOf(CodeGradientStart, CodeGradientEnd),
                testTag = "enter_code_button",
                onClick = onOpenEnterCode
            )

            // 4. YouTube
            SidebarMenuButton(
                icon = {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                },
                label = "",
                bgGradient = listOf(YoutubeRed, Color(0xFFB71C1C)),
                testTag = "youtube_button",
                onClick = onOpenYoutube
            )

            // 5. Discord
            SidebarMenuButton(
                icon = {
                    Icon(Icons.Default.SportsEsports, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                },
                label = "",
                bgGradient = listOf(DiscordPurple, Color(0xFF3F51B5)),
                testTag = "discord_button",
                onClick = onOpenDiscord
            )
        }
    }
}

@Composable
private fun SidebarMenuButton(
    icon: @Composable () -> Unit,
    label: String,
    bgGradient: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(70.dp)
            .height(36.dp)
            .shadow(4.dp, RoundedCornerShape(8.dp))
            .background(Brush.verticalGradient(bgGradient), RoundedCornerShape(8.dp))
            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            if (label.isNotEmpty()) {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    maxLines = 1
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// CENTER MODE CARDS CAROUSEL (SLIDING PAGER WITH 3D POP ANIMATIONS)
// EXACT MATCH FOR USER VIDEO (VID_20261031_123512_1: SANDBOX, CLASSIC, HARDCORE, CHALLENGE, ARMS RACE)
// ---------------------------------------------------------------------------
data class GameModeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val buttonGradients: List<Color>,
    val buttonIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.PlayArrow,
    val isLocked: Boolean = false,
    val testTag: String,
    val onPlay: () -> Unit
)

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + fraction * (stop - start)
}

@Composable
fun ModeCardsCarousel(
    currentLevel: Int,
    levelsClearedCount: Int = 0,
    highscore: Int,
    onStartGame: () -> Unit,
    onStartChallengeMode: () -> Unit = {},
    onOpenDialog: (LobbyDialogType) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    // Exactly 3 requested modes: CUSTOM, LEVELS, CHALLENGES
    val gameModes = remember(currentLevel, levelsClearedCount, highscore) {
        listOf(
            GameModeItem(
                id = "custom",
                title = "CUSTOM",
                subtitle = "MULTIPLAYER & P2P",
                accentColor = Color(0xFF00E5FF),
                buttonGradients = listOf(Color(0xFF00E5FF), Color(0xFF0091EA)),
                testTag = "custom_play_button",
                onPlay = {
                    SoundManager.playReload()
                    onOpenDialog(LobbyDialogType.CUSTOM_ROOM_P2P)
                }
            ),
            GameModeItem(
                id = "levels",
                title = "LEVELS",
                subtitle = if (levelsClearedCount > 0) "LEVEL $currentLevel • $levelsClearedCount CLEARED" else "LEVEL $currentLevel • READY TO CLEAR",
                accentColor = Color(0xFF00E676),
                buttonGradients = listOf(LevelsGreenStart, LevelsGreenMid, LevelsGreenEnd),
                testTag = "levels_play_button",
                onPlay = {
                    SoundManager.playReload()
                    onStartGame()
                }
            ),
            GameModeItem(
                id = "challenges",
                title = "CHALLENGES",
                subtitle = "SURVIVAL WAVES & RAIDS",
                accentColor = Color(0xFFFF5252),
                buttonGradients = listOf(Color(0xFFFF5252), Color(0xFFD50000)),
                testTag = "challenges_play_button",
                onPlay = {
                    SoundManager.playReload()
                    onStartChallengeMode()
                }
            )
        )
    }

    // Default focused on index 1 ("LEVELS"), with CUSTOM on left and CHALLENGES on right
    val pagerState = rememberPagerState(
        initialPage = 1,
        pageCount = { gameModes.size }
    )

    // Dash sound effect when swiping between mode cards
    LaunchedEffect(pagerState.currentPage) {
        SoundManager.playDash()
    }

    BoxWithConstraints(
        modifier = modifier.testTag("mode_cards_carousel"),
        contentAlignment = Alignment.Center
    ) {
        val cardWidth = 240.dp
        val horizontalPadding = ((maxWidth - cardWidth) / 2).coerceAtLeast(16.dp)

        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fixed(cardWidth),
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            pageSpacing = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
        ) { pageIndex: Int ->
            val item: GameModeItem = gameModes[pageIndex]

            // Fluid scale and alpha transition based on offset from center
            val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
            val absOffset = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
            val scale = lerpFloat(1.05f, 0.85f, absOffset)
            val alpha = lerpFloat(1.0f, 0.65f, absOffset)
            val isCentered = absOffset < 0.25f

            Box(
                modifier = Modifier
                    .width(cardWidth)
                    .height(175.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .shadow(if (isCentered) 14.dp else 4.dp, RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (isCentered) Color(0xF20A3847) else Color(0xCC06232D),
                                if (isCentered) Color(0xF5041F28) else Color(0xDD03161C)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .border(
                        width = if (isCentered) 2.dp else 1.dp,
                        brush = if (isCentered) {
                            Brush.horizontalGradient(listOf(item.accentColor, item.accentColor.copy(alpha = 0.6f)))
                        } else {
                            Brush.horizontalGradient(listOf(CardPanelBorder.copy(alpha = 0.4f), CardPanelBorder.copy(alpha = 0.2f)))
                        },
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        if (!isCentered) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pageIndex)
                            }
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("${item.id}_mode_card"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Title Header
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 24.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black,
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.85f),
                                blurRadius = 6f
                            )
                        ),
                        color = Color.White
                    )

                    // 2. Subtitle Status Pill
                    Box(
                        modifier = Modifier
                            .background(Color(0xDD02141A), RoundedCornerShape(10.dp))
                            .border(1.dp, item.accentColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.subtitle,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic
                        )
                    }

                    // 3. Animated Beveled Play Button (Exact Match for 1793370421665.png with Outlined Triangle & Pulse Animation)
                    AnimatedBevelPlayButton(
                        gradients = item.buttonGradients,
                        accentColor = item.accentColor,
                        testTag = item.testTag,
                        onClick = item.onPlay
                    )
                }
            }
        }
    }
}

// Backward compatibility helpers
@Composable
private fun ModeCardCustom(onPlayClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .height(180.dp)
            .background(CardPanelBg, RoundedCornerShape(16.dp))
            .border(1.dp, CardPanelBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("custom_card"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Text(
                text = "CUSTOM",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                color = Color.White
            )

            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(38.dp)
                    .shadow(6.dp, HexagonShape(cornerCut = 12f))
                    .background(
                        Brush.horizontalGradient(listOf(CustomBlueStart, CustomBlueEnd)),
                        shape = HexagonShape(cornerCut = 12f)
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.8f), shape = HexagonShape(cornerCut = 12f))
                    .clickable { onPlayClick() }
                    .testTag("custom_play_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Play Custom",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ModeCardLevels(
    currentLevel: Int,
    onPlayClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(220.dp)
            .height(210.dp)
            .shadow(10.dp, RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xE60A3847), Color(0xE605222C))),
                RoundedCornerShape(20.dp)
            )
            .border(2.dp, CardFeaturedBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
            .testTag("levels_featured_card"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Text(
                text = "LEVELS",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 26.sp),
                color = Color.White
            )

            Box(
                modifier = Modifier
                    .background(Color(0xCC031922), CircleShape)
                    .border(1.dp, Color(0x6600E5FF), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "CURRENT LEVEL: $currentLevel",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
            }

            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(48.dp)
                    .shadow(12.dp, HexagonShape(cornerCut = 16f))
                    .background(
                        Brush.horizontalGradient(listOf(LevelsGreenStart, LevelsGreenMid, LevelsGreenEnd)),
                        shape = HexagonShape(cornerCut = 16f)
                    )
                    .border(2.dp, Color.White, shape = HexagonShape(cornerCut = 16f))
                    .clickable { onPlayClick() }
                    .testTag("levels_play_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Play Level",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun ModeCardChallenges(
    highscore: Int,
    onPlayClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .height(180.dp)
            .background(CardPanelBg, RoundedCornerShape(16.dp))
            .border(1.dp, CardPanelBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("challenges_card"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "CHALLENGES",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 18.sp),
                    color = Color.White
                )
                Text(
                    text = "HIGHSCORE: %,d".format(java.util.Locale.US, highscore),
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic
                )
            }

            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(38.dp)
                    .shadow(6.dp, HexagonShape(cornerCut = 12f))
                    .background(
                        Brush.horizontalGradient(listOf(ChallengesRedStart, ChallengesRedEnd)),
                        shape = HexagonShape(cornerCut = 12f)
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.8f), shape = HexagonShape(cornerCut = 12f))
                    .clickable { onPlayClick() }
                    .testTag("challenges_play_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Play Challenges",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// BOTTOM ROW
// ---------------------------------------------------------------------------
@Composable
private fun LobbyBottomRow(
    selectedGunType: GunType,
    selectedGunIndex: Int,
    selectedEvoGunIndex: Int,
    onOpenGuns: () -> Unit,
    onOpenEvoGuns: () -> Unit,
    onStartClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            WeaponSelectorItem(
                label = "GUNS",
                isEvo = false,
                gunType = selectedGunType,
                testTag = "guns_button",
                onClick = onOpenGuns
            )

            WeaponSelectorItem(
                label = "EVO GUNS",
                isEvo = true,
                gunType = null,
                testTag = "evo_guns_button",
                onClick = onOpenEvoGuns
            )
        }

        AnimatedStartButton(onClick = onStartClick)
    }
}

// ---------------------------------------------------------------------------
// ANIMATED BEVEL PLAY BUTTON (EXACT MATCH FOR 1793373942494.png & 1793370421665.png)
// Features: Outlined white play icon triangle, glowing bevel border, live pulsing animation
// ---------------------------------------------------------------------------
@Composable
private fun AnimatedBevelPlayButton(
    gradients: List<Color>,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "play_button_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .width(115.dp)
            .height(46.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .shadow(10.dp, HexagonShape(cornerCut = 14f))
            .background(
                Brush.horizontalGradient(gradients),
                shape = HexagonShape(cornerCut = 14f)
            )
            .border(2.dp, Color.White, shape = HexagonShape(cornerCut = 14f))
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        // Outlined Play Triangle Icon Canvas (exact match for 1793370421665.png)
        Canvas(modifier = Modifier.size(width = 28.dp, height = 28.dp)) {
            val w = size.width
            val h = size.height
            val trianglePath = Path().apply {
                moveTo(w * 0.36f, h * 0.22f)
                lineTo(w * 0.74f, h * 0.50f)
                lineTo(w * 0.36f, h * 0.78f)
                close()
            }
            drawPath(
                path = trianglePath,
                color = Color.White,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 3.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            )
        }
    }
}

// ---------------------------------------------------------------------------
// ANIMATED START BUTTON (EXACT MATCH FOR 1793370421665.png)
// Features: Golden-Orange bevel gradient, white bold italic START text, top-right sparkle star, live pulse
// ---------------------------------------------------------------------------
@Composable
private fun AnimatedStartButton(
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "start_button_anim")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "start_pulse"
    )

    Box(
        modifier = Modifier
            .width(170.dp)
            .height(56.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .shadow(16.dp, HexagonShape(cornerCut = 18f))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF176), StartOrangeStart, StartOrangeEnd)
                ),
                shape = HexagonShape(cornerCut = 18f)
            )
            .border(2.5.dp, Color.White, shape = HexagonShape(cornerCut = 18f))
            .clickable { onClick() }
            .testTag("start_button"),
        contentAlignment = Alignment.Center
    ) {
        // Sparkling 4-point star on top-right corner
        Canvas(modifier = Modifier.fillMaxSize()) {
            val starCenter = Offset(size.width * 0.90f, size.height * 0.20f)
            val starRadius = 8f
            val starPath = Path().apply {
                moveTo(starCenter.x, starCenter.y - starRadius)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x + starRadius, starCenter.y)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x, starCenter.y + starRadius)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x - starRadius, starCenter.y)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x, starCenter.y - starRadius)
                close()
            }
            drawPath(starPath, color = Color.White)
            drawCircle(color = Color.White.copy(alpha = 0.5f), radius = 12f, center = starCenter)
        }

        Text(
            text = "START",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 29.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Black,
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.6f),
                    blurRadius = 4f
                )
            ),
            color = Color.White
        )
    }
}

@Composable
private fun WeaponSelectorItem(
    label: String,
    isEvo: Boolean,
    gunType: GunType?,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .width(110.dp)
                .height(50.dp),
            contentAlignment = Alignment.Center
        ) {
            if (gunType != null) {
                RenderRealisticGunModel(
                    gunType = gunType,
                    isPlayer = true,
                    isFiring = false
                )
            } else {
                Text(
                    text = "?",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Box(
            modifier = Modifier
                .width(110.dp)
                .height(28.dp)
                .background(
                    Brush.horizontalGradient(listOf(CodeGradientStart, CodeGradientEnd)),
                    shape = TrapezoidPillShape(sideCut = 10f)
                )
                .border(1.dp, LevelBadgeBorder, shape = TrapezoidPillShape(sideCut = 10f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic
            )
        }
    }
}
