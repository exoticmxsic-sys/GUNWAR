package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.*
import com.example.ui.components.*
import com.example.ui.dialogs.GameOverlayType
import com.example.ui.dialogs.RealisticGameOverlay
import com.example.ui.theme.*
import com.example.ui.viewmodel.LobbyUiState
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun LevelGameplayScreen(
    uiState: LobbyUiState,
    onFireWeapon: () -> Unit,
    onReloadWeapon: () -> Unit,
    onDashWeapon: () -> Unit,
    onJoystickMove: (angle: Float, intensity: Float) -> Unit,
    onStartNextLevel: () -> Unit,
    onRestartLevel: () -> Unit,
    onExitToLobby: () -> Unit,
    onTogglePause: () -> Unit
) {
    val context = LocalContext.current

    // "Ye jo likha aa raha h level 1 werehouse squad ye sirf ek baar starting me 3 sec k liye likha aaye"
    var showLevelBanner by remember(uiState.currentLevel) { mutableStateOf(true) }
    LaunchedEffect(uiState.currentLevel) {
        showLevelBanner = true
        delay(3000)
        showLevelBanner = false
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("level_gameplay_screen")
    ) {
        val screenWidthDp = maxWidth
        val screenHeightDp = maxHeight

        // 1. DYNAMIC PROCEDURAL BACKGROUND WITH BUTTERY SMOOTH CONTINUOUS COLOR TRANSITION:
        // Sky Blue (आसमानी) -> Vibrant Green (हरा) -> Warm Orange (नारंगी) -> Danger Red (लाल)
        ProceduralGridBackground(
            targetColor = uiState.screenBaseColor,
            heatLevel = uiState.heatLevel,
            gridStyleVariant = uiState.gridStyleVariant,
            gridSizeDp = 38f,
            subdivisions = 4,
            gridOpacity = 0.32f
        )

        val isOverlayActive = uiState.isPaused || uiState.isNextLevelDialog || uiState.isGameOverDialog

        BackHandler {
            if (isOverlayActive) {
                onExitToLobby()
            } else {
                onTogglePause()
            }
        }

        // 2. SHAKEABLE BATTLE ARENA WRAPPER (Driven by Screen Shake physics)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(
                        uiState.shakeOffsetX.roundToInt(),
                        uiState.shakeOffsetY.roundToInt()
                    )
                }
                .then(if (isOverlayActive) Modifier.blur(14.dp) else Modifier)
        ) {
            // Damage Red Flash when hit
            if (uiState.damageFlashAlpha > 0.05f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red.copy(alpha = uiState.damageFlashAlpha * 0.45f))
                )
            }

            // A. MAP BOXES / CRATES (Wood, TNT, Iron) - Scaled with Dp so they are 100% visible
            uiState.activeBoxes.filter { !it.isDestroyed }.forEach { box ->
                val boxCenterX = screenWidthDp * box.xRatio
                val boxCenterY = screenHeightDp * box.yRatio
                val boxWidth = screenWidthDp * box.widthRatio
                val boxHeight = screenHeightDp * box.heightRatio

                RenderGameBox(
                    box = box,
                    x = boxCenterX,
                    y = boxCenterY,
                    w = boxWidth,
                    h = boxHeight
                )
            }

            // B. BULLETS, TRACERS, PARTICLES & CASINGS CANVAS
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Aiming Guide Line for Player Gun
                val pGunX = uiState.playerX * w
                val pGunY = uiState.playerY * h
                val pRad = Math.toRadians(uiState.gunAngleDegree.toDouble())
                val guideLen = if (uiState.playerGunType == GunType.SHOTGUN) 600f else 460f

                if (uiState.playerGunType == GunType.SHOTGUN) {
                    val endX = (pGunX + cos(pRad) * guideLen).toFloat()
                    val endY = (pGunY + sin(pRad) * guideLen).toFloat()
                    drawLine(
                        color = Color(0xFFFF1744).copy(alpha = 0.85f),
                        start = Offset(pGunX, pGunY),
                        end = Offset(endX, endY),
                        strokeWidth = 2.5f
                    )
                    drawCircle(Color(0xFFFF1744), radius = 4f, center = Offset(endX, endY))
                } else {
                    var step = 0f
                    while (step <= 1.0f) {
                        val dotX = (pGunX + cos(pRad) * (guideLen * step)).toFloat()
                        val dotY = (pGunY + sin(pRad) * (guideLen * step)).toFloat()
                        drawCircle(Color.White.copy(alpha = 0.55f), radius = 2.8f, center = Offset(dotX, dotY))
                        step += 0.055f
                    }
                }

                // Melee Crescent Slash Waves (Firearm bullets & trails are rendered with real PNG assets below)
                uiState.bullets.forEach { b ->
                    if (b.isSlashWave || b.gunType.isMelee) {
                        val bx = b.xRatio * w
                        val by = b.yRatio * h
                        val bColor = Color(b.colorHex)
                        val rad = kotlin.math.atan2(b.dy.toDouble(), b.dx.toDouble()).toFloat()
                        val perpRad = rad + (Math.PI / 2).toFloat()
                        val waveWidth = 30f
                        val p1X = (bx + kotlin.math.cos(perpRad) * waveWidth).toFloat()
                        val p1Y = (by + kotlin.math.sin(perpRad) * waveWidth).toFloat()
                        val p2X = (bx - kotlin.math.cos(perpRad) * waveWidth).toFloat()
                        val p2Y = (by - kotlin.math.sin(perpRad) * waveWidth).toFloat()
                        val tipX = (bx + kotlin.math.cos(rad) * 16f).toFloat()
                        val tipY = (by + kotlin.math.sin(rad) * 16f).toFloat()

                        val slashPath = Path().apply {
                            moveTo(p1X, p1Y)
                            quadraticBezierTo(tipX, tipY, p2X, p2Y)
                            quadraticBezierTo((bx - kotlin.math.cos(rad) * 8f).toFloat(), (by - kotlin.math.sin(rad) * 8f).toFloat(), p1X, p1Y)
                            close()
                        }
                        drawPath(slashPath, bColor.copy(alpha = 0.45f))
                        drawPath(slashPath, bColor, style = Stroke(width = 3.5f))
                        drawLine(Color.White, Offset(p1X, p1Y), Offset(p2X, p2Y), strokeWidth = 2.5f)
                    }
                }

                // Particles (Smoke puffs, Debris cubes, Sparks; Shell Casings & Box Shards use real PNG sprites below)
                uiState.particles.forEach { part ->
                    if (!part.isShellCasing && part.shardBoxType == null) {
                        val px = part.xRatio * w
                        val py = part.yRatio * h
                        val pColor = Color(part.colorHex).copy(alpha = part.alpha)

                        when {
                            part.isSmoke -> {
                                drawCircle(pColor, radius = part.sizeDp, center = Offset(px, py))
                            }
                            part.isCube -> {
                                drawRoundRect(
                                    color = pColor,
                                    topLeft = Offset(px - part.sizeDp / 2, py - part.sizeDp / 2),
                                    size = Size(part.sizeDp, part.sizeDp),
                                    cornerRadius = CornerRadius(2f, 2f)
                                )
                            }
                            else -> {
                                drawCircle(pColor, radius = part.sizeDp / 2, center = Offset(px, py))
                            }
                        }
                    }
                }
            }

            // B1.5 REAL BOX DESTRUCTION & EXPLOSION FRAME CLIPS (normal_crate/break_dust, tnt_crate/explosion, creeper_crate/explosion)
            uiState.boxEffects.forEach { eff ->
                val effXDp = screenWidthDp * eff.xRatio
                val effYDp = screenHeightDp * eff.yRatio
                val frameRes = getBoxEffectFrameRes(eff.boxType, eff.currentFrame)
                val effSize = eff.sizeDp.dp
                Image(
                    painter = painterResource(id = frameRes),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = effXDp - effSize / 2, y = effYDp - effSize / 2)
                        .size(effSize),
                    contentScale = ContentScale.Fit
                )
            }

            // B1.8 REAL BOX DEBRIS SHARDS (shard_0.png .. shard_8.png with gravity, spin & fade)
            uiState.particles.forEach { part ->
                val shardType = part.shardBoxType
                if (shardType != null) {
                    val sXDp = screenWidthDp * part.xRatio
                    val sYDp = screenHeightDp * part.yRatio
                    val shardRes = getBoxShardDrawableRes(shardType, part.shardIndex)
                    val shardSize = part.sizeDp.dp
                    Image(
                        painter = painterResource(id = shardRes),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = sXDp - shardSize / 2, y = sYDp - shardSize / 2)
                            .size(shardSize)
                            .rotate(part.rotationDeg)
                            .alpha(part.alpha),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // B2. REAL ZIP-PACK BULLETS & BULLET TRAILS ("Goliya and unki puchh")
            uiState.bullets.forEach { b ->
                if (!b.isSlashWave && !b.gunType.isMelee) {
                    val bXDp = screenWidthDp * b.xRatio
                    val bYDp = screenHeightDp * b.yRatio
                    val angleDeg = Math.toDegrees(kotlin.math.atan2(b.dy.toDouble(), b.dx.toDouble())).toFloat()

                    val (bulletRes, trailRes) = getRealBulletAndTrailRes(b.gunType)

                    Box(
                        modifier = Modifier
                            .offset(x = bXDp - 48.dp, y = bYDp - 11.dp)
                            .size(width = 64.dp, height = 22.dp)
                            .rotate(angleDeg),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        if (trailRes != null) {
                            Image(
                                painter = painterResource(id = trailRes),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                                    .align(Alignment.CenterStart),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                        Image(
                            painter = painterResource(id = bulletRes),
                            contentDescription = null,
                            modifier = Modifier
                                .width(if (b.gunType.isHelicopter) 60.dp else 30.dp)
                                .height(if (b.gunType.isHelicopter) 20.dp else 14.dp)
                                .align(Alignment.CenterEnd),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            // B3. REAL ZIP-PACK SHELL CASINGS
            uiState.particles.forEach { part ->
                if (part.isShellCasing) {
                    val cXDp = screenWidthDp * part.xRatio
                    val cYDp = screenHeightDp * part.yRatio
                    val casingRes = getRealCasingRes(part.gunType)
                    val spinDeg = (part.life * 720f) % 360f
                    Image(
                        painter = painterResource(id = casingRes),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = cXDp - 7.dp, y = cYDp - 4.dp)
                            .size(width = 14.dp, height = 8.dp)
                            .rotate(spinDeg)
                            .alpha(part.alpha),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // C. REALISTIC FLOATING GUNS & HELICOPTERS (With Solid Invisible Outer Wall)
            // 1. PLAYER GUN / HELICOPTER
            val playerXDp = screenWidthDp * uiState.playerX
            val playerYDp = screenHeightDp * uiState.playerY
            val playerRecoilKickDp = (uiState.playerGunRecoilOffset).dp
            val playerReloadTilt = if (uiState.isReloading) -22f else 0f
            val playerMeleeSwing = if (uiState.playerGunType.isMelee && uiState.isFiring) 38f else 0f
            val playerTotalAngle = uiState.gunAngleDegree + playerReloadTilt + playerMeleeSwing
            val playerFlipY = if (uiState.playerGunType.isHelicopter && cos(Math.toRadians(playerTotalAngle.toDouble())) < 0.0) -1f else 1f

            val playerGunOffsetX = when {
                uiState.playerGunType.isHelicopter -> 130.dp
                uiState.playerGunType.isUzi -> 52.dp
                uiState.playerGunType.isAk47 || uiState.playerGunType.isScar -> 57.dp
                else -> 38.dp
            }
            val playerGunOffsetY = when {
                uiState.playerGunType.isHelicopter -> 84.dp
                uiState.playerGunType.isUzi -> 32.dp
                uiState.playerGunType.isAk47 || uiState.playerGunType.isScar -> 30.dp
                else -> 27.dp
            }

            Box(
                modifier = Modifier
                    .offset(x = playerXDp - playerGunOffsetX, y = playerYDp - playerGunOffsetY)
                    .rotate(playerTotalAngle)
                    .scale(scaleX = 1f, scaleY = playerFlipY)
                    .offset(x = playerRecoilKickDp)
            ) {
                RenderRealisticGunModel(
                    gunType = uiState.playerGunType,
                    isPlayer = true,
                    isFiring = uiState.isFiring,
                    isReloading = uiState.isReloading,
                    reloadProgress = uiState.reloadProgress
                )
            }

            // 2. ENEMY BOTS & TOP-PATROL 500 HP HELICOPTER
            uiState.activeBots.filter { it.hp > 0 }.forEach { bot ->
                val botXDp = screenWidthDp * bot.xRatio
                val botYDp = screenHeightDp * bot.yRatio
                val botRecoilKickDp = (bot.gunRecoilOffset).dp
                val botReloadTilt = if (bot.isReloading) -20f else 0f
                val botTotalAngle = bot.angleDegree + botReloadTilt
                val botFlipY = if (bot.gunType.isHelicopter && cos(Math.toRadians(botTotalAngle.toDouble())) < 0.0) -1f else 1f

                val botGunOffsetX = when {
                    bot.gunType.isHelicopter -> 130.dp
                    bot.gunType.isUzi -> 52.dp
                    bot.gunType.isAk47 || bot.gunType.isScar -> 57.dp
                    else -> 38.dp
                }
                val botGunOffsetY = when {
                    bot.gunType.isHelicopter -> 84.dp
                    bot.gunType.isUzi -> 32.dp
                    bot.gunType.isAk47 || bot.gunType.isScar -> 30.dp
                    else -> 27.dp
                }

                // Rotated Weapon / Helicopter Body
                Box(
                    modifier = Modifier
                        .offset(x = botXDp - botGunOffsetX, y = botYDp - botGunOffsetY)
                        .rotate(botTotalAngle)
                        .scale(scaleX = 1f, scaleY = botFlipY)
                        .offset(x = botRecoilKickDp)
                ) {
                    RenderRealisticGunModel(
                        gunType = bot.gunType,
                        isPlayer = false,
                        isFiring = bot.gunRecoilOffset < -5f,
                        isReloading = bot.isReloading
                    )
                }

                // Upright Health Bar & HP Label above Enemy Gun / Helicopter (Never upside down)
                val barOffsetY = if (bot.gunType.isHelicopter) 88.dp else 36.dp
                Box(
                    modifier = Modifier
                        .offset(x = botXDp - 34.dp, y = botYDp - barOffsetY)
                        .width(68.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (bot.isReloading) {
                        Text(
                            text = "RELOAD",
                            color = Color(0xFFFFD600),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (bot.gunType.isHelicopter) {
                                Text(
                                    text = "🚁 ${bot.hp}/500",
                                    color = Color(0xFF00E5FF),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(if (bot.gunType.isHelicopter) 64.dp else 54.dp)
                                    .height(if (bot.gunType.isHelicopter) 6.dp else 5.dp)
                                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
                                    .border(0.6.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth((bot.hp.toFloat() / bot.maxHp).coerceIn(0f, 1f))
                                        .background(
                                            if (bot.gunType.isHelicopter) Color(0xFFFF9100) else Color(0xFFFF1744),
                                            RoundedCornerShape(3.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Floating Hit Badge Indicator
            if (uiState.hitBadgeText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-80).dp)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                        .border(1.5.dp, StartOrangeStart, RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = uiState.hitBadgeText!!,
                        color = StartOrangeStart,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Animated Cobweb & Dangling Spider in Top-Left Corner (EXACT MATCH FOR 1793373942494.png)
        AnimatedCobwebAndSpider(
            modifier = Modifier.align(Alignment.TopStart)
        )

        // 3. TOP HUD BAR: LEVEL TITLE, AMMO MAGAZINES COUNT, PLAYER HP VS ENEMY HP WITH RED SKULL
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Player HP & Magazines Display (EXACT MATCH FOR 1793373942494.png)
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 3D Red Heart Emblem inside Cyan Ring
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(6.dp, CircleShape)
                            .background(
                                Brush.radialGradient(listOf(Color(0xFFFF5252), Color(0xFFD50000), Color(0xFF8B0000))),
                                CircleShape
                            )
                            .border(2.dp, Color(0xFF00E5FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Health",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Beveled Cyan Hex Frame containing Green Health Bar (200/166)
                    Box(
                        modifier = Modifier
                            .width(160.dp)
                            .height(32.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF063A47), Color(0xFF0A2630))),
                                ParallelogramShape(skewWidth = 14f)
                            )
                            .border(1.5.dp, Color(0xFF00E5FF), ParallelogramShape(skewWidth = 14f))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(Color(0x66000000), RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((uiState.playerHp.toFloat() / uiState.maxPlayerHp).coerceIn(0f, 1f))
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF69F0AE))),
                                        RoundedCornerShape(4.dp)
                                    )
                            )
                            Text(
                                text = "${uiState.maxPlayerHp}/${uiState.playerHp}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // MAGAZINE & AMMO SYSTEM (Clean Cartridges HUD instead of long yellow lines)
                if (uiState.playerGunType.isMelee) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(uiState.playerGunType.bulletColorHex).copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                                .border(1.dp, Color(uiState.playerGunType.bulletColorHex), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "⚔️ CLEAVE READY",
                                color = Color(uiState.playerGunType.bulletColorHex),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                } else if (uiState.isFullSupplyReloading) {
                    // 7-SECOND FULL EMPTY MAGAZINE SUPPLY RELOAD DISPLAY
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xCCB71C1C), RoundedCornerShape(4.dp))
                                .border(1.5.dp, Color(0xFFFFD600), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("⚡", fontSize = 10.sp)
                                Text(
                                    text = "SUPPLY DROP: ${String.format(java.util.Locale.US, "%.1f", uiState.supplyReloadSecondsRemaining)}s",
                                    color = Color(0xFFFFD600),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Box(
                                    modifier = Modifier
                                        .width(42.dp)
                                        .height(6.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(uiState.supplyReloadProgress.coerceIn(0f, 1f))
                                            .background(Color(0xFFFFD600), RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // ACTIVE MAGAZINE & RESERVE MAGAZINES (e.g., MAG 8/8 • 3 RESERVES)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        // Loaded Magazine Indicator
                        Box(
                            modifier = Modifier
                                .background(Color(0xAA082E38), RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "MAG ${uiState.ammoCount}/${uiState.maxAmmoCount}",
                                color = if (uiState.ammoCount == 0) Color(0xFFFF5252) else Color(0xFF00E5FF),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        // Reserve Magazine Cartridges
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(uiState.maxReserveMagazines) { rIdx ->
                                val hasMag = rIdx < uiState.reserveMagazines
                                Box(
                                    modifier = Modifier
                                        .width(8.dp)
                                        .height(13.dp)
                                        .background(
                                            if (hasMag) Color(0xFF00E5FF) else Color(0x33FFFFFF),
                                            RoundedCornerShape(2.dp)
                                        )
                                        .border(0.8.dp, if (hasMag) Color.White else Color(0x55FFFFFF), RoundedCornerShape(2.dp))
                                )
                            }
                        }

                        if (uiState.isReloading) {
                            Text(
                                text = "RELOADING...",
                                color = Color(0xFFFFD600),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Center: Level Title & Subtitle Badge (Appears for 3 seconds only on level start)
            AnimatedVisibility(
                visible = showLevelBanner,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xCC0D1B2A), RoundedCornerShape(8.dp))
                            .border(1.5.dp, Color(0xFF00E5FF), RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = uiState.levelConfig.title,
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.levelConfig.subtitle,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 9.sp
                    )
                }
            }

            // Enemy Team HP Bar with Stylized Menacing Red Skull (EXACT MATCH FOR IMG_20261031_105201.png & 1793373942494.png)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(32.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF0A2630), Color(0xFF063A47))),
                            ParallelogramShape(skewWidth = -14f)
                        )
                        .border(1.5.dp, Color(0xFF00E5FF), ParallelogramShape(skewWidth = -14f))
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .background(Color(0x66000000), RoundedCornerShape(4.dp))
                    ) {
                        val enemyRatio = if (uiState.maxTotalEnemyHp > 0) {
                            (uiState.totalEnemyHp.toFloat() / uiState.maxTotalEnemyHp).coerceIn(0f, 1f)
                        } else 0f

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(enemyRatio)
                                .background(Brush.horizontalGradient(listOf(Color(0xFFFF1744), Color(0xFFD50000))), RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "${uiState.maxTotalEnemyHp}/${uiState.totalEnemyHp}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Stylized Menacing Red Skull Icon (from IMG_20261031_105201.png)
                StylizedMenacingSkullIcon(modifier = Modifier.size(36.dp))
            }
        }

        // 4. INDIVIDUAL TOUCH CONTROLS (CUSTOM HUD PROFILE DRIVEN)
        // User Requirement: "Kisi bhi button ka alg alg size and location set kr ske proper and visibility sab kuj proper alg alg set kr ske"
        val activeProfile = if (uiState.activeHudSlot == 1) uiState.hud1Profile else uiState.hud2Profile

        // A. Virtual Joystick
        val joyCfg = activeProfile.joystick
        val joyXDp = screenWidthDp * joyCfg.xRatio
        val joyYDp = screenHeightDp * joyCfg.yRatio
        Box(
            modifier = Modifier
                .offset(x = joyXDp - 68.dp, y = joyYDp - 68.dp)
                .scale(joyCfg.sizePercent / 100f)
                .alpha((joyCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
        ) {
            VirtualJoystick(onJoystickMove = onJoystickMove)
        }

        // B. Pause Button at bottom-left under joystick (EXACT MATCH FOR 1793373942494.png)
        HUDPauseButton(
            onClick = onTogglePause,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 24.dp, y = (-18).dp)
        )

        // C. Fire Button
        val fireCfg = activeProfile.fireButton
        val fireXDp = screenWidthDp * fireCfg.xRatio
        val fireYDp = screenHeightDp * fireCfg.yRatio
        val fireScale = if (uiState.isFiring) 1.15f else 1.0f
        Box(
            modifier = Modifier
                .offset(x = fireXDp - 51.dp, y = fireYDp - 51.dp)
                .scale(fireCfg.sizePercent / 100f)
                .alpha((fireCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
        ) {
            HUDFireButton(
                scale = fireScale,
                onClick = onFireWeapon
            )
        }

        // D. Dash Button
        val dashCfg = activeProfile.dashButton
        val dashXDp = screenWidthDp * dashCfg.xRatio
        val dashYDp = screenHeightDp * dashCfg.yRatio
        Box(
            modifier = Modifier
                .offset(x = dashXDp - 26.dp, y = dashYDp - 26.dp)
                .scale(dashCfg.sizePercent / 100f)
                .alpha((dashCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
        ) {
            HUDDashButton(
                isActive = uiState.isDashActive,
                dashEnergy = uiState.dashEnergy,
                activeSecRemaining = uiState.dashActiveSeconds,
                cooldownSecRemaining = uiState.dashCooldownSeconds,
                onClick = onDashWeapon
            )
        }

        // E. Reload Button
        val reloadCfg = activeProfile.reloadButton
        val reloadXDp = screenWidthDp * reloadCfg.xRatio
        val reloadYDp = screenHeightDp * reloadCfg.yRatio
        Box(
            modifier = Modifier
                .offset(x = reloadXDp - 26.dp, y = reloadYDp - 26.dp)
                .scale(reloadCfg.sizePercent / 100f)
                .alpha((reloadCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
        ) {
            HUDReloadButton(
                isReloading = uiState.isReloading,
                reloadProgress = uiState.reloadProgress,
                isFullSupplyReloading = uiState.isFullSupplyReloading,
                supplyReloadSecondsRemaining = uiState.supplyReloadSecondsRemaining,
                onClick = onReloadWeapon
            )
        }

        // 5. UNIFIED FROSTED GAME OVERLAY (PAUSE / LEVEL COMPLETED / DEFEATED)
        // (EXACT MATCH FOR IMG_20261030_211111: BLURRED ARENA BACKGROUND + STYLIZED TITLE + 3D BEVELED BUTTONS)
        if (isOverlayActive) {
            val overlayType = when {
                uiState.isNextLevelDialog -> GameOverlayType.LEVEL_COMPLETED
                uiState.isGameOverDialog -> GameOverlayType.DEFEATED
                else -> GameOverlayType.PAUSED
            }

            RealisticGameOverlay(
                type = overlayType,
                onPrimaryAction = {
                    when (overlayType) {
                        GameOverlayType.PAUSED -> onTogglePause()
                        GameOverlayType.LEVEL_COMPLETED -> onStartNextLevel()
                        GameOverlayType.DEFEATED -> onRestartLevel()
                    }
                },
                onHome = onExitToLobby
            )
        }
    }
}

// ---------------------------------------------------------------------------
// REALISTIC GUN MODELS (Matching uploaded images: Cobalt Blue, Desert Two-Tone,
// Crimson Assault, Chrome Spec-Ops)
// ---------------------------------------------------------------------------
@Composable
fun RenderRealisticGunModel(
    gunType: GunType,
    isPlayer: Boolean,
    isFiring: Boolean,
    isReloading: Boolean = false,
    reloadProgress: Float = 0f
) {
    if (gunType.isMelee) {
        RenderBattleAxeModel(
            gunType = gunType,
            isPlayer = isPlayer,
            isFiring = isFiring,
            isReloading = isReloading
        )
        return
    }

    if (gunType.isUzi) {
        RenderAssembledRealUzi(
            gunType = gunType,
            isFiring = isFiring,
            isReloading = isReloading,
            reloadProgress = reloadProgress
        )
        return
    }

    if (gunType.isAk47) {
        RenderAssembledRealAk47(
            gunType = gunType,
            isFiring = isFiring,
            isReloading = isReloading,
            reloadProgress = reloadProgress
        )
        return
    }

    if (gunType.isScar) {
        RenderAssembledRealScar(
            gunType = gunType,
            isFiring = isFiring,
            isReloading = isReloading,
            reloadProgress = reloadProgress
        )
        return
    }

    if (gunType.isHelicopter) {
        RenderAssembledRealHelicopter(
            gunType = gunType,
            isFiring = isFiring,
            isReloading = isReloading,
            reloadProgress = reloadProgress
        )
        return
    }

    // Real Assembled Pistol PNGs (from user's zip package)
    val realPistolConfig = when (gunType) {
        GunType.PISTOL_RED -> PistolSkinConfig(
            frameRes = R.drawable.gun_pistol_red_frame,
            slideRes = R.drawable.gun_pistol_red_slide,
            triggerRes = R.drawable.gun_pistol_red_trigger,
            fullRes = R.drawable.gun_pistol_red
        )
        GunType.PISTOL_DESERT -> PistolSkinConfig(
            frameRes = R.drawable.gun_pistol_green_frame,
            slideRes = R.drawable.gun_pistol_green_slide,
            triggerRes = R.drawable.gun_pistol_green_trigger,
            fullRes = R.drawable.gun_pistol_green
        )
        GunType.PISTOL_BLUE, GunType.PISTOL_CHROME -> PistolSkinConfig(
            frameRes = R.drawable.gun_pistol_blue_frame,
            slideRes = R.drawable.gun_pistol_blue_slide,
            triggerRes = R.drawable.gun_pistol_blue_trigger,
            fullRes = R.drawable.gun_pistol_blue
        )
        else -> null
    }

    if (realPistolConfig != null) {
        RenderAssembledRealPistol(
            config = realPistolConfig,
            isFiring = isFiring,
            isReloading = isReloading,
            reloadProgress = reloadProgress
        )
        return
    }

    Box(
        modifier = Modifier
            .width(72.dp)
            .height(38.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            when (gunType.modelStyle) {
                // 1. COBALT TACTICAL PISTOL (Image 1 left blue gun)
                "tactical_blue" -> {
                    // Slide (Upper Frame)
                    drawRoundRect(
                        color = Color(0xFF0077B6),
                        topLeft = Offset(w * 0.12f, h * 0.18f),
                        size = Size(w * 0.68f, h * 0.36f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Slide top highlight
                    drawRoundRect(
                        color = Color(0xFF00B4D8),
                        topLeft = Offset(w * 0.14f, h * 0.18f),
                        size = Size(w * 0.64f, h * 0.12f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    // Rear slide serrations (black grip cuts)
                    for (i in 0..3) {
                        val sx = w * 0.16f + (i * 7f)
                        drawLine(Color(0xFF03045E), Offset(sx, h * 0.22f), Offset(sx, h * 0.50f), strokeWidth = 2.5f)
                    }
                    // Front barrel nozzle / compensator
                    drawRoundRect(
                        color = Color(0xFF023E8A),
                        topLeft = Offset(w * 0.78f, h * 0.25f),
                        size = Size(w * 0.14f, h * 0.22f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    // Lower receiver & tactical trigger guard
                    drawRoundRect(
                        color = Color(0xFF1A1A24),
                        topLeft = Offset(w * 0.20f, h * 0.48f),
                        size = Size(w * 0.28f, h * 0.46f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    // Grip texture lines
                    for (j in 0..2) {
                        val gy = h * 0.60f + (j * 8f)
                        drawLine(Color(0xFF333344), Offset(w * 0.23f, gy), Offset(w * 0.44f, gy), strokeWidth = 2f)
                    }
                    // Ejection port
                    drawRoundRect(
                        color = Color(0xFF03045E),
                        topLeft = Offset(w * 0.44f, h * 0.22f),
                        size = Size(w * 0.15f, h * 0.14f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }

                // 2. DESERT SPEC-OPS PISTOL (Image 2 two-tone gun)
                "desert_two_tone" -> {
                    // Machined Steel Silver Slide
                    drawRoundRect(
                        color = Color(0xFFCFD8DC),
                        topLeft = Offset(w * 0.12f, h * 0.16f),
                        size = Size(w * 0.70f, h * 0.36f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Front diagonal cooling vents
                    for (i in 0..2) {
                        val vx = w * 0.60f + (i * 8f)
                        drawLine(Color(0xFF607D8B), Offset(vx, h * 0.22f), Offset(vx + 4f, h * 0.46f), strokeWidth = 2.5f)
                    }
                    // Desert Tan ribbed grip handle
                    drawRoundRect(
                        color = Color(0xFFFFB300),
                        topLeft = Offset(w * 0.20f, h * 0.48f),
                        size = Size(w * 0.28f, h * 0.46f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    // Grip ribs
                    for (j in 0..3) {
                        val ry = h * 0.54f + (j * 7f)
                        drawLine(Color(0xFFFF8F00), Offset(w * 0.23f, ry), Offset(w * 0.45f, ry), strokeWidth = 2.5f)
                    }
                    // Trigger guard & hammer
                    drawCircle(Color(0xFF37474F), radius = 6f, center = Offset(w * 0.14f, h * 0.26f))
                }

                // 3. CRIMSON ASSAULT PISTOL (Image 1 left red gun)
                "crimson_assault" -> {
                    // Crimson slide
                    drawRoundRect(
                        color = Color(0xFFD50000),
                        topLeft = Offset(w * 0.12f, h * 0.18f),
                        size = Size(w * 0.68f, h * 0.36f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Slide highlight
                    drawRoundRect(
                        color = Color(0xFFFF5252),
                        topLeft = Offset(w * 0.14f, h * 0.18f),
                        size = Size(w * 0.64f, h * 0.10f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    // Dark grip
                    drawRoundRect(
                        color = Color(0xFF212121),
                        topLeft = Offset(w * 0.20f, h * 0.48f),
                        size = Size(w * 0.28f, h * 0.46f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    // Muzzle nozzle
                    drawRoundRect(
                        color = Color(0xFFB71C1C),
                        topLeft = Offset(w * 0.78f, h * 0.25f),
                        size = Size(w * 0.14f, h * 0.22f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }

                // 4. CHROME ENFORCER PISTOL (Image 1 right sleek chrome gun)
                "chrome_enforcer" -> {
                    // Chrome Slide
                    drawRoundRect(
                        color = Color(0xFFECEFF1),
                        topLeft = Offset(w * 0.10f, h * 0.18f),
                        size = Size(w * 0.72f, h * 0.36f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    // Dual White-Dot Sights
                    drawCircle(Color.White, radius = 2.5f, center = Offset(w * 0.14f, h * 0.14f))
                    drawCircle(Color.White, radius = 2.5f, center = Offset(w * 0.76f, h * 0.14f))
                    // Black tactical polymer grip
                    drawRoundRect(
                        color = Color(0xFF263238),
                        topLeft = Offset(w * 0.20f, h * 0.48f),
                        size = Size(w * 0.28f, h * 0.46f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                }

                // 5. SNAKEGUN (Wavy energy coil inside chassis)
                "snakegun" -> {
                    drawRoundRect(
                        color = Color(0xFF00E5FF),
                        topLeft = Offset(w * 0.12f, h * 0.16f),
                        size = Size(w * 0.68f, h * 0.42f),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 7f)
                    )
                    val path = Path()
                    val sx = w * 0.16f
                    val ex = w * 0.74f
                    val wy = h * 0.37f
                    path.moveTo(sx, wy)
                    var cx = sx
                    var up = true
                    while (cx < ex) {
                        val nx = cx + (w * 0.08f)
                        val qy = if (up) wy - 9f else wy + 9f
                        path.quadraticBezierTo(cx + (w * 0.04f), qy, nx, wy)
                        cx = nx
                        up = !up
                    }
                    drawPath(path, color = Color.White, style = Stroke(width = 4f))
                    drawRoundRect(
                        color = Color(0xFF00FFA2),
                        topLeft = Offset(w * 0.78f, h * 0.26f),
                        size = Size(w * 0.14f, h * 0.22f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    drawRoundRect(
                        color = Color(0xFF007799),
                        topLeft = Offset(w * 0.20f, h * 0.52f),
                        size = Size(w * 0.26f, h * 0.42f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                // 6. SHOTGUN (Elongated pump action)
                "shotgun" -> {
                    drawRoundRect(
                        color = Color(0xFF0091EA),
                        topLeft = Offset(w * 0.08f, h * 0.24f),
                        size = Size(w * 0.85f, h * 0.26f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        color = Color(0xFF80D8FF),
                        topLeft = Offset(w * 0.32f, h * 0.36f),
                        size = Size(w * 0.32f, h * 0.22f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        color = Color(0xFF0064B0),
                        topLeft = Offset(w * 0.10f, h * 0.46f),
                        size = Size(w * 0.22f, h * 0.44f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                // 7. REVOLVER (Heavy cylinder)
                else -> {
                    drawRoundRect(
                        color = Color(0xFF0288D1),
                        topLeft = Offset(w * 0.46f, h * 0.22f),
                        size = Size(w * 0.46f, h * 0.26f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        color = Color(0xFFB3E5FC),
                        topLeft = Offset(w * 0.26f, h * 0.18f),
                        size = Size(w * 0.24f, h * 0.36f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFF01579B),
                        topLeft = Offset(w * 0.18f, h * 0.46f),
                        size = Size(w * 0.24f, h * 0.46f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }

        // Realistic Muzzle Flash Burst Flame (as shown in user images)
        if (isFiring) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 18.dp)
                    .size(36.dp, 28.dp)
            ) {
                val fw = size.width
                val fh = size.height

                // Star flame burst
                val flamePath = Path()
                flamePath.moveTo(0f, fh * 0.5f)
                flamePath.lineTo(fw * 0.6f, fh * 0.2f)
                flamePath.lineTo(fw, fh * 0.5f)
                flamePath.lineTo(fw * 0.6f, fh * 0.8f)
                flamePath.close()

                drawPath(flamePath, color = Color(0xFFFF9100))

                val innerFlame = Path()
                innerFlame.moveTo(0f, fh * 0.5f)
                innerFlame.lineTo(fw * 0.4f, fh * 0.35f)
                innerFlame.lineTo(fw * 0.75f, fh * 0.5f)
                innerFlame.lineTo(fw * 0.4f, fh * 0.65f)
                innerFlame.close()

                drawPath(innerFlame, color = Color(0xFFFFEA00))
                drawCircle(Color.White, radius = 5f, center = Offset(fw * 0.2f, fh * 0.5f))
            }
        }

        // Realistic Reload Animation: Ejected mag and circular progress ring
        if (isReloading) {
            // Ejected magazine sliding motion
            val magOffset = (kotlin.math.sin(reloadProgress * Math.PI) * 14f).toFloat()
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 18.dp, y = (magOffset + 6f).dp)
                    .size(8.dp, 14.dp)
            ) {
                drawRoundRect(
                    color = Color(0xFFFFD54F),
                    size = size,
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }

            // Circular reload progress ring above gun
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-14).dp)
                    .size(18.dp)
            ) {
                drawCircle(Color.Black.copy(alpha = 0.65f), radius = size.width / 2f)
                drawCircle(Color.White.copy(alpha = 0.25f), radius = size.width / 2f, style = Stroke(width = 2.5f))
                drawArc(
                    color = Color(0xFF00E5FF),
                    startAngle = -90f,
                    sweepAngle = 360f * reloadProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 3f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// AUTHENTIC CRATE RENDERING FROM boxes_pack.zip (normal_crate, tnt_crate, creeper_crate)
// Rules:
// - Normal crate: idle_0, crack_1 (at 2 HP), crack_2 (at 1 HP), hit_flash on hit.
// - TNT crate: 8 fps idle_0/idle_1 fuse spark, crack_1 (at 1 HP), hit_flash on hit.
// - Creeper crate: 2 fps idle_0/idle_1 glow; on 1st hit, 1.4s shake (shake_0..15 + scale 1.0->1.12 + rotZ + whiteFlash), crack_1/crack_2.
// ---------------------------------------------------------------------------
@Composable
private fun RenderGameBox(
    box: GameBox,
    x: androidx.compose.ui.unit.Dp,
    y: androidx.compose.ui.unit.Dp,
    w: androidx.compose.ui.unit.Dp,
    h: androidx.compose.ui.unit.Dp
) {
    val boxType = box.normalizedBoxType

    // Idle frame ticker (8 fps = 125ms for TNT fuse spark; 2 fps = 500ms for Creeper glow)
    var idleFrame by remember(box.id, boxType) { mutableStateOf(0) }
    if (boxType == "tnt_crate" || (boxType == "creeper_crate" && !box.isCreeperShaking)) {
        val delayMs = if (boxType == "tnt_crate") 125L else 500L
        LaunchedEffect(box.id, boxType, box.isCreeperShaking) {
            while (true) {
                delay(delayMs)
                idleFrame = 1 - idleFrame
            }
        }
    }

    // Hit scale & jitter (animations.json: hit track scale 1.0 -> 0.94 -> 1.0, shake 0.1)
    val isHitFlashing = box.hitFlashTicks > 0
    val hitScale = if (isHitFlashing && !box.isCreeperShaking) 0.94f else 1.0f
    val hitJitterX = if (isHitFlashing && !box.isCreeperShaking) {
        (if (box.hitFlashTicks % 2 == 0) 2.5f else -2.5f).dp
    } else 0.dp

    // Creeper 1.4s shake timeline (animations.json: posX, posY, rotZ, scale 1.0 -> 1.12, whiteFlash)
    val creeperProgress = if (box.isCreeperShaking) (box.creeperShakeTicks / 88f).coerceIn(0f, 1f) else 0f
    val creeperScale = if (box.isCreeperShaking) 1.0f + 0.12f * creeperProgress else 1.0f
    val creeperRotZ = if (box.isCreeperShaking) {
        sin(box.creeperShakeTicks * 1.45f) * (2.5f + 2.5f * creeperProgress)
    } else 0f
    val creeperJitterX = if (box.isCreeperShaking) {
        (sin(box.creeperShakeTicks * 2.1f) * (2.5f + 3.5f * creeperProgress)).dp
    } else 0.dp
    val creeperJitterY = if (box.isCreeperShaking) {
        (cos(box.creeperShakeTicks * 2.6f) * (2.0f + 3.0f * creeperProgress)).dp
    } else 0.dp

    // White flash pulse during Creeper 1.4s shake (matches whiteFlash track in animations.json)
    val isCreeperWhiteFlashPulse = box.isCreeperShaking && (
        (box.creeperShakeTicks in 12..17) ||
        (box.creeperShakeTicks in 25..30) ||
        (box.creeperShakeTicks in 37..42) ||
        (box.creeperShakeTicks in 47..52) ||
        (box.creeperShakeTicks in 56..61) ||
        (box.creeperShakeTicks in 65..70) ||
        (box.creeperShakeTicks in 72..76) ||
        (box.creeperShakeTicks in 78..88)
    )

    val baseSpriteRes = when (boxType) {
        "tnt_crate" -> if (idleFrame == 0) R.drawable.box_tnt_idle_0 else R.drawable.box_tnt_idle_1
        "creeper_crate" -> {
            if (box.isCreeperShaking) {
                val shakeFrameIdx = ((box.creeperShakeTicks * 16) / 88).coerceIn(0, 15)
                getCreeperShakeFrameRes(shakeFrameIdx)
            } else {
                if (idleFrame == 0) R.drawable.box_creeper_idle_0 else R.drawable.box_creeper_idle_1
            }
        }
        else -> R.drawable.box_normal_idle_0
    }

    val crackRes: Int? = when (box.crackStage) {
        1 -> when (boxType) {
            "tnt_crate" -> R.drawable.box_tnt_crack_1
            "creeper_crate" -> R.drawable.box_creeper_crack_1
            else -> R.drawable.box_normal_crack_1
        }
        2 -> when (boxType) {
            "tnt_crate" -> R.drawable.box_tnt_crack_2
            "creeper_crate" -> R.drawable.box_creeper_crack_2
            else -> R.drawable.box_normal_crack_2
        }
        else -> null
    }

    val hitFlashRes = when (boxType) {
        "tnt_crate" -> R.drawable.box_tnt_hit_flash
        "creeper_crate" -> R.drawable.box_creeper_hit_flash
        else -> R.drawable.box_normal_hit_flash
    }

    // Use square aspect visual size so 256x256 crate sprites look crisp and undistorted
    val visualSize = maxOf(w, h)

    Box(
        modifier = Modifier
            .offset(
                x = x - visualSize / 2 + hitJitterX + creeperJitterX,
                y = y - visualSize / 2 + creeperJitterY
            )
            .size(visualSize)
            .scale(hitScale * creeperScale)
            .rotate(creeperRotZ),
        contentAlignment = Alignment.Center
    ) {
        // 1. Base Crate Sprite (idle_0 / idle_1 or creeper shake_0..15)
        Image(
            painter = painterResource(id = baseSpriteRes),
            contentDescription = boxType,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        // 2. Progressive Damage Cracks (crack_1.png / crack_2.png)
        if (crackRes != null) {
            Image(
                painter = painterResource(id = crackRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        // 3. Hit Flash / Creeper White Flash Overlay (hit_flash.png)
        if (isHitFlashing || isCreeperWhiteFlashPulse) {
            val flashAlpha = if (isHitFlashing) 0.85f else 0.70f
            Image(
                painter = painterResource(id = hitFlashRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(flashAlpha),
                contentScale = ContentScale.Fit
            )
        }
    }
}

private fun getCreeperShakeFrameRes(frameIndex: Int): Int {
    return when (frameIndex.coerceIn(0, 15)) {
        0 -> R.drawable.box_creeper_shake_0
        1 -> R.drawable.box_creeper_shake_1
        2 -> R.drawable.box_creeper_shake_2
        3 -> R.drawable.box_creeper_shake_3
        4 -> R.drawable.box_creeper_shake_4
        5 -> R.drawable.box_creeper_shake_5
        6 -> R.drawable.box_creeper_shake_6
        7 -> R.drawable.box_creeper_shake_7
        8 -> R.drawable.box_creeper_shake_8
        9 -> R.drawable.box_creeper_shake_9
        10 -> R.drawable.box_creeper_shake_10
        11 -> R.drawable.box_creeper_shake_11
        12 -> R.drawable.box_creeper_shake_12
        13 -> R.drawable.box_creeper_shake_13
        14 -> R.drawable.box_creeper_shake_14
        else -> R.drawable.box_creeper_shake_15
    }
}

private fun getBoxEffectFrameRes(boxType: String, frameIndex: Int): Int {
    return when (boxType) {
        "tnt_crate" -> when (frameIndex.coerceIn(0, 11)) {
            0 -> R.drawable.box_tnt_blast_0
            1 -> R.drawable.box_tnt_blast_1
            2 -> R.drawable.box_tnt_blast_2
            3 -> R.drawable.box_tnt_blast_3
            4 -> R.drawable.box_tnt_blast_4
            5 -> R.drawable.box_tnt_blast_5
            6 -> R.drawable.box_tnt_blast_6
            7 -> R.drawable.box_tnt_blast_7
            8 -> R.drawable.box_tnt_blast_8
            9 -> R.drawable.box_tnt_blast_9
            10 -> R.drawable.box_tnt_blast_10
            else -> R.drawable.box_tnt_blast_11
        }
        "creeper_crate" -> when (frameIndex.coerceIn(0, 9)) {
            0 -> R.drawable.box_creeper_blast_0
            1 -> R.drawable.box_creeper_blast_1
            2 -> R.drawable.box_creeper_blast_2
            3 -> R.drawable.box_creeper_blast_3
            4 -> R.drawable.box_creeper_blast_4
            5 -> R.drawable.box_creeper_blast_5
            6 -> R.drawable.box_creeper_blast_6
            7 -> R.drawable.box_creeper_blast_7
            8 -> R.drawable.box_creeper_blast_8
            else -> R.drawable.box_creeper_blast_9
        }
        else -> when (frameIndex.coerceIn(0, 7)) {
            0 -> R.drawable.box_normal_dust_0
            1 -> R.drawable.box_normal_dust_1
            2 -> R.drawable.box_normal_dust_2
            3 -> R.drawable.box_normal_dust_3
            4 -> R.drawable.box_normal_dust_4
            5 -> R.drawable.box_normal_dust_5
            6 -> R.drawable.box_normal_dust_6
            else -> R.drawable.box_normal_dust_7
        }
    }
}

private fun getBoxShardDrawableRes(boxType: String, shardIndex: Int): Int {
    return when (boxType) {
        "tnt_crate" -> when (shardIndex.coerceIn(0, 8)) {
            0 -> R.drawable.box_tnt_shard_0
            1 -> R.drawable.box_tnt_shard_1
            2 -> R.drawable.box_tnt_shard_2
            3 -> R.drawable.box_tnt_shard_3
            4 -> R.drawable.box_tnt_shard_4
            5 -> R.drawable.box_tnt_shard_5
            6 -> R.drawable.box_tnt_shard_6
            7 -> R.drawable.box_tnt_shard_7
            else -> R.drawable.box_tnt_shard_8
        }
        "creeper_crate" -> when (shardIndex.coerceIn(0, 8)) {
            0 -> R.drawable.box_creeper_shard_0
            1 -> R.drawable.box_creeper_shard_1
            2 -> R.drawable.box_creeper_shard_2
            3 -> R.drawable.box_creeper_shard_3
            4 -> R.drawable.box_creeper_shard_4
            5 -> R.drawable.box_creeper_shard_5
            6 -> R.drawable.box_creeper_shard_6
            7 -> R.drawable.box_creeper_shard_7
            else -> R.drawable.box_creeper_shard_8
        }
        else -> when (shardIndex.coerceIn(0, 8)) {
            0 -> R.drawable.box_normal_shard_0
            1 -> R.drawable.box_normal_shard_1
            2 -> R.drawable.box_normal_shard_2
            3 -> R.drawable.box_normal_shard_3
            4 -> R.drawable.box_normal_shard_4
            5 -> R.drawable.box_normal_shard_5
            6 -> R.drawable.box_normal_shard_6
            7 -> R.drawable.box_normal_shard_7
            else -> R.drawable.box_normal_shard_8
        }
    }
}

// ---------------------------------------------------------------------------
// PROCEDURAL BATTLE AXE MODEL (with Crimson, Void Amethyst & Royal Gold Skins)
// ---------------------------------------------------------------------------
@Composable
fun RenderBattleAxeModel(
    gunType: GunType,
    isPlayer: Boolean,
    isFiring: Boolean,
    isReloading: Boolean = false
) {
    val bladeColor = when (gunType) {
        GunType.AXE_PURPLE -> Color(0xFF6A1B9A)
        GunType.AXE_GOLD -> Color(0xFFF57F17)
        else -> Color(0xFFB71C1C)
    }
    val edgeColor = when (gunType) {
        GunType.AXE_PURPLE -> Color(0xFFE040FB)
        GunType.AXE_GOLD -> Color(0xFFFFD700)
        else -> Color(0xFFFF1744)
    }
    val runeColor = when (gunType) {
        GunType.AXE_PURPLE -> Color(0xFFEA80FC)
        GunType.AXE_GOLD -> Color(0xFFFFF9C4)
        else -> Color(0xFFFF8A80)
    }
    val glowColor = when (gunType) {
        GunType.AXE_PURPLE -> Color(0x99AA00FF)
        GunType.AXE_GOLD -> Color(0x99FFD700)
        else -> Color(0x99FF1744)
    }

    Box(
        modifier = Modifier
            .width(76.dp)
            .height(46.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. REINFORCED HAFT / SHAFT (Angled combat handle)
            val shaftPath = Path().apply {
                moveTo(w * 0.08f, h * 0.72f)
                lineTo(w * 0.62f, h * 0.30f)
                lineTo(w * 0.66f, h * 0.36f)
                lineTo(w * 0.12f, h * 0.78f)
                close()
            }
            drawPath(
                path = shaftPath,
                color = if (gunType == GunType.AXE_GOLD) Color(0xFF2E241E) else Color(0xFF1E242B)
            )

            // Metallic Grip Wraps along shaft
            for (i in 0..4) {
                val t = 0.14f + i * 0.09f
                val gx = w * t
                val gy = h * (0.74f - t * 0.65f)
                drawLine(
                    color = if (gunType == GunType.AXE_GOLD) Color(0xFFFFD54F) else Color(0xFF455A64),
                    start = Offset(gx, gy),
                    end = Offset(gx + w * 0.035f, gy + h * 0.045f),
                    strokeWidth = 2.5f
                )
            }

            // Pommel (Bottom weighted skull/ring cap)
            drawCircle(
                color = if (gunType == GunType.AXE_GOLD) Color(0xFFFFD700) else Color(0xFF78909C),
                radius = 4.5f,
                center = Offset(w * 0.09f, h * 0.75f)
            )

            // 2. SOCKET / COLLAR (Fastener holding head to shaft)
            val collarPath = Path().apply {
                moveTo(w * 0.58f, h * 0.28f)
                lineTo(w * 0.70f, h * 0.20f)
                lineTo(w * 0.74f, h * 0.38f)
                lineTo(w * 0.62f, h * 0.46f)
                close()
            }
            drawPath(collarPath, color = Color(0xFF37474F))
            drawPath(collarPath, color = edgeColor, style = Stroke(width = 1.5f))

            // 3. REAR COUNTER-SPIKE (Armor piercer on back)
            val rearSpike = Path().apply {
                moveTo(w * 0.60f, h * 0.42f)
                lineTo(w * 0.46f, h * 0.58f)
                lineTo(w * 0.58f, h * 0.48f)
                close()
            }
            drawPath(rearSpike, color = bladeColor)
            drawLine(edgeColor, Offset(w * 0.60f, h * 0.42f), Offset(w * 0.46f, h * 0.58f), strokeWidth = 2f)

            // 4. MAIN BATTLE AXE BLADE (Sweeping bearded axe geometry)
            val mainBlade = Path().apply {
                moveTo(w * 0.68f, h * 0.22f)
                quadraticBezierTo(w * 0.76f, h * 0.08f, w * 0.95f, h * 0.05f)
                quadraticBezierTo(w * 0.86f, h * 0.46f, w * 0.97f, h * 0.74f)
                quadraticBezierTo(w * 0.78f, h * 0.60f, w * 0.64f, h * 0.40f)
                close()
            }
            drawPath(mainBlade, color = bladeColor)

            // Blade Bevel / Razor Cutting Edge
            val bladeEdge = Path().apply {
                moveTo(w * 0.95f, h * 0.05f)
                quadraticBezierTo(w * 0.86f, h * 0.46f, w * 0.97f, h * 0.74f)
            }
            drawPath(
                path = bladeEdge,
                color = edgeColor,
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
            drawPath(
                path = bladeEdge,
                color = Color.White,
                style = Stroke(width = 1.5f, cap = StrokeCap.Round)
            )

            // 5. ETCHED CYBER RUNE
            val runePath = Path().apply {
                moveTo(w * 0.74f, h * 0.28f)
                lineTo(w * 0.83f, h * 0.24f)
                lineTo(w * 0.86f, h * 0.38f)
                lineTo(w * 0.78f, h * 0.42f)
            }
            drawPath(runePath, color = runeColor, style = Stroke(width = 2f))

            // 6. SWING / SLASH TRAIL (When attacking)
            if (isFiring) {
                val slashArc = Path().apply {
                    moveTo(w * 0.88f, h * 0.0f)
                    quadraticBezierTo(w * 1.18f, h * 0.40f, w * 0.98f, h * 0.88f)
                    quadraticBezierTo(w * 1.05f, h * 0.40f, w * 0.88f, h * 0.0f)
                    close()
                }
                drawPath(slashArc, color = glowColor)
                drawPath(slashArc, color = edgeColor, style = Stroke(width = 2.5f))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// ASSEMBLED REAL PISTOL MODEL (from user's extracted textures & config)
// ---------------------------------------------------------------------------
data class PistolSkinConfig(
    val frameRes: Int,
    val slideRes: Int,
    val triggerRes: Int,
    val fullRes: Int
)

@Composable
fun RenderAssembledRealPistol(
    config: PistolSkinConfig,
    isFiring: Boolean,
    isReloading: Boolean = false,
    reloadProgress: Float = 0f
) {
    // Dynamic Slide Rack & Trigger Pull animated state matching game_config.json
    val slideRackOffset = if (isFiring) (-12).dp else 0.dp
    val triggerAngle = if (isFiring) -55f else 0f
    val triggerOffsetX = if (isFiring) (-3).dp else 0.dp

    Box(
        modifier = Modifier
            .width(76.dp)
            .height(54.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!isFiring && !isReloading) {
            // High-resolution pre-assembled PNG from original game assets
            Image(
                painter = painterResource(id = config.fullRes),
                contentDescription = "Pistol",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            // Dynamic Animated Parts Assembly (Slide Rack + Trigger Rotation)
            val slideRackOffset = if (isFiring) (-12).dp else 0.dp
            val triggerAngle = if (isFiring) -55f else 0f
            val triggerOffsetX = if (isFiring) (-3).dp else 0.dp

            // LAYER 1: TRIGGER (sortingOrder = 1, rotates on shot)
            Image(
                painter = painterResource(id = config.triggerRes),
                contentDescription = "Trigger",
                modifier = Modifier
                    .offset(x = (28).dp + triggerOffsetX, y = (16).dp)
                    .size(width = 9.dp, height = 8.dp)
                    .rotate(triggerAngle),
                contentScale = ContentScale.Fit
            )

            // LAYER 2: FRAME (Lower Receiver & Grip, sortingOrder = 1)
            Image(
                painter = painterResource(id = config.frameRes),
                contentDescription = "Pistol Frame",
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = 0.dp, y = 3.dp),
                contentScale = ContentScale.Fit
            )

            // LAYER 3: SLIDE (Upper Assembly, sortingOrder = 4, racks back on shot)
            Image(
                painter = painterResource(id = config.slideRes),
                contentDescription = "Pistol Slide",
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .height(20.dp)
                    .align(Alignment.TopCenter)
                    .offset(x = slideRackOffset + 1.dp, y = (-2).dp),
                contentScale = ContentScale.Fit
            )
        }

        // LAYER 4: REALISTIC MUZZLE FLASH BURST (at muzzlePoint [6.43, 2.87])
        if (isFiring) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 18.dp, y = (-12).dp)
                    .size(38.dp, 28.dp)
            ) {
                val fw = size.width
                val fh = size.height

                val flamePath = Path()
                flamePath.moveTo(0f, fh * 0.5f)
                flamePath.lineTo(fw * 0.6f, fh * 0.15f)
                flamePath.lineTo(fw, fh * 0.5f)
                flamePath.lineTo(fw * 0.6f, fh * 0.85f)
                flamePath.close()

                drawPath(flamePath, color = Color(0xFFFF9100))

                val innerFlame = Path()
                innerFlame.moveTo(0f, fh * 0.5f)
                innerFlame.lineTo(fw * 0.45f, fh * 0.3f)
                innerFlame.lineTo(fw * 0.8f, fh * 0.5f)
                innerFlame.lineTo(fw * 0.45f, fh * 0.7f)
                innerFlame.close()

                drawPath(innerFlame, color = Color(0xFFFFEA00))
                drawCircle(Color.White, radius = 5f, center = Offset(fw * 0.2f, fh * 0.5f))
            }
        }

        // LAYER 5: RELOAD PROGRESS & MAGAZINE EJECTION
        if (isReloading) {
            val magOffset = (kotlin.math.sin(reloadProgress * Math.PI) * 16f).toFloat()
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-8).dp, y = (magOffset + 8f).dp)
                    .size(10.dp, 16.dp)
            ) {
                drawRoundRect(
                    color = Color(0xFF212121),
                    size = size,
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawRoundRect(
                    color = Color(0xFFFFD700),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, 3f),
                    cornerRadius = CornerRadius(1f, 1f)
                )
            }

            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(34.dp)
            ) {
                drawArc(
                    color = Color(0x66000000),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 4f)
                )
                drawArc(
                    color = Color(0xFF00E5FF),
                    startAngle = -90f,
                    sweepAngle = reloadProgress * 360f,
                    useCenter = false,
                    style = Stroke(width = 4f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// ASSEMBLED REAL UZI SMG (from uzi_redesign_bundle: Dark Green, Dark Red, Orange)
// ---------------------------------------------------------------------------
data class UziSkinConfig(
    val gunRes: Int,
    val muzzleFlashRes: Int,
    val bulletRes: Int,
    val glowColor: Color
)

@Composable
fun RenderAssembledRealUzi(
    gunType: GunType,
    isFiring: Boolean,
    isReloading: Boolean = false,
    reloadProgress: Float = 0f
) {
    val config = when (gunType) {
        GunType.UZI_DARKRED -> UziSkinConfig(
            gunRes = R.drawable.gun_uzi_darkred,
            muzzleFlashRes = R.drawable.muzzle_flash_uzi_darkred,
            bulletRes = R.drawable.bullet_uzi_darkred,
            glowColor = Color(0xFFFF1744)
        )
        GunType.UZI_ORANGE -> UziSkinConfig(
            gunRes = R.drawable.gun_uzi_orange,
            muzzleFlashRes = R.drawable.muzzle_flash_uzi_orange,
            bulletRes = R.drawable.bullet_uzi_orange,
            glowColor = Color(0xFFFF9100)
        )
        else -> UziSkinConfig(
            gunRes = R.drawable.gun_uzi_green,
            muzzleFlashRes = R.drawable.muzzle_flash_uzi_green,
            bulletRes = R.drawable.bullet_uzi_green,
            glowColor = Color(0xFF00E676)
        )
    }

    // Recoil Animation matching clip_shake_green.json: kicks -10dp X, tilts +6 deg on shot
    val recoilOffset = if (isFiring) (-10).dp else 0.dp
    val recoilAngle = if (isFiring) 6f else 0f

    // Reload animation matching clip_reload.json: gun tilts up +20 deg, dips down
    val reloadOffsetY = if (isReloading) 6.dp else 0.dp
    val reloadAngle = if (isReloading) 20f else 0f

    Box(
        modifier = Modifier
            .width(105.dp)
            .height(64.dp)
            .offset(x = recoilOffset, y = reloadOffsetY)
            .rotate(recoilAngle + reloadAngle),
        contentAlignment = Alignment.Center
    ) {
        // High-res authentic Uzi PNG (100% transparent cutout, zero white background)
        Image(
            painter = painterResource(id = config.gunRes),
            contentDescription = "Uzi SMG",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        // Authentic Muzzle Flash Burst at front barrel tip [7.54, 2.34]
        if (isFiring) {
            Image(
                painter = painterResource(id = config.muzzleFlashRes),
                contentDescription = "Uzi Muzzle Flash",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 34.dp, y = (-9).dp)
                    .size(width = 56.dp, height = 38.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Reload magazine animation & circular progress ring
        if (isReloading) {
            val magEjectOffset = (kotlin.math.sin(reloadProgress * Math.PI) * 18f).toFloat()
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-4).dp, y = (magEjectOffset + 6f).dp)
                    .size(width = 10.dp, height = 20.dp)
            ) {
                drawRoundRect(
                    color = Color(0xFF1E272E),
                    size = size,
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawRoundRect(
                    color = config.glowColor,
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, 4f),
                    cornerRadius = CornerRadius(1f, 1f)
                )
            }

            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-16).dp)
                    .size(24.dp)
            ) {
                drawCircle(Color.Black.copy(alpha = 0.7f), radius = size.width / 2f)
                drawCircle(Color.White.copy(alpha = 0.25f), radius = size.width / 2f, style = Stroke(width = 2.5f))
                drawArc(
                    color = config.glowColor,
                    startAngle = -90f,
                    sweepAngle = 360f * reloadProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 3.5f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// REAL ASSEMBLED AK-47 RIFLE MODEL (from ak47_full_pack: Classic Wood, Burnt Orange, Tactical Green, Crimson Shadow)
// ---------------------------------------------------------------------------
data class Ak47SkinConfig(
    val gunRes: Int,
    val muzzleFlashRes: Int,
    val bulletRes: Int,
    val glowColor: Color
)

@Composable
fun RenderAssembledRealAk47(
    gunType: GunType,
    isFiring: Boolean,
    isReloading: Boolean = false,
    reloadProgress: Float = 0f
) {
    val config = when (gunType) {
        GunType.AK47_BURNT_ORANGE -> Ak47SkinConfig(
            gunRes = R.drawable.gun_ak47_burnt_orange,
            muzzleFlashRes = R.drawable.muzzle_flash_ak47_1,
            bulletRes = R.drawable.bullet_ak47,
            glowColor = Color(0xFFD35400)
        )
        GunType.AK47_DARK_GREEN -> Ak47SkinConfig(
            gunRes = R.drawable.gun_ak47_dark_green,
            muzzleFlashRes = R.drawable.muzzle_flash_ak47_1,
            bulletRes = R.drawable.bullet_ak47,
            glowColor = Color(0xFF27AE60)
        )
        GunType.AK47_DARK_RED -> Ak47SkinConfig(
            gunRes = R.drawable.gun_ak47_dark_red,
            muzzleFlashRes = R.drawable.muzzle_flash_ak47_2,
            bulletRes = R.drawable.bullet_ak47,
            glowColor = Color(0xFFC0392B)
        )
        else -> Ak47SkinConfig(
            gunRes = R.drawable.gun_ak47_default,
            muzzleFlashRes = R.drawable.muzzle_flash_ak47_1,
            bulletRes = R.drawable.bullet_ak47,
            glowColor = Color(0xFFFF9100)
        )
    }

    // Recoil Animation: kicks back -12dp X, tilts +5 deg on shot
    val recoilOffset = if (isFiring) (-12).dp else 0.dp
    val recoilAngle = if (isFiring) 5f else 0f

    // Reload animation: gun tilts up +18 deg
    val reloadOffsetY = if (isReloading) 6.dp else 0.dp
    val reloadAngle = if (isReloading) 18f else 0f

    Box(
        modifier = Modifier
            .width(115.dp)
            .height(60.dp)
            .offset(x = recoilOffset, y = reloadOffsetY)
            .rotate(recoilAngle + reloadAngle),
        contentAlignment = Alignment.Center
    ) {
        // Authentic AK-47 PNG from user's asset pack (100% transparent cutout)
        Image(
            painter = painterResource(id = config.gunRes),
            contentDescription = "AK-47 Rifle",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        // Authentic Muzzle Flash Burst at barrel tip
        if (isFiring) {
            Image(
                painter = painterResource(id = config.muzzleFlashRes),
                contentDescription = "AK-47 Muzzle Flash",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 34.dp, y = (-4).dp)
                    .size(width = 52.dp, height = 36.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Reload magazine animation & circular progress ring
        if (isReloading) {
            val magEjectOffset = (kotlin.math.sin(reloadProgress * Math.PI) * 18f).toFloat()
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-2).dp, y = (magEjectOffset + 8f).dp)
                    .size(width = 10.dp, height = 20.dp)
            ) {
                drawRoundRect(
                    color = Color(0xFF1E272E),
                    size = size,
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawRoundRect(
                    color = config.glowColor,
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, 4f),
                    cornerRadius = CornerRadius(1f, 1f)
                )
            }

            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-16).dp)
                    .size(24.dp)
            ) {
                drawCircle(Color.Black.copy(alpha = 0.7f), radius = size.width / 2f)
                drawCircle(Color.White.copy(alpha = 0.25f), radius = size.width / 2f, style = Stroke(width = 2.5f))
                drawArc(
                    color = config.glowColor,
                    startAngle = -90f,
                    sweepAngle = 360f * reloadProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 3.5f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// REAL ASSEMBLED SCAR-L RIFLE MODEL (from scar_v2: Tactical Green, Crimson Shadow, Solar Flare)
// ---------------------------------------------------------------------------
data class ScarSkinConfig(
    val gunRes: Int,
    val muzzleFlashRes: Int,
    val bulletRes: Int,
    val glowColor: Color
)

@Composable
fun RenderAssembledRealScar(
    gunType: GunType,
    isFiring: Boolean,
    isReloading: Boolean = false,
    reloadProgress: Float = 0f
) {
    val config = when (gunType) {
        GunType.SCAR_DARKRED -> ScarSkinConfig(
            gunRes = R.drawable.gun_scar_darkred,
            muzzleFlashRes = R.drawable.muzzle_flash_scar_darkred,
            bulletRes = R.drawable.bullet_scar_darkred,
            glowColor = Color(0xFFFF1744)
        )
        GunType.SCAR_ORANGE -> ScarSkinConfig(
            gunRes = R.drawable.gun_scar_orange,
            muzzleFlashRes = R.drawable.muzzle_flash_scar_orange,
            bulletRes = R.drawable.bullet_scar_orange,
            glowColor = Color(0xFFFF9100)
        )
        else -> ScarSkinConfig(
            gunRes = R.drawable.gun_scar_darkgreen,
            muzzleFlashRes = R.drawable.muzzle_flash_scar_darkgreen,
            bulletRes = R.drawable.bullet_scar_darkgreen,
            glowColor = Color(0xFF00E676)
        )
    }

    // Recoil Animation: kicks back -11dp X, tilts +5 deg on shot
    val recoilOffset = if (isFiring) (-11).dp else 0.dp
    val recoilAngle = if (isFiring) 5f else 0f

    // Reload animation: gun tilts up +18 deg
    val reloadOffsetY = if (isReloading) 6.dp else 0.dp
    val reloadAngle = if (isReloading) 18f else 0f

    Box(
        modifier = Modifier
            .width(115.dp)
            .height(60.dp)
            .offset(x = recoilOffset, y = reloadOffsetY)
            .rotate(recoilAngle + reloadAngle),
        contentAlignment = Alignment.Center
    ) {
        // High-res authentic SCAR-L PNG from scar_v2 asset pack (100% transparent cutout)
        Image(
            painter = painterResource(id = config.gunRes),
            contentDescription = "SCAR-L Rifle",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        // Authentic Muzzle Flash Burst at barrel tip
        if (isFiring) {
            Image(
                painter = painterResource(id = config.muzzleFlashRes),
                contentDescription = "SCAR Muzzle Flash",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 32.dp, y = (-4).dp)
                    .size(width = 52.dp, height = 36.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Reload magazine animation & circular progress ring
        if (isReloading) {
            val magEjectOffset = (kotlin.math.sin(reloadProgress * Math.PI) * 18f).toFloat()
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-2).dp, y = (magEjectOffset + 8f).dp)
                    .size(width = 10.dp, height = 20.dp)
            ) {
                drawRoundRect(
                    color = Color(0xFF1E272E),
                    size = size,
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawRoundRect(
                    color = config.glowColor,
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, 4f),
                    cornerRadius = CornerRadius(1f, 1f)
                )
            }

            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-16).dp)
                    .size(24.dp)
            ) {
                drawCircle(Color.Black.copy(alpha = 0.7f), radius = size.width / 2f)
                drawCircle(Color.White.copy(alpha = 0.25f), radius = size.width / 2f, style = Stroke(width = 2.5f))
                drawArc(
                    color = config.glowColor,
                    startAngle = -90f,
                    sweepAngle = 360f * reloadProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 3.5f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// REAL ASSEMBLED HELICOPTER GUNSHIP MODEL (from helicopter_new_skins_small zip)
// ---------------------------------------------------------------------------
data class HelicopterSkinConfig(
    val frame0Res: Int,
    val frame1Res: Int,
    val muzzleFlashRes: Int,
    val bulletRes: Int,
    val casingRes: Int,
    val glowColor: Color
)

@Composable
fun RenderAssembledRealHelicopter(
    gunType: GunType,
    isFiring: Boolean,
    isReloading: Boolean = false,
    reloadProgress: Float = 0f
) {
    val config = when (gunType) {
        GunType.HELI_INFERNO_REAPER -> HelicopterSkinConfig(
            frame0Res = R.drawable.heli_inferno_reaper_0,
            frame1Res = R.drawable.heli_inferno_reaper_1,
            muzzleFlashRes = R.drawable.muzzle_flash_heli_inferno_reaper,
            bulletRes = R.drawable.bullet_heli_inferno_reaper,
            casingRes = R.drawable.casing_heli_inferno_reaper,
            glowColor = Color(0xFFFF1744)
        )
        GunType.HELI_TOXIC_MAMBA -> HelicopterSkinConfig(
            frame0Res = R.drawable.heli_toxic_mamba_0,
            frame1Res = R.drawable.heli_toxic_mamba_1,
            muzzleFlashRes = R.drawable.muzzle_flash_heli_toxic_mamba,
            bulletRes = R.drawable.bullet_heli_toxic_mamba,
            casingRes = R.drawable.casing_heli_toxic_mamba,
            glowColor = Color(0xFF00E676)
        )
        GunType.HELI_ROYAL_AURUM -> HelicopterSkinConfig(
            frame0Res = R.drawable.heli_royal_aurum_0,
            frame1Res = R.drawable.heli_royal_aurum_1,
            muzzleFlashRes = R.drawable.muzzle_flash_heli_royal_aurum,
            bulletRes = R.drawable.bullet_heli_royal_aurum,
            casingRes = R.drawable.casing_heli_royal_aurum,
            glowColor = Color(0xFFFFD700)
        )
        GunType.HELI_ARCTIC_FROST -> HelicopterSkinConfig(
            frame0Res = R.drawable.heli_arctic_frost_0,
            frame1Res = R.drawable.heli_arctic_frost_1,
            muzzleFlashRes = R.drawable.muzzle_flash_heli_arctic_frost,
            bulletRes = R.drawable.bullet_heli_arctic_frost,
            casingRes = R.drawable.casing_heli_arctic_frost,
            glowColor = Color(0xFF80D8FF)
        )
        GunType.HELI_PLASMA_VIOLET -> HelicopterSkinConfig(
            frame0Res = R.drawable.heli_plasma_violet_0,
            frame1Res = R.drawable.heli_plasma_violet_1,
            muzzleFlashRes = R.drawable.muzzle_flash_heli_plasma_violet,
            bulletRes = R.drawable.bullet_heli_plasma_violet,
            casingRes = R.drawable.casing_heli_plasma_violet,
            glowColor = Color(0xFFE040FB)
        )
        else -> HelicopterSkinConfig(
            frame0Res = R.drawable.heli_cyber_phantom_0,
            frame1Res = R.drawable.heli_cyber_phantom_1,
            muzzleFlashRes = R.drawable.muzzle_flash_heli_cyber_phantom,
            bulletRes = R.drawable.bullet_heli_cyber_phantom,
            casingRes = R.drawable.casing_heli_cyber_phantom,
            glowColor = Color(0xFF00E5FF)
        )
    }

    // Continuous 2-frame high-speed rotor blade animation
    var rotorFrame by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(55L)
            rotorFrame = 1 - rotorFrame
        }
    }

    val recoilOffset = if (isFiring) (-8).dp else 0.dp
    val reloadOffsetY = if (isReloading) 5.dp else 0.dp

    Box(
        modifier = Modifier
            .width(260.dp)
            .height(168.dp)
            .offset(x = recoilOffset, y = reloadOffsetY),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = if (rotorFrame == 0) config.frame0Res else config.frame1Res),
            contentDescription = "Attack Helicopter",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        if (isFiring) {
            Image(
                painter = painterResource(id = config.muzzleFlashRes),
                contentDescription = "Helicopter Muzzle Flash",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 55.dp, y = 24.dp)
                    .size(width = 95.dp, height = 80.dp),
                contentScale = ContentScale.Fit
            )
        }

        if (isReloading) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-12).dp)
                    .size(24.dp)
            ) {
                drawCircle(Color.Black.copy(alpha = 0.7f), radius = size.width / 2f)
                drawCircle(Color.White.copy(alpha = 0.25f), radius = size.width / 2f, style = Stroke(width = 2.5f))
                drawArc(
                    color = config.glowColor,
                    startAngle = -90f,
                    sweepAngle = 360f * reloadProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 3.5f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// REAL BULLET, BULLET TRAIL ("PUCHH"), AND CASING ASSET RESOLVERS
// ---------------------------------------------------------------------------
private fun getRealBulletAndTrailRes(gunType: GunType): Pair<Int, Int?> {
    return when (gunType) {
        // Helicopter skins (bullet PNG includes glowing head + long energy tail)
        GunType.HELI_CYBER_PHANTOM -> R.drawable.bullet_heli_cyber_phantom to null
        GunType.HELI_INFERNO_REAPER -> R.drawable.bullet_heli_inferno_reaper to null
        GunType.HELI_TOXIC_MAMBA -> R.drawable.bullet_heli_toxic_mamba to null
        GunType.HELI_ROYAL_AURUM -> R.drawable.bullet_heli_royal_aurum to null
        GunType.HELI_ARCTIC_FROST -> R.drawable.bullet_heli_arctic_frost to null
        GunType.HELI_PLASMA_VIOLET -> R.drawable.bullet_heli_plasma_violet to null

        // SCAR-L skins (real SCAR bullet + SCAR trail PNG)
        GunType.SCAR_DARKGREEN -> R.drawable.bullet_scar_darkgreen to R.drawable.bullet_trail_scar_darkgreen
        GunType.SCAR_DARKRED -> R.drawable.bullet_scar_darkred to R.drawable.bullet_trail_scar_darkred
        GunType.SCAR_ORANGE -> R.drawable.bullet_scar_orange to R.drawable.bullet_trail_scar_orange

        // Uzi skins (real Uzi bullet + Uzi trail PNG)
        GunType.UZI_GREEN -> R.drawable.bullet_uzi_green to R.drawable.bullet_trail_uzi_green
        GunType.UZI_DARKRED -> R.drawable.bullet_uzi_darkred to R.drawable.bullet_trail_uzi_darkred
        GunType.UZI_ORANGE -> R.drawable.bullet_uzi_orange to R.drawable.bullet_trail_uzi_orange

        // AK-47 skins (real AK-47 bullet + matching trail PNG)
        GunType.AK47_DARK_GREEN -> R.drawable.bullet_ak47 to R.drawable.bullet_trail_scar_darkgreen
        GunType.AK47_DARK_RED -> R.drawable.bullet_ak47 to R.drawable.bullet_trail_scar_darkred
        GunType.AK47_BURNT_ORANGE, GunType.AK47_DEFAULT -> R.drawable.bullet_ak47 to R.drawable.bullet_trail_scar_orange

        // Pistols & other firearms
        GunType.PISTOL_RED -> R.drawable.bullet_ak47 to R.drawable.bullet_trail_scar_darkred
        GunType.PISTOL_DESERT -> R.drawable.bullet_ak47 to R.drawable.bullet_trail_scar_orange
        else -> R.drawable.bullet_ak47 to R.drawable.bullet_trail_scar_darkgreen
    }
}

private fun getRealCasingRes(gunType: GunType): Int {
    return when (gunType) {
        GunType.HELI_CYBER_PHANTOM -> R.drawable.casing_heli_cyber_phantom
        GunType.HELI_INFERNO_REAPER -> R.drawable.casing_heli_inferno_reaper
        GunType.HELI_TOXIC_MAMBA -> R.drawable.casing_heli_toxic_mamba
        GunType.HELI_ROYAL_AURUM -> R.drawable.casing_heli_royal_aurum
        GunType.HELI_ARCTIC_FROST -> R.drawable.casing_heli_arctic_frost
        GunType.HELI_PLASMA_VIOLET -> R.drawable.casing_heli_plasma_violet
        GunType.SCAR_DARKGREEN -> R.drawable.casing_scar_darkgreen
        GunType.SCAR_DARKRED -> R.drawable.casing_scar_darkred
        GunType.SCAR_ORANGE -> R.drawable.casing_scar_orange
        GunType.UZI_GREEN -> R.drawable.casing_uzi_green
        GunType.UZI_DARKRED -> R.drawable.casing_uzi_darkred
        GunType.UZI_ORANGE -> R.drawable.casing_uzi_orange
        else -> R.drawable.casing_ak47
    }
}


