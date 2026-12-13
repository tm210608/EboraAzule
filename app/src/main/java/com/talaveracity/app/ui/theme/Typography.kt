package com.talaveracity.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.talaveracity.app.R

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val SpaceGroteskFont = GoogleFont("Space Grotesk")
private val DmSansFont = GoogleFont("DM Sans")
private val SpaceMonoFont = GoogleFont("Space Mono")

private val SansFallback = DeviceFontFamilyName("sans-serif")
private val MonoFallback = DeviceFontFamilyName("monospace")

/**
 * Display y titulares: Space Grotesk con respaldo limpio offline a SansSerif.
 */
val DisplayFontFamily: FontFamily = FontFamily(
    Font(googleFont = SpaceGroteskFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = SpaceGroteskFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = SpaceGroteskFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(familyName = SansFallback, weight = FontWeight.Medium),
    Font(familyName = SansFallback, weight = FontWeight.SemiBold),
    Font(familyName = SansFallback, weight = FontWeight.Bold)
)

/**
 * Cuerpo, controles y UI general: DM Sans con respaldo limpio offline a SansSerif.
 */
val BodyFontFamily: FontFamily = FontFamily(
    Font(googleFont = DmSansFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = DmSansFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = DmSansFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = DmSansFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(familyName = SansFallback, weight = FontWeight.Normal),
    Font(familyName = SansFallback, weight = FontWeight.Medium),
    Font(familyName = SansFallback, weight = FontWeight.SemiBold),
    Font(familyName = SansFallback, weight = FontWeight.Bold)
)

/**
 * Sellos, etiquetas ticket, horas y badges: Space Mono con respaldo limpio offline a Monospace.
 */
val MonoFontFamily: FontFamily = FontFamily(
    Font(googleFont = SpaceMonoFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = SpaceMonoFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(familyName = MonoFallback, weight = FontWeight.Normal),
    Font(familyName = MonoFallback, weight = FontWeight.Bold)
)

/**
 * Estilo editorial para sellos tipo ticket y horarios ("[VIERNES · 22:00]", "25 MIN EN COCHE").
 */
val MonoTagStyle = TextStyle(
    fontFamily = MonoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
    lineHeight = 15.sp,
    letterSpacing = 0.06.em
)

/**
 * Escala tipográfica Cobalto Fanzine para Tuverah.
 */
val TuveraTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 52.sp,
        letterSpacing = (-0.03).em
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.03).em
    ),
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.03).em
    ),
    headlineLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.03).em
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.025).em
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.02).em
    ),
    titleLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.01).em
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.05.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp
    )
)

/**
 * Alias de compatibilidad hacia TuveraTypography.
 */
val Typography: Typography = TuveraTypography
