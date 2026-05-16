package com.yakin.app.features.onboarding.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinPrimaryButton
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.presentation.AuthViewModel

@Composable
fun RoleSelectionScreen(
    onRoleSelected: (UserRole) -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val spacing = YakinTheme.spacing
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.lg, vertical = spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        Text(
            text = "Siz kimsiniz?",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "YAKIN deneyiminizi kurmak için rolünüzü seçin",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(spacing.xl))

        RoleCard(
            title = "Bakıma ihtiyacım var",
            subtitle = "Bakıcımla bağlantıda kalmak isteyen bir bireyim",
            icon = Icons.Default.Person,
            selected = selectedRole == UserRole.CARE_RECIPIENT,
            onClick = { selectedRole = UserRole.CARE_RECIPIENT },
        )

        RoleCard(
            title = "Bakıcıyım",
            subtitle = "Bir aile üyesine veya sevdiğime bakıyorum ve sağlığını takip etmek istiyorum",
            icon = Icons.Default.Favorite,
            selected = selectedRole == UserRole.CAREGIVER,
            onClick = { selectedRole = UserRole.CAREGIVER },
        )

        Spacer(modifier = Modifier.weight(1f))

        YakinPrimaryButton(
            text = "Devam Et",
            onClick = {
                selectedRole?.let { role ->
                    authViewModel.setRole(role)
                    onRoleSelected(role)
                }
            },
            enabled = selectedRole != null,
        )
    }
}

@Composable
private fun RoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val spacing = YakinTheme.spacing
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 120.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(text = title, style = MaterialTheme.typography.titleLarge)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
