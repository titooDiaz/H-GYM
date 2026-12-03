package com.titoodev.h_gym.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SyncStatus {
    OFFLINE,
    SYNCING,
    UPDATED,
    ERROR
}

@Composable
fun SyncStatusIndicator(
    status: SyncStatus,
    modifier: Modifier = Modifier
) {
    val (label, color, icon) = when (status) {
        SyncStatus.OFFLINE -> Triple("Sin conexión (Local)", Color(0xFFD97706), Icons.Default.CloudOff)
        SyncStatus.SYNCING -> Triple("Sincronizando...", MaterialTheme.colorScheme.primary, Icons.Default.Sync)
        SyncStatus.UPDATED -> Triple("Actualizado", DuolingoGreen, Icons.Default.CloudDone)
        SyncStatus.ERROR -> Triple("Error de red", DuolingoRed, Icons.Default.CloudOff)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
