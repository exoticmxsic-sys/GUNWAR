package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.HUDDashButton
import com.example.ui.components.HUDFireButton
import com.example.ui.components.HUDReloadButton
import com.example.ui.components.ParallelogramShape
import com.example.ui.components.ProceduralGridBackground
import com.example.ui.components.StylizedMenacingSkullIcon
import com.example.ui.components.VirtualJoystick
import com.example.ui.theme.LevelBadgeBorder
import com.example.ui.viewmodel.CustomHudProfile
import com.example.ui.viewmodel.HudControlConfig
import com.example.ui.viewmodel.LobbyUiState
import kotlin.math.roundToInt

@Composable
fun CustomHudEditorScreen(
    uiState: LobbyUiState,
    onSelectHudSlot: (Int) -> Unit,
    onSelectControl: (String) -> Unit = {},
    onUpdateVisibility: (Int) -> Unit,
    onUpdateSize: (Int) -> Unit,
    onUpdateControlPos: (controlName: String, xRatio: Float, yRatio: Float) -> Unit,
    onResetDefault: () -> Unit,
    onSaveAndExit: () -> Unit,
    onExit: () -> Unit
) {
    val activeProfile = if (uiState.activeHudSlot == 1) uiState.hud1Profile else uiState.hud2Profile
    val selectedControl = uiState.selectedEditorControl.uppercase()
    val activeControlConfig = activeProfile.getControl(selectedControl)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("custom_hud_editor_screen")
    ) {
        val screenWidthPx = constraints.maxWidth.toFloat().takeIf { it > 0f && it.isFinite() } ?: 1200f
        val screenHeightPx = constraints.maxHeight.toFloat().takeIf { it > 0f && it.isFinite() } ?: 600f

        // 1. CYAN PROCEDURAL CYBER GRID BACKGROUND
        ProceduralGridBackground(
            targetColor = Color(0xFF0B6A78),
            gridStyleVariant = uiState.gridStyleVariant,
            heatLevel = 0f,
            gridSizeDp = 40f,
            subdivisions = 4,
            gridOpacity = 0.45f
        )

        // 2. INDIVIDUAL INTERACTIVE DRAGGABLE CONTROLS ACROSS ENTIRE SCREEN
        // User Requirement: "Kisi bhi button ka alg alg size and location set kr ske proper and visibility sab kuj proper alg alg set kr ske"

        // ==========================================
        // CONTROL A: TOP HEALTH BARS (PLAYER & ENEMY HP)
        // ==========================================
        val healthCfg = activeProfile.topHealths
        val healthXPx = (healthCfg.xRatio * screenWidthPx).roundToInt()
        val healthYPx = (healthCfg.yRatio * screenHeightPx).roundToInt()
        val isHealthSelected = selectedControl in listOf("HEALTH", "TOP_HEALTHS", "HEALTHS")

        Box(
            modifier = Modifier
                .offset { IntOffset(healthXPx - 240, healthYPx - 26) }
                .scale(healthCfg.sizePercent / 100f)
                .alpha((healthCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
                .clickable { onSelectControl("HEALTH") }
                .pointerInput(uiState.activeHudSlot) {
                    detectDragGestures(
                        onDragStart = { onSelectControl("HEALTH") }
                    ) { change, dragAmount ->
                        change.consume()
                        val newX = ((healthXPx + dragAmount.x) / screenWidthPx).coerceIn(0.18f, 0.82f)
                        val newY = ((healthYPx + dragAmount.y) / screenHeightPx).coerceIn(0.04f, 0.90f)
                        onUpdateControlPos("HEALTH", newX, newY)
                    }
                }
                .then(
                    if (isHealthSelected) {
                        Modifier
                            .border(2.dp, Color(0xFF00E5FF), RoundedCornerShape(12.dp))
                            .background(Color(0x3300E5FF), RoundedCornerShape(12.dp))
                            .padding(4.dp)
                    } else Modifier.padding(4.dp)
                )
        ) {
            Row(
                modifier = Modifier.width(480.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Player HP Preview
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .shadow(6.dp, CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFFFF5252), Color(0xFFD50000))), CircleShape)
                            .border(2.dp, Color(0xFF00E5FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(28.dp)
                            .background(Color(0xFF063A47), ParallelogramShape(skewWidth = 12f))
                            .border(1.5.dp, Color(0xFF00E5FF), ParallelogramShape(skewWidth = 12f))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text("PLAYER: 200/200", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Enemy HP Preview
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(28.dp)
                            .background(Color(0xFF063A47), ParallelogramShape(skewWidth = 12f))
                            .border(1.5.dp, Color(0xFF00E5FF), ParallelogramShape(skewWidth = 12f))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text("ENEMY: 200/200", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    StylizedMenacingSkullIcon(modifier = Modifier.size(34.dp))
                }
            }
        }

        // ==========================================
        // CONTROL B: VIRTUAL JOYSTICK
        // ==========================================
        val joyCfg = activeProfile.joystick
        val joyXPx = (joyCfg.xRatio * screenWidthPx).roundToInt()
        val joyYPx = (joyCfg.yRatio * screenHeightPx).roundToInt()
        val isJoySelected = selectedControl == "JOYSTICK"

        Box(
            modifier = Modifier
                .offset { IntOffset(joyXPx - 68, joyYPx - 68) }
                .scale(joyCfg.sizePercent / 100f)
                .alpha((joyCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
                .clickable { onSelectControl("JOYSTICK") }
                .pointerInput(uiState.activeHudSlot) {
                    detectDragGestures(
                        onDragStart = { onSelectControl("JOYSTICK") }
                    ) { change, dragAmount ->
                        change.consume()
                        val newX = ((joyXPx + dragAmount.x) / screenWidthPx).coerceIn(0.06f, 0.94f)
                        val newY = ((joyYPx + dragAmount.y) / screenHeightPx).coerceIn(0.08f, 0.92f)
                        onUpdateControlPos("JOYSTICK", newX, newY)
                    }
                }
                .then(
                    if (isJoySelected) {
                        Modifier
                            .border(2.dp, Color(0xFF00E5FF), CircleShape)
                            .background(Color(0x3300E5FF), CircleShape)
                            .padding(6.dp)
                    } else Modifier.padding(6.dp)
                )
        ) {
            VirtualJoystick(onJoystickMove = { _, _ -> })
        }

        // ==========================================
        // CONTROL C: FIRE BUTTON
        // ==========================================
        val fireCfg = activeProfile.fireButton
        val fireXPx = (fireCfg.xRatio * screenWidthPx).roundToInt()
        val fireYPx = (fireCfg.yRatio * screenHeightPx).roundToInt()
        val isFireSelected = selectedControl == "FIRE"

        Box(
            modifier = Modifier
                .offset { IntOffset(fireXPx - 51, fireYPx - 51) }
                .scale(fireCfg.sizePercent / 100f)
                .alpha((fireCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
                .clickable { onSelectControl("FIRE") }
                .pointerInput(uiState.activeHudSlot) {
                    detectDragGestures(
                        onDragStart = { onSelectControl("FIRE") }
                    ) { change, dragAmount ->
                        change.consume()
                        val newX = ((fireXPx + dragAmount.x) / screenWidthPx).coerceIn(0.06f, 0.94f)
                        val newY = ((fireYPx + dragAmount.y) / screenHeightPx).coerceIn(0.08f, 0.92f)
                        onUpdateControlPos("FIRE", newX, newY)
                    }
                }
                .then(
                    if (isFireSelected) {
                        Modifier
                            .border(2.5.dp, Color(0xFF00E5FF), CircleShape)
                            .background(Color(0x3300E5FF), CircleShape)
                            .padding(4.dp)
                    } else Modifier.padding(4.dp)
                )
        ) {
            HUDFireButton(scale = 1.0f, onClick = { onSelectControl("FIRE") })
        }

        // ==========================================
        // CONTROL D: DASH BUTTON
        // ==========================================
        val dashCfg = activeProfile.dashButton
        val dashXPx = (dashCfg.xRatio * screenWidthPx).roundToInt()
        val dashYPx = (dashCfg.yRatio * screenHeightPx).roundToInt()
        val isDashSelected = selectedControl == "DASH"

        Box(
            modifier = Modifier
                .offset { IntOffset(dashXPx - 26, dashYPx - 26) }
                .scale(dashCfg.sizePercent / 100f)
                .alpha((dashCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
                .clickable { onSelectControl("DASH") }
                .pointerInput(uiState.activeHudSlot) {
                    detectDragGestures(
                        onDragStart = { onSelectControl("DASH") }
                    ) { change, dragAmount ->
                        change.consume()
                        val newX = ((dashXPx + dragAmount.x) / screenWidthPx).coerceIn(0.06f, 0.94f)
                        val newY = ((dashYPx + dragAmount.y) / screenHeightPx).coerceIn(0.08f, 0.92f)
                        onUpdateControlPos("DASH", newX, newY)
                    }
                }
                .then(
                    if (isDashSelected) {
                        Modifier
                            .border(2.dp, Color(0xFF00E5FF), CircleShape)
                            .background(Color(0x3300E5FF), CircleShape)
                            .padding(4.dp)
                    } else Modifier.padding(4.dp)
                )
        ) {
            HUDDashButton(
                isActive = false,
                activeSecRemaining = 0f,
                cooldownSecRemaining = 0,
                onClick = { onSelectControl("DASH") }
            )
        }

        // ==========================================
        // CONTROL E: RELOAD BUTTON
        // ==========================================
        val reloadCfg = activeProfile.reloadButton
        val reloadXPx = (reloadCfg.xRatio * screenWidthPx).roundToInt()
        val reloadYPx = (reloadCfg.yRatio * screenHeightPx).roundToInt()
        val isReloadSelected = selectedControl == "RELOAD"

        Box(
            modifier = Modifier
                .offset { IntOffset(reloadXPx - 26, reloadYPx - 26) }
                .scale(reloadCfg.sizePercent / 100f)
                .alpha((reloadCfg.visibilityPercent / 100f).coerceIn(0.2f, 1f))
                .clickable { onSelectControl("RELOAD") }
                .pointerInput(uiState.activeHudSlot) {
                    detectDragGestures(
                        onDragStart = { onSelectControl("RELOAD") }
                    ) { change, dragAmount ->
                        change.consume()
                        val newX = ((reloadXPx + dragAmount.x) / screenWidthPx).coerceIn(0.06f, 0.94f)
                        val newY = ((reloadYPx + dragAmount.y) / screenHeightPx).coerceIn(0.08f, 0.92f)
                        onUpdateControlPos("RELOAD", newX, newY)
                    }
                }
                .then(
                    if (isReloadSelected) {
                        Modifier
                            .border(2.dp, Color(0xFF00E5FF), CircleShape)
                            .background(Color(0x3300E5FF), CircleShape)
                            .padding(4.dp)
                    } else Modifier.padding(4.dp)
                )
        ) {
            HUDReloadButton(
                isReloading = false,
                reloadProgress = 0f,
                isFullSupplyReloading = false,
                supplyReloadSecondsRemaining = 0f,
                onClick = { onSelectControl("RELOAD") }
            )
        }

        // ==========================================
        // 3. CENTRAL CONTROL CUSTOMIZATION WINDOW
        // ==========================================
        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .width(460.dp)
                .wrapContentHeight()
                .testTag("custom_hud_editor_panel"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF041824).copy(alpha = 0.95f),
            border = androidx.compose.foundation.BorderStroke(2.dp, LevelBadgeBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Badge
                Box(
                    modifier = Modifier
                        .width(280.dp)
                        .height(34.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF006680), Color(0xFF003846))),
                            shape = ParallelogramShape(skewWidth = 14f)
                        )
                        .border(1.5.dp, LevelBadgeBorder, shape = ParallelogramShape(skewWidth = 14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CUSTOM HUD EDITOR",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 17.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // HUD 1 vs HUD 2 Slots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HudTabButton(
                        label = "HUD 1",
                        isSelected = uiState.activeHudSlot == 1,
                        modifier = Modifier.weight(1f)
                    ) { onSelectHudSlot(1) }

                    HudTabButton(
                        label = "HUD 2",
                        isSelected = uiState.activeHudSlot == 2,
                        modifier = Modifier.weight(1f)
                    ) { onSelectHudSlot(2) }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Control Selector Chips (Individual Controls)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("JOYSTICK", "FIRE", "DASH", "RELOAD", "HEALTH").forEach { ctrlName ->
                        val isCurr = selectedControl == ctrlName
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .background(
                                    if (isCurr) Color(0xFF00E5FF) else Color(0x3300E5FF),
                                    RoundedCornerShape(6.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isCurr) Color.White else Color(0x6600E5FF),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectControl(ctrlName) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ctrlName,
                                color = if (isCurr) Color(0xFF002233) else Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Selected Control Label Tag
                Text(
                    text = "EDITING: $selectedControl",
                    color = Color(0xFF00E5FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Slider 1: SELECTED CONTROL VISIBILITY
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "VISIBILITY",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                        Text(
                            text = "${activeControlConfig.visibilityPercent}%",
                            color = Color(0xFF00E5FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Slider(
                        value = activeControlConfig.visibilityPercent.toFloat(),
                        onValueChange = { onUpdateVisibility(it.roundToInt()) },
                        valueRange = 20f..100f,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF80EEFF),
                            activeTrackColor = LevelBadgeBorder,
                            inactiveTrackColor = Color(0x6600E5FF)
                        )
                    )
                }

                // Slider 2: SELECTED CONTROL SIZE
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "SIZE",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                        Text(
                            text = "${activeControlConfig.sizePercent}%",
                            color = Color(0xFF00E5FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Slider(
                        value = activeControlConfig.sizePercent.toFloat(),
                        onValueChange = { onUpdateSize(it.roundToInt()) },
                        valueRange = 50f..160f,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF80EEFF),
                            activeTrackColor = LevelBadgeBorder,
                            inactiveTrackColor = Color(0x6600E5FF)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Bar (Exit, Default, Save)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorActionButton(
                        icon = Icons.Default.ExitToApp,
                        label = "Exit",
                        modifier = Modifier.weight(1f),
                        onClick = onExit
                    )

                    EditorActionButton(
                        icon = Icons.Default.Refresh,
                        label = "Default",
                        modifier = Modifier.weight(1f),
                        onClick = onResetDefault
                    )

                    EditorActionButton(
                        icon = Icons.Default.Save,
                        label = "Save",
                        modifier = Modifier.weight(1f),
                        onClick = onSaveAndExit
                    )
                }
            }
        }
    }
}

@Composable
private fun HudTabButton(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .shadow(if (isSelected) 6.dp else 0.dp, RoundedCornerShape(8.dp))
            .background(
                if (isSelected) Brush.verticalGradient(listOf(Color(0xFF00B0FF), Color(0xFF0066FF)))
                else Brush.verticalGradient(listOf(Color(0xFF042433), Color(0xFF021621))),
                RoundedCornerShape(8.dp)
            )
            .border(
                1.5.dp,
                if (isSelected) LevelBadgeBorder else Color(0x4400E5FF),
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic
        )
    }
}

@Composable
private fun EditorActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .background(Color(0x44000000), RoundedCornerShape(8.dp))
            .border(1.dp, LevelBadgeBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, tint = LevelBadgeBorder, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            )
        }
    }
}
