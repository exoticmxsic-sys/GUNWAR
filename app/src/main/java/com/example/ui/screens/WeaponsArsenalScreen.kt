package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HapticManager
import com.example.audio.SoundManager
import com.example.game.GunType
import com.example.ui.components.ProceduralGridBackground

data class WeaponSlotData(
    val id: Int,
    val name: String,
    val category: String, // "COMMON", "MELEE", "ENERGY", "REVOLVER", "AUTOMATIC", "HEAVY", "DUAL", "SNIPER", "SPECIAL", "ASSAULT"
    val isUnlocked: Boolean,
    val hasFreeBadge: Boolean = false,
    val defaultGunType: GunType,
    val skins: List<WeaponSkinData> = emptyList()
)

data class WeaponSkinData(
    val skinId: Int,
    val name: String,
    val gunType: GunType,
    val isUnlocked: Boolean = true,
    val isAdOrFree: Boolean = false
)

// Weapons catalog with Pistol, Uzi, AK-47 (Enemy Exclusive), SCAR-L, and Helicopter 🚁
val arsenalWeaponSlots = listOf(
    WeaponSlotData(
        id = 0,
        name = "Pistol",
        category = "COMMON",
        isUnlocked = true,
        defaultGunType = GunType.PISTOL_DESERT,
        skins = listOf(
            WeaponSkinData(0, "Golden Spec-Ops", GunType.PISTOL_DESERT, isUnlocked = true),
            WeaponSkinData(1, "Ice Diamond", GunType.PISTOL_BLUE, isUnlocked = true, isAdOrFree = true),
            WeaponSkinData(2, "Crimson Tactical", GunType.PISTOL_RED, isUnlocked = true),
            WeaponSkinData(3, "Arctic Spec-Ops", GunType.PISTOL_CHROME, isUnlocked = true)
        )
    ),
    WeaponSlotData(
        id = 1,
        name = "Uzi",
        category = "SMG",
        isUnlocked = true,
        defaultGunType = GunType.UZI_GREEN,
        skins = listOf(
            WeaponSkinData(0, "Tactical Green", GunType.UZI_GREEN, isUnlocked = true),
            WeaponSkinData(1, "Crimson Shadow", GunType.UZI_DARKRED, isUnlocked = true, isAdOrFree = true),
            WeaponSkinData(2, "Solar Flare", GunType.UZI_ORANGE, isUnlocked = true)
        )
    ),
    WeaponSlotData(
        id = 2,
        name = "AK-47 Rifle",
        category = "ENEMY EXCLUSIVE 💀",
        isUnlocked = true,
        defaultGunType = GunType.AK47_DEFAULT,
        skins = listOf(
            WeaponSkinData(0, "Classic Wood", GunType.AK47_DEFAULT, isUnlocked = true),
            WeaponSkinData(1, "Burnt Orange", GunType.AK47_BURNT_ORANGE, isUnlocked = true),
            WeaponSkinData(2, "Tactical Green", GunType.AK47_DARK_GREEN, isUnlocked = true),
            WeaponSkinData(3, "Crimson Shadow", GunType.AK47_DARK_RED, isUnlocked = true)
        )
    ),
    WeaponSlotData(
        id = 3,
        name = "SCAR-L Rifle",
        category = "ASSAULT",
        isUnlocked = true,
        defaultGunType = GunType.SCAR_DARKGREEN,
        skins = listOf(
            WeaponSkinData(0, "Tactical Green", GunType.SCAR_DARKGREEN, isUnlocked = true),
            WeaponSkinData(1, "Crimson Shadow", GunType.SCAR_DARKRED, isUnlocked = true),
            WeaponSkinData(2, "Solar Flare", GunType.SCAR_ORANGE, isUnlocked = true)
        )
    ),
    WeaponSlotData(
        id = 4,
        name = "Helicopter 🚁",
        category = "HELICOPTER 🚁 (500 HP)",
        isUnlocked = true,
        hasFreeBadge = true,
        defaultGunType = GunType.HELI_CYBER_PHANTOM,
        skins = listOf(
            WeaponSkinData(0, "Cyber Phantom", GunType.HELI_CYBER_PHANTOM, isUnlocked = true),
            WeaponSkinData(1, "Inferno Reaper", GunType.HELI_INFERNO_REAPER, isUnlocked = true),
            WeaponSkinData(2, "Toxic Mamba", GunType.HELI_TOXIC_MAMBA, isUnlocked = true),
            WeaponSkinData(3, "Royal Aurum", GunType.HELI_ROYAL_AURUM, isUnlocked = true),
            WeaponSkinData(4, "Arctic Frost", GunType.HELI_ARCTIC_FROST, isUnlocked = true),
            WeaponSkinData(5, "Plasma Violet", GunType.HELI_PLASMA_VIOLET, isUnlocked = true)
        )
    )
)

@Composable
fun WeaponsArsenalScreen(
    selectedIndex: Int = 0,
    equippedGunType: GunType = GunType.PISTOL_BLUE,
    isMusicOn: Boolean = true,
    isVibrationOn: Boolean = true,
    onToggleMusic: () -> Unit = {},
    onToggleVibration: () -> Unit = {},
    onSelectWeapon: (Int) -> Unit = {},
    onEquipWeapon: (GunType) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // Determine initial active weapon slot from current equipped gun (0: Pistol, 1: Uzi, 2: AK-47, 3: SCAR-L, 4: Helicopter)
    var activeSlotId by remember(equippedGunType) {
        val initialId = when {
            equippedGunType.isHelicopter -> 4
            equippedGunType.isScar -> 3
            equippedGunType.isAk47 -> 2
            equippedGunType.isUzi -> 1
            else -> 0
        }
        mutableStateOf(initialId)
    }

    val selectedSlot = arsenalWeaponSlots.find { it.id == activeSlotId } ?: arsenalWeaponSlots[0]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("weapons_arsenal_screen")
    ) {
        // 1. TEXTURED DEEP CYBER BLUE GRID BACKGROUND (Matching IMG_20261030_200420.jpg)
        ProceduralGridBackground(
            targetColor = Color(0xFF0F172A),
            heatLevel = 0f,
            gridSizeDp = 30f,
            subdivisions = 3,
            gridOpacity = 0.28f
        )

        // 2. TOP RIGHT RED EXIT BADGE WITH "X" CLOSE BUTTON
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp, top = 8.dp)
                .clickable { onDismiss() }
                .testTag("weapons_exit_button")
        ) {
            Canvas(
                modifier = Modifier
                    .size(width = 80.dp, height = 38.dp)
            ) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.22f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path, color = Color(0xFFD32F2F))
                drawPath(path, color = Color(0xFFFF5252), style = Stroke(width = 2f))
            }
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(24.dp)
            )
        }

        // Top bar Audio / Haptic controls (top left)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 22.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(if (isMusicOn) Color(0x3300E5FF) else Color(0x33444444), CircleShape)
                    .border(1.dp, if (isMusicOn) Color(0xFF00E5FF) else Color.Gray, CircleShape)
                    .clickable { onToggleMusic() }
                    .testTag("arsenal_sound_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isMusicOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = "Audio Toggle",
                    tint = if (isMusicOn) Color.White else Color.Gray,
                    modifier = Modifier.size(17.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(if (isVibrationOn) Color(0x3300E676) else Color(0x33444444), CircleShape)
                    .border(1.dp, if (isVibrationOn) Color(0xFF00E676) else Color.Gray, CircleShape)
                    .clickable { onToggleVibration() }
                    .testTag("arsenal_vibration_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = "Haptics Toggle",
                    tint = if (isVibrationOn) Color.White else Color.Gray,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        // 3. MAIN DUAL-PANE CONTENT (LEFT: WEAPONS GRID, RIGHT: SKINS & EQUIP)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 46.dp, bottom = 12.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // =========================================================================
            // LEFT PANEL: WEAPONS GRID (Exact match to reference screenshot)
            // =========================================================================
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
            ) {
                Text(
                    text = "WEAPONS",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Dark Card Container with 4x3 Grid
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0E1522), RoundedCornerShape(14.dp))
                        .border(1.5.dp, Color(0xFF1E2B3E), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(arsenalWeaponSlots.size) { idx ->
                            val slot = arsenalWeaponSlots[idx]
                            val isSlotSelected = (slot.id == activeSlotId)
                            val isWeaponCurrentlyEquipped = when (slot.id) {
                                0 -> !equippedGunType.isUzi && !equippedGunType.isAk47 && !equippedGunType.isScar && !equippedGunType.isHelicopter && !equippedGunType.isMelee
                                1 -> equippedGunType.isUzi
                                2 -> equippedGunType.isAk47
                                3 -> equippedGunType.isScar
                                4 -> equippedGunType.isHelicopter
                                else -> false
                            }

                            WeaponSlotGridCard(
                                slot = slot,
                                isSlotSelected = isSlotSelected,
                                isCurrentlyEquipped = isWeaponCurrentlyEquipped,
                                equippedGunType = equippedGunType,
                                onClick = {
                                    activeSlotId = slot.id
                                    onSelectWeapon(slot.id)
                                    if (slot.isUnlocked) {
                                        SoundManager.playGun(slot.defaultGunType)
                                        if (!slot.defaultGunType.isAk47) {
                                            onEquipWeapon(slot.defaultGunType)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // RIGHT PANEL: CATEGORY HEADER, SKINS LIST & "SKINS" TAB
            // =========================================================================
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Category Trapezoid / Ribbon Banner (e.g. "COMMON" or "MELEE")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .height(38.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val ribbonPath = Path().apply {
                                moveTo(w * 0.08f, 0f)
                                lineTo(w * 0.92f, 0f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(
                                ribbonPath,
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF00C853), Color(0xFF00E5FF))
                                )
                            )
                            drawPath(
                                ribbonPath,
                                color = Color.White.copy(alpha = 0.5f),
                                style = Stroke(width = 1.5f)
                            )
                        }

                        Text(
                            text = selectedSlot.category,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 18.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Skins Rows Stack (Scrollable for 6 Helicopter skins)
                    if (selectedSlot.skins.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                        ) {
                            selectedSlot.skins.forEach { skin ->
                                val isSkinEquipped = (equippedGunType == skin.gunType)

                                WeaponSkinRowCard(
                                    skin = skin,
                                    isEquipped = isSkinEquipped,
                                    onEquip = {
                                        onEquipWeapon(skin.gunType)
                                        SoundManager.playGun(skin.gunType)
                                        SoundManager.playReload()
                                        if (isVibrationOn) {
                                            HapticManager.vibrateShot(context)
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        // Locked Weapon placeholder message
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Color(0xFF0E1522), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF1E2B3E), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "LOCKED IN HIGHER LEVEL",
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // Bottom Right "SKINS" Green Tab (Exact match to screenshot bottom-right)
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(bottom = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(34.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF00B248), Color(0xFF00E676))),
                                RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                            )
                            .border(1.dp, Color(0xFF00FF88), RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SKINS",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// SUB-COMPONENTS: GRID CARD & SKIN ROW
// =============================================================================

@Composable
private fun WeaponSlotGridCard(
    slot: WeaponSlotData,
    isSlotSelected: Boolean,
    isCurrentlyEquipped: Boolean,
    equippedGunType: GunType,
    onClick: () -> Unit
) {
    val cardBg = if (isSlotSelected) Color(0xFF182635) else Color(0xFF111925)
    val borderColor = when {
        isSlotSelected -> Color(0xFF00E676)
        slot.isUnlocked -> Color(0xFF00B0FF)
        else -> Color(0xFF233145)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .shadow(if (isSlotSelected) 8.dp else 2.dp, RoundedCornerShape(10.dp))
            .background(cardBg, RoundedCornerShape(10.dp))
            .border(if (isSlotSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("weapon_slot_${slot.id}"),
        contentAlignment = Alignment.Center
    ) {
        // Weapon Preview in center
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (slot.id) {
                0 -> {
                    // Gun 1: Pistol preview (guaranteed no melee axe)
                    val pistolSkin = if (isCurrentlyEquipped && !equippedGunType.isMelee) equippedGunType else GunType.PISTOL_DESERT
                    RenderRealisticGunModel(gunType = pistolSkin, isPlayer = true, isFiring = false)
                }
                1 -> {
                    // Gun 2: Uzi preview
                    val uziSkin = if (isCurrentlyEquipped) equippedGunType else GunType.UZI_GREEN
                    RenderRealisticGunModel(gunType = uziSkin, isPlayer = true, isFiring = false)
                }
                2 -> {
                    // Gun 3: AK-47 preview
                    val akSkin = if (isCurrentlyEquipped) equippedGunType else GunType.AK47_DEFAULT
                    RenderRealisticGunModel(gunType = akSkin, isPlayer = true, isFiring = false)
                }
                3 -> {
                    // Gun 4: SCAR-L preview
                    val scarSkin = if (isCurrentlyEquipped) equippedGunType else GunType.SCAR_DARKGREEN
                    RenderRealisticGunModel(gunType = scarSkin, isPlayer = true, isFiring = false)
                }
                4 -> {
                    // Gun 5: Helicopter 🚁 preview
                    val heliSkin = if (isCurrentlyEquipped) equippedGunType else GunType.HELI_CYBER_PHANTOM
                    RenderRealisticGunModel(gunType = heliSkin, isPlayer = true, isFiring = false)
                }
                else -> {
                    RenderRealisticGunModel(gunType = slot.defaultGunType, isPlayer = true, isFiring = false)
                }
            }
        }

        // Top Badges: "SELECTED" or "FREE!"
        if (isCurrentlyEquipped) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-6).dp)
                    .background(Color(0xFF00E676), RoundedCornerShape(10.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "SELECTED",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp
                )
            }
        } else if (slot.hasFreeBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-6).dp)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFFFF6D00), Color(0xFFFF9100))),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "FREE!",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp
                )
            }
        }
    }
}

@Composable
private fun WeaponSkinRowCard(
    skin: WeaponSkinData,
    isEquipped: Boolean,
    onEquip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .shadow(if (isEquipped) 6.dp else 2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F1726))
            .border(1.5.dp, if (isEquipped) Color(0xFF00E676) else Color(0xFF1E2D44), RoundedCornerShape(12.dp))
            .clickable { onEquip() }
            .testTag("skin_row_card_${skin.skinId}")
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Weapon Skin Model Preview
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(44.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                RenderRealisticGunModel(gunType = skin.gunType, isPlayer = true, isFiring = false)
            }

            // Cyan stylized arrow `>`
            Text(
                text = "▶",
                color = Color(0xFF00E5FF),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            // Equip or 0/1 Ad Action Button or Dushman Only Badge
            if (skin.gunType.isAk47) {
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(36.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFFB71C1C), Color(0xFFFF1744))),
                            RoundedCornerShape(18.dp)
                        )
                        .border(1.5.dp, Color(0xFFFFD600), RoundedCornerShape(18.dp))
                        .clickable { onEquip() }
                        .testTag("dushman_ak_button_${skin.skinId}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "💀 DUSHMAN ONLY",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            } else if (isEquipped) {
                Box(
                    modifier = Modifier
                        .width(118.dp)
                        .height(36.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF00C853))),
                            RoundedCornerShape(18.dp)
                        )
                        .border(1.5.dp, Color(0xFFB9F6CA), RoundedCornerShape(18.dp))
                        .testTag("equipped_badge_${skin.skinId}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓ EQUIPPED",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            } else if (!skin.isUnlocked) {
                Box(
                    modifier = Modifier
                        .width(118.dp)
                        .height(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else if (skin.isAdOrFree) {
                Box(
                    modifier = Modifier
                        .width(118.dp)
                        .height(36.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF00B0FF), Color(0xFF00E5FF))),
                            RoundedCornerShape(18.dp)
                        )
                        .border(1.5.dp, Color.White, RoundedCornerShape(18.dp))
                        .clickable { onEquip() }
                        .testTag("equip_ad_button_${skin.skinId}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🎬 0/1",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .width(118.dp)
                        .height(36.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF00C853), Color(0xFF00E676))),
                            RoundedCornerShape(18.dp)
                        )
                        .border(1.5.dp, Color(0xFFB9F6CA), RoundedCornerShape(18.dp))
                        .clickable { onEquip() }
                        .testTag("equip_button_${skin.skinId}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "EQUIP",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
