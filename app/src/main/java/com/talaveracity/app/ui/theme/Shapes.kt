package com.talaveracity.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Sistema de Formas Editorial Stitch "Contemporary Exploration".
 * Proporciones arquitectónicas limpias y equilibradas sin redondeos exagerados.
 */
val TalaveraCityShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

// Formas reutilizables del sistema editorial
val PillShape = RoundedCornerShape(percent = 50)
val HeroCardShape = RoundedCornerShape(20.dp)
val FloatingBarShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
val BentoTileShape = RoundedCornerShape(16.dp)
val AsymmetricCardShape = RoundedCornerShape(16.dp)
