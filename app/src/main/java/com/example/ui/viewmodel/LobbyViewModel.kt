package com.example.ui.viewmodel

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticManager
import com.example.audio.LobbyMusicManager
import com.example.audio.SoundManager
import com.example.game.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.*
import kotlin.random.Random

data class HudControlConfig(
    val xRatio: Float,
    val yRatio: Float,
    val sizePercent: Int = 100,      // 50..160%
    val visibilityPercent: Int = 100 // 20..100%
)

data class CustomHudProfile(
    val joystick: HudControlConfig = HudControlConfig(xRatio = 0.14f, yRatio = 0.76f, sizePercent = 80, visibilityPercent = 100),
    val fireButton: HudControlConfig = HudControlConfig(xRatio = 0.88f, yRatio = 0.80f, sizePercent = 100, visibilityPercent = 100),
    val dashButton: HudControlConfig = HudControlConfig(xRatio = 0.78f, yRatio = 0.60f, sizePercent = 100, visibilityPercent = 100),
    val reloadButton: HudControlConfig = HudControlConfig(xRatio = 0.76f, yRatio = 0.88f, sizePercent = 100, visibilityPercent = 100),
    val topHealths: HudControlConfig = HudControlConfig(xRatio = 0.50f, yRatio = 0.08f, sizePercent = 100, visibilityPercent = 100)
) {
    // Backward compatibility helper properties
    val joystickXRatio: Float get() = joystick.xRatio
    val joystickYRatio: Float get() = joystick.yRatio
    val fireXRatio: Float get() = fireButton.xRatio
    val fireYRatio: Float get() = fireButton.yRatio
    val dashXRatio: Float get() = dashButton.xRatio
    val dashYRatio: Float get() = dashButton.yRatio
    val reloadXRatio: Float get() = reloadButton.xRatio
    val reloadYRatio: Float get() = reloadButton.yRatio
    val sizePercent: Int get() = fireButton.sizePercent
    val visibilityPercent: Int get() = fireButton.visibilityPercent

    fun getControl(name: String): HudControlConfig {
        return when (name.uppercase()) {
            "JOYSTICK" -> joystick
            "FIRE" -> fireButton
            "DASH" -> dashButton
            "RELOAD" -> reloadButton
            "HEALTH", "TOP_HEALTHS", "HEALTHS" -> topHealths
            else -> joystick
        }
    }

    fun updateControl(name: String, transform: (HudControlConfig) -> HudControlConfig): CustomHudProfile {
        return when (name.uppercase()) {
            "JOYSTICK" -> copy(joystick = transform(joystick))
            "FIRE" -> copy(fireButton = transform(fireButton))
            "DASH" -> copy(dashButton = transform(dashButton))
            "RELOAD" -> copy(reloadButton = transform(reloadButton))
            "HEALTH", "TOP_HEALTHS", "HEALTHS" -> copy(topHealths = transform(topHealths))
            else -> this
        }
    }
}

data class LobbyUiState(
    val currentLevel: Int = 1,
    val highscore: Int = 12000,
    val gemsCount: Int = 450,
    val coinsCount: Int = 278,
    val unreadNotifications: Int = 1,
    val isMusicOn: Boolean = true,
    val isSfxOn: Boolean = true,
    val isVibrationOn: Boolean = true,
    val selectedGunIndex: Int = 0,
    val selectedEvoGunIndex: Int = 0,
    // Active Screen & Dialogs
    val activeDialog: LobbyDialogType? = null,
    val isPlayingGame: Boolean = false,
    val isPaused: Boolean = false,
    val isNextLevelDialog: Boolean = false,
    val isGameOverDialog: Boolean = false,
    val codeRedeemMessage: String? = null,
    val errorMessage: String? = null,
    // Custom P2P Room State
    val roomCode: String = "",
    val isRoomConnected: Boolean = false,
    val connectedPlayerName: String? = null,
    // Settings & Sensitivity (1..100)
    val sensitivity: Float = 50.0f,
    // Custom HUD Profiles & Editor State
    val activeHudSlot: Int = 1,
    val hud1Profile: CustomHudProfile = CustomHudProfile(),
    val hud2Profile: CustomHudProfile = CustomHudProfile(),
    val isCustomHudEditorOpen: Boolean = false,
    val selectedEditorControl: String = "JOYSTICK",
    // Dynamic Procedural Background Engine state & Variant
    val screenBaseColor: Color = Color(0xFF0B6A78),
    val gridStyleVariant: Int = kotlin.random.Random.nextInt(4),
    val heatLevel: Float = 0f,
    // Screen Shake Offset
    val shakeOffsetX: Float = 0f,
    val shakeOffsetY: Float = 0f,
    // Core Gameplay 360° Movement & Entity Physics State
    val playerX: Float = 0.18f,
    val playerY: Float = 0.50f,
    val playerVx: Float = 0f,
    val playerVy: Float = 0f,
    val gunAngleDegree: Float = 0f,
    val playerHp: Int = 200,
    val maxPlayerHp: Int = 200,
    val ammoCount: Int = 8,
    val maxAmmoCount: Int = 8,
    val reserveMagazines: Int = 5,
    val maxReserveMagazines: Int = 5,
    val isReloading: Boolean = false,
    val reloadProgress: Float = 0f,
    val isFullSupplyReloading: Boolean = false,
    val supplyReloadProgress: Float = 0f,
    val supplyReloadSecondsRemaining: Float = 0f,
    val playerGunRecoilOffset: Float = 0f,
    val comboMultiplier: Int = 1,
    val hitBadgeText: String? = null,
    val isFiring: Boolean = false,
    val playerGunType: GunType = GunType.PISTOL_DESERT,
    // Dynamic Level Layout, Entities, Projectiles, and Particles
    val levelConfig: LevelConfig = LevelRepository.getLevel(1),
    val activeBoxes: List<GameBox> = emptyList(),
    val boxEffects: List<BoxEffectAnim> = emptyList(),
    val activeBots: List<GameEntity> = emptyList(),
    val bullets: List<GameBullet> = emptyList(),
    val particles: List<GameParticle> = emptyList(),
    val damageFlashAlpha: Float = 0f,
    // Dash Energy Meter (0..100f, min 10 required to start dash)
    val dashEnergy: Float = 100f,
    val isDashActive: Boolean = false,
    val dashActiveTicksLeft: Int = 0,
    val dashCooldownTicksLeft: Int = 0,
    val levelsClearedCount: Int = 0,
    val currentBotDifficulty: String = "EASY",
    // Campaign Levels (1..25) vs Challenge Mode (Endless Survival Waves)
    val isChallengeMode: Boolean = false,
    val challengeWave: Int = 1,
    // Last Enemy Lethal Shot Slow-Motion Kill-Cam VFX
    val isSlowMotionVictory: Boolean = false,
    val slowMotionProgress: Float = 0f,
    val slowMotionTargetX: Float = 0.5f,
    val slowMotionTargetY: Float = 0.5f
) {
    val totalEnemyHp: Int
        get() = activeBots.sumOf { it.hp }

    val maxTotalEnemyHp: Int
        get() = activeBots.sumOf { it.maxHp }.coerceAtLeast(1)

    val dashActiveSeconds: Float
        get() = (dashActiveTicksLeft * 0.016f).coerceAtLeast(0f)

    val dashCooldownSeconds: Int
        get() = kotlin.math.ceil(dashCooldownTicksLeft * 0.016f).toInt()
}

enum class LobbyDialogType {
    SHOP,
    ENTER_CODE,
    NOTIFICATIONS,
    SETTINGS,
    YOUTUBE,
    DISCORD,
    GUNS_SELECTOR,
    EVO_GUNS_SELECTOR,
    LEVEL_PREVIEW,
    CUSTOM_MATCH,
    CHALLENGES_MODE,
    CUSTOM_ROOM_P2P
}

class LobbyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LobbyUiState())
    val uiState: StateFlow<LobbyUiState> = _uiState.asStateFlow()

    private var nextBulletId = 1L
    private var nextParticleId = 1L
    private var botAiTickCounter = 0
    private var slowMotionTicksRemaining = 0

    init {
        SoundManager.isSfxEnabled = _uiState.value.isSfxOn
        HapticManager.isVibrationEnabled = _uiState.value.isVibrationOn
        LobbyMusicManager.setMusicEnabled(_uiState.value.isMusicOn)
        // Immediately start random track when game opens in lobby
        LobbyMusicManager.onEnterLobby(forceSwitchTrack = false)

        loadLevel(1)

        // Real-Time High-Performance Gameplay Physics Loop (60 FPS ~ 16ms)
        viewModelScope.launch {
            while (true) {
                delay(16)
                if (_uiState.value.isPlayingGame && !_uiState.value.isPaused) {
                    tickGameplayEngine()
                }
            }
        }
    }

    private fun loadLevel(levelNum: Int) {
        val cfg = LevelRepository.getLevel(levelNum)
        val rawGun = _uiState.value.playerGunType
        val pGun = if (rawGun.isMelee) GunType.PISTOL_DESERT else rawGun
        val maxHp = when {
            pGun.isHelicopter -> 500
            pGun.isUzi -> 400
            else -> 200
        }
        slowMotionTicksRemaining = 0
        // Assign distinct bot personalities & waypoints (supporting dual helicopters)
        var heliCount = 0
        val personalizedBots = cfg.botConfigs.mapIndexed { idx, bot ->
            val isHeli = bot.gunType.isHelicopter
            val heliIdx = if (isHeli) heliCount++ else 0
            bot.copy(
                personalityType = idx % 3,
                ammo = bot.gunType.ammoCapacity,
                maxAmmo = bot.gunType.ammoCapacity,
                isReloading = false,
                reloadTicksLeft = 0,
                targetWaypointX = if (isHeli) (if (heliIdx == 0) 0.16f else 0.84f) else if (idx % 2 == 0) 0.74f else 0.82f,
                targetWaypointY = if (isHeli) (if (heliIdx == 0) 0.12f else 0.22f) else if (idx == 0) 0.34f else if (idx == 1) 0.72f else 0.54f,
                nextDecisionTick = idx * 19,
                gunRecoilOffset = 0f
            )
        }
        _uiState.update { state ->
            state.copy(
                currentLevel = levelNum,
                isChallengeMode = false,
                isSlowMotionVictory = false,
                slowMotionProgress = 0f,
                levelConfig = cfg,
                activeBoxes = cfg.boxes.map { it.copy() },
                boxEffects = emptyList(),
                activeBots = personalizedBots,
                bullets = emptyList(),
                particles = emptyList(),
                playerX = 0.18f,
                playerY = 0.50f,
                playerVx = 0f,
                playerVy = 0f,
                gunAngleDegree = 0f,
                playerHp = maxHp,
                maxPlayerHp = maxHp,
                playerGunType = pGun,
                ammoCount = pGun.ammoCapacity,
                maxAmmoCount = pGun.ammoCapacity,
                reserveMagazines = 5,
                maxReserveMagazines = 5,
                isFullSupplyReloading = false,
                supplyReloadProgress = 0f,
                supplyReloadSecondsRemaining = 0f,
                isReloading = false,
                reloadProgress = 0f,
                playerGunRecoilOffset = 0f,
                heatLevel = 0f,
                shakeOffsetX = 0f,
                shakeOffsetY = 0f,
                isNextLevelDialog = false,
                isGameOverDialog = false,
                damageFlashAlpha = 0f,
                hitBadgeText = null
            )
        }
    }

    private fun loadChallengeWave(waveNum: Int) {
        val cfg = LevelRepository.getChallengeWave(waveNum)
        val rawGun = _uiState.value.playerGunType
        val pGun = if (rawGun.isMelee) GunType.PISTOL_DESERT else rawGun
        val maxHp = when {
            pGun.isHelicopter -> 500
            pGun.isUzi -> 400
            else -> 200
        }
        slowMotionTicksRemaining = 0
        var heliCount = 0
        val personalizedBots = cfg.botConfigs.mapIndexed { idx, bot ->
            val isHeli = bot.gunType.isHelicopter
            val heliIdx = if (isHeli) heliCount++ else 0
            bot.copy(
                personalityType = idx % 3,
                ammo = bot.gunType.ammoCapacity,
                maxAmmo = bot.gunType.ammoCapacity,
                isReloading = false,
                reloadTicksLeft = 0,
                targetWaypointX = if (isHeli) (if (heliIdx == 0) 0.16f else 0.84f) else if (idx % 2 == 0) 0.74f else 0.82f,
                targetWaypointY = if (isHeli) (if (heliIdx == 0) 0.12f else 0.22f) else if (idx == 0) 0.34f else if (idx == 1) 0.72f else 0.54f,
                nextDecisionTick = idx * 19,
                gunRecoilOffset = 0f
            )
        }
        _uiState.update { state ->
            state.copy(
                challengeWave = waveNum,
                isChallengeMode = true,
                isSlowMotionVictory = false,
                slowMotionProgress = 0f,
                levelConfig = cfg,
                activeBoxes = cfg.boxes.map { it.copy() },
                boxEffects = emptyList(),
                activeBots = personalizedBots,
                bullets = emptyList(),
                particles = emptyList(),
                playerX = 0.18f,
                playerY = 0.50f,
                playerVx = 0f,
                playerVy = 0f,
                gunAngleDegree = 0f,
                playerHp = maxHp,
                maxPlayerHp = maxHp,
                playerGunType = pGun,
                ammoCount = pGun.ammoCapacity,
                maxAmmoCount = pGun.ammoCapacity,
                reserveMagazines = 5,
                maxReserveMagazines = 5,
                isFullSupplyReloading = false,
                supplyReloadProgress = 0f,
                supplyReloadSecondsRemaining = 0f,
                isReloading = false,
                reloadProgress = 0f,
                playerGunRecoilOffset = 0f,
                heatLevel = 0f,
                shakeOffsetX = 0f,
                shakeOffsetY = 0f,
                isNextLevelDialog = false,
                isGameOverDialog = false,
                damageFlashAlpha = 0f,
                hitBadgeText = null
            )
        }
    }

    // -------------------------------------------------------------------------
    // REAL-TIME PHYSICS ENGINE & BOT AI (60 FPS)
    // -------------------------------------------------------------------------
    private fun tickGameplayEngine() {
        runCatching {
            botAiTickCounter++
            val state = _uiState.value

            // 1. Update Player 360° Position via Velocity
            var px = state.playerX + state.playerVx
            var py = state.playerY + state.playerVy
            val friction = 0.88f
            var pvx = state.playerVx * friction
            var pvy = state.playerVy * friction

            // INVISIBLE WALL BOUNDARY: Clamps player strictly inside visible screen arena
            if (px < 0.08f) { px = 0.08f; pvx = 0f }
            if (px > 0.90f) { px = 0.90f; pvx = 0f }
            if (py < 0.14f) { py = 0.14f; pvy = 0f }
            if (py > 0.84f) { py = 0.84f; pvy = 0f }

            // Collision with active solid boxes
            state.activeBoxes.filter { !it.isDestroyed }.forEach { box ->
                val halfW = box.widthRatio / 2f + 0.04f
                val halfH = box.heightRatio / 2f + 0.05f
                if (abs(px - box.xRatio) < halfW && abs(py - box.yRatio) < halfH) {
                    if (abs(px - box.xRatio) > abs(py - box.yRatio)) {
                        px = if (px > box.xRatio) box.xRatio + halfW else box.xRatio - halfW
                        pvx = 0f
                    } else {
                        py = if (py > box.yRatio) box.yRatio + halfH else box.yRatio - halfH
                        pvy = 0f
                    }
                }
            }

            // 2. Dynamic Stamina Dash Energy Meter (0..100f, min 10 required to start)
            var newDashActive = state.isDashActive
            var newDashEnergy = state.dashEnergy

            if (newDashActive) {
                newDashEnergy = (newDashEnergy - 0.75f).coerceAtLeast(0f)
                if (newDashEnergy <= 0f) {
                    newDashActive = false
                }
            } else {
                newDashEnergy = (newDashEnergy + 0.40f).coerceAtMost(100f)
            }

            val newParticles = mutableListOf<GameParticle>()

            // Speed trail particles during active 5-second Dash boost
            if (newDashActive && botAiTickCounter % 3 == 0) {
                newParticles.add(
                    GameParticle(
                        id = nextParticleId++,
                        xRatio = px - pvx * 1.5f,
                        yRatio = py - pvy * 1.5f,
                        vx = (Random.nextFloat() - 0.5f) * 0.005f,
                        vy = (Random.nextFloat() - 0.5f) * 0.005f,
                        sizeDp = Random.nextFloat() * 6f + 7f,
                        colorHex = 0xAA00E5FF, // Cyan speed trail
                        alpha = 0.85f,
                        life = 0.45f,
                        maxLife = 0.45f,
                        isSmoke = false
                    )
                )
            }

            val newHeat = (state.heatLevel - 0.005f).coerceAtLeast(0f)
            val newFlash = (state.damageFlashAlpha - 0.05f).coerceAtLeast(0f)
            val newShakeX = state.shakeOffsetX * 0.82f
            val newShakeY = state.shakeOffsetY * 0.82f
            val newPlayerRecoil = state.playerGunRecoilOffset * 0.72f

            // 3. ADAPTIVE BOT AI ENGINE (3 Levels: Easy, Medium, Hard + Top Patrol Helicopter)
            val baseDifficulty = when {
                state.currentLevel <= 2 -> "EASY"
                state.currentLevel in 3..5 -> "MEDIUM"
                else -> "HARD"
            }

            val playerHpRatio = state.playerHp.toFloat() / state.maxPlayerHp.coerceAtLeast(1)
            val effectiveDifficulty = if (playerHpRatio < 0.45f && baseDifficulty == "HARD") {
                "MEDIUM"
            } else {
                baseDifficulty
            }

            val updatedBots = state.activeBots.mapIndexed { index, bot ->
                if (bot.hp <= 0) return@mapIndexed bot

                val isHeli = bot.gunType.isHelicopter
                val botHpRatio = bot.hp.toFloat() / bot.maxHp.coerceAtLeast(1)
                val isBotCritical = botHpRatio < 0.35f && !isHeli

                // Track player angle
                val targetAngleRad = atan2(py - bot.yRatio, px - bot.xRatio)
                val targetAngleDeg = Math.toDegrees(targetAngleRad.toDouble()).toFloat()

                // Smooth angle rotational tracking (using shortest-path delta)
                val newAngle = GunMovementController.computeSmoothAngle(
                    currentAngleDeg = bot.angleDegree,
                    targetAngleDeg = targetAngleDeg,
                    smoothingFactor = if (isHeli) 0.18f else 0.15f
                )

                var wx = bot.targetWaypointX
                var wy = bot.targetWaypointY
                var bx = bot.xRatio
                var by = bot.yRatio

                if (isHeli) {
                    // HELICOPTER TOP PATROL: "ye top me right se left, left se right chkkr kat ta rhe and user par fire krta rhe"
                    val heliList = state.activeBots.filter { it.gunType.isHelicopter }
                    val heliIdx = heliList.indexOfFirst { it.id == bot.id }.coerceAtLeast(0)
                    val patrolAltitude = if (heliIdx == 1) 0.22f else 0.12f
                    wy = patrolAltitude
                    val patrolSpeed = if (heliIdx == 1) 0.0048f else 0.0042f
                    val movingLeft = wx < 0.50f
                    if (movingLeft) {
                        bx -= patrolSpeed
                        if (bx <= 0.15f) {
                            bx = 0.15f
                            wx = 0.85f // switch to moving Right
                        }
                    } else {
                        bx += patrolSpeed
                        if (bx >= 0.85f) {
                            bx = 0.85f
                            wx = 0.15f // switch to moving Left
                        }
                    }
                    val phaseOffset = if (heliIdx == 1) 50 else 0
                    by = patrolAltitude + sin((botAiTickCounter + phaseOffset) * 0.08f) * 0.012f
                } else {
                    val waypointDecisionInterval = if (isBotCritical) 45 else 28
                    if ((botAiTickCounter + bot.id * 19) % waypointDecisionInterval == 0) {
                        if (isBotCritical) {
                            val fleeDirX = if (bot.xRatio > px) 1f else -1f
                            val fleeDirY = if (bot.yRatio > py) 1f else -1f
                            wx = (bot.xRatio + fleeDirX * (Random.nextFloat() * 0.25f + 0.15f)).coerceIn(0.14f, 0.88f)
                            wy = (bot.yRatio + fleeDirY * (Random.nextFloat() * 0.25f + 0.15f)).coerceIn(0.28f, 0.82f)
                        } else if (bot.personalityType % 2 == 0) {
                            val availableCovers = state.activeBoxes.filter { !it.isDestroyed && !it.isExplosive }
                            if (availableCovers.isNotEmpty()) {
                                val bestCover = availableCovers.minByOrNull { hypot(it.xRatio - bot.xRatio, it.yRatio - bot.yRatio) }!!
                                val dirX = bestCover.xRatio - px
                                val dirY = bestCover.yRatio - py
                                val dLen = hypot(dirX, dirY).coerceAtLeast(0.001f)
                                val normX = dirX / dLen
                                val normY = dirY / dLen
                                val isPeeking = (botAiTickCounter / 32) % 2 == 0
                                val peekSide = if (bot.id % 2 == 0) 1f else -1f
                                val peekDist = if (isPeeking) 0.07f else 0f
                                val coverDist = bestCover.widthRatio * 0.65f + 0.06f
                                wx = (bestCover.xRatio + normX * coverDist - normY * peekDist * peekSide).coerceIn(0.14f, 0.88f)
                                wy = (bestCover.yRatio + normY * coverDist + normX * peekDist * peekSide).coerceIn(0.28f, 0.82f)
                            } else {
                                wx = Random.nextFloat() * 0.65f + 0.18f
                                wy = Random.nextFloat() * 0.50f + 0.28f
                            }
                        } else {
                            val distToPlayer = hypot(px - bot.xRatio, py - bot.yRatio)
                            val strafeAngle = targetAngleRad + (if ((botAiTickCounter / 35) % 2 == 0) PI / 2 else -PI / 2)
                            val desiredDist = if (bot.gunType.isUzi) 0.30f else 0.40f
                            val strafeRadius = if (distToPlayer > desiredDist) 0.18f else 0.12f
                            wx = (px - cos(targetAngleRad) * desiredDist + cos(strafeAngle) * strafeRadius).toFloat().coerceIn(0.14f, 0.88f)
                            wy = (py - sin(targetAngleRad) * desiredDist + sin(strafeAngle) * strafeRadius).toFloat().coerceIn(0.28f, 0.82f)
                        }
                    }

                    val baseMoveSpeed = when {
                        isBotCritical -> 0.010f
                        effectiveDifficulty == "EASY" -> 0.012f
                        effectiveDifficulty == "MEDIUM" -> 0.018f
                        else -> 0.024f
                    }
                    val moveSpeedFactor = if (bot.isReloading) baseMoveSpeed * 1.3f else baseMoveSpeed
                    val bdx = (wx - bot.xRatio) * moveSpeedFactor
                    val bdy = (wy - bot.yRatio) * moveSpeedFactor

                    bx = (bot.xRatio + bdx).coerceIn(0.10f, 0.90f)
                    by = (bot.yRatio + bdy).coerceIn(0.26f, 0.84f)

                    // Collision with active solid boxes
                    state.activeBoxes.filter { !it.isDestroyed }.forEach { box ->
                        val halfW = box.widthRatio / 2f + 0.04f
                        val halfH = box.heightRatio / 2f + 0.05f
                        if (abs(bx - box.xRatio) < halfW && abs(by - box.yRatio) < halfH) {
                            bx = if (bx > box.xRatio) box.xRatio + halfW else box.xRatio - halfW
                            by = if (by > box.yRatio) box.yRatio + halfH else box.yRatio - halfH
                        }
                    }
                }

                // INVISIBLE OUTER WALL AROUND EVERY GUN (Sari guns ki bahri boundary ko invisible wall se cover kro)
                val minEntityDist = 0.24f
                val dxP = px - bx
                val dyP = py - by
                val distP = hypot(dxP, dyP)
                if (distP < minEntityDist && distP > 0.001f) {
                    val overlap = minEntityDist - distP
                    val nx = dxP / distP
                    val ny = dyP / distP
                    if (isHeli) {
                        // Helicopter stays in top lane, push player outside its invisible boundary wall
                        px = (px + nx * overlap).coerceIn(0.08f, 0.90f)
                        py = (py + ny * overlap).coerceIn(0.26f, 0.84f)
                    } else {
                        px = (px + nx * overlap * 0.55f).coerceIn(0.08f, 0.90f)
                        py = (py + ny * overlap * 0.55f).coerceIn(0.14f, 0.84f)
                        bx = (bx - nx * overlap * 0.55f).coerceIn(0.10f, 0.90f)
                        by = (by - ny * overlap * 0.55f).coerceIn(0.26f, 0.84f)
                    }
                }

                // Bot reload state handling
                var isRel = bot.isReloading
                var relTicks = bot.reloadTicksLeft
                var botAmmo = bot.ammo

                if (botAmmo <= 0 && !isRel) {
                    isRel = true
                    relTicks = if (bot.gunType.isUzi || bot.gunType.isHelicopter) 72 else Random.nextInt(55, 75)
                    SoundManager.playReload(bot.gunType)
                } else if (isRel) {
                    relTicks--
                    if (relTicks <= 0) {
                        isRel = false
                        botAmmo = bot.gunType.ammoCapacity
                    }
                }

                val cooldown = (bot.fireCooldownTicks - 1).coerceAtLeast(0)
                val recoilDecay = bot.gunRecoilOffset * 0.72f

                bot.copy(
                    xRatio = bx,
                    yRatio = by,
                    angleDegree = newAngle,
                    targetWaypointX = wx,
                    targetWaypointY = wy,
                    fireCooldownTicks = cooldown,
                    isReloading = isRel,
                    reloadTicksLeft = relTicks,
                    ammo = botAmmo,
                    gunRecoilOffset = recoilDecay
                )
            }.toMutableList()

            // Bot-to-Bot Solid Invisible Outer Wall Collision Pushback (No two guns can ever go under/over each other)
            for (i in 0 until updatedBots.size) {
                for (j in i + 1 until updatedBots.size) {
                    val b1 = updatedBots[i]
                    val b2 = updatedBots[j]
                    if (b1.hp <= 0 || b2.hp <= 0) continue
                    val dx = b1.xRatio - b2.xRatio
                    val dy = b1.yRatio - b2.yRatio
                    val dist = hypot(dx, dy)
                    val minDist = 0.24f
                    if (dist < minDist && dist > 0.001f) {
                        val overlap = minDist - dist
                        val nx = dx / dist
                        val ny = dy / dist
                        if (b1.gunType.isHelicopter) {
                            val new2X = (b2.xRatio - nx * overlap).coerceIn(0.10f, 0.90f)
                            val new2Y = (b2.yRatio - ny * overlap).coerceIn(0.26f, 0.84f)
                            updatedBots[j] = b2.copy(xRatio = new2X, yRatio = new2Y)
                        } else if (b2.gunType.isHelicopter) {
                            val new1X = (b1.xRatio + nx * overlap).coerceIn(0.10f, 0.90f)
                            val new1Y = (b1.yRatio + ny * overlap).coerceIn(0.26f, 0.84f)
                            updatedBots[i] = b1.copy(xRatio = new1X, yRatio = new1Y)
                        } else {
                            val new1X = (b1.xRatio + nx * overlap * 0.55f).coerceIn(0.10f, 0.90f)
                            val new1Y = (b1.yRatio + ny * overlap * 0.55f).coerceIn(0.26f, 0.84f)
                            val new2X = (b2.xRatio - nx * overlap * 0.55f).coerceIn(0.10f, 0.90f)
                            val new2Y = (b2.yRatio - ny * overlap * 0.55f).coerceIn(0.26f, 0.84f)
                            updatedBots[i] = b1.copy(xRatio = new1X, yRatio = new1Y)
                            updatedBots[j] = b2.copy(xRatio = new2X, yRatio = new2Y)
                        }
                    }
                }
            }

            // Bot Firing Projectiles
            val newBotBullets = mutableListOf<GameBullet>()

            updatedBots.forEachIndexed { index, bot ->
                if (bot.hp > 0 && !bot.isReloading && bot.ammo > 0 && bot.fireCooldownTicks <= 0) {
                    val botGun = bot.gunType
                    val rad = Math.toRadians(bot.angleDegree.toDouble())
                    val speed = botGun.bulletSpeed * (if (effectiveDifficulty == "HARD" || botGun.isHelicopter) 0.95f else 0.85f)

                    // Accuracy spread: Easy has wider spread; Hard has tighter spread
                    val aimError = when {
                        botGun.isHelicopter -> (Random.nextFloat() - 0.5f) * 0.04f
                        effectiveDifficulty == "EASY" -> (Random.nextFloat() - 0.5f) * 0.12f
                        effectiveDifficulty == "MEDIUM" -> (Random.nextFloat() - 0.5f) * 0.06f
                        else -> (Random.nextFloat() - 0.5f) * 0.02f
                    }
                    val finalShotRad = rad + aimError

                    // Spawn bot bullet (bouncesLeft = 0 so bullets dissipate on wall hit)
                    val bdx = (cos(finalShotRad) * speed).toFloat()
                    val bdy = (sin(finalShotRad) * speed).toFloat()
                    val botBulletDamage = when {
                        botGun.isHelicopter -> (botGun.damage * 0.45f).toInt().coerceAtLeast(10)
                        effectiveDifficulty == "EASY" -> (botGun.damage * 0.6f).toInt().coerceAtLeast(4)
                        effectiveDifficulty == "MEDIUM" -> (botGun.damage * 0.8f).toInt().coerceAtLeast(6)
                        else -> (botGun.damage * 1.0f).toInt().coerceAtLeast(8)
                    }

                    newBotBullets.add(
                        GameBullet(
                            id = nextBulletId++,
                            xRatio = bot.xRatio + (cos(finalShotRad) * 0.055f).toFloat(),
                            yRatio = bot.yRatio + (sin(finalShotRad) * 0.055f).toFloat(),
                            dx = bdx,
                            dy = bdy,
                            gunType = botGun,
                            isPlayerBullet = false,
                            damage = botBulletDamage,
                            bouncesLeft = 0,
                            colorHex = botGun.bulletColorHex
                        )
                    )

                    // Ejected shell casing from bot weapon
                    val casingAngle = finalShotRad - PI / 2 + (Random.nextFloat() - 0.5f) * 0.35f
                    newParticles.add(
                        GameParticle(
                            id = nextParticleId++,
                            xRatio = bot.xRatio,
                            yRatio = bot.yRatio,
                            vx = (cos(casingAngle) * 0.015f).toFloat(),
                            vy = (sin(casingAngle) * 0.015f).toFloat(),
                            sizeDp = 6f,
                            colorHex = botGun.bulletColorHex,
                            alpha = 1f,
                            life = 0.75f,
                            maxLife = 0.75f,
                            isShellCasing = true,
                            gunType = botGun
                        )
                    )

                    // Smoke puff at bot muzzle
                    newParticles.add(
                        GameParticle(
                            id = nextParticleId++,
                            xRatio = bot.xRatio + (cos(finalShotRad) * 0.055f).toFloat(),
                            yRatio = bot.yRatio + (sin(finalShotRad) * 0.055f).toFloat(),
                            vx = (cos(finalShotRad + PI) * 0.005f).toFloat(),
                            vy = (sin(finalShotRad + PI) * 0.005f).toFloat(),
                            sizeDp = 10f,
                            colorHex = 0x88FFA726,
                            alpha = 0.8f,
                            life = 0.8f,
                            maxLife = 0.8f,
                            isSmoke = true
                        )
                    )

                    // Sound
                    SoundManager.playGun(botGun)

                    val botHpRatio = bot.hp.toFloat() / bot.maxHp.coerceAtLeast(1)
                    val isCritical = botHpRatio < 0.35f && !botGun.isHelicopter

                    // Next fire cooldown depending on difficulty and weapon type:
                    val nextCooldown = when {
                        botGun.isHelicopter -> Random.nextInt(26, 42) // Continuous aerial patrol suppressive fire
                        isCritical -> Random.nextInt(80, 130) // Cautious, hesitant firing
                        effectiveDifficulty == "EASY" -> Random.nextInt(65, 105)
                        effectiveDifficulty == "MEDIUM" -> when {
                            botGun.isUzi -> Random.nextInt(28, 48)
                            botGun == GunType.SHOTGUN -> Random.nextInt(70, 100)
                            else -> Random.nextInt(45, 75)
                        }
                        else -> when { // HARD
                            botGun.isUzi -> Random.nextInt(18, 30)
                            botGun == GunType.SHOTGUN -> Random.nextInt(55, 75)
                            else -> Random.nextInt(25, 45)
                        }
                    }

                    updatedBots[index] = bot.copy(
                        fireCooldownTicks = nextCooldown,
                        ammo = bot.ammo - 1,
                        gunRecoilOffset = if (botGun.isHelicopter) -7f else -12f
                    )
                }
            }

            // 4. Update Crates (Creeper 1.4s Shake Fuse & TNT Chain Reactions), Bullets & Wall Collisions
            val currentBoxes = state.activeBoxes.toMutableList()
            val newBoxEffects = mutableListOf<BoxEffectAnim>()
            var playerHp = state.playerHp
            var playerFlashAlpha = newFlash
            var scoreGained = 0
            var comboIncrease = 0
            var hitText: String? = state.hitBadgeText
            var playedHitSound = false
            var extraShakeX = 0f
            var extraShakeY = 0f
            var triggeredLastBotSlowMo = false

            // 3x3 Debris Shard Offsets from data/sprites.json (PPU 100, offsetFromCenter)
            val shardOffsets = arrayOf(
                -0.853f to -0.853f, 0.0f to -0.853f, 0.853f to -0.853f,
                -0.853f to  0.0f,   0.0f to  0.0f,   0.853f to  0.0f,
                -0.853f to  0.853f, 0.0f to  0.853f, 0.853f to  0.853f
            )

            fun triggerCrateDestroy(boxIndex: Int) {
                val b = currentBoxes[boxIndex]
                if (b.isBroken) return
                val bType = b.normalizedBoxType

                // Rule 5: Immediately hide crate sprite on destroy
                currentBoxes[boxIndex] = b.copy(
                    hp = 0,
                    isBroken = true,
                    isCreeperShaking = false,
                    chainReactionDelayTicks = -1
                )

                // Rule 5: Spawn all 9 authentic debris/shard_0..8.png pieces with gravity + spin + fade
                val baseSpeed = when (bType) {
                    "tnt_crate" -> 0.023f     // speed: 230 in animations.json
                    "creeper_crate" -> 0.020f // speed: 200 in animations.json
                    else -> 0.017f            // speed: 170 in animations.json
                }
                for (shardIdx in 0..8) {
                    val (offX, offY) = shardOffsets[shardIdx]
                    val outAngle = atan2(offY.toDouble(), offX.toDouble()).toFloat() + (Random.nextFloat() - 0.5f) * 0.65f
                    val spd = baseSpeed * (0.75f + Random.nextFloat() * 0.55f)
                    val vx = if (offX == 0f && offY == 0f) {
                        (Random.nextFloat() - 0.5f) * baseSpeed * 1.4f
                    } else {
                        cos(outAngle) * spd
                    }
                    // Give initial upward kick before gravity pulls shards down
                    val vy = (if (offX == 0f && offY == 0f) -baseSpeed * 0.8f else sin(outAngle) * spd) - 0.008f
                    val spinSign = if (shardIdx % 2 == 0) 1f else -1f
                    newParticles.add(
                        GameParticle(
                            id = nextParticleId++,
                            xRatio = (b.xRatio + offX * 0.022f).coerceIn(0.05f, 0.95f),
                            yRatio = (b.yRatio + offY * 0.038f).coerceIn(0.12f, 0.88f),
                            vx = vx,
                            vy = vy,
                            sizeDp = 28f,
                            colorHex = 0xFFFFFFFF,
                            alpha = 1f,
                            life = 1.0f,
                            maxLife = 1.0f,
                            shardBoxType = bType,
                            shardIndex = shardIdx,
                            rotationDeg = Random.nextFloat() * 360f,
                            angularVelocity = spinSign * (4.8f + Random.nextFloat() * 4.5f), // spin: 300 deg/s
                            gravityPerTick = 0.00115f, // gravity: 520 world units/s^2
                            fadeStartRatio = 0.55f     // fadeStart: 0.55
                        )
                    )
                }

                when (bType) {
                    "normal_crate" -> {
                        // Rule 1: Normal crate -> 3 hits -> break_dust (8 frames @ 20fps) + debris + wood_break sound. Zero damage.
                        SoundManager.playWoodBreak()
                        newBoxEffects.add(
                            BoxEffectAnim(
                                id = nextParticleId++,
                                boxType = "normal_crate",
                                xRatio = b.xRatio,
                                yRatio = b.yRatio,
                                totalFrames = 8,
                                fps = 20f,
                                sizeDp = 128f
                            )
                        )
                    }
                    "tnt_crate" -> {
                        // Rule 2: TNT crate -> 2 hits -> instant blast (radius 4.5 -> 0.25f ratio, damage 100, explosion_tnt, camera shake, chain reaction ON)
                        SoundManager.playExplosionTnt()
                        newBoxEffects.add(
                            BoxEffectAnim(
                                id = nextParticleId++,
                                boxType = "tnt_crate",
                                xRatio = b.xRatio,
                                yRatio = b.yRatio,
                                totalFrames = 12,
                                fps = 24f,
                                sizeDp = 185f
                            )
                        )
                        // Camera shake (duration 0.45, amplitude 0.35)
                        extraShakeX += (Random.nextFloat() - 0.5f) * 34f
                        extraShakeY += (Random.nextFloat() - 0.5f) * 34f

                        // Area damage (radius 4.5 world units -> 0.25f screen ratio, damage 100, linear falloff, knockback 8.0)
                        val tntRadiusRatio = 0.25f
                        val tntMaxDamage = 100
                        updatedBots.forEachIndexed { bIdx, bot ->
                            if (bot.hp > 0) {
                                val dist = hypot(bot.xRatio - b.xRatio, bot.yRatio - b.yRatio)
                                if (dist <= tntRadiusRatio) {
                                    val falloff = (1f - (dist / tntRadiusRatio) * 0.45f).coerceIn(0.4f, 1f)
                                    val dmg = (tntMaxDamage * falloff).toInt().coerceAtLeast(40)
                                    val newBotHp = (bot.hp - dmg).coerceAtLeast(0)
                                    val knockAngle = atan2(bot.yRatio - b.yRatio, bot.xRatio - b.xRatio)
                                    val knockDist = 0.045f * falloff
                                    val pushedBotX = if (bot.gunType.isHelicopter) bot.xRatio else (bot.xRatio + cos(knockAngle) * knockDist).coerceIn(0.10f, 0.90f)
                                    val pushedBotY = if (bot.gunType.isHelicopter) bot.yRatio else (bot.yRatio + sin(knockAngle) * knockDist).coerceIn(0.26f, 0.84f)
                                    updatedBots[bIdx] = bot.copy(hp = newBotHp, xRatio = pushedBotX, yRatio = pushedBotY)
                                    scoreGained += 40
                                    if (bot.hp > 0 && newBotHp <= 0) {
                                        if (bot.gunType.isHelicopter) SoundManager.playHelicopterExplosion()
                                        if (updatedBots.count { it.hp > 0 } == 0 && !state.isSlowMotionVictory && !state.isNextLevelDialog) {
                                            triggeredLastBotSlowMo = true
                                        }
                                    }
                                }
                            }
                        }

                        val pDist = hypot(px - b.xRatio, py - b.yRatio)
                        if (pDist <= tntRadiusRatio) {
                            val falloff = (1f - (pDist / tntRadiusRatio) * 0.45f).coerceIn(0.4f, 1f)
                            val pDmg = (tntMaxDamage * falloff).toInt().coerceAtLeast(35)
                            playerHp = (playerHp - pDmg).coerceAtLeast(0)
                            playerFlashAlpha = 0.8f
                            val knockAngle = atan2(py - b.yRatio, px - b.xRatio)
                            px = (px + cos(knockAngle) * 0.04f * falloff).coerceIn(0.08f, 0.90f)
                            py = (py + sin(knockAngle) * 0.04f * falloff).coerceIn(0.14f, 0.84f)
                        }

                        // Chain Reaction ON (triggersOtherCratesInRadius = true, delayPerCrate = 0.12s ~ 8 ticks)
                        var chainCount = 1
                        for (otherIdx in currentBoxes.indices) {
                            if (otherIdx == boxIndex) continue
                            val other = currentBoxes[otherIdx]
                            if (!other.isDestroyed && other.chainReactionDelayTicks < 0) {
                                val cDist = hypot(other.xRatio - b.xRatio, other.yRatio - b.yRatio)
                                if (cDist <= tntRadiusRatio) {
                                    currentBoxes[otherIdx] = other.copy(
                                        chainReactionDelayTicks = (8 * chainCount).coerceAtMost(24),
                                        hitFlashTicks = 8
                                    )
                                    chainCount++
                                }
                            }
                        }
                    }
                    "creeper_crate" -> {
                        // Rule 3: Creeper crate -> after 1.4s shake -> blast (radius 2.6 -> 0.16f ratio, damage 45, explosion_creeper)
                        SoundManager.playExplosionCreeper()
                        newBoxEffects.add(
                            BoxEffectAnim(
                                id = nextParticleId++,
                                boxType = "creeper_crate",
                                xRatio = b.xRatio,
                                yRatio = b.yRatio,
                                totalFrames = 10,
                                fps = 24f,
                                sizeDp = 170f
                            )
                        )
                        // Camera shake (duration 0.3, amplitude 0.2)
                        extraShakeX += (Random.nextFloat() - 0.5f) * 22f
                        extraShakeY += (Random.nextFloat() - 0.5f) * 22f

                        // Area damage (radius 2.6 world units -> 0.16f screen ratio, damage 45, linear falloff, knockback 5.0)
                        val creeperRadiusRatio = 0.16f
                        val creeperMaxDamage = 45
                        updatedBots.forEachIndexed { bIdx, bot ->
                            if (bot.hp > 0) {
                                val dist = hypot(bot.xRatio - b.xRatio, bot.yRatio - b.yRatio)
                                if (dist <= creeperRadiusRatio) {
                                    val falloff = (1f - (dist / creeperRadiusRatio) * 0.4f).coerceIn(0.45f, 1f)
                                    val dmg = (creeperMaxDamage * falloff).toInt().coerceAtLeast(20)
                                    val newBotHp = (bot.hp - dmg).coerceAtLeast(0)
                                    val knockAngle = atan2(bot.yRatio - b.yRatio, bot.xRatio - b.xRatio)
                                    val knockDist = 0.03f * falloff
                                    val pushedBotX = if (bot.gunType.isHelicopter) bot.xRatio else (bot.xRatio + cos(knockAngle) * knockDist).coerceIn(0.10f, 0.90f)
                                    val pushedBotY = if (bot.gunType.isHelicopter) bot.yRatio else (bot.yRatio + sin(knockAngle) * knockDist).coerceIn(0.26f, 0.84f)
                                    updatedBots[bIdx] = bot.copy(hp = newBotHp, xRatio = pushedBotX, yRatio = pushedBotY)
                                    scoreGained += 30
                                    if (bot.hp > 0 && newBotHp <= 0) {
                                        if (bot.gunType.isHelicopter) SoundManager.playHelicopterExplosion()
                                        if (updatedBots.count { it.hp > 0 } == 0 && !state.isSlowMotionVictory && !state.isNextLevelDialog) {
                                            triggeredLastBotSlowMo = true
                                        }
                                    }
                                }
                            }
                        }

                        val pDist = hypot(px - b.xRatio, py - b.yRatio)
                        if (pDist <= creeperRadiusRatio) {
                            val falloff = (1f - (pDist / creeperRadiusRatio) * 0.4f).coerceIn(0.45f, 1f)
                            val pDmg = (creeperMaxDamage * falloff).toInt().coerceAtLeast(20)
                            playerHp = (playerHp - pDmg).coerceAtLeast(0)
                            playerFlashAlpha = 0.65f
                            val knockAngle = atan2(py - b.yRatio, px - b.xRatio)
                            px = (px + cos(knockAngle) * 0.028f * falloff).coerceIn(0.08f, 0.90f)
                            py = (py + sin(knockAngle) * 0.028f * falloff).coerceIn(0.14f, 0.84f)
                        }
                    }
                }
            }

            // Step 4A: Advance active crate timers (hitFlash, Creeper 1.4s shake fuse, and TNT chain reactions)
            for (i in currentBoxes.indices) {
                val box = currentBoxes[i]
                if (box.isDestroyed) continue

                val nextFlash = (box.hitFlashTicks - 1).coerceAtLeast(0)
                var nextChain = box.chainReactionDelayTicks
                var nextShakeTicks = box.creeperShakeTicks

                if (nextChain >= 0) {
                    nextChain--
                    if (nextChain <= 0) {
                        triggerCrateDestroy(i)
                        continue
                    }
                }

                if (box.isCreeperShaking) {
                    nextShakeTicks++
                    // 1.4 seconds at 16ms tick = 88 ticks
                    if (nextShakeTicks >= 88) {
                        triggerCrateDestroy(i)
                        continue
                    }
                }

                if (nextFlash != box.hitFlashTicks || nextChain != box.chainReactionDelayTicks || nextShakeTicks != box.creeperShakeTicks) {
                    currentBoxes[i] = box.copy(
                        hitFlashTicks = nextFlash,
                        chainReactionDelayTicks = nextChain,
                        creeperShakeTicks = nextShakeTicks
                    )
                }
            }

            val remainingBullets = mutableListOf<GameBullet>()
            val allBullets = state.bullets + newBotBullets

            for (bullet in allBullets) {
                var bx = bullet.xRatio + bullet.dx
                var by = bullet.yRatio + bullet.dy
                var isAlive = true

                // OUTER WALL COLLISION: Bullets vanish instantly on hitting walls (No bounce back!)
                if (bx < 0.04f || bx > 0.96f || by < 0.12f || by > 0.88f) {
                    isAlive = false
                    newParticles.add(
                        GameParticle(
                            id = nextParticleId++,
                            xRatio = bx.coerceIn(0.04f, 0.96f),
                            yRatio = by.coerceIn(0.12f, 0.88f),
                            vx = (Random.nextFloat() - 0.5f) * 0.01f,
                            vy = (Random.nextFloat() - 0.5f) * 0.01f,
                            sizeDp = 6f,
                            colorHex = 0xFFFFD700,
                            alpha = 0.9f,
                            life = 0.3f,
                            maxLife = 0.3f,
                            isSmoke = false
                        )
                    )
                }

                // Step 4B: Bullet Collision with Authentic Crates (normal_crate, tnt_crate, creeper_crate)
                if (isAlive) {
                    for (i in currentBoxes.indices) {
                        val box = currentBoxes[i]
                        if (box.isDestroyed) continue

                        val halfW = box.widthRatio / 2f
                        val halfH = box.heightRatio / 2f
                        if (abs(bx - box.xRatio) < halfW && abs(by - box.yRatio) < halfH) {
                            isAlive = false
                            SoundManager.playBulletHitBox()

                            val bType = box.normalizedBoxType
                            val newHits = box.hitsTaken + 1

                            when (bType) {
                                "normal_crate" -> {
                                    // Rule 1 & 4: 3 hits to break; hit 1 -> crack_1, hit 2 -> crack_2, hit 3 -> break
                                    val newHp = (3 - newHits).coerceAtLeast(0)
                                    currentBoxes[i] = box.copy(
                                        hp = newHp,
                                        hitsTaken = newHits,
                                        hitFlashTicks = 8
                                    )
                                    if (newHits >= 3 || newHp <= 0) {
                                        triggerCrateDestroy(i)
                                    }
                                }
                                "tnt_crate" -> {
                                    // Rule 2 & 4: 2 hits to instant blast; hit 1 -> crack_1 + fuse spark sound, hit 2 -> blast
                                    val newHp = (2 - newHits).coerceAtLeast(0)
                                    currentBoxes[i] = box.copy(
                                        hp = newHp,
                                        hitsTaken = newHits,
                                        hitFlashTicks = 8
                                    )
                                    if (newHits == 1) {
                                        SoundManager.playTntFuse()
                                    } else if (newHits >= 2 || newHp <= 0) {
                                        triggerCrateDestroy(i)
                                    }
                                }
                                "creeper_crate" -> {
                                    // Rule 3 & 4: On 1st bullet hit, shakes for 1.4s (shake_0..15 + creeper_hiss + white flash), then blasts!
                                    val startedFuseNow = !box.isCreeperShaking
                                    if (startedFuseNow) {
                                        SoundManager.playCreeperHiss()
                                    }
                                    currentBoxes[i] = box.copy(
                                        hp = 1, // Stays alive at 1 HP while shaking until 1.4s fuse ends
                                        hitsTaken = newHits,
                                        hitFlashTicks = 8,
                                        isCreeperShaking = true,
                                        creeperShakeTicks = if (startedFuseNow) 1 else box.creeperShakeTicks
                                    )
                                }
                            }
                            break
                        }
                    }
                }

                // Bullets hitting Bots
                var justKilledLastBot = false
                var killedBotX = 0.5f
                var killedBotY = 0.5f
                if (isAlive && bullet.isPlayerBullet) {
                    for (bIdx in updatedBots.indices) {
                        val bot = updatedBots[bIdx]
                        if (bot.hp <= 0) continue

                        val hitRadius = if (bot.gunType.isHelicopter) 0.085f else 0.055f
                        if (hypot(bx - bot.xRatio, by - bot.yRatio) < hitRadius) {
                            val newBotHp = (bot.hp - bullet.damage).coerceAtLeast(0)
                            updatedBots[bIdx] = bot.copy(hp = newBotHp)
                            isAlive = false
                            scoreGained += 25
                            comboIncrease++
                            hitText = null

                            if (bot.hp > 0 && newBotHp <= 0) {
                                // Bot was just destroyed!
                                if (bot.gunType.isHelicopter) {
                                    // HELICOPTER EXPLOSION BOOM & MASSIVE VFX
                                    SoundManager.playHelicopterExplosion()
                                    extraShakeX = (Random.nextFloat() - 0.5f) * 36f
                                    extraShakeY = (Random.nextFloat() - 0.5f) * 36f
                                    scoreGained += 500
                                    // 24 Fireball particles + 14 heavy smoke clouds
                                    repeat(24) {
                                        val hAngle = Random.nextFloat() * 2f * PI.toFloat()
                                        val hSpd = Random.nextFloat() * 0.04f + 0.015f
                                        newParticles.add(
                                            GameParticle(
                                                id = nextParticleId++,
                                                xRatio = bot.xRatio,
                                                yRatio = bot.yRatio,
                                                vx = (cos(hAngle) * hSpd).toFloat(),
                                                vy = (sin(hAngle) * hSpd).toFloat(),
                                                sizeDp = Random.nextFloat() * 18f + 14f,
                                                colorHex = if (it % 2 == 0) 0xFFFF3D00 else 0xFFFFD600,
                                                alpha = 1f,
                                                life = 1.2f,
                                                maxLife = 1.2f,
                                                isSmoke = false
                                            )
                                        )
                                    }
                                    repeat(14) {
                                        val hAngle = Random.nextFloat() * 2f * PI.toFloat()
                                        val hSpd = Random.nextFloat() * 0.02f + 0.005f
                                        newParticles.add(
                                            GameParticle(
                                                id = nextParticleId++,
                                                xRatio = bot.xRatio,
                                                yRatio = bot.yRatio,
                                                vx = (cos(hAngle) * hSpd).toFloat(),
                                                vy = (sin(hAngle) * hSpd).toFloat(),
                                                sizeDp = Random.nextFloat() * 22f + 18f,
                                                colorHex = 0xAA212121,
                                                alpha = 0.9f,
                                                life = 1.4f,
                                                maxLife = 1.4f,
                                                isSmoke = true
                                            )
                                        )
                                    }
                                } else {
                                    if (!playedHitSound) {
                                        SoundManager.playHit()
                                        playedHitSound = true
                                    }
                                }

                                // Check if this was the last remaining living enemy -> TRIGGER SLOW MOTION KILL CAM!
                                val remainingLiving = updatedBots.count { it.hp > 0 }
                                if (remainingLiving == 0 && !state.isSlowMotionVictory && !state.isNextLevelDialog) {
                                    justKilledLastBot = true
                                    killedBotX = bot.xRatio
                                    killedBotY = bot.yRatio
                                }
                            } else {
                                if (!playedHitSound) {
                                    SoundManager.playHit()
                                    playedHitSound = true
                                    extraShakeX = (Random.nextFloat() - 0.5f) * 10f
                                    extraShakeY = (Random.nextFloat() - 0.5f) * 10f
                                }
                            }

                            repeat(8) {
                                val sAngle = Random.nextFloat() * 2f * PI.toFloat()
                                val sSpd = Random.nextFloat() * 0.03f + 0.01f
                                newParticles.add(
                                    GameParticle(
                                        id = nextParticleId++,
                                        xRatio = bot.xRatio,
                                        yRatio = bot.yRatio,
                                        vx = (cos(sAngle) * sSpd).toFloat(),
                                        vy = (sin(sAngle) * sSpd).toFloat(),
                                        sizeDp = 7f,
                                        colorHex = 0xFFFFEB3B,
                                        alpha = 1f,
                                        life = 1f,
                                        maxLife = 1f,
                                        isCube = false
                                    )
                                )
                            }
                            break
                        }
                    }
                }

                if (justKilledLastBot) {
                    slowMotionTicksRemaining = 65
                    SoundManager.playSlowMotionVictory()
                }

                // Bullets hitting Player
                if (isAlive && !bullet.isPlayerBullet) {
                    val playerHitRadius = if (state.playerGunType.isHelicopter) 0.085f else 0.055f
                    if (hypot(bx - px, by - py) < playerHitRadius) {
                        playerHp = (playerHp - bullet.damage).coerceAtLeast(0)
                        playerFlashAlpha = 0.65f
                        isAlive = false
                        extraShakeX = (Random.nextFloat() - 0.5f) * 26f
                        extraShakeY = (Random.nextFloat() - 0.5f) * 26f
                        if (!playedHitSound) {
                            SoundManager.playHit()
                            playedHitSound = true
                        }
                        repeat(6) {
                            val sAngle = Random.nextFloat() * 2f * PI.toFloat()
                            newParticles.add(
                                GameParticle(
                                    id = nextParticleId++,
                                    xRatio = px,
                                    yRatio = py,
                                    vx = (cos(sAngle) * 0.02f).toFloat(),
                                    vy = (sin(sAngle) * 0.02f).toFloat(),
                                    sizeDp = 8f,
                                    colorHex = 0xFFFF1744,
                                    alpha = 1f,
                                    life = 1f,
                                    maxLife = 1f,
                                    isCube = false
                                )
                            )
                        }
                    }
                }

                if (isAlive) {
                    bullet.xRatio = bx
                    bullet.yRatio = by
                    remainingBullets.add(bullet)
                }
            }

            if (triggeredLastBotSlowMo && slowMotionTicksRemaining <= 0) {
                slowMotionTicksRemaining = 65
                SoundManager.playSlowMotionVictory()
            }

            // 5. Update Particle & BoxEffectAnim Lifecycles (including authentic shard physics: gravity + spin + fade)
            val particleTimeScale = if (state.isSlowMotionVictory) 0.45f else 1.0f
            val updatedParticles = (state.particles + newParticles).mapNotNull { p ->
                val isShard = p.shardBoxType != null
                val decayRate = when {
                    isShard -> 0.016f // 1.0s lifetime at 60 FPS
                    p.isShellCasing -> 0.045f
                    else -> 0.035f
                }
                val newLife = p.life - decayRate * particleTimeScale
                if (newLife > 0f) {
                    val newVy = p.vy + p.gravityPerTick * particleTimeScale
                    val lifeFraction = (newLife / p.maxLife).coerceIn(0f, 1f)
                    val newAlpha = if (isShard) {
                        // fadeStart: 0.55 -> full alpha for first 55% of lifetime, then smooth fade to 0
                        val fadeThreshold = 1f - p.fadeStartRatio
                        if (lifeFraction >= fadeThreshold) 1f else (lifeFraction / fadeThreshold).coerceIn(0f, 1f)
                    } else {
                        lifeFraction
                    }
                    p.copy(
                        xRatio = p.xRatio + p.vx * particleTimeScale,
                        yRatio = p.yRatio + newVy * particleTimeScale + (if (p.isShellCasing) 0.003f * particleTimeScale else 0f),
                        vy = newVy,
                        life = newLife,
                        alpha = newAlpha,
                        rotationDeg = (p.rotationDeg + p.angularVelocity * particleTimeScale) % 360f,
                        sizeDp = if (p.isSmoke) p.sizeDp + 0.35f else p.sizeDp
                    )
                } else null
            }

            val updatedBoxEffects = (state.boxEffects + newBoxEffects).mapNotNull { eff ->
                val nextElapsed = eff.elapsedSeconds + 0.016f * particleTimeScale
                val updated = eff.copy(elapsedSeconds = nextElapsed)
                if (!updated.isFinished) updated else null
            }

            // 6. Check Win / Loss Condition & Slow Motion Progression
            val allBotsDefeated = updatedBots.all { it.hp <= 0 }
            val isPlayerDead = playerHp <= 0

            var isSlowMoActive = state.isSlowMotionVictory
            var slowMoProgress = state.slowMotionProgress
            var isNextDialog = state.isNextLevelDialog
            var isGameOver = state.isGameOverDialog

            if (slowMotionTicksRemaining > 0) {
                isSlowMoActive = true
                slowMotionTicksRemaining--
                slowMoProgress = (65 - slowMotionTicksRemaining) / 65f
                if (slowMotionTicksRemaining <= 0) {
                    isSlowMoActive = false
                    if (allBotsDefeated && !isNextDialog && state.isPlayingGame) {
                        isNextDialog = true
                        scoreGained += 500
                    }
                }
            } else if (allBotsDefeated && !isNextDialog && state.isPlayingGame && !isSlowMoActive) {
                isNextDialog = true
                scoreGained += 500
            }

            if (isPlayerDead && !isGameOver && state.isPlayingGame) {
                isGameOver = true
            }

            // 7. Dynamic Situational Background Color & UI State Update
            val situationColor = when {
                allBotsDefeated -> Color(0xFF047857) // Victorious Emerald Green
                playerHp < state.maxPlayerHp * 0.30f -> Color(0xFF991B1B) // Danger Critical HP Red (<30%)
                newHeat > 0.35f -> Color(0xFFC2410C) // Heated Battle Amber/Orange
                else -> Color(0xFF0B6A78) // Default Deep Cyan-Teal Arena
            }

            val newlyCleared = if (allBotsDefeated && !state.isNextLevelDialog && state.isPlayingGame) 1 else 0
            _uiState.update { current ->
                current.copy(
                    playerX = px,
                    playerY = py,
                    playerVx = pvx,
                    playerVy = pvy,
                    playerHp = playerHp,
                    screenBaseColor = situationColor,
                    heatLevel = newHeat,
                    shakeOffsetX = newShakeX + extraShakeX,
                    shakeOffsetY = newShakeY + extraShakeY,
                    damageFlashAlpha = playerFlashAlpha,
                    activeBoxes = currentBoxes,
                    boxEffects = updatedBoxEffects,
                    activeBots = updatedBots,
                    bullets = remainingBullets,
                    particles = updatedParticles,
                    coinsCount = current.coinsCount + scoreGained,
                    comboMultiplier = if (comboIncrease > 0) current.comboMultiplier + comboIncrease else current.comboMultiplier,
                    hitBadgeText = hitText ?: current.hitBadgeText,
                    isSlowMotionVictory = isSlowMoActive,
                    slowMotionProgress = slowMoProgress,
                    isNextLevelDialog = isNextDialog,
                    isGameOverDialog = isGameOver,
                    dashEnergy = newDashEnergy,
                    isDashActive = newDashActive,
                    currentBotDifficulty = effectiveDifficulty,
                    levelsClearedCount = current.levelsClearedCount + newlyCleared
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // SOLID INVISIBLE OUTER WALL HELPER (Prevents any gun from going under/over another)
    // -------------------------------------------------------------------------
    private fun enforceSolidGunBoundaries(rawX: Float, rawY: Float, state: LobbyUiState): Pair<Float, Float> {
        var cx = rawX.coerceIn(0.08f, 0.90f)
        var cy = rawY.coerceIn(0.14f, 0.84f)

        // 1. Solid crate boundaries
        state.activeBoxes.filter { !it.isDestroyed }.forEach { box ->
            val halfW = box.widthRatio / 2f + 0.04f
            val halfH = box.heightRatio / 2f + 0.05f
            if (abs(cx - box.xRatio) < halfW && abs(cy - box.yRatio) < halfH) {
                if (abs(cx - box.xRatio) > abs(cy - box.yRatio)) {
                    cx = if (cx > box.xRatio) box.xRatio + halfW else box.xRatio - halfW
                } else {
                    cy = if (cy > box.yRatio) box.yRatio + halfH else box.yRatio - halfH
                }
            }
        }

        // 2. Invisible outer wall around every active enemy gun / helicopter (minEntityDist = 0.24f)
        val minEntityDist = 0.24f
        state.activeBots.filter { it.hp > 0 }.forEach { bot ->
            val dx = cx - bot.xRatio
            val dy = cy - bot.yRatio
            val dist = hypot(dx, dy)
            if (dist < minEntityDist && dist > 0.0001f) {
                val nx = dx / dist
                val ny = dy / dist
                cx = (bot.xRatio + nx * minEntityDist).coerceIn(0.08f, 0.90f)
                cy = (bot.yRatio + ny * minEntityDist).coerceIn(0.14f, 0.84f)
            }
        }

        return Pair(cx, cy)
    }

    // -------------------------------------------------------------------------
    // PLAYER CONTROLS (360° JOYSTICK & SMOOTH GUN MOVEMENT)
    // -------------------------------------------------------------------------
    fun updateJoystickAim(angleDeg: Float, intensity: Float) {
        if (intensity > 0.14f) {
            val state = _uiState.value
            val sens = state.sensitivity // 1 .. 100
            val angleRad = Math.toRadians(angleDeg.toDouble()).toFloat()

            val (rawX, rawY) = GunMovementController.computeSmoothMovement(
                currentX = state.playerX,
                currentY = state.playerY,
                joystickAngleRad = angleRad,
                joystickIntensity = intensity,
                sensitivity = sens,
                isDashActive = state.isDashActive
            )

            val (newX, newY) = enforceSolidGunBoundaries(rawX, rawY, state)

            val smoothAngle = GunMovementController.computeSmoothAngle(
                currentAngleDeg = state.gunAngleDegree,
                targetAngleDeg = angleDeg,
                smoothingFactor = 0.45f
            )

            _uiState.update { s ->
                s.copy(
                    playerX = newX,
                    playerY = newY,
                    gunAngleDegree = smoothAngle,
                    playerVx = 0f,
                    playerVy = 0f
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // PLAYER WEAPON FIRING & ARSENAL MECHANICS
    // -------------------------------------------------------------------------
    fun fireWeapon(context: Context? = null) {
        val state = _uiState.value
        if (state.ammoCount <= 0 || state.isReloading || state.isFullSupplyReloading || !state.isPlayingGame) {
            if (state.ammoCount <= 0 && !state.isReloading && !state.isFullSupplyReloading && !state.playerGunType.isMelee) {
                reloadWeapon(context)
            }
            return
        }

        val pGun = state.playerGunType
        val rad = Math.toRadians(state.gunAngleDegree.toDouble())

        // MELEE AXE COMBAT, SLASH ANIMATION & CLASH LOGIC
        if (pGun.isMelee) {
            SoundManager.playAxeSlash()
            if (state.isVibrationOn) {
                context?.let { HapticManager.vibrateShot(it) }
            }

            val shakeX = (Random.nextFloat() - 0.5f) * 16f
            val shakeY = (Random.nextFloat() - 0.5f) * 16f

            val lungeDist = 0.012f
            val (pushedX, pushedY) = enforceSolidGunBoundaries(
                (state.playerX + cos(rad) * lungeDist).toFloat(),
                (state.playerY + sin(rad) * lungeDist).toFloat(),
                state
            )

            val currentBots = state.activeBots.toMutableList()
            val currentBoxes = state.activeBoxes.toMutableList()
            var extraClashBadge: String? = null
            val newParticles = mutableListOf<GameParticle>()

            // Frontal Cleave Arc (Bots)
            var hitBot = false
            currentBots.forEachIndexed { bIdx, bot ->
                if (bot.hp > 0) {
                    val bDist = hypot(bot.xRatio - pushedX, bot.yRatio - pushedY)
                    if (bDist < 0.18f) {
                        val toBotAngleDeg = Math.toDegrees(atan2(bot.yRatio - pushedY, bot.xRatio - pushedX).toDouble()).toFloat()
                        val angleDiff = abs((toBotAngleDeg - state.gunAngleDegree + 180f) % 360f - 180f)
                        if (angleDiff < 70f) {
                            val newHp = (bot.hp - pGun.damage).coerceAtLeast(0)
                            currentBots[bIdx] = bot.copy(hp = newHp)
                            hitBot = true
                            extraClashBadge = "AXE HEAVY CLEAVE -${pGun.damage}!"
                            repeat(8) {
                                val sAngle = Random.nextFloat() * 2f * PI.toFloat()
                                val sSpd = Random.nextFloat() * 0.02f + 0.008f
                                newParticles.add(
                                    GameParticle(
                                        id = nextParticleId++,
                                        xRatio = bot.xRatio,
                                        yRatio = bot.yRatio,
                                        vx = (cos(sAngle) * sSpd).toFloat(),
                                        vy = (sin(sAngle) * sSpd).toFloat(),
                                        sizeDp = Random.nextFloat() * 8f + 5f,
                                        colorHex = pGun.bulletColorHex,
                                        alpha = 1f,
                                        life = 0.8f,
                                        maxLife = 0.8f
                                    )
                                )
                            }
                        }
                    }
                }
            }
            if (hitBot) {
                SoundManager.playBladeChop()
            }

            // Frontal Cleave Arc (Boxes)
            var hitBox = false
            currentBoxes.forEachIndexed { bIdx, box ->
                if (!box.isDestroyed) {
                    val bDist = hypot(box.xRatio - pushedX, box.yRatio - pushedY)
                    if (bDist < 0.16f) {
                        val toBoxAngleDeg = Math.toDegrees(atan2(box.yRatio - pushedY, box.xRatio - pushedX).toDouble()).toFloat()
                        val angleDiff = abs((toBoxAngleDeg - state.gunAngleDegree + 180f) % 360f - 180f)
                        if (angleDiff < 70f) {
                            hitBox = true
                            val newHits = box.hitsTaken + 1
                            when (box.normalizedBoxType) {
                                "creeper_crate" -> {
                                    if (!box.isCreeperShaking) SoundManager.playCreeperHiss()
                                    currentBoxes[bIdx] = box.copy(
                                        hp = 1,
                                        hitsTaken = newHits,
                                        hitFlashTicks = 8,
                                        isCreeperShaking = true,
                                        creeperShakeTicks = if (!box.isCreeperShaking) 1 else box.creeperShakeTicks
                                    )
                                }
                                "tnt_crate" -> {
                                    val newHp = (2 - newHits).coerceAtLeast(0)
                                    currentBoxes[bIdx] = box.copy(
                                        hp = newHp,
                                        hitsTaken = newHits,
                                        hitFlashTicks = 8,
                                        chainReactionDelayTicks = if (newHits >= 2) 1 else box.chainReactionDelayTicks
                                    )
                                    if (newHits == 1) SoundManager.playTntFuse()
                                }
                                else -> {
                                    val newHp = (3 - newHits).coerceAtLeast(0)
                                    currentBoxes[bIdx] = box.copy(
                                        hp = newHp,
                                        hitsTaken = newHits,
                                        hitFlashTicks = 8,
                                        chainReactionDelayTicks = if (newHits >= 3) 1 else box.chainReactionDelayTicks
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (hitBox && !hitBot) {
                SoundManager.playBulletHitBox()
            }

            // BULLET CLASH & PARRY: deflect and destroy incoming enemy bullets
            var deflectedCount = 0
            val survivingBullets = mutableListOf<GameBullet>()
            state.bullets.forEach { b ->
                if (!b.isPlayerBullet) {
                    val bDist = hypot(b.xRatio - pushedX, b.yRatio - pushedY)
                    if (bDist < 0.18f) {
                        val toBulletAngleDeg = Math.toDegrees(atan2(b.yRatio - pushedY, b.xRatio - pushedX).toDouble()).toFloat()
                        val angleDiff = abs((toBulletAngleDeg - state.gunAngleDegree + 180f) % 360f - 180f)
                        if (angleDiff < 75f) {
                            deflectedCount++
                            repeat(6) {
                                val cAngle = Random.nextFloat() * 2f * PI.toFloat()
                                val cSpd = Random.nextFloat() * 0.025f + 0.01f
                                newParticles.add(
                                    GameParticle(
                                        id = nextParticleId++,
                                        xRatio = b.xRatio,
                                        yRatio = b.yRatio,
                                        vx = (cos(cAngle) * cSpd).toFloat(),
                                        vy = (sin(cAngle) * cSpd).toFloat(),
                                        sizeDp = 9f,
                                        colorHex = 0xFFFFFFFF,
                                        alpha = 1f,
                                        life = 0.6f,
                                        maxLife = 0.6f
                                    )
                                )
                            }
                            return@forEach
                        }
                    }
                }
                survivingBullets.add(b)
            }

            if (deflectedCount > 0) {
                SoundManager.playBladeClash()
                extraClashBadge = "⚔️ BULLET CLASH / PARRY!"
            }

            // Projectile Crescent Slash Wave
            val muzzleDist = 0.065f
            val muzzleX = pushedX + (cos(rad) * muzzleDist).toFloat()
            val muzzleY = pushedY + (sin(rad) * muzzleDist).toFloat()
            val waveBullet = GameBullet(
                id = nextBulletId++,
                xRatio = muzzleX,
                yRatio = muzzleY,
                dx = (cos(rad) * pGun.bulletSpeed).toFloat(),
                dy = (sin(rad) * pGun.bulletSpeed).toFloat(),
                gunType = pGun,
                isPlayerBullet = true,
                damage = pGun.damage,
                bouncesLeft = 1,
                colorHex = pGun.bulletColorHex,
                isSlashWave = true
            )
            survivingBullets.add(waveBullet)

            _uiState.update { current ->
                current.copy(
                    playerX = pushedX,
                    playerY = pushedY,
                    isFiring = true,
                    playerGunRecoilOffset = -14f,
                    activeBots = currentBots,
                    activeBoxes = currentBoxes,
                    bullets = survivingBullets,
                    particles = current.particles + newParticles,
                    hitBadgeText = extraClashBadge ?: current.hitBadgeText,
                    shakeOffsetX = current.shakeOffsetX + shakeX,
                    shakeOffsetY = current.shakeOffsetY + shakeY
                )
            }

            viewModelScope.launch {
                delay(120)
                _uiState.update { it.copy(isFiring = false) }
            }
            return
        }

        // HELICOPTER 3-ROUND HEAVY CANNON BURST (rounds_per_shot 3, fire_interval 85ms matching weapon_config.json)
        if (pGun.isHelicopter) {
            val burstShots = minOf(3, state.ammoCount)
            viewModelScope.launch {
                for (shotIndex in 0 until burstShots) {
                    val currentState = _uiState.value
                    if (!currentState.isPlayingGame) break

                    val curRad = Math.toRadians(currentState.gunAngleDegree.toDouble())
                    val recoilPower = pGun.recoilForce * 1.6f
                    val recoilX = (-cos(curRad) * recoilPower).toFloat()
                    val recoilY = (-sin(curRad) * recoilPower).toFloat()
                    val (curPushedX, curPushedY) = enforceSolidGunBoundaries(
                        currentState.playerX + recoilX * 0.6f,
                        currentState.playerY + recoilY * 0.6f,
                        currentState
                    )

                    val heliMuzzleDist = 0.082f
                    val hMuzzleX = curPushedX + (cos(curRad) * heliMuzzleDist).toFloat()
                    val hMuzzleY = curPushedY + (sin(curRad) * heliMuzzleDist).toFloat()

                    val spread = 0f
                    val finalRad = curRad + spread
                    val heliBullet = GameBullet(
                        id = nextBulletId++,
                        xRatio = hMuzzleX,
                        yRatio = hMuzzleY,
                        dx = (cos(finalRad) * pGun.bulletSpeed).toFloat(),
                        dy = (sin(finalRad) * pGun.bulletSpeed).toFloat(),
                        gunType = pGun,
                        isPlayerBullet = true,
                        damage = pGun.damage,
                        bouncesLeft = 1,
                        colorHex = pGun.bulletColorHex
                    )

                    SoundManager.playGun(pGun)
                    if (currentState.isVibrationOn) {
                        context?.let { HapticManager.vibrateShot(it) }
                    }

                    val shakeX = (Random.nextFloat() - 0.5f) * 11f
                    val shakeY = (Random.nextFloat() - 0.5f) * 11f

                    val casingAngle = curRad - PI / 2 + (Random.nextFloat() - 0.5f) * 0.35f
                    val heliParticle = GameParticle(
                        id = nextParticleId++,
                        xRatio = curPushedX,
                        yRatio = curPushedY,
                        vx = (cos(casingAngle) * 0.017f).toFloat(),
                        vy = (sin(casingAngle) * 0.017f).toFloat(),
                        sizeDp = 6f,
                        colorHex = pGun.bulletColorHex,
                        alpha = 1f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        isShellCasing = true,
                        gunType = pGun
                    )

                    _uiState.update { curr ->
                        curr.copy(
                            playerX = curPushedX,
                            playerY = curPushedY,
                            ammoCount = (curr.ammoCount - 1).coerceAtLeast(0),
                            isFiring = true,
                            playerGunRecoilOffset = -9f,
                            shakeOffsetX = curr.shakeOffsetX + shakeX,
                            shakeOffsetY = curr.shakeOffsetY + shakeY,
                            bullets = curr.bullets + heliBullet,
                            particles = curr.particles + heliParticle
                        )
                    }
                    delay(80L)
                }
                delay(90L)
                _uiState.update { it.copy(isFiring = false) }
            }
            return
        }

        // UZI RAPID 3-ROUND BURST (burstAmount 3, fireDelay 0.05s matching gun_stats.json)
        if (pGun.isUzi) {
            val burstShots = minOf(3, state.ammoCount)
            viewModelScope.launch {
                for (shotIndex in 0 until burstShots) {
                    val currentState = _uiState.value
                    if (!currentState.isPlayingGame) break

                    val curRad = Math.toRadians(currentState.gunAngleDegree.toDouble())
                    val recoilPower = pGun.recoilForce * 2.0f
                    val recoilX = (-cos(curRad) * recoilPower).toFloat()
                    val recoilY = (-sin(curRad) * recoilPower).toFloat()
                    val (curPushedX, curPushedY) = enforceSolidGunBoundaries(
                        currentState.playerX + recoilX * 0.7f,
                        currentState.playerY + recoilY * 0.7f,
                        currentState
                    )

                    val uziMuzzleDist = 0.070f
                    val uMuzzleX = curPushedX + (cos(curRad) * uziMuzzleDist).toFloat()
                    val uMuzzleY = curPushedY + (sin(curRad) * uziMuzzleDist).toFloat()

                    // 100% Laser-straight player bullet flight along aim line
                    val spread = 0f
                    val finalRad = curRad + spread
                    val uziBullet = GameBullet(
                        id = nextBulletId++,
                        xRatio = uMuzzleX,
                        yRatio = uMuzzleY,
                        dx = (cos(finalRad) * pGun.bulletSpeed).toFloat(),
                        dy = (sin(finalRad) * pGun.bulletSpeed).toFloat(),
                        gunType = pGun,
                        isPlayerBullet = true,
                        damage = pGun.damage,
                        bouncesLeft = 1,
                        colorHex = pGun.bulletColorHex
                    )

                    SoundManager.playGun(pGun)
                    if (currentState.isVibrationOn) {
                        context?.let { HapticManager.vibrateShot(it) }
                    }

                    val shakeX = (Random.nextFloat() - 0.5f) * 10f
                    val shakeY = (Random.nextFloat() - 0.5f) * 10f

                    // Ejected casing
                    val casingAngle = curRad - PI / 2 + (Random.nextFloat() - 0.5f) * 0.4f
                    val uziParticle = GameParticle(
                        id = nextParticleId++,
                        xRatio = curPushedX,
                        yRatio = curPushedY,
                        vx = (cos(casingAngle) * 0.016f).toFloat(),
                        vy = (sin(casingAngle) * 0.016f).toFloat(),
                        sizeDp = 5f,
                        colorHex = pGun.bulletColorHex,
                        alpha = 1f,
                        life = 0.8f,
                        maxLife = 0.8f,
                        isShellCasing = true,
                        gunType = pGun
                    )

                    _uiState.update { curr ->
                        curr.copy(
                            playerX = curPushedX,
                            playerY = curPushedY,
                            ammoCount = (curr.ammoCount - 1).coerceAtLeast(0),
                            isFiring = true,
                            playerGunRecoilOffset = -12f,
                            shakeOffsetX = curr.shakeOffsetX + shakeX,
                            shakeOffsetY = curr.shakeOffsetY + shakeY,
                            bullets = curr.bullets + uziBullet,
                            particles = curr.particles + uziParticle
                        )
                    }
                    delay(50L)
                }
                delay(80L)
                _uiState.update { it.copy(isFiring = false) }
            }
            return
        }

        // AK-47 RIFLE BURST FIRING (3-Round Heavy Rifle Burst with Real Sound)
        if (pGun.isAk47) {
            val burstShots = minOf(3, state.ammoCount)
            viewModelScope.launch {
                for (shotIndex in 0 until burstShots) {
                    val currentState = _uiState.value
                    if (!currentState.isPlayingGame) break

                    val curRad = Math.toRadians(currentState.gunAngleDegree.toDouble())
                    val recoilPower = pGun.recoilForce * 2.2f
                    val recoilX = (-cos(curRad) * recoilPower).toFloat()
                    val recoilY = (-sin(curRad) * recoilPower).toFloat()
                    val (curPushedX, curPushedY) = enforceSolidGunBoundaries(
                        currentState.playerX + recoilX * 0.7f,
                        currentState.playerY + recoilY * 0.7f,
                        currentState
                    )

                    val akMuzzleDist = 0.080f
                    val akMuzzleX = curPushedX + (cos(curRad) * akMuzzleDist).toFloat()
                    val akMuzzleY = curPushedY + (sin(curRad) * akMuzzleDist).toFloat()

                    val spread = 0f
                    val finalRad = curRad + spread
                    val akBullet = GameBullet(
                        id = nextBulletId++,
                        xRatio = akMuzzleX,
                        yRatio = akMuzzleY,
                        dx = (cos(finalRad) * pGun.bulletSpeed).toFloat(),
                        dy = (sin(finalRad) * pGun.bulletSpeed).toFloat(),
                        gunType = pGun,
                        isPlayerBullet = true,
                        damage = pGun.damage,
                        bouncesLeft = 1,
                        colorHex = pGun.bulletColorHex
                    )

                    SoundManager.playGun(pGun)
                    if (currentState.isVibrationOn) {
                        context?.let { HapticManager.vibrateShot(it) }
                    }

                    val shakeX = (Random.nextFloat() - 0.5f) * 14f
                    val shakeY = (Random.nextFloat() - 0.5f) * 14f

                    val casingAngle = curRad - PI / 2 + (Random.nextFloat() - 0.5f) * 0.3f
                    val akParticle = GameParticle(
                        id = nextParticleId++,
                        xRatio = curPushedX,
                        yRatio = curPushedY,
                        vx = (cos(casingAngle) * 0.018f).toFloat(),
                        vy = (sin(casingAngle) * 0.018f).toFloat(),
                        sizeDp = 6f,
                        colorHex = 0xFFFFD700,
                        alpha = 1f,
                        life = 0.8f,
                        maxLife = 0.8f,
                        isShellCasing = true,
                        gunType = pGun
                    )

                    _uiState.update { curr ->
                        curr.copy(
                            playerX = curPushedX,
                            playerY = curPushedY,
                            ammoCount = (curr.ammoCount - 1).coerceAtLeast(0),
                            isFiring = true,
                            playerGunRecoilOffset = -14f,
                            shakeOffsetX = curr.shakeOffsetX + shakeX,
                            shakeOffsetY = curr.shakeOffsetY + shakeY,
                            bullets = curr.bullets + akBullet,
                            particles = curr.particles + akParticle
                        )
                    }
                    delay(70L)
                }
                delay(100L)
                _uiState.update { it.copy(isFiring = false) }
            }
            return
        }

        // SCAR-L RIFLE BURST FIRING (3-Round Tactical Rifle Burst with Real Audio & Recoil)
        if (pGun.isScar) {
            val burstShots = minOf(3, state.ammoCount)
            viewModelScope.launch {
                for (shotIndex in 0 until burstShots) {
                    val currentState = _uiState.value
                    if (!currentState.isPlayingGame) break

                    val curRad = Math.toRadians(currentState.gunAngleDegree.toDouble())
                    val recoilPower = pGun.recoilForce * 2.1f
                    val recoilX = (-cos(curRad) * recoilPower).toFloat()
                    val recoilY = (-sin(curRad) * recoilPower).toFloat()
                    val (curPushedX, curPushedY) = enforceSolidGunBoundaries(
                        currentState.playerX + recoilX * 0.7f,
                        currentState.playerY + recoilY * 0.7f,
                        currentState
                    )

                    val scarMuzzleDist = 0.082f
                    val scarMuzzleX = curPushedX + (cos(curRad) * scarMuzzleDist).toFloat()
                    val scarMuzzleY = curPushedY + (sin(curRad) * scarMuzzleDist).toFloat()

                    val spread = 0f
                    val finalRad = curRad + spread
                    val scarBullet = GameBullet(
                        id = nextBulletId++,
                        xRatio = scarMuzzleX,
                        yRatio = scarMuzzleY,
                        dx = (cos(finalRad) * pGun.bulletSpeed).toFloat(),
                        dy = (sin(finalRad) * pGun.bulletSpeed).toFloat(),
                        gunType = pGun,
                        isPlayerBullet = true,
                        damage = pGun.damage,
                        bouncesLeft = 1,
                        colorHex = pGun.bulletColorHex
                    )

                    SoundManager.playGun(pGun)
                    if (currentState.isVibrationOn) {
                        context?.let { HapticManager.vibrateShot(it) }
                    }

                    val shakeX = (Random.nextFloat() - 0.5f) * 12f
                    val shakeY = (Random.nextFloat() - 0.5f) * 12f

                    val casingAngle = curRad - PI / 2 + (Random.nextFloat() - 0.5f) * 0.3f
                    val scarParticle = GameParticle(
                        id = nextParticleId++,
                        xRatio = curPushedX,
                        yRatio = curPushedY,
                        vx = (cos(casingAngle) * 0.018f).toFloat(),
                        vy = (sin(casingAngle) * 0.018f).toFloat(),
                        sizeDp = 6f,
                        colorHex = 0xFFFFD700,
                        alpha = 1f,
                        life = 0.8f,
                        maxLife = 0.8f,
                        isShellCasing = true,
                        gunType = pGun
                    )

                    _uiState.update { curr ->
                        curr.copy(
                            playerX = curPushedX,
                            playerY = curPushedY,
                            ammoCount = (curr.ammoCount - 1).coerceAtLeast(0),
                            isFiring = true,
                            playerGunRecoilOffset = -12f,
                            shakeOffsetX = curr.shakeOffsetX + shakeX,
                            shakeOffsetY = curr.shakeOffsetY + shakeY,
                            bullets = curr.bullets + scarBullet,
                            particles = curr.particles + scarParticle
                        )
                    }
                    delay(60L)
                }
                delay(90L)
                _uiState.update { it.copy(isFiring = false) }
            }
            return
        }

        val newAmmo = state.ammoCount - 1

        // REAL GUN RECOIL PUSHBACK:
        // "Gun ki goli chlane par wo gun bhi thodi push hoke jgh badal le jese upr ko goli chlai h than peeche ko push ho"
        val recoilPower = pGun.recoilForce * 2.8f
        val recoilX = (-cos(rad) * recoilPower).toFloat()
        val recoilY = (-sin(rad) * recoilPower).toFloat()

        val (pushedX, pushedY) = enforceSolidGunBoundaries(
            state.playerX + recoilX * 0.85f,
            state.playerY + recoilY * 0.85f,
            state
        )

        // Heat builds up continuously (Sky Blue -> Green -> Orange -> Red)
        val heatIncrement = when (pGun) {
            GunType.SHOTGUN -> 0.28f
            GunType.REVOLVER -> 0.22f
            GunType.SNAKEGUN -> 0.18f
            else -> 0.14f
        }
        val newHeat = (state.heatLevel + heatIncrement).coerceAtMost(1.0f)

        // Screen Shake on shot
        val shakeX = (Random.nextFloat() - 0.5f) * 12f
        val shakeY = (Random.nextFloat() - 0.5f) * 12f

        // Real-Time Vibration
        if (state.isVibrationOn) {
            context?.let { HapticManager.vibrateShot(it) }
        }

        // Spawn bullets
        val newBullets = mutableListOf<GameBullet>()
        val muzzleDist = 0.065f
        val muzzleX = pushedX + (cos(rad) * muzzleDist).toFloat()
        val muzzleY = pushedY + (sin(rad) * muzzleDist).toFloat()

        for (i in 0 until pGun.pelletCount) {
            val spreadOffset = if (pGun.pelletCount > 1) {
                (i - (pGun.pelletCount - 1) / 2.0) * 0.12
            } else 0.0
            val pelletRad = rad + spreadOffset
            val bulletSpeed = pGun.bulletSpeed
            newBullets.add(
                GameBullet(
                    id = nextBulletId++,
                    xRatio = muzzleX,
                    yRatio = muzzleY,
                    dx = (cos(pelletRad) * bulletSpeed).toFloat(),
                    dy = (sin(pelletRad) * bulletSpeed).toFloat(),
                    gunType = pGun,
                    isPlayerBullet = true,
                    damage = pGun.damage,
                    bouncesLeft = if (pGun == GunType.REVOLVER) 3 else 2,
                    colorHex = pGun.bulletColorHex
                )
            )
        }

        // Spawn Muzzle Smoke Puffs & Ejected Brass Bullet Casings
        val newParticles = mutableListOf<GameParticle>()
        repeat(3) {
            val smokeAngle = rad + PI + (Random.nextFloat() - 0.5f) * 0.5f
            val smokeSpd = Random.nextFloat() * 0.008f + 0.004f
            newParticles.add(
                GameParticle(
                    id = nextParticleId++,
                    xRatio = muzzleX,
                    yRatio = muzzleY,
                    vx = (cos(smokeAngle) * smokeSpd).toFloat(),
                    vy = (sin(smokeAngle) * smokeSpd).toFloat(),
                    sizeDp = Random.nextFloat() * 8f + 12f,
                    colorHex = 0xAAFFFFFF,
                    alpha = 0.85f,
                    life = 1f,
                    maxLife = 1f,
                    isSmoke = true
                )
            )
        }

        // Ejected brass shell casing spinning out
        val casingAngle = rad - PI / 2 + (Random.nextFloat() - 0.5f) * 0.4f
        newParticles.add(
            GameParticle(
                id = nextParticleId++,
                xRatio = pushedX,
                yRatio = pushedY,
                vx = (cos(casingAngle) * 0.015f).toFloat(),
                vy = (sin(casingAngle) * 0.015f).toFloat(),
                sizeDp = 6f,
                colorHex = 0xFFFFD700,
                alpha = 1f,
                life = 1f,
                maxLife = 1f,
                isShellCasing = true,
                gunType = pGun
            )
        )

        // Sound
        SoundManager.playGun(pGun)

        _uiState.update { current ->
            current.copy(
                playerX = pushedX,
                playerY = pushedY,
                playerVx = current.playerVx + recoilX * 1.6f,
                playerVy = current.playerVy + recoilY * 1.6f,
                playerGunRecoilOffset = -14f,
                ammoCount = newAmmo,
                heatLevel = newHeat,
                isFiring = true,
                shakeOffsetX = current.shakeOffsetX + shakeX,
                shakeOffsetY = current.shakeOffsetY + shakeY,
                bullets = current.bullets + newBullets,
                particles = current.particles + newParticles
            )
        }

        viewModelScope.launch {
            delay(120)
            _uiState.update { it.copy(isFiring = false) }
        }
    }

    fun reloadWeapon(context: Context? = null) {
        val state = _uiState.value
        if (state.isReloading || state.isFullSupplyReloading || !state.isPlayingGame) return
        if (state.playerGunType.isMelee) return

        // If active magazine already full and all reserve magazines are full, do nothing
        if (state.ammoCount >= state.maxAmmoCount && state.reserveMagazines >= state.maxReserveMagazines) return

        // 7-SECOND FULL EMPTY MAGAZINE SUPPLY RELOAD:
        // "sari magazines khatam hone par reload me 7 sec ka time legi ammo aane me tab and normal reload shi h"
        if (state.reserveMagazines <= 0 && state.ammoCount <= 0) {
            triggerFullSupplyReload(context)
            return
        }

        // NORMAL RELOAD (Consumes 1 spare magazine, ~1.0s animation)
        if (state.reserveMagazines > 0 && state.ammoCount < state.maxAmmoCount) {
            SoundManager.playReload(state.playerGunType)
            if (state.isVibrationOn) {
                context?.let { HapticManager.vibrateDash(it) }
            }

            _uiState.update { it.copy(isReloading = true, reloadProgress = 0f) }

            viewModelScope.launch {
                val totalDurationMs = if (state.playerGunType.isUzi || state.playerGunType.isHelicopter) 1250L else 850L
                val steps = 16
                val delayStep = totalDurationMs / steps
                for (i in 1..steps) {
                    delay(delayStep)
                    val progress = i.toFloat() / steps
                    _uiState.update { it.copy(reloadProgress = progress) }
                }
                val pGun = _uiState.value.playerGunType
                _uiState.update {
                    it.copy(
                        isReloading = false,
                        reloadProgress = 0f,
                        ammoCount = pGun.ammoCapacity,
                        reserveMagazines = (it.reserveMagazines - 1).coerceAtLeast(0)
                    )
                }
            }
        }
    }

    private fun triggerFullSupplyReload(context: Context? = null) {
        val state = _uiState.value
        if (state.isFullSupplyReloading) return

        SoundManager.playReload(state.playerGunType)
        if (state.isVibrationOn) {
            context?.let { HapticManager.vibrateDash(it) }
        }

        _uiState.update {
            it.copy(
                isFullSupplyReloading = true,
                supplyReloadProgress = 0f,
                supplyReloadSecondsRemaining = 7.0f
            )
        }

        viewModelScope.launch {
            val totalTimeMs = 7000L
            val tickInterval = 100L
            val totalTicks = (totalTimeMs / tickInterval).toInt()

            for (tick in 1..totalTicks) {
                delay(tickInterval)
                val remainingSec = ((totalTicks - tick) * tickInterval) / 1000f
                val progress = tick.toFloat() / totalTicks
                _uiState.update {
                    it.copy(
                        supplyReloadProgress = progress,
                        supplyReloadSecondsRemaining = remainingSec.coerceAtLeast(0f)
                    )
                }
            }

            // 7 Seconds complete: All magazines fully resupplied!
            val pGun = _uiState.value.playerGunType
            SoundManager.playReload(pGun)
            _uiState.update {
                it.copy(
                    isFullSupplyReloading = false,
                    supplyReloadProgress = 0f,
                    supplyReloadSecondsRemaining = 0f,
                    ammoCount = pGun.ammoCapacity,
                    reserveMagazines = it.maxReserveMagazines
                )
            }
        }
    }

    fun dashWeapon(context: Context? = null) {
        val state = _uiState.value
        // Require at least 10 stamina energy to start dashing
        if (state.dashEnergy < 10f || state.isDashActive) return

        val rad = Math.toRadians(state.gunAngleDegree.toDouble())
        val dashSpeed = 0.040f
        SoundManager.playDash()
        context?.let { HapticManager.vibrateDash(it) }
        _uiState.update {
            it.copy(
                isDashActive = true,
                playerVx = (cos(rad) * dashSpeed).toFloat(),
                playerVy = (sin(rad) * dashSpeed).toFloat(),
                coinsCount = it.coinsCount + 5
            )
        }
    }

    fun equipWeapon(gunType: GunType) {
        SoundManager.playGun(gunType)
        SoundManager.playReload()
        val maxHp = when {
            gunType.isHelicopter -> 500
            gunType.isUzi -> 400
            else -> 200
        }
        _uiState.update {
            it.copy(
                selectedGunIndex = gunType.ordinal,
                playerGunType = gunType,
                playerHp = maxHp,
                maxPlayerHp = maxHp,
                ammoCount = gunType.ammoCapacity,
                maxAmmoCount = gunType.ammoCapacity,
                reserveMagazines = 5,
                maxReserveMagazines = 5,
                isFullSupplyReloading = false,
                isReloading = false
            )
        }
    }

    fun selectGun(index: Int) {
        val pGun = GunType.fromIndex(index)
        equipWeapon(pGun)
    }

    fun selectEvoGun(index: Int) {
        _uiState.update { it.copy(selectedEvoGunIndex = index) }
    }

    fun startNextLevel() {
        val state = _uiState.value
        if (state.isChallengeMode) {
            val nextWave = state.challengeWave + 1
            loadChallengeWave(nextWave)
        } else {
            val nextLvl = if (state.currentLevel >= 25) 1 else state.currentLevel + 1
            loadLevel(nextLvl)
        }
    }

    fun restartCurrentLevel() {
        val state = _uiState.value
        if (state.isChallengeMode) {
            loadChallengeWave(state.challengeWave)
        } else {
            loadLevel(state.currentLevel)
        }
    }

    fun startChallengeMode() {
        LobbyMusicManager.onExitLobbyToGame()
        _uiState.update {
            it.copy(
                isPlayingGame = true,
                isChallengeMode = true,
                challengeWave = 1,
                activeDialog = null,
                isPaused = false,
                isNextLevelDialog = false,
                isGameOverDialog = false
            )
        }
        loadChallengeWave(1)
    }

    fun startGameLevel() {
        // Stop lobby music during match ("Jab tak kuj start nhi krte tab tak ye music chlta rhe lobby me")
        LobbyMusicManager.onExitLobbyToGame()
        loadLevel(_uiState.value.currentLevel)
        _uiState.update {
            it.copy(
                isPlayingGame = true,
                isChallengeMode = false,
                activeDialog = null,
                isPaused = false,
                isNextLevelDialog = false,
                isGameOverDialog = false
            )
        }
    }

    fun exitGameToLobby() {
        // Returned from match to lobby -> switch to next different track ("Ek game khel k aa gya than fir bhi switch ho jaye same hi play na ho")
        LobbyMusicManager.onEnterLobby(forceSwitchTrack = true)
        _uiState.update {
            it.copy(
                isPlayingGame = false,
                isPaused = false,
                isNextLevelDialog = false,
                isGameOverDialog = false,
                heatLevel = 0f
            )
        }
    }

    fun togglePause() {
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false, isNextLevelDialog = false, isGameOverDialog = false) }
    }

    fun toggleMusic() {
        val newMusic = !_uiState.value.isMusicOn
        LobbyMusicManager.setMusicEnabled(newMusic)
        _uiState.update { it.copy(isMusicOn = newMusic) }
    }

    fun toggleSfx() {
        val newState = !_uiState.value.isSfxOn
        SoundManager.isSfxEnabled = newState
        _uiState.update { it.copy(isSfxOn = newState) }
    }

    fun toggleVibration() {
        val newState = !_uiState.value.isVibrationOn
        HapticManager.isVibrationEnabled = newState
        _uiState.update { it.copy(isVibrationOn = newState) }
    }

    fun updateSensitivity(value: Float) {
        _uiState.update { it.copy(sensitivity = value.coerceIn(1.0f, 100.0f)) }
    }

    fun resetSensitivity() {
        _uiState.update { it.copy(sensitivity = 50.0f) }
    }

    fun openCustomHudEditor(slot: Int = 1) {
        _uiState.update {
            it.copy(
                activeHudSlot = slot,
                isCustomHudEditorOpen = true,
                activeDialog = null
            )
        }
    }

    fun closeCustomHudEditor() {
        _uiState.update { it.copy(isCustomHudEditorOpen = false) }
    }

    fun setActiveHudSlot(slot: Int) {
        _uiState.update { it.copy(activeHudSlot = slot) }
    }

    fun setSelectedEditorControl(controlName: String) {
        _uiState.update { it.copy(selectedEditorControl = controlName) }
    }

    fun updateControlPosition(controlName: String, xRatio: Float, yRatio: Float) {
        val clampedX = xRatio.coerceIn(0.06f, 0.94f)
        val clampedY = yRatio.coerceIn(0.06f, 0.94f)
        _uiState.update { state ->
            val slot = state.activeHudSlot
            val currentProfile = if (slot == 1) state.hud1Profile else state.hud2Profile
            val updatedProfile = currentProfile.updateControl(controlName) { cfg ->
                cfg.copy(xRatio = clampedX, yRatio = clampedY)
            }
            if (slot == 1) state.copy(hud1Profile = updatedProfile, selectedEditorControl = controlName)
            else state.copy(hud2Profile = updatedProfile, selectedEditorControl = controlName)
        }
    }

    fun updateSelectedControlVisibility(visibilityPercent: Int) {
        val clamped = visibilityPercent.coerceIn(20, 100)
        _uiState.update { state ->
            val slot = state.activeHudSlot
            val control = state.selectedEditorControl
            val currentProfile = if (slot == 1) state.hud1Profile else state.hud2Profile
            val updatedProfile = currentProfile.updateControl(control) { cfg ->
                cfg.copy(visibilityPercent = clamped)
            }
            if (slot == 1) state.copy(hud1Profile = updatedProfile) else state.copy(hud2Profile = updatedProfile)
        }
    }

    fun updateSelectedControlSize(sizePercent: Int) {
        val clamped = sizePercent.coerceIn(50, 160)
        _uiState.update { state ->
            val slot = state.activeHudSlot
            val control = state.selectedEditorControl
            val currentProfile = if (slot == 1) state.hud1Profile else state.hud2Profile
            val updatedProfile = currentProfile.updateControl(control) { cfg ->
                cfg.copy(sizePercent = clamped)
            }
            if (slot == 1) state.copy(hud1Profile = updatedProfile) else state.copy(hud2Profile = updatedProfile)
        }
    }

    fun updateHudVisibility(visibilityPercent: Int) {
        updateSelectedControlVisibility(visibilityPercent)
    }

    fun updateHudSize(sizePercent: Int) {
        updateSelectedControlSize(sizePercent)
    }

    fun resetHudToDefault() {
        SoundManager.playDash()
        _uiState.update { state ->
            val defaultProfile = CustomHudProfile()
            if (state.activeHudSlot == 1) {
                state.copy(hud1Profile = defaultProfile)
            } else {
                state.copy(hud2Profile = defaultProfile)
            }
        }
    }

    fun saveAndCloseCustomHud() {
        SoundManager.playReload()
        _uiState.update { it.copy(isCustomHudEditorOpen = false) }
    }

    fun openDialog(dialogType: LobbyDialogType) {
        val themeColor = when (dialogType) {
            LobbyDialogType.SHOP -> Color(0xFFCA8A04)
            LobbyDialogType.ENTER_CODE -> Color(0xFF0083B0)
            LobbyDialogType.SETTINGS -> Color(0xFF4F46E5)
            LobbyDialogType.CUSTOM_MATCH -> Color(0xFF0066FF)
            else -> Color(0xFF008080)
        }
        _uiState.update { it.copy(activeDialog = dialogType, screenBaseColor = themeColor) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(activeDialog = null, codeRedeemMessage = null, screenBaseColor = Color(0xFF0099CC)) }
    }

    fun createCustomRoom() {
        val randomCode = "GAME-${Random.nextInt(1000, 9999)}"
        _uiState.update {
            it.copy(
                roomCode = randomCode,
                isRoomConnected = true,
                connectedPlayerName = "PLAYER_P2P_GUEST"
            )
        }
    }

    fun joinCustomRoom(code: String) {
        if (code.isNotBlank()) {
            _uiState.update {
                it.copy(
                    roomCode = code.uppercase(),
                    isRoomConnected = true,
                    connectedPlayerName = "HOST_P2P_SERVER"
                )
            }
        }
    }

    fun startCustomRoomMatch() {
        startGameLevel()
    }

    fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun redeemCode(code: String) {
        val trimmed = code.trim().uppercase()
        when (trimmed) {
            "LEVEL100", "GUNWAR", "FREEGEMS" -> {
                _uiState.update {
                    it.copy(
                        gemsCount = it.gemsCount + 100,
                        coinsCount = it.coinsCount + 5000,
                        codeRedeemMessage = "SUCCESS: 100 Gems & 5,000 Coins Claimed!"
                    )
                }
            }
            else -> {
                _uiState.update { it.copy(errorMessage = "INVALID CODE") }
            }
        }
    }

    fun clearNotificationBadge() {
        _uiState.update { it.copy(unreadNotifications = 0) }
    }
}
