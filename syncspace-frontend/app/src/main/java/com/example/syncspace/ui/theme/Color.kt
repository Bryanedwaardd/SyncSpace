package com.example.syncspace.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val PrimaryNavy = Color(0xFF211C84)
val PrimaryBlue = Color(0xFF4D55CC)
val PrimaryBlueLight = Color(0xFF6168D0)
val PrimaryPurpleSoft = Color(0xFF7F7BD5)

val Blue20 = Color(0xFFD7D9FF)
val Blue40 = Color(0xFFAFB4FF)

val Black100 = Color(0xFF040415)
val Black60 = Color(0xFF686873)
val Black20 = Color(0xFFCDCDD0)
val Black10 = Color(0xFFEAECF0)
val Green100 = Color(0xFF3BA935)
val Red100 = Color(0xFFE3524F)

val HeadingNavy = Color(0xFF1F2B3A)
val TextMutedGray = Color(0xFF9B9BA1)
val TextBodyGray = Color(0xFF4B5563)
val TextSlateGray = Color(0xFF6B7280)
val SurfaceLightGray = Color(0xFFF7F8FA)
val ChipUnselectedBg = Color(0xFFF3F4F6)
val CheckboxBorderGray = Color(0xFFD1D5DB)
val TagBlueBg = Color(0xFFEEF2FF)
val TagOrangeBg = Color(0xFFFFF3E0)
val TagOrangeText = Color(0xFFF97316)
val TagGreenBg = Color(0xFFECFDF5)
val TagGreenText = Color(0xFF059669)
val TagPinkBg = Color(0xFFFDF2F8)
val TagPinkText = Color(0xFFDB2777)
val InfoCardBg = Color(0xFFEFEEFF)
val BadgeBgSoft = Color(0xFFEEF0FF)
val BorderPeriwinkle = Color(0xFFDADCF4)
val PersonalDotBg = Color(0x3B211C84)
val BudgetGreen = Color(0xFF61E16D)
val ExpenseRed = Color(0xF5E34E4E)
val BalanceCardBlueDark = Color(0xFF111BB4)
val BalanceCardBlueLight = Color(0xFF666EE9)
val ProgressTrackWhite = Color(0x91EAECF0)

val OrTextGray = Color(0xFFB1B1B1)
val DividerLineGray = Color(0xFFD9D9D9)
val AuthFooterGray = Color(0xBD4B5563)
val OtpPlaceholderGray = Color(0x474B5563)
val SocialBorderBlack = Color(0xFF000000)
val SocialButtonShadow = Color(0x12232C5D)

val SplashGradient = Brush.horizontalGradient(
    colors = listOf(PrimaryBlue, PrimaryBlueLight)
)

val MiddleButtonGradient = Brush.linearGradient(
    colors = listOf(PrimaryBlue, PrimaryPurpleSoft),
    start = Offset(0f, 0f),
    end = Offset.Infinite
)

val OnboardingBackgroundGradient = Brush.linearGradient(
    colorStops = arrayOf(
        0.0f to PrimaryBlue,
        0.254f to PrimaryBlue,
        0.746f to PrimaryPurpleSoft,
        1.0f to PrimaryPurpleSoft
    ),
    start = Offset(0f, 0f),
    end = Offset.Infinite
)
