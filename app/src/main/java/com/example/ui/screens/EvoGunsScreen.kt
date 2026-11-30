package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.HexagonShape
import com.example.ui.components.ParallelogramShape
import com.example.ui.components.ProceduralGridBackground
import com.example.ui.theme.LevelBadgeBorder
import com.example.ui.theme.StartOrangeStart

@Composable
fun EvoGunsScreen(
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("evo_guns_screen")
    ) {
        // 1. DARK BLUE GRID PROCEDURAL BACKGROUND
        ProceduralGridBackground(
            targetColor = Color(0xFF0D1B2A),
            heatLevel = 0f,
            gridSizeDp = 32f,
            subdivisions = 4,
            gridOpacity = 0.45f
        )

        // 2. TOP RIGHT RED EXIT BUTTON
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 16.dp)
                .width(60.dp)
                .height(36.dp)
                .shadow(8.dp, ParallelogramShape(skewWidth = -16f))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFFFF1744), Color(0xFFB71C1C))),
                    shape = ParallelogramShape(skewWidth = -16f)
                )
                .border(1.5.dp, Color.White, shape = ParallelogramShape(skewWidth = -16f))
                .clickable { onDismiss() }
                .testTag("evo_exit_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "X",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic
            )
        }

        // 3. HORIZONTAL EVOLUTION PROGRESSION TREE (Exact Screenshot Match)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Connecting Black Baseline Line
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(4.dp)
                        .background(Color.Black.copy(alpha = 0.8f))
                        .align(Alignment.Center)
                )

                // 5 Connected Evolution Nodes Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Node 1: Pink Gem
                    EvoNodeItem(
                        header = "DYNAMIC",
                        nodeIndexText = "1",
                        iconType = "gem",
                        priceTag = null,
                        isLocked = false,
                        isAdButton = false
                    )

                    // Connecting Arrow 1
                    Text("➔", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)

                    // Node 2: Shark Gun
                    EvoNodeItem(
                        header = "DYNAMIC\nEVO SHARK",
                        nodeIndexText = "2",
                        iconType = "shark",
                        priceTag = null,
                        isLocked = false,
                        isAdButton = false
                    )

                    // Connecting Arrow 2
                    Text("➔", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)

                    // Node 3: Evo Fist
                    EvoNodeItem(
                        header = "DYNAMIC\nEVO FIST",
                        nodeIndexText = "3",
                        iconType = "fist",
                        priceTag = "🪙 4,400 📑",
                        isLocked = false,
                        isAdButton = false
                    )

                    // Connecting Arrow 3
                    Text("➔", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)

                    // Node 4: Evo Lynx
                    EvoNodeItem(
                        header = "DYNAMIC\nEVO LYNX",
                        nodeIndexText = "4",
                        iconType = "lynx",
                        priceTag = null,
                        isLocked = true,
                        isAdButton = true
                    )

                    // Connecting Arrow 4
                    Text("➔", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)

                    // Node 5: Evo Draco
                    EvoNodeItem(
                        header = "DYNAMIC\nEVO DRACO",
                        nodeIndexText = "5",
                        iconType = "draco",
                        priceTag = null,
                        isLocked = true,
                        isAdButton = false
                    )
                }
            }

            // Down Arrow Footer: MORE
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = "MORE",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "More",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun EvoNodeItem(
    header: String,
    nodeIndexText: String,
    iconType: String,
    priceTag: String?,
    isLocked: Boolean,
    isAdButton: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Header Text
        Text(
            text = header,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 11.sp,
            modifier = Modifier.height(26.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Hexagon Node Frame
        Box(
            modifier = Modifier
                .size(76.dp)
                .shadow(8.dp, HexagonShape(cornerCut = 18f))
                .background(
                    Brush.radialGradient(listOf(Color(0xFF380814), Color(0xFF140206))),
                    shape = HexagonShape(cornerCut = 18f)
                )
                .border(2.dp, Color(0xFFFF1744), shape = HexagonShape(cornerCut = 18f)),
            contentAlignment = Alignment.Center
        ) {
            // Icon Illustration
            Canvas(modifier = Modifier.size(46.dp)) {
                val w = size.width
                val h = size.height

                when (iconType) {
                    "gem" -> {
                        drawRoundRect(Color(0xFFE040FB), topLeft = Offset(w * 0.25f, h * 0.25f), size = Size(w * 0.5f, h * 0.5f), cornerRadius = CornerRadius(8f, 8f))
                    }
                    "shark" -> {
                        drawRoundRect(Color(0xFF00E5FF), topLeft = Offset(w * 0.2f, h * 0.3f), size = Size(w * 0.6f, h * 0.4f), cornerRadius = CornerRadius(6f, 6f))
                    }
                    "fist" -> {
                        drawOval(Color(0xFFFFD54F), topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.5f))
                    }
                    "lynx" -> {
                        drawCircle(Color.White, radius = w * 0.35f, center = Offset(w / 2f, h / 2f))
                    }
                    "draco" -> {
                        drawCircle(Color(0xFF00E676), radius = w * 0.38f, center = Offset(w / 2f, h / 2f))
                    }
                }
            }

            // Price Tag Overlay on Node 3
            if (priceTag != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 8.dp)
                        .background(Color(0xFF380814), RoundedCornerShape(12.dp))
                        .border(1.dp, StartOrangeStart, RoundedCornerShape(12.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = priceTag,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Lock Overlay
            if (isLocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Index Badge Pill (1, 2, 3, 4, 5)
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(20.dp)
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF380814), Color(0xFF180206))),
                    shape = ParallelogramShape(skewWidth = 8f)
                )
                .border(1.dp, Color(0xFFFF1744), shape = ParallelogramShape(skewWidth = 8f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nodeIndexText,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic
            )
        }

        // Action Button below Node 4: 🎬 0/4
        if (isAdButton) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .height(28.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF00E676), Color(0xFF00B0FF))),
                        HexagonShape(cornerCut = 8f)
                    )
                    .border(1.dp, Color.White, HexagonShape(cornerCut = 8f)),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Movie, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("0/4", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                }
            }
        }
    }
}
