package com.yakin.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class YakinSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
    val xxxl: Dp = 64.dp,
    // Touch targets
    val minTouchTarget: Dp = 48.dp,
    val preferredTouchTarget: Dp = 56.dp,
    val sosTouchTarget: Dp = 120.dp,
)

val LocalYakinSpacing = staticCompositionLocalOf { YakinSpacing() }
