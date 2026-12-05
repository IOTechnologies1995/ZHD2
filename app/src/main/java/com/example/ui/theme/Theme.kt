package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ZuneAccent
import com.example.model.ZuneBackgroundConfig
import com.example.model.ZuneFontStyle
import com.example.model.ZuneUiStyle

data class ZuneAccentColors(
    val primary: Color,
    val secondary: Color
)

data class ZuneUiThemeTokens(
    val canvas: Color,
    val surface: Color,
    val tile: Color,
    val border: Color,
    val cornerRadius: Dp
)

val LocalZuneAccent = staticCompositionLocalOf {
    ZuneAccentColors(primary = ZuneMagenta, secondary = ZuneOrange)
}

val LocalZuneUiStyle = staticCompositionLocalOf {
    ZuneUiStyle.ZUNE_HD
}

val LocalZuneThemeTokens = staticCompositionLocalOf {
    ZuneUiThemeTokens(
        canvas = ZuneBlack,
        surface = ZuneSurface,
        tile = ZuneTile,
        border = ZuneBorder,
        cornerRadius = 2.dp
    )
}

val LocalZuneAlbumArt = staticCompositionLocalOf<Any?> { null }

val LocalZuneBackground = staticCompositionLocalOf {
    ZuneBackgroundConfig()
}

@Composable
fun Zhd2Theme(
    accent: ZuneAccent = ZuneAccent.MAGENTA,
    fontStyle: ZuneFontStyle = ZuneFontStyle.METRO_LIGHT,
    uiStyle: ZuneUiStyle = ZuneUiStyle.ZUNE_HD,
    backgroundConfig: ZuneBackgroundConfig = ZuneBackgroundConfig(),
    albumArt: Any? = null,
    content: @Composable () -> Unit
) {
    val accentColors = ZuneAccentColors(
        primary = accent.primaryColor,
        secondary = accent.secondaryColor
    )

    val uiTokens = when (uiStyle) {
        ZuneUiStyle.ZUNE_CLASSIC -> ZuneUiThemeTokens(
            canvas = ClassicZuneBg,
            surface = ClassicZuneSurface,
            tile = ClassicZuneTile,
            border = ClassicZuneBorder,
            cornerRadius = 6.dp
        )
        ZuneUiStyle.ZUNE_HD -> ZuneUiThemeTokens(
            canvas = ZuneBlack,
            surface = ZuneSurface,
            tile = ZuneTile,
            border = ZuneBorder,
            cornerRadius = 2.dp
        )
        ZuneUiStyle.WINDOWS_8_METRO -> ZuneUiThemeTokens(
            canvas = Win8SlateBg,
            surface = Win8SlateSurface,
            tile = Win8SlateTile,
            border = Win8SlateBorder,
            cornerRadius = 0.dp
        )
    }

    val colorScheme = darkColorScheme(
        primary = accent.primaryColor,
        onPrimary = ZuneWhite,
        secondary = accent.secondaryColor,
        onSecondary = ZuneWhite,
        tertiary = ZuneCyan,
        background = uiTokens.canvas,
        onBackground = ZuneWhite,
        surface = uiTokens.surface,
        onSurface = ZuneWhite,
        surfaceVariant = uiTokens.tile,
        onSurfaceVariant = ZuneTextSecondary,
        outline = uiTokens.border,
        outlineVariant = ZuneTileElevated
    )

    val shapes = remember(uiTokens.cornerRadius) {
        val r = uiTokens.cornerRadius
        Shapes(
            extraSmall = RoundedCornerShape(0.dp),
            small = RoundedCornerShape(r),
            medium = RoundedCornerShape(r),
            large = RoundedCornerShape(r),
            extraLarge = RoundedCornerShape(r)
        )
    }

    val typography = remember(fontStyle) { buildZuneTypography(fontStyle) }

    CompositionLocalProvider(
        LocalZuneAccent provides accentColors,
        LocalZuneUiStyle provides uiStyle,
        LocalZuneThemeTokens provides uiTokens,
        LocalZuneBackground provides backgroundConfig,
        LocalZuneAlbumArt provides albumArt
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
