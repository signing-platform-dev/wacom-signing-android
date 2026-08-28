package com.steven.dynamicformdemo.ui.theme

import androidx.compose.ui.graphics.Color

/*
    Shared Signy palette aligned with the admin portal.

    Structure stays neutral. Blue-violet is the product accent; green, amber
    and red are reserved for semantic state. Compatibility aliases are kept so
    older screens can migrate without changing functional behaviour.
*/
val SignyInk = Color(0xFF111111)
val SignyMuted = Color(0xFF5B6472)
val SignyCanvas = Color(0xFFFFFFFF)
val SignyPaper = Color(0xFFF7F8FB)
val SignySurface = Color(0xFFFFFFFF)

// Admin portal accent tokens.
val SignyPlum = Color(0xFF5E6AD2)
val SignyPlumBright = Color(0xFF7780E8)
val SignyLavender = Color(0xFFEEF0FF)
val SignyPlumSoftOnDark = Color(0xFFB7BDFF)

val SignyBorder = Color(0xFFE2E4EA)
val SignyBorderStrong = Color(0xFFB8BDC8)

// Semantic-only accents.
val SignyGold = Color(0xFFD99A16)
val SignyGoldSoft = Color(0xFFFFF1CC)
val SignyBlue = SignyPlum
val SignyCyan = SignyPlumBright
val SignyTeal = Color(0xFF16845B)
val SignyCoral = Color(0xFFC74B55)
val SignySuccess = Color(0xFF167D5A)
val SignyWarning = Color(0xFF7A5600)
val SignyDanger = Color(0xFFB33A45)

// Admin portal dark-mode neutrals.
val SignyNight = Color(0xFF000000)
val SignyNightSurface = Color(0xFF212121)
val SignyNightSurface2 = Color(0xFF262626)
val SignyNightMuted = Color(0xFFC7C7C7)
val SignyNightBorder = Color(0xFF343434)

val EnterpriseNavy950 = SignyNight
val EnterpriseNavy900 = SignyNightSurface
val EnterpriseNavy800 = SignyNightSurface2
val EnterpriseNavy700 = Color(0xFF303030)

val EnterpriseBlue900 = SignyPlum
val EnterpriseBlue800 = SignyPlum
val EnterpriseBlue700 = SignyPlum
val EnterpriseBlue600 = SignyPlumBright
val EnterpriseBlue500 = SignyPlumSoftOnDark
val EnterpriseBlue100 = SignyLavender
val EnterpriseBlue50 = Color(0xFFF6F7FF)

val EnterpriseSlate950 = SignyInk
val EnterpriseSlate900 = Color(0xFF202124)
val EnterpriseSlate800 = Color(0xFF2F343B)
val EnterpriseSlate700 = Color(0xFF454B55)
val EnterpriseSlate600 = SignyMuted
val EnterpriseSlate500 = Color(0xFF737B88)
val EnterpriseSlate400 = Color(0xFF9AA1AC)
val EnterpriseSlate300 = SignyBorderStrong
val EnterpriseSlate200 = SignyBorder
val EnterpriseSlate100 = Color(0xFFF0F1F4)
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
val EnterpriseRed100 = Color(0xFFF8DDE1)
val EnterpriseRed50 = Color(0xFFFFF4F5)

val SigningSuccessContainer = EnterpriseGreen100
val SigningOnSuccessContainer = EnterpriseGreen900
val SigningWarningContainer = SignyGoldSoft
val SigningOnWarningContainer = SignyWarning
val SigningInfoContainer = SignyLavender
val SigningOnInfoContainer = SignyPlum
