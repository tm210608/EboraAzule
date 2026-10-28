package com.talaveracity.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Sistema de Formas Material 3 Expressive ("Neo-Cerámica Juvenil").
 * Combina curvas orgánicas (28.dp - 32.dp) con geometría asimétrica y píldoras.
 */
val TalaveraCityShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// Formas de uso expresivo específicas para componentes Neo-Cerámica
val PillShape = RoundedCornerShape(percent = 50)
val HeroCardShape = RoundedCornerShape(28.dp)
val FloatingBarShape = RoundedCornerShape(32.dp)
val BentoTileShape = RoundedCornerShape(24.dp)
val AsymmetricCardShape = RoundedCornerShape(
    topStart = 28.dp,
    topEnd = 12.dp,
    bottomEnd = 28.dp,
    bottomStart = 12.dp
)
