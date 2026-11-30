package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.HexagonShape
import com.example.ui.components.ParallelogramShape
import com.example.ui.theme.*

// ---------------------------------------------------------------------------
// 1. DISCORD DIALOG (EXACT SCREENSHOT MATCH)
// ---------------------------------------------------------------------------
@Composable
fun DiscordDialog(
    onJoinDiscord: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(420.dp)
                .wrapContentHeight()
                .testTag("discord_dialog"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF041824),
            border = androidx.compose.foundation.BorderStroke(2.dp, LevelBadgeBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Badge
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(38.dp)
                        .background(
                            Brush.horizontalGradient(listOf(LevelBadgeBgStart, LevelBadgeBgEnd)),
                            shape = ParallelogramShape(skewWidth = 16f)
                        )
                        .border(1.5.dp, LevelBadgeBorder, shape = ParallelogramShape(skewWidth = 16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OUR DISCORD",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Content Row (Discord Logo + Bullet Points)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Discord Logo Circle
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .shadow(6.dp, CircleShape)
                            .background(DiscordPurple, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.SportsEsports,
                            contentDescription = "Discord",
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                    }

                    // Bullet points list with highlighted keywords
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                append("• GET ")
                                withStyle(SpanStyle(color = Color(0xFFFFD600), fontWeight = FontWeight.Black)) { append("SECRET ") }
                                append("WEAPONS")
                            },
                            color = Color.White,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = buildAnnotatedString {
                                append("• EXCLUSIVE ")
                                withStyle(SpanStyle(color = Color(0xFF00E676), fontWeight = FontWeight.Black)) { append("GIVEAWAYS") }
                            },
                            color = Color.White,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "• SUGGEST US YOUR IDEAS",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Golden Join Button
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(46.dp)
                        .shadow(8.dp, HexagonShape(cornerCut = 14f))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF8F00))),
                            shape = HexagonShape(cornerCut = 14f)
                        )
                        .border(2.dp, Color.White, shape = HexagonShape(cornerCut = 14f))
                        .clickable { onJoinDiscord() }
                        .testTag("discord_join_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Diamond, contentDescription = null, tint = LevelsGreenMid, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "JOIN",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text("JOIN TO GET FREE XP!", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. YOUTUBE DIALOG (EXACT SCREENSHOT MATCH)
// ---------------------------------------------------------------------------
@Composable
fun YoutubeDialog(
    onSubscribe: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(420.dp)
                .wrapContentHeight()
                .testTag("youtube_dialog"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF041824),
            border = androidx.compose.foundation.BorderStroke(2.dp, LevelBadgeBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Badge
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(38.dp)
                        .background(
                            Brush.horizontalGradient(listOf(LevelBadgeBgStart, LevelBadgeBgEnd)),
                            shape = ParallelogramShape(skewWidth = 16f)
                        )
                        .border(1.5.dp, LevelBadgeBorder, shape = ParallelogramShape(skewWidth = 16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OUR YOUTUBE",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Content Row (YouTube Logo + Bullet Points)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // YouTube Logo Red Rounded Rect
                    Box(
                        modifier = Modifier
                            .size(75.dp, 52.dp)
                            .shadow(6.dp, RoundedCornerShape(12.dp))
                            .background(YoutubeRed, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "YouTube",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                append("• WATCH LATEST GAMEPLAY ")
                                withStyle(SpanStyle(color = Color(0xFFFFD600), fontWeight = FontWeight.Black)) { append("TRAILERS") }
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = buildAnnotatedString {
                                append("• SUBSCRIBE FOR EXCLUSIVE ")
                                withStyle(SpanStyle(color = Color(0xFF00E676), fontWeight = FontWeight.Black)) { append("GIVEAWAYS") }
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "• GET BEHIND-THE-SCENES CONTENT",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Golden Subscribe Button
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(46.dp)
                        .shadow(8.dp, HexagonShape(cornerCut = 14f))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF8F00))),
                            shape = HexagonShape(cornerCut = 14f)
                        )
                        .border(2.dp, Color.White, shape = HexagonShape(cornerCut = 14f))
                        .clickable { onSubscribe() }
                        .testTag("youtube_subscribe_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(Color.Red, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("You Tube", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SUBSCRIBE",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text("SUBSCRIBE TO GET A FREE REWARD BOX!", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. NOTIFICATION DIALOG (EXACT SCREENSHOT MATCH - 2 MODES)
// ---------------------------------------------------------------------------
@Composable
fun NotificationDialog(
    onClaimReward: () -> Unit,
    onDismiss: () -> Unit
) {
    var showClaimModal by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(420.dp)
                .wrapContentHeight()
                .testTag("notification_dialog"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF041824),
            border = androidx.compose.foundation.BorderStroke(2.dp, LevelBadgeBorder)
        ) {
            if (!showClaimModal) {
                // News List View (From Screenshot)
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Item 1: Plasma Blaster
                    NotificationListCard(
                        icon = { Icon(Icons.Default.SportsEsports, contentDescription = null, tint = LevelBadgeBorder) },
                        text = "NEW WEAPON ADDED: PLASMA BLASTER!",
                        onClick = { showClaimModal = true }
                    )

                    // Item 2: Version 1.5
                    NotificationListCard(
                        icon = { Icon(Icons.Default.Build, contentDescription = null, tint = LevelsGreenMid) },
                        text = "UPDATE AVAILABLE: VERSION 1.5!",
                        onClick = { showClaimModal = true }
                    )

                    // Item 3: Daily Reward
                    NotificationListCard(
                        icon = { Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = StartOrangeMid) },
                        text = "DAILY REWARD AWAITS!",
                        onClick = { showClaimModal = true }
                    )
                }
            } else {
                // Claim Detail View (From Screenshot)
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(StartOrangeStart, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("• New Weapon Added: Plasma Blaster!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontStyle = FontStyle.Italic)
                            Text("• Update Available: Version 1.5!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontStyle = FontStyle.Italic)
                            Text("• Daily Reward Awaits!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontStyle = FontStyle.Italic)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Claim Button
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(42.dp)
                            .shadow(8.dp, HexagonShape(cornerCut = 12f))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF8F00))),
                                shape = HexagonShape(cornerCut = 12f)
                            )
                            .border(2.dp, Color.White, shape = HexagonShape(cornerCut = 12f))
                            .clickable {
                                onClaimReward()
                                onDismiss()
                            }
                            .testTag("claim_notification_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CLAIM REWARD",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationListCard(
    icon: @Composable () -> Unit,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x44000000), RoundedCornerShape(10.dp))
            .border(1.dp, CardPanelBorder, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp
        )
    }
}

// ---------------------------------------------------------------------------
// 4. ENTER CODE DIALOG (EXACT SCREENSHOT MATCH)
// ---------------------------------------------------------------------------
@Composable
fun CodeRedeemDialog(
    message: String?,
    onRedeem: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var codeText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(420.dp)
                .wrapContentHeight()
                .testTag("code_dialog"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF041824),
            border = androidx.compose.foundation.BorderStroke(2.dp, LevelBadgeBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ENTER CODE BELOW:",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = codeText,
                    onValueChange = { codeText = it },
                    placeholder = {
                        Text(
                            "EXAMPLE-CODE...",
                            color = Color.LightGray.copy(alpha = 0.7f),
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LevelBadgeBorder,
                        unfocusedBorderColor = Color(0x6600E5FF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0x33000000),
                        unfocusedContainerColor = Color(0x22000000)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("code_input_field")
                )

                if (message != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        color = if (message.startsWith("SUCCESS")) LevelsGreenMid else ChallengesRedStart,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons: ABORT (Red) vs CONFIRM (Green/Teal)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ABORT
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .shadow(6.dp, RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFFE52D27), Color(0xFFB31217))),
                                RoundedCornerShape(10.dp)
                            )
                            .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                            .clickable { onDismiss() }
                            .testTag("abort_code_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("ABORT", color = Color.White, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontSize = 16.sp)
                    }

                    // CONFIRM
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .shadow(6.dp, RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF11998E), Color(0xFF38EF7D))),
                                RoundedCornerShape(10.dp)
                            )
                            .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                            .clickable { onRedeem(codeText) }
                            .testTag("confirm_code_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("CONFIRM", color = Color.White, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. CUSTOM ROOM & SETTINGS & OTHER DIALOGS
// ---------------------------------------------------------------------------
@Composable
fun CustomRoomDialog(
    roomCode: String,
    isRoomConnected: Boolean,
    connectedPlayerName: String?,
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onStartCustomMatch: () -> Unit,
    onDismiss: () -> Unit
) {
    var inputCode by remember { mutableStateOf("") }
    var isBluetoothMode by remember { mutableStateOf(false) }
    var showJoinInput by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(480.dp)
                .wrapContentHeight()
                .testTag("custom_room_dialog"),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xF0041D2C),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF00E5FF))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Title: "CUSTOM ROOM" (matching 1793453144017_3f13395c.png)
                Text(
                    text = "CUSTOM ROOM",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 24.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Tabs: ONLINE ROOM | BLUETOOTH P2P
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(Color(0x66000000), RoundedCornerShape(22.dp))
                        .border(1.dp, Color(0x6600E5FF), RoundedCornerShape(22.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Tab 1: ONLINE ROOM
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                if (!isBluetoothMode) Brush.horizontalGradient(listOf(Color(0xFF0091EA), Color(0xFF00E5FF)))
                                else Brush.horizontalGradient(listOf(Color(0xFF0B2536), Color(0xFF071B28))),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                1.dp,
                                if (!isBluetoothMode) Color.White else Color(0x4400E5FF),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { isBluetoothMode = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ONLINE ROOM",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }

                    // Tab 2: BLUETOOTH P2P
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                if (isBluetoothMode) Brush.horizontalGradient(listOf(Color(0xFF0091EA), Color(0xFF00E5FF)))
                                else Brush.horizontalGradient(listOf(Color(0xFF0B2536), Color(0xFF071B28))),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                1.dp,
                                if (isBluetoothMode) Color.White else Color(0x4400E5FF),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { isBluetoothMode = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "BLUETOOTH P2P",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Subtitle Text
                Text(
                    text = if (!isBluetoothMode) "PLAY WITH FRIENDS OVER THE INTERNET" else "CONNECT WITH NEARBY DEVICES VIA BLUETOOTH",
                    color = Color(0xFF00E5FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (!isBluetoothMode) {
                    if (roomCode.isNotEmpty()) {
                        // Room Code Created State
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x44000000), RoundedCornerShape(14.dp))
                                .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(14.dp))
                                .padding(16.dp)
                        ) {
                            Text(text = "ROOM CODE GENERATED", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = roomCode,
                                color = Color(0xFFFFD54F),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 3.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isRoomConnected) "PLAYER 2 CONNECTED: $connectedPlayerName" else "WAITING FOR FRIEND TO JOIN...",
                                color = if (isRoomConnected) Color(0xFF00E676) else Color(0xFFFF9100),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .shadow(8.dp, RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF00C853))),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(1.5.dp, Color.White, RoundedCornerShape(12.dp))
                                .clickable {
                                    onDismiss()
                                    onStartCustomMatch()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "START MATCH",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    } else if (showJoinInput) {
                        // Join Code Input State
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = inputCode,
                                    onValueChange = { inputCode = it },
                                    placeholder = { Text("Enter 6-Digit Room Code", fontSize = 12.sp, color = Color.Gray) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF00E5FF),
                                        unfocusedBorderColor = Color.Gray,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .width(90.dp)
                                        .height(44.dp)
                                        .background(
                                            Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF00C853))),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .border(1.dp, Color.White, RoundedCornerShape(10.dp))
                                        .clickable { onJoinRoom(inputCode) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("JOIN", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "BACK TO ROOM SELECT",
                                color = Color.LightGray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { showJoinInput = false }
                            )
                        }
                    } else {
                        // Action Buttons Row: CREATE A ROOM | JOIN A ROOM (Exact match 1793453144017_3f13395c.png)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // CREATE A ROOM Button
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .shadow(6.dp, ParallelogramShape(skewWidth = -10f))
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF073042), Color(0xFF0B4C69))),
                                        shape = ParallelogramShape(skewWidth = -10f)
                                    )
                                    .border(1.5.dp, Color(0xFF00E5FF), shape = ParallelogramShape(skewWidth = -10f))
                                    .clickable { onCreateRoom() }
                                    .testTag("create_room_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "CREATE A ROOM",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp
                                )
                            }

                            // JOIN A ROOM Button
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .shadow(6.dp, ParallelogramShape(skewWidth = -10f))
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF073042), Color(0xFF0B4C69))),
                                        shape = ParallelogramShape(skewWidth = -10f)
                                    )
                                    .border(1.5.dp, Color(0xFF00E5FF), shape = ParallelogramShape(skewWidth = -10f))
                                    .clickable { showJoinInput = true }
                                    .testTag("join_room_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "JOIN A ROOM",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    // Bluetooth P2P State
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x33000000), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0x6600E5FF), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("BLUETOOTH P2P MATCHMAKING", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Searching for nearby players in landscape mode...", color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        CircularProgressIndicator(color = Color(0xFF00E5FF), modifier = Modifier.size(24.dp))
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .shadow(6.dp, RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF0091EA), Color(0xFF00E5FF))),
                                RoundedCornerShape(10.dp)
                            )
                            .border(1.5.dp, Color.White, RoundedCornerShape(10.dp))
                            .clickable {
                                onDismiss()
                                onStartCustomMatch()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("START BLUETOOTH MATCH", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. SETTINGS DIALOG (EXACT SCREENSHOT 3 MATCH)
// ---------------------------------------------------------------------------
@Composable
fun SettingsDialog(
    sensitivity: Float,
    onUpdateSensitivity: (Float) -> Unit,
    onResetSensitivity: () -> Unit,
    onOpenCustomHud: (slot: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(460.dp)
                .wrapContentHeight()
                .testTag("settings_dialog"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF041624),
            border = androidx.compose.foundation.BorderStroke(2.dp, LevelBadgeBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Title
                Text(
                    text = "SETTINGS",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 24.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Custom HUD Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // CUSTOM HUD 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .shadow(6.dp, RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF063A4D), Color(0xFF021E29))),
                                RoundedCornerShape(10.dp)
                            )
                            .border(1.5.dp, LevelBadgeBorder, RoundedCornerShape(10.dp))
                            .clickable { onOpenCustomHud(1) }
                            .testTag("custom_hud_1_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CUSTOM HUD 1",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }

                    // CUSTOM HUD 2
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .shadow(6.dp, RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF063A4D), Color(0xFF021E29))),
                                RoundedCornerShape(10.dp)
                            )
                            .border(1.5.dp, LevelBadgeBorder, RoundedCornerShape(10.dp))
                            .clickable { onOpenCustomHud(2) }
                            .testTag("custom_hud_2_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CUSTOM HUD 2",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sensitivity Control Box (Screenshot 3 Box design)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x33000000), RoundedCornerShape(12.dp))
                        .border(1.5.dp, LevelBadgeBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "SENSITIVITY",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Custom Cyan Slider (1 .. 100)
                        Slider(
                            value = sensitivity,
                            onValueChange = { onUpdateSensitivity(it) },
                            valueRange = 1.0f..100.0f,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF80EEFF),
                                activeTrackColor = LevelBadgeBorder,
                                inactiveTrackColor = Color(0x6600E5FF)
                            )
                        )

                        Text(
                            text = "${sensitivity.toInt()}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Refresh / Reset Button
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .border(1.dp, LevelBadgeBorder, RoundedCornerShape(6.dp))
                                .background(Color(0x44000000), RoundedCornerShape(6.dp))
                                .clickable { onResetSensitivity() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Reset Sensitivity",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Sub-Buttons (TERMS & CONDITIONS, PRIVACY POLICY, HELP SUPPORT)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubInfoButton("TERMS & CONDITIONS", Modifier.weight(1f)) {
                        infoDialogTitle = "TERMS & CONDITIONS"
                    }
                    SubInfoButton("PRIVACY POLICY", Modifier.weight(1f)) {
                        infoDialogTitle = "PRIVACY POLICY"
                    }
                    SubInfoButton("HELP SUPPORT", Modifier.weight(1f)) {
                        infoDialogTitle = "HELP SUPPORT"
                    }
                }
            }
        }
    }

    // Info Sub-dialog for terms / privacy / help
    if (infoDialogTitle != null) {
        SimpleInfoDialog(
            title = infoDialogTitle!!,
            message = when (infoDialogTitle) {
                "TERMS & CONDITIONS" -> "Welcome to Gun War! Play fair, respect opponents, and have fun!"
                "PRIVACY POLICY" -> "Your game data is saved locally and synced via P2P. No private data is collected."
                else -> "For assistance or questions, contact support@gunwar.com or join our Discord!"
            },
            onDismiss = { infoDialogTitle = null }
        )
    }
}

@Composable
private fun SubInfoButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .background(Color(0x33000000), RoundedCornerShape(6.dp))
            .border(1.dp, LevelBadgeBorder.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic
        )
    }
}

// ---------------------------------------------------------------------------
// 6. REALISTIC GAME OVERLAY (PAUSE / NEXT LEVEL / RETRY)
// (EXACT MATCH FOR IMG_20261030_211111: BLURRED BACKGROUND + STYLIZED TITLE + 3D BEVELED BUTTONS)
// ---------------------------------------------------------------------------
enum class GameOverlayType {
    PAUSED,
    LEVEL_COMPLETED,
    DEFEATED
}

@Composable
fun RealisticGameOverlay(
    type: GameOverlayType,
    onPrimaryAction: () -> Unit,
    onHome: () -> Unit
) {
    val title = when (type) {
        GameOverlayType.PAUSED -> "GAME PAUSED"
        GameOverlayType.LEVEL_COMPLETED -> "LEVEL COMPLETED!"
        GameOverlayType.DEFEATED -> "DEFEATED!"
    }

    val actionIcon = when (type) {
        GameOverlayType.PAUSED -> Icons.Default.PlayArrow
        GameOverlayType.LEVEL_COMPLETED -> Icons.Default.ArrowForward
        GameOverlayType.DEFEATED -> Icons.Default.Refresh
    }

    val actionDesc = when (type) {
        GameOverlayType.PAUSED -> "Resume Game"
        GameOverlayType.LEVEL_COMPLETED -> "Next Level"
        GameOverlayType.DEFEATED -> "Retry Level"
    }

    val actionTag = when (type) {
        GameOverlayType.PAUSED -> "pause_play_button"
        GameOverlayType.LEVEL_COMPLETED -> "next_level_button"
        GameOverlayType.DEFEATED -> "retry_button"
    }

    val leftOuterBorder = if (type == GameOverlayType.DEFEATED) Color(0xFF450A0A) else Color(0xFF042045)
    val leftGradientTop = if (type == GameOverlayType.DEFEATED) Color(0xFFFF5252) else Color(0xFF1E88E5)
    val leftGradientBottom = if (type == GameOverlayType.DEFEATED) Color(0xFFC62828) else Color(0xFF0258A8)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xD9066675), // glowing frosted aqua/teal center from user screenshot
                        Color(0xF0033A42), // deep turquoise
                        Color(0xFA011A20)  // dark vignette edge
                    ),
                    radius = 1200f
                )
            )
            .clickable(enabled = false) {}, // absorb touch events
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Stylized Comic Header matching Screenshot
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 36.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.85f),
                        offset = androidx.compose.ui.geometry.Offset(3f, 5f),
                        blurRadius = 8f
                    )
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Two 3D Beveled Action Buttons (Left: Action, Right: Red Home)
            Row(
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. LEFT ACTION BUTTON (Play / Next Level / Retry)
                Box(
                    modifier = Modifier
                        .width(132.dp)
                        .height(50.dp)
                        .shadow(10.dp, RoundedCornerShape(13.dp))
                        .background(leftOuterBorder, RoundedCornerShape(13.dp))
                        .padding(2.5.dp) // Dark 3D outer bevel rim
                        .background(
                            Brush.verticalGradient(listOf(leftGradientTop, leftGradientBottom)),
                            RoundedCornerShape(10.5.dp)
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = 0.10f),
                                    Color.Black.copy(alpha = 0.40f)
                                )
                            ),
                            shape = RoundedCornerShape(10.5.dp)
                        )
                        .clickable { onPrimaryAction() }
                        .testTag(actionTag),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = actionDesc,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // 2. RIGHT RED HOME BUTTON (Lobby / Exit)
                Box(
                    modifier = Modifier
                        .width(132.dp)
                        .height(50.dp)
                        .shadow(10.dp, RoundedCornerShape(13.dp))
                        .background(Color(0xFF420505), RoundedCornerShape(13.dp))
                        .padding(2.5.dp) // Dark crimson 3D outer bevel rim
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFEF5350), Color(0xFFB71C1C))),
                            RoundedCornerShape(10.5.dp)
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = 0.10f),
                                    Color.Black.copy(alpha = 0.40f)
                                )
                            ),
                            shape = RoundedCornerShape(10.5.dp)
                        )
                        .clickable { onHome() }
                        .testTag("game_overlay_home_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Return to Lobby",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PauseOrNextLevelDialog(
    isNextLevel: Boolean = false,
    onResumeOrNext: () -> Unit,
    onHome: () -> Unit
) {
    RealisticGameOverlay(
        type = if (isNextLevel) GameOverlayType.LEVEL_COMPLETED else GameOverlayType.PAUSED,
        onPrimaryAction = onResumeOrNext,
        onHome = onHome
    )
}

@Composable
fun GunsSelectDialog(
    title: String,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val weapons = if (title.contains("EVO")) {
        listOf("PYTHON REVOLVER .44", "MAGNUM DESERT EAGLE", "PLASMA PISTOL MAX")
    } else {
        listOf("SNIPER RIFLE SILENCER", "M4A1 TACTICAL RIFLE", "HEAVY MACHINE GUN")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(420.dp)
                .wrapContentHeight()
                .testTag("guns_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = LobbyBgDark,
            border = androidx.compose.foundation.BorderStroke(2.dp, CustomBlueEnd)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                weapons.forEachIndexed { index, weapon ->
                    val isEquipped = index == selectedIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(
                                if (isEquipped) Color(0x6600E5FF) else Color(0x22000000),
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.dp,
                                if (isEquipped) LevelBadgeBorder else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelect(index) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = LevelBadgeBorder)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = weapon, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(
                            text = if (isEquipped) "EQUIPPED" else "SELECT",
                            color = if (isEquipped) LevelsGreenMid else Color.LightGray,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleInfoDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(360.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            color = LobbyBgDark,
            border = androidx.compose.foundation.BorderStroke(2.dp, CardFeaturedBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = message,
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CustomBlueStart)
                ) {
                    Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
