package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ZuneFontStyle

val WorkSansFontFamily = FontFamily(
    Font(R.font.work_sans, FontWeight.Light),
    Font(R.font.work_sans, FontWeight.Normal),
    Font(R.font.work_sans, FontWeight.Medium),
    Font(R.font.work_sans, FontWeight.SemiBold),
    Font(R.font.work_sans, FontWeight.Bold)
)

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.ExtraLight),
    Font(R.font.outfit, FontWeight.Light),
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.SemiBold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Light),
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Light),
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Light),
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

fun fontFamiliesFor(style: ZuneFontStyle): Pair<FontFamily, FontFamily> {
    return when (style) {
        ZuneFontStyle.METRO_LIGHT -> OutfitFontFamily to WorkSansFontFamily
        ZuneFontStyle.ZUNE_TECH -> SpaceGroteskFontFamily to SpaceGroteskFontFamily
        ZuneFontStyle.HUMANIST_SOFT -> PlusJakartaFontFamily to PlusJakartaFontFamily
        ZuneFontStyle.DIGITAL_MONO -> JetBrainsMonoFontFamily to JetBrainsMonoFontFamily
    }
}

fun buildZuneTypography(fontStyle: ZuneFontStyle): Typography {
    val (displayFamily, bodyFamily) = fontFamiliesFor(fontStyle)
    val isMono = fontStyle == ZuneFontStyle.DIGITAL_MONO

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Light,
            fontSize = if (isMono) 42.sp else 54.sp,
            lineHeight = if (isMono) 46.sp else 58.sp,
            letterSpacing = if (isMono) (-1.0).sp else (-1.5).sp
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Light,
            fontSize = if (isMono) 32.sp else 40.sp,
            lineHeight = if (isMono) 36.sp else 44.sp,
            letterSpacing = if (isMono) (-0.5).sp else (-1.0).sp
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isMono) 24.sp else 30.sp,
            lineHeight = if (isMono) 28.sp else 34.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Light,
            fontSize = if (isMono) 23.sp else 28.sp,
            lineHeight = if (isMono) 27.sp else 32.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isMono) 19.sp else 22.sp,
            lineHeight = if (isMono) 23.sp else 26.sp,
            letterSpacing = (-0.25).sp
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isMono) 17.sp else 19.sp,
            lineHeight = 24.sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = if (isMono) 14.sp else 16.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isMono) 13.5.sp else 15.sp,
            lineHeight = 21.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isMono) 12.sp else 13.sp,
            lineHeight = 18.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            letterSpacing = 1.2.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 1.5.sp
        )
    )
}
