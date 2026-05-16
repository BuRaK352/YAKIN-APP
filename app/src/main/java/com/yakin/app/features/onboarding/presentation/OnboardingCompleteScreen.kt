package com.yakin.app.features.onboarding.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yakin.app.core.designsystem.YakinGreen40
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinPrimaryButton

@Composable
fun OnboardingCompleteScreen(
    onGetStarted: () -> Unit,
    isReady: Boolean = true,
) {
    val spacing = YakinTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.lg, vertical = spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = YakinGreen40,
        )

        Spacer(modifier = Modifier.height(spacing.xl))

        Text(
            text = "Hazırsınız!",
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(spacing.md))

        Text(
            text = "YAKIN sizi bağlı ve güvende tutmaya hazır.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(spacing.xxl))

        YakinPrimaryButton(text = "Başlayın", onClick = onGetStarted, enabled = isReady)
    }
}
