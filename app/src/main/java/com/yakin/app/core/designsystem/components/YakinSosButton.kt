package com.yakin.app.core.designsystem.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yakin.app.core.designsystem.YakinRed40

// Minimum 120dp touch target as specified. Circular, high-visibility emergency red.
@Composable
fun YakinSosButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "SOS",
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(120.dp)
            .semantics { contentDescription = "Acil SOS butonu. Yardım çağırmak için dokunun." },
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = YakinRed40,
            contentColor = Color.White,
            disabledContainerColor = YakinRed40.copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.38f),
        ),
    ) {
        Text(
            text = label,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            letterSpacing = 2.sp,
        )
    }
}
