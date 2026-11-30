package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Dark Theme Surface Palette (matched to Cashy design)
val CashyBgDark = Color(0xFF121212)
val CashySurfaceDark = Color(0xFF1E1E1E)
val CashySurfaceElevatedDark = Color(0xFF252525)
val CashySurfaceInnerDark = Color(0xFF151515)
val CashyBorderDark = Color(0xFF2C2C2C)
val CashyTextPrimaryDark = Color(0xFFF5F5F5)
val CashyTextSecondaryDark = Color(0xFF9E9E9E)

// Light Theme Surface Palette
val CashyBgLight = Color(0xFFF6F6F2)
val CashySurfaceLight = Color(0xFFFFFFFF)
val CashySurfaceElevatedLight = Color(0xFFEFEFE9)
val CashySurfaceInnerLight = Color(0xFFF2F2EC)
val CashyBorderLight = Color(0xFFE0E0D8)
val CashyTextPrimaryLight = Color(0xFF141414)
val CashyTextSecondaryLight = Color(0xFF666666)

// Signature Cashy Pastel Sage-Yellow to Lavender Gradient
val CashyGradYellow = Color(0xFFE6EEA6)
val CashyGradMid = Color(0xFFE8EAD9)
val CashyGradLavender = Color(0xFFCDD0EC)

val CashySignatureGradient = Brush.linearGradient(
    colors = listOf(CashyGradYellow, CashyGradMid, CashyGradLavender)
)

val CashyProgressGradient = Brush.horizontalGradient(
    colors = listOf(CashyGradYellow, CashyGradMid, CashyGradLavender)
)

// Pastel Category Colors (matched to Financial Report chart)
val CategoryPink = Color(0xFFF3CEDB)      // Food
val CategoryMint = Color(0xFFD7EAD8)      // Housing
val CategoryYellow = Color(0xFFF2EDAA)    // Transport
val CategoryLavender = Color(0xFFCCCEF0)  // Entertainment
val CategoryWhite = Color(0xFFF0F0EE)     // Other

// Semantic Accents
val CashyIncomeGreen = Color(0xFFA7E3B5)
val CashyExpenseCoral = Color(0xFFF2A6B8)
val CashyWarningAmber = Color(0xFFF4D078)
val CashyErrorRed = Color(0xFFEF7E89)
