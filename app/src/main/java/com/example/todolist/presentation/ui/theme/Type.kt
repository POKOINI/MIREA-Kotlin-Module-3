package com.example.todolist.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.todolist.R

private val NotoSans = FontFamily(
    Font(R.font.noto_sans_regular, FontWeight.Normal),
    Font(R.font.noto_sans_bold, FontWeight.Bold),
)
private val defaults = Typography()
internal val ModuleTypography = defaults.copy(
    headlineLarge = defaults.headlineLarge.copy(fontFamily = NotoSans, fontWeight = FontWeight.Bold),
    titleLarge = defaults.titleLarge.copy(fontFamily = NotoSans, fontWeight = FontWeight.Bold),
    titleMedium = defaults.titleMedium.copy(fontFamily = NotoSans, fontWeight = FontWeight.Bold),
    bodyLarge = defaults.bodyLarge.copy(fontFamily = NotoSans),
    bodyMedium = defaults.bodyMedium.copy(fontFamily = NotoSans),
    labelLarge = defaults.labelLarge.copy(fontFamily = NotoSans, fontWeight = FontWeight.Bold),
)
