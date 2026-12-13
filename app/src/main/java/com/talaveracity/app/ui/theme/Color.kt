package com.talaveracity.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta oficial del sistema de diseño "Cobalto Fanzine" (Dirección 2) para Tuverah.
 * Fanzine cultural urbano + cerámica talaverana contemporánea (18-35 años).
 */

// --- Tokens de Marca y Acentos Gráficos Cobalto Fanzine ---
val CobaltoUltramar = Color(0xFF163CE0)
val CobaltoElectricoNocturno = Color(0xFF7CA1FF)
val AmarilloEsmalte = Color(0xFFFACC15)
val OnAmarilloEsmalte = Color(0xFF141414)
val TintaManganeso = Color(0xFF141414)
val PapelPiedra = Color(0xFFF4F1EA)
val BlancoCartel = Color(0xFFFFFFFF)
val AsfaltoManganeso = Color(0xFF101014)
val AzulejoGrafito = Color(0xFF2A2A37)
val VerdeCobreFanzine = Color(0xFF0F766E)
val VerdeCobreVivo = Color(0xFF34D399)

// --- Modo Claro: Papel Piedra & Junta Manganeso ---
val PrimaryLight = CobaltoUltramar
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFDBE4FF)
val OnPrimaryContainerLight = Color(0xFF071654)

val SecondaryLight = TintaManganeso
val OnSecondaryLight = PapelPiedra
val SecondaryContainerLight = Color(0xFFE4DDD0)
val OnSecondaryContainerLight = TintaManganeso

val TertiaryLight = VerdeCobreFanzine
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFCCFBF1)
val OnTertiaryContainerLight = Color(0xFF042F2E)

val ErrorLight = Color(0xFFB91C1C)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFEE2E2)
val OnErrorContainerLight = Color(0xFF450A0A)

val BackgroundLight = PapelPiedra
val OnBackgroundLight = TintaManganeso
val SurfaceLight = PapelPiedra
val OnSurfaceLight = TintaManganeso
val SurfaceVariantLight = Color(0xFFE4DDD0)
val OnSurfaceVariantLight = Color(0xFF4B4740)

val SurfaceContainerLowestLight = BlancoCartel
val SurfaceContainerLowLight = Color(0xFFECE7DC)
val SurfaceContainerLight = Color(0xFFE4DDD0)
val SurfaceContainerHighLight = Color(0xFFDDD5C6)
val SurfaceContainerHighestLight = Color(0xFFD5CCBC)
val OutlineLight = TintaManganeso
val OutlineVariantLight = Color(0xFFC9C0B0)

// --- Modo Oscuro: Asfalto Nocturno & Cobalto Eléctrico ---
val PrimaryDark = CobaltoElectricoNocturno
val OnPrimaryDark = Color(0xFF081952)
val PrimaryContainerDark = Color(0xFF10286E)
val OnPrimaryContainerDark = Color(0xFFDBE4FF)

val SecondaryDark = AmarilloEsmalte
val OnSecondaryDark = TintaManganeso
val SecondaryContainerDark = AzulejoGrafito
val OnSecondaryContainerDark = PapelPiedra

val TertiaryDark = VerdeCobreVivo
val OnTertiaryDark = Color(0xFF03261B)
val TertiaryContainerDark = Color(0xFF0C3B2E)
val OnTertiaryContainerDark = Color(0xFFCCFBF1)

val ErrorDark = Color(0xFFF87171)
val OnErrorDark = Color(0xFF450A0A)
val ErrorContainerDark = Color(0xFF7F1D1D)
val OnErrorContainerDark = Color(0xFFFEE2E2)

val BackgroundDark = AsfaltoManganeso
val OnBackgroundDark = PapelPiedra
val SurfaceDark = AsfaltoManganeso
val OnSurfaceDark = PapelPiedra
val SurfaceVariantDark = Color(0xFF20202A)
val OnSurfaceVariantDark = Color(0xFFB3AEA5)

val SurfaceContainerLowestDark = Color(0xFF09090C)
val SurfaceContainerLowDark = Color(0xFF18181F)
val SurfaceContainerDark = Color(0xFF20202A)
val SurfaceContainerHighDark = AzulejoGrafito
val SurfaceContainerHighestDark = Color(0xFF343444)
val OutlineDark = Color(0xFF4A4A5E)
val OutlineVariantDark = Color(0xFF343444)

// --- Aliases de compatibilidad temporal (Etapa B -> Etapa C) ---
@Deprecated(
    message = "Usa CobaltoUltramar o MaterialTheme.colorScheme.primary",
    replaceWith = ReplaceWith("CobaltoUltramar")
)
val CobaltoElectrico = CobaltoUltramar

@Deprecated(
    message = "Usa CobaltoElectricoNocturno o MaterialTheme.colorScheme.primary",
    replaceWith = ReplaceWith("CobaltoElectricoNocturno")
)
val CobaltoElectricoDark = CobaltoElectricoNocturno

@Deprecated(
    message = "Usa AmarilloEsmalte",
    replaceWith = ReplaceWith("AmarilloEsmalte")
)
val AmarilloAlfarero = AmarilloEsmalte

@Deprecated(
    message = "Usa AmarilloEsmalte",
    replaceWith = ReplaceWith("AmarilloEsmalte")
)
val AmarilloAlfareroDark = AmarilloEsmalte

@Deprecated(
    message = "Usa MaterialTheme.colorScheme.error o tokens Cobalto Fanzine",
    replaceWith = ReplaceWith("CobaltoUltramar")
)
val TerracotaCoral = Color(0xFFD9531E)

@Deprecated(
    message = "Usa MaterialTheme.colorScheme.error o tokens Cobalto Fanzine",
    replaceWith = ReplaceWith("CobaltoElectricoNocturno")
)
val TerracotaCoralDark = Color(0xFFFF8A65)

@Deprecated(
    message = "Usa VerdeCobreFanzine o MaterialTheme.colorScheme.tertiary",
    replaceWith = ReplaceWith("VerdeCobreFanzine")
)
val VerdeTajoMenta = VerdeCobreFanzine

@Deprecated(
    message = "Usa VerdeCobreVivo o MaterialTheme.colorScheme.tertiary",
    replaceWith = ReplaceWith("VerdeCobreVivo")
)
val VerdeTajoMentaDark = VerdeCobreVivo

@Deprecated(
    message = "Usa CobaltoUltramar",
    replaceWith = ReplaceWith("CobaltoUltramar")
)
val AzulCobalto = CobaltoUltramar

@Deprecated(
    message = "Usa BlancoCartel",
    replaceWith = ReplaceWith("BlancoCartel")
)
val BlancoVidriado = BlancoCartel

@Deprecated(
    message = "Usa PapelPiedra",
    replaceWith = ReplaceWith("PapelPiedra")
)
val CremaCeramica = PapelPiedra

@Deprecated(
    message = "Usa TintaManganeso",
    replaceWith = ReplaceWith("TintaManganeso")
)
val NegroManganeso = TintaManganeso

@Deprecated(
    message = "Usa AmarilloEsmalte",
    replaceWith = ReplaceWith("AmarilloEsmalte")
)
val AmarilloCeramica = AmarilloEsmalte

@Deprecated(
    message = "Usa VerdeCobreFanzine",
    replaceWith = ReplaceWith("VerdeCobreFanzine")
)
val VerdeCobre = VerdeCobreFanzine

@Deprecated(
    message = "Usa tokens de Cobalto Fanzine",
    replaceWith = ReplaceWith("CobaltoUltramar")
)
val Terracota = Color(0xFFD9531E)
