package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.game.GunType
import com.example.ui.components.ParallelogramShape
import com.example.ui.components.ProceduralGridBackground

data class ShopCatalogItem(
    val id: Int,
    val name: String,
    val category: String,
    val rarity: String, // "COMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC"
    val gunType: GunType,
    val damage: Int,
    val speed: String,
    val isUnlocked: Boolean = true,
    val priceCoins: Int = 0
)

val shopCategories = listOf("PISTOLS", "UZI / SMG", "AK-47 RIFLE", "SCAR-L RIFLE")

val shopPistolItems = listOf(
    ShopCatalogItem(
        id = 10,
        name = "Ice Diamond Pistol",
        category = "PISTOLS",
        rarity = "RARE",
        gunType = GunType.PISTOL_BLUE,
        damage = 30,
        speed = "STANDARD",
        isUnlocked = true,
        priceCoins = 0
    ),
    ShopCatalogItem(
        id = 11,
        name = "Golden Emperor Pistol",
        category = "PISTOLS",
        rarity = "LEGENDARY",
        gunType = GunType.PISTOL_DESERT,
        damage = 35,
        speed = "HEAVY",
        isUnlocked = true,
        priceCoins = 500
    ),
    ShopCatalogItem(
        id = 12,
        name = "Crimson Tactical Pistol",
        category = "PISTOLS",
        rarity = "MYTHIC",
        gunType = GunType.PISTOL_RED,
        damage = 38,
        speed = "RAPID",
        isUnlocked = true,
        priceCoins = 850
    )
)

val shopUziItems = listOf(
    ShopCatalogItem(
        id = 20,
        name = "Tactical Uzi",
        category = "SMG",
        rarity = "RARE",
        gunType = GunType.UZI_GREEN,
        damage = 54,
        speed = "EXTREME",
        isUnlocked = true,
        priceCoins = 0
    ),
    ShopCatalogItem(
        id = 21,
        name = "Crimson Shadow Uzi",
        category = "SMG",
        rarity = "MYTHIC",
        gunType = GunType.UZI_DARKRED,
        damage = 60,
        speed = "EXTREME",
        isUnlocked = true,
        priceCoins = 600
    ),
    ShopCatalogItem(
        id = 22,
        name = "Solar Flare Uzi",
        category = "SMG",
        rarity = "LEGENDARY",
        gunType = GunType.UZI_ORANGE,
        damage = 66,
        speed = "HYPER",
        isUnlocked = true,
        priceCoins = 950
    )
)

val shopAk47Items = listOf(
    ShopCatalogItem(
        id = 30,
        name = "Classic Wood AK-47",
        category = "AK-47 RIFLE",
        rarity = "RARE",
        gunType = GunType.AK47_DEFAULT,
        damage = 75,
        speed = "HIGH",
        isUnlocked = true,
        priceCoins = 0
    ),
    ShopCatalogItem(
        id = 31,
        name = "Burnt Orange AK-47",
        category = "AK-47 RIFLE",
        rarity = "EPIC",
        gunType = GunType.AK47_BURNT_ORANGE,
        damage = 80,
        speed = "HIGH",
        isUnlocked = true,
        priceCoins = 750
    ),
    ShopCatalogItem(
        id = 32,
        name = "Tactical Green AK-47",
        category = "AK-47 RIFLE",
        rarity = "LEGENDARY",
        gunType = GunType.AK47_DARK_GREEN,
        damage = 85,
        speed = "VERY HIGH",
        isUnlocked = true,
        priceCoins = 1000
    ),
    ShopCatalogItem(
        id = 33,
        name = "Crimson Shadow AK-47",
        category = "AK-47 RIFLE",
        rarity = "MYTHIC",
        gunType = GunType.AK47_DARK_RED,
        damage = 92,
        speed = "HYPER",
        isUnlocked = true,
        priceCoins = 1500
    )
)

val shopScarItems = listOf(
    ShopCatalogItem(
        id = 40,
        name = "Tactical Green SCAR-L",
        category = "SCAR-L RIFLE",
        rarity = "EPIC",
        gunType = GunType.SCAR_DARKGREEN,
        damage = 88,
        speed = "VERY HIGH",
        isUnlocked = true,
        priceCoins = 0
    ),
    ShopCatalogItem(
        id = 41,
        name = "Crimson Shadow SCAR-L",
        category = "SCAR-L RIFLE",
        rarity = "MYTHIC",
        gunType = GunType.SCAR_DARKRED,
        damage = 95,
        speed = "EXTREME",
        isUnlocked = true,
        priceCoins = 1200
    ),
    ShopCatalogItem(
        id = 42,
        name = "Solar Flare SCAR-L",
        category = "SCAR-L RIFLE",
        rarity = "LEGENDARY",
        gunType = GunType.SCAR_ORANGE,
        damage = 98,
        speed = "HYPER",
        isUnlocked = true,
        priceCoins = 1600
    )
)

@Composable
fun ShopScreen(
    gemsCount: Int,
    coinsCount: Int,
    onEquipWeapon: (GunType) -> Unit = {},
    onDismiss: () -> Unit
) {
    var activeCategory by remember { mutableStateOf("PISTOLS") }
    var selectedItemIndex by remember { mutableStateOf(0) }

    val currentItems = when (activeCategory) {
        "UZI / SMG" -> shopUziItems
        "AK-47 RIFLE" -> shopAk47Items
        "SCAR-L RIFLE" -> shopScarItems
        else -> shopPistolItems
    }
    val currentSelected = currentItems.getOrElse(selectedItemIndex.coerceIn(0, currentItems.lastIndex)) { currentItems[0] }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("shop_screen")
    ) {
        // 1. PROCEDURAL GRID BACKGROUND
        ProceduralGridBackground(
            targetColor = Color(0xFF0D1B2A),
            heatLevel = 0f,
            gridSizeDp = 30f,
            subdivisions = 4,
            gridOpacity = 0.38f
        )

        // 2. HEADER: TITLE & RED CLOSE BUTTON
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, start = 20.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STORE & WEAPONS",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 24.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black
                ),
                color = Color.White
            )

            // Close button
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(34.dp)
                    .shadow(8.dp, ParallelogramShape(skewWidth = -14f))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFFFF1744), Color(0xFFB71C1C))),
                        shape = ParallelogramShape(skewWidth = -14f)
                    )
                    .border(1.5.dp, Color.White, shape = ParallelogramShape(skewWidth = -14f))
                    .clickable { onDismiss() }
                    .testTag("shop_exit_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        // 3. MAIN SHOP DUAL PANE
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 54.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // A. CATEGORY TABS (MELEE & PISTOLS)
            Column(
                modifier = Modifier
                    .width(130.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shopCategories.forEach { category ->
                    val isActive = category == activeCategory
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .shadow(if (isActive) 6.dp else 0.dp, RoundedCornerShape(10.dp))
                            .background(
                                if (isActive) Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF00B0FF)))
                                else Brush.verticalGradient(listOf(Color(0xFF0A2230), Color(0xFF051520))),
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.5.dp,
                                if (isActive) Color.White else Color(0x4400E5FF),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                activeCategory = category
                                selectedItemIndex = 0
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            }

            // B. WEAPONS GRID FOR ACTIVE CATEGORY
            Box(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .background(Color(0xFF061421).copy(alpha = 0.92f), RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color(0xFF1E3A52), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "$activeCategory ARSENAL",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(currentItems.size) { idx ->
                            val item = currentItems[idx]
                            val isSelected = (idx == selectedItemIndex)

                            ShopItemCard(
                                item = item,
                                isSelected = isSelected,
                                onClick = {
                                    selectedItemIndex = idx
                                    SoundManager.playGun(item.gunType)
                                }
                            )
                        }
                    }
                }
            }

            // C. INSPECTION PEDESTAL & STATS PANEL
            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .background(Color(0xFF061421).copy(alpha = 0.92f), RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color(0xFF1E3A52), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Floating Pedestal Stage Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Glowing Pedestal Base
                            drawOval(
                                color = Color(0xFF00E5FF).copy(alpha = 0.35f),
                                topLeft = Offset(w * 0.15f, h * 0.70f),
                                size = Size(w * 0.70f, h * 0.26f)
                            )
                            drawOval(
                                color = Color(0xFF00B0FF),
                                topLeft = Offset(w * 0.22f, h * 0.73f),
                                size = Size(w * 0.56f, h * 0.18f)
                            )
                        }

                        // Weapon Preview
                        RenderRealisticGunModel(gunType = currentSelected.gunType, isPlayer = true, isFiring = false)
                    }

                    // Stats & Details
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = currentSelected.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Black
                            ),
                            color = Color(0xFFFFD54F)
                        )

                        Text(
                            text = "DAMAGE: ${currentSelected.damage} HP | SPEED: ${currentSelected.speed}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Damage bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .background(Color(0x66000000), RoundedCornerShape(6.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((currentSelected.damage / 100f).coerceIn(0.1f, 1f))
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFFFF1744))),
                                        RoundedCornerShape(6.dp)
                                    )
                            )
                        }
                    }

                    // Equip Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(42.dp)
                            .shadow(8.dp, RoundedCornerShape(21.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF00C853))),
                                RoundedCornerShape(21.dp)
                            )
                            .border(1.5.dp, Color(0xFFB9F6CA), RoundedCornerShape(21.dp))
                            .clickable {
                                onEquipWeapon(currentSelected.gunType)
                                SoundManager.playGun(currentSelected.gunType)
                                SoundManager.playReload()
                            }
                            .testTag("shop_equip_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "EQUIP WEAPON",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopCatalogItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Color(0xFF00E676) else Color(0xFF1E3A52)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(10.dp))
            .background(if (isSelected) Color(0xFF162536) else Color(0xFF0C1926), RoundedCornerShape(10.dp))
            .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("shop_item_${item.id}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                RenderRealisticGunModel(gunType = item.gunType, isPlayer = true, isFiring = false)
            }

            Text(
                text = item.name,
                color = if (isSelected) Color(0xFF00E676) else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
