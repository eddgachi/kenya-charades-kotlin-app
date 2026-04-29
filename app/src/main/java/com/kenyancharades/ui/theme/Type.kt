package com.kenyancharades.ui.theme

import com.kenyancharades.R

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import androidx.compose.ui.graphics.Color

val Bungee = FontFamily(Font(R.font.bungee_regular))
val DmSans = FontFamily(Font(R.font.dmsans_regular))

val KenyanCharadesTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Bungee,
        fontSize = 36.sp,
        letterSpacing = 0.01.sp,
        color = Color.White
    ),
    titleLarge = TextStyle(
        fontFamily = Bungee,
        fontSize = 22.sp,
        color = Color.White
    ),
    bodyLarge = TextStyle(
        fontFamily = DmSans,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSans,
        fontSize = 14.sp,
        color = Color.LightGray
    )
)