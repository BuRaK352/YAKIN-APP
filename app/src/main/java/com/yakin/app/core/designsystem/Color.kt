package com.yakin.app.core.designsystem

import androidx.compose.ui.graphics.Color

// ── Primary Teal ────────────────────────────────────────────────────────────
// teal40 on white: contrast 5.75:1 → WCAG AA ✓ (AA requires 4.5:1)
val YakinTeal10 = Color(0xFF002020)
val YakinTeal20 = Color(0xFF003737)
val YakinTeal30 = Color(0xFF004F50)
val YakinTeal40 = Color(0xFF006C6C)  // primary light
val YakinTeal80 = Color(0xFF4DD9D9)  // primary dark
val YakinTeal90 = Color(0xFF70F5F5)

// ── Emergency Red ────────────────────────────────────────────────────────────
// red40 on white: contrast 5.9:1 → WCAG AA ✓
val YakinRed10 = Color(0xFF410002)
val YakinRed20 = Color(0xFF690005)
val YakinRed30 = Color(0xFF93000A)
val YakinRed40 = Color(0xFFBA1A1A)  // error / SOS light
val YakinRed80 = Color(0xFFFFB4AB)
val YakinRed90 = Color(0xFFFFDAD6)

// ── Safe Green ───────────────────────────────────────────────────────────────
val YakinGreen10 = Color(0xFF002204)
val YakinGreen20 = Color(0xFF00390A)
val YakinGreen30 = Color(0xFF005313)
val YakinGreen40 = Color(0xFF176D22)  // safe / confirmed light
val YakinGreen80 = Color(0xFF86D98A)
val YakinGreen90 = Color(0xFFA1F5A5)

// ── Warning Amber ────────────────────────────────────────────────────────────
val YakinAmber10 = Color(0xFF261A00)
val YakinAmber20 = Color(0xFF3D2C00)
val YakinAmber30 = Color(0xFF564000)
val YakinAmber40 = Color(0xFF725500)  // warning light
val YakinAmber80 = Color(0xFFEFC044)
val YakinAmber90 = Color(0xFFFFDC83)

// ── Neutral ──────────────────────────────────────────────────────────────────
val YakinNeutral10 = Color(0xFF1A1C1E)
val YakinNeutral20 = Color(0xFF2F3133)
val YakinNeutral30 = Color(0xFF46474A)
val YakinNeutral40 = Color(0xFF5E5E62)
val YakinNeutral80 = Color(0xFFC8C6CA)
val YakinNeutral90 = Color(0xFFE5E1E6)
val YakinNeutral95 = Color(0xFFF3EFF4)
val YakinNeutral99 = Color(0xFFFFFBFF)

// ── High-contrast overrides ──────────────────────────────────────────────────
val YakinHcBackground = Color(0xFF000000)
val YakinHcOnBackground = Color(0xFFFFFFFF)
val YakinHcPrimary = Color(0xFF00FFFF)        // bright teal for max contrast
val YakinHcError = Color(0xFFFF6B6B)          // bright red
val YakinHcSafe = Color(0xFF00FF66)           // bright green
