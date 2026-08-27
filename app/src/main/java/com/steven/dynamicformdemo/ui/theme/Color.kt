package com.steven.dynamicformdemo.ui.theme

import androidx.compose.ui.graphics.Color

/*
    Shared Signy palette.

    This mirrors the public Signy marketing site so the Android signing
    experience belongs to the same product family while preserving clear
    semantic success, warning and error states.
*/

val SignyInk = Color(0xFF1D1C1D)
val SignyMuted = Color(0xFF454245)
val SignyCanvas = Color(0xFFFFFFFF)
val SignyPaper = Color(0xFFF4EDE4)
val SignySurface = Color(0xFFFFFFFF)
val SignyPlum = Color(0xFF4A154B)
val SignyPlumBright = Color(0xFF611F69)
val SignyLavender = Color(0xFFEEE7F2)
val SignyBorder = Color(0xFFC8C3C9)
val SignyBorderStrong = Color(0xFF8B858D)
val SignyGold = Color(0xFFECB22E)
val SignyGoldSoft = Color(0xFFF7E6B8)
val SignyBlue = Color(0xFF1264A3)
val SignyCyan = Color(0xFF36C5F0)
val SignyTeal = Color(0xFF2EB67D)
val SignyCoral = Color(0xFFE01E5A)
val SignySuccess = Color(0xFF167D5A)
val SignyWarning = Color(0xFF8A5A10)
val SignyDanger = Color(0xFFA13B32)

/* Dark-mode companions derived from the same plum/ink family. */
val SignyNight = Color(0xFF1D121E)
val SignyNightSurface = Color(0xFF2B162D)
val SignyNightSurface2 = Color(0xFF3B1D3E)
val SignyNightMuted = Color(0xFFD7CCD9)
val SignyNightBorder = Color(0xFF705B73)
val SignyPlumSoftOnDark = Color(0xFFF0B7F3)

/*
    Compatibility aliases used throughout the existing UI. Keeping these names
    avoids broad behavior changes while moving every screen onto Signy's brand
    system.
*/
val EnterpriseNavy950 = SignyNight
val EnterpriseNavy900 = SignyNightSurface
val EnterpriseNavy800 = SignyNightSurface2
val EnterpriseNavy700 = Color(0xFF4F3152)

val EnterpriseBlue900 = SignyPlum
val EnterpriseBlue800 = SignyPlumBright
val EnterpriseBlue700 = SignyPlum
val EnterpriseBlue600 = SignyPlumBright
val EnterpriseBlue500 = SignyPlumSoftOnDark
val EnterpriseBlue100 = SignyLavender
val EnterpriseBlue50 = Color(0xFFF8F3F9)

val EnterpriseSlate950 = SignyInk
val EnterpriseSlate900 = SignyInk
val EnterpriseSlate800 = Color(0xFF332F33)
val EnterpriseSlate700 = SignyMuted
val EnterpriseSlate600 = Color(0xFF69636B)
val EnterpriseSlate500 = Color(0xFF7B747D)
val EnterpriseSlate400 = SignyBorderStrong
val EnterpriseSlate300 = SignyBorder
val EnterpriseSlate200 = Color(0xFFDED9DF)
val EnterpriseSlate100 = SignyLavender
val EnterpriseSlate50 = SignyPaper

val EnterpriseWhite = SignyCanvas

val EnterpriseGreen900 = Color(0xFF0F5E43)
val EnterpriseGreen800 = SignySuccess
val EnterpriseGreen700 = SignySuccess
val EnterpriseGreen600 = SignyTeal
val EnterpriseGreen100 = Color(0xFFDDF4EA)
val EnterpriseGreen50 = Color(0xFFF2FBF7)

val EnterpriseRed900 = Color(0xFF7D2728)
val EnterpriseRed700 = SignyDanger
val EnterpriseRed600 = SignyCoral
val EnterpriseRed100 = Color(0xFFF8DDE6)
val EnterpriseRed50 = Color(0xFFFFF4F7)

val SigningSuccessContainer = EnterpriseGreen100
val SigningOnSuccessContainer = EnterpriseGreen900

val SigningWarningContainer = SignyGoldSoft
val SigningOnWarningContainer = SignyWarning

val SigningInfoContainer = SignyLavender
val SigningOnInfoContainer = SignyPlum
