package com.yakin.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yakin.app.core.designsystem.YakinGreen40
import com.yakin.app.core.designsystem.YakinRed40
import com.yakin.app.core.designsystem.YakinAmber40
import com.yakin.app.core.designsystem.YakinTheme

enum class StatusLevel { OK, WARNING, ERROR, INACTIVE }

@Composable
fun YakinStatusIndicator(
    label: String,
    status: StatusLevel,
    modifier: Modifier = Modifier,
) {
    val dotColor: Color = when (status) {
        StatusLevel.OK -> YakinGreen40
        StatusLevel.WARNING -> YakinAmber40
        StatusLevel.ERROR -> YakinRed40
        StatusLevel.INACTIVE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Status dot — 12dp
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
