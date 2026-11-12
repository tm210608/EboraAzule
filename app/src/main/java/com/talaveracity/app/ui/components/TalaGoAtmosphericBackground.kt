package com.talaveracity.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.talaveracity.app.R

/**
 * Tokens de cristal esmerilado translúcido (*Ceramic Frosted Glass*):
 * Fusión de la atmósfera cálida cobalto-ámbar de Opción 2 con cabecera de Opción 3.
 */
object TalaGoGlassTokens {
    // Fondo de tarjeta translúcido con tinte cobalto-ámbar cálido
    @Composable
    fun cardContainerColor(isDark: Boolean = isSystemInDarkTheme()): Color =
        if (isDark) {
            Color(0xFF0C2242).copy(alpha = 0.68f)
        } else {
            Color(0xFF0E2A52).copy(alpha = 0.62f)
        }

    // Contenedor elevado (Hero) con mayor refracción
    @Composable
    fun elevatedGlassColor(isDark: Boolean = isSystemInDarkTheme()): Color =
        if (isDark) {
            Color(0xFF10284D).copy(alpha = 0.74f)
        } else {
            Color(0xFF122E58).copy(alpha = 0.70f)
        }

    // Píldoras de filtro y botones de acción translúcidos
    @Composable
    fun pillGlassColor(isDark: Boolean = isSystemInDarkTheme()): Color =
        Color(0xFF0A2244).copy(alpha = 0.55f)

    // Borde fino dorado alfarero / nacarado
    @Composable
    fun cardBorder(isDark: Boolean = isSystemInDarkTheme()): BorderStroke =
        BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.35f))

    // Borde de tarjeta destacado
    @Composable
    fun heroBorder(isDark: Boolean = isSystemInDarkTheme()): BorderStroke =
        BorderStroke(1.dp, Color(0xFFE5B84B).copy(alpha = 0.42f))

    // Color ámbar alfarero icónico
    val AmberGold = Color(0xFFD4A338)
    val AmberLight = Color(0xFFF7E7CE)
    val CobaltDeep = Color(0xFF0A2B5E)
    val TerracottaWarm = Color(0xFF9E472A)
    val TextWhiteIvory = Color(0xFFF9F7F2)
    val TextMutedAmber = Color(0xFFD6C8AC)

    // Aliases y tokens de superficie translúcida
    val GoldAmberOchre = Color(0xFFD4A338)
    val TextWarmIvory = Color(0xFFF7E7CE)
    val GlassSurfaceDark = Color(0xD90A1526)
    val GlassSurfaceMedium = Color(0x33122B4D)
    val GlassBorderAmber = Color(0xFFD4A338).copy(alpha = 0.40f)
    val GlassBorderSubtle = Color(0xFFD4A338).copy(alpha = 0.18f)
}

/**
 * Fondo Atmosférico "Atardecer Cerámico Translúcido" (Opción 2 de Stitch):
 * Combina la fotografía del Puente Viejo sobre el Tajo con baño en Azul Cobalto (#0A2B5E),
 * destellos dorados en Ámbar Alfarero (#D4A338), terracota suave y cenefa ornamental.
 * Elimina completamente los fondos planos blancos o grises fríos.
 */
@Composable
fun TalaGoAtmosphericBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A2B5E),
                        Color(0xFF0E2342),
                        Color(0xFF091A33),
                        Color(0xFF061429)
                    )
                )
            )
    ) {
        // Capa 1: Fotografía del Puente Romano de Talavera al atardecer sobre el río Tajo
        Image(
            painter = painterResource(id = R.drawable.bg_talavera_tajo_sunset),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(16.dp)
                .alpha(0.38f)
        )

        // Capa 2: Halos lumínicos de atardecer talaverano (Cobalto, Ámbar dorado y Terracota)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Resplandor superior central: Ámbar Dorado Alfarero (#D4A338)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFD4A338).copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.08f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.5f, h * 0.08f)
            )

            // Halo lateral izquierdo: Terracota cálido de barro cocido
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9E472A).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.1f, h * 0.35f),
                    radius = w * 0.70f
                ),
                radius = w * 0.70f,
                center = Offset(w * 0.1f, h * 0.35f)
            )

            // Halo inferior: Azul Cobalto profundo reflejado en el Tajo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00327D).copy(alpha = 0.32f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.8f, h * 0.75f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.8f, h * 0.75f)
            )

            // Cenefa de azulejería renacentista talaverana en la franja superior
            drawTalaveraCeramicFringe()
        }

        content()
    }
}

/**
 * Dibuja la cenefa geométrica de azulejo talaverano con puntos ámbar y líneas cobalto esmaltadas.
 */
private fun DrawScope.drawTalaveraCeramicFringe() {
    val fringeHeight = 160.dp.toPx()
    val tileSize = 44.dp.toPx()
    val cols = (size.width / tileSize).toInt() + 2
    val rows = (fringeHeight / tileSize).toInt() + 1

    val cobaltLine = Color(0xFF6B9DF8).copy(alpha = 0.08f)
    val goldDot = Color(0xFFD4A338).copy(alpha = 0.16f)

    for (r in 0..rows) {
        val y = r * tileSize
        for (c in 0..cols) {
            val x = c * tileSize
            val half = tileSize * 0.40f

            val diamond = Path().apply {
                moveTo(x, y - half)
                lineTo(x + half, y)
                lineTo(x, y + half)
                lineTo(x - half, y)
                close()
            }
            drawPath(
                path = diamond,
                color = cobaltLine,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = goldDot,
                radius = 2.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
