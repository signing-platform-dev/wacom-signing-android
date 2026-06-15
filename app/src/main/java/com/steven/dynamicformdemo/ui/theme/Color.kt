package com.steven.dynamicformdemo.ui.theme

import androidx.compose.ui.graphics.Color

/*
    Calm enterprise palette.

    Goal:
    - No pink/orange
    - No sharp painful blue
    - Soft Google-like professional UI
    - White cards
    - Clear readable dark text
*/

val EnterpriseNavy950 = Color(0xFF111827)
val EnterpriseNavy900 = Color(0xFF1F2937)
val EnterpriseNavy800 = Color(0xFF273449)
val EnterpriseNavy700 = Color(0xFF334155)

val EnterpriseBlue900 = Color(0xFF243B63)
val EnterpriseBlue800 = Color(0xFF31527A)
val EnterpriseBlue700 = Color(0xFF3F6B99)
val EnterpriseBlue600 = Color(0xFF4F7FAB)
val EnterpriseBlue500 = Color(0xFF6B93BD)
val EnterpriseBlue100 = Color(0xFFDDEAF7)
val EnterpriseBlue50 = Color(0xFFF1F6FB)

val EnterpriseSlate950 = Color(0xFF111827)
val EnterpriseSlate900 = Color(0xFF1F2937)
val EnterpriseSlate800 = Color(0xFF2F3A4A)
val EnterpriseSlate700 = Color(0xFF3F4A5A)
val EnterpriseSlate600 = Color(0xFF5B6472)
val EnterpriseSlate500 = Color(0xFF737B88)
val EnterpriseSlate400 = Color(0xFF9AA3AF)
val EnterpriseSlate300 = Color(0xFFC7CED8)
val EnterpriseSlate200 = Color(0xFFE1E6ED)
val EnterpriseSlate100 = Color(0xFFF0F3F7)
val EnterpriseSlate50 = Color(0xFFF7F9FC)

val EnterpriseWhite = Color(0xFFFFFFFF)

val EnterpriseGreen900 = Color(0xFF14532D)
val EnterpriseGreen800 = Color(0xFF166534)
val EnterpriseGreen700 = Color(0xFF2E6F4E)
val EnterpriseGreen600 = Color(0xFF3E8060)
val EnterpriseGreen100 = Color(0xFFDDEFE6)
val EnterpriseGreen50 = Color(0xFFF2F8F5)

val EnterpriseRed900 = Color(0xFF7F1D1D)
val EnterpriseRed700 = Color(0xFFB42318)
val EnterpriseRed600 = Color(0xFFC33A2C)
val EnterpriseRed100 = Color(0xFFF8DAD6)
val EnterpriseRed50 = Color(0xFFFCF2F1)

/*
    These names are used by AppDesign.kt.

    We keep the names so the app compiles,
    but map them to soft enterprise colors.
*/

val SigningSuccessContainer = EnterpriseGreen100
val SigningOnSuccessContainer = EnterpriseGreen900

val SigningWarningContainer = EnterpriseBlue50
val SigningOnWarningContainer = EnterpriseBlue900

val SigningInfoContainer = EnterpriseSlate100
val SigningOnInfoContainer = EnterpriseSlate900