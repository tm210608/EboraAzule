package com.talaveracity.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Escala de formas y juntas cerámicas del sistema "Cobalto Fanzine" para Tuverah.
 */
val CobaltoOutlineWidth = 1.5.dp
val CobaltoHairlineWidth = 1.dp

val TuveraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val PillShape = RoundedCornerShape(9999.dp)
val StampBadgeShape = RoundedCornerShape(8.dp)
val BentoCardShape = RoundedCornerShape(16.dp)
val FloatingNavBarShape = RoundedCornerShape(24.dp)

// --- Aliases de compatibilidad temporal (Etapa B -> Etapa C) ---
@Deprecated(
    message = "Usa TuveraShapes",
    replaceWith = ReplaceWith("TuveraShapes")
)
val TalaveraCityShapes = TuveraShapes

@Deprecated(
    message = "Usa TuveraShapes.extraLarge o BentoCardShape",
    replaceWith = ReplaceWith("TuveraShapes.extraLarge")
)
val HeroCardShape = RoundedCornerShape(28.dp)

@Deprecated(
    message = "Usa FloatingNavBarShape",
    replaceWith = ReplaceWith("FloatingNavBarShape")
)
val FloatingBarShape = FloatingNavBarShape

@Deprecated(
    message = "Usa BentoCardShape",
    replaceWith = ReplaceWith("BentoCardShape")
)
val BentoTileShape = BentoCardShape

@Deprecated(
    message = "Usa TuveraShapes.large",
    replaceWith = ReplaceWith("TuveraShapes.large")
)
val AsymmetricCardShape = RoundedCornerShape(24.dp)
