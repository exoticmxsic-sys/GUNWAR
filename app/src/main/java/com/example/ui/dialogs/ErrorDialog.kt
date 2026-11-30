package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun ErrorDialog(
    errorMessage: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99008080)) // Cyan backdrop blur
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            // Red Sci-Fi Error Box (Exact Screenshot Match)
            Box(
                modifier = Modifier
                    .width(420.dp)
                    .height(200.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp))
                    .background(Color(0xFF360804), RoundedCornerShape(16.dp))
                    .border(2.5.dp, Color(0xFFFF1744), RoundedCornerShape(16.dp))
                    .clickable { onDismiss() }
                    .testTag("error_dialog_box"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage.ifEmpty { "INVALID CODE" },
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 24.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black
                    ),
                    color = Color.White
                )
            }
        }
    }
}
