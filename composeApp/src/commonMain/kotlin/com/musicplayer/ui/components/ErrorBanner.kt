package com.musicplayer.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicplayer.domain.models.ErrorAction
import com.musicplayer.domain.models.ErrorIcon
import com.musicplayer.domain.models.UIError

@Composable
fun ErrorBanner(
    error: UIError,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = getErrorBackgroundColor(error.icon)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = getErrorIconEmoji(error.icon),
                fontSize = 24.sp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = error.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = error.message,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 20.sp
                )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (error.action) {
                            is ErrorAction.Retry -> {
                                FilledTonalButton(
                                    onClick = onRetry,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f),
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Retry")
                                }

                                TextButton(
                                    onClick = onDismiss,
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = Color.White.copy(alpha = 0.9f)
                                    )
                                ) {
                                    Text("Dismiss")
                                }
                            }

                            is ErrorAction.CheckConnection -> {
                                FilledTonalButton(
                                    onClick = onRetry,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f),
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Try Again")
                                }
                            }

                            is ErrorAction.SelectAnotherTrack -> {
                                TextButton(
                                    onClick = onDismiss,
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = Color.White.copy(alpha = 0.9f)
                                    )
                                ) {
                                    Text("Select Another Track")
                                }
                            }

                            is ErrorAction.Dismiss -> {
                                TextButton(
                                    onClick = onDismiss,
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = Color.White.copy(alpha = 0.9f)
                                    )
                                ) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }

            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(24.dp)
            ) {
                Text("✕", fontSize = 18.sp, color = Color.White)
            }
        }
    }
}

private fun getErrorBackgroundColor(icon: ErrorIcon): Color {
    return when (icon) {
        ErrorIcon.NETWORK -> Color(0xFF1976D2)
        ErrorIcon.WARNING -> Color(0xFFF57C00)
        ErrorIcon.ERROR -> Color(0xFFD32F2F)
        ErrorIcon.INFO -> Color(0xFF455A64)
    }
}

private fun getErrorIconEmoji(icon: ErrorIcon): String {
    return when (icon) {
        ErrorIcon.NETWORK -> "📡"
        ErrorIcon.WARNING -> "⚠️"
        ErrorIcon.ERROR -> "❌"
        ErrorIcon.INFO -> "ℹ️"
    }
}