package com.yakin.app.core.designsystem.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yakin.app.core.designsystem.YakinAmber80
import com.yakin.app.core.designsystem.YakinRed90
import com.yakin.app.core.designsystem.YakinTheme

@Composable
fun YakinElevatedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = YakinTheme.spacing
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium,
        content = {
            val innerModifier = Modifier.padding(spacing.md)
            // wrap content in a Column with inner padding
            androidx.compose.foundation.layout.Column(
                modifier = innerModifier,
                content = content,
            )
        },
    )
}

@Composable
fun YakinAlertCard(
    modifier: Modifier = Modifier,
    critical: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = YakinTheme.spacing
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (critical) YakinRed90 else YakinAmber80.copy(alpha = 0.3f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(spacing.md),
                content = content,
            )
        },
    )
}
