package com.talaveracity.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talaveracity.app.R
import com.talaveracity.app.ui.theme.AzulCobalto
import com.talaveracity.app.ui.theme.CobaltoElectrico
import com.talaveracity.app.ui.theme.CobaltoElectricoDark
import com.talaveracity.app.ui.theme.TalaveraCityTheme
import com.talaveracity.app.ui.theme.TerracotaCoral
import com.talaveracity.app.ui.theme.VerdeTajoMentaDark

/**
 * Franjas horarias del día usadas en la Bienvenida Bento y la cabecera de portada.
 */
enum class GreetingSlot(
    @param:StringRes val greetingRes: Int,
    val emoji: String
) {
    MORNING(greetingRes = R.string.greeting_morning, emoji = "☀️"),
    AFTERNOON(greetingRes = R.string.greeting_afternoon, emoji = "🌤️"),
    NIGHT(greetingRes = R.string.greeting_night, emoji = "🌙")
}

/**
 * Calcula la franja de saludo de forma determinista a partir de la hora local (0..23):
 * - 06:00 a 12:59 -> MORNING
 * - 13:00 a 20:59 -> AFTERNOON
 * - 21:00 a 05:59 -> NIGHT
 */
fun resolveGreetingSlot(hourOfDay: Int): GreetingSlot {
    val normalizedHour = Math.floorMod(hourOfDay, 24)
    return when (normalizedHour) {
        in 6..12 -> GreetingSlot.MORNING
        in 13..20 -> GreetingSlot.AFTERNOON
        else -> GreetingSlot.NIGHT
    }
}

/**
 * Emblema neo-cerámico oficial de TalaGo:
 * azulejo cobalto esmaltado con sol alfarero dorado, puente de arcadas blanco
 * y onda menta del río Tajo.
 */
@Composable
fun TalaGoCeramicEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.28f

        // Azulejo base en cobalto eléctrico -> azul cobalto profundo
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(CobaltoElectrico, AzulCobalto),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Brillo interior vidriado característico de cerámica talaverana
        val inset = w * 0.08f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            cornerRadius = CornerRadius(corner * 0.78f, corner * 0.78f),
            style = Stroke(width = (w * 0.025f).coerceAtLeast(1.2f))
        )

        // Sol alfarero dorado asomando sobre el puente
        val sunRadius = w * 0.145f
        val sunCenterY = h * 0.45f
        drawArc(
            color = Color(0xFFFFD54F),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.5f - sunRadius, sunCenterY - sunRadius),
            size = Size(sunRadius * 2f, sunRadius * 2f)
        )

        // Halo terracota sutil en torno al sol
        val haloRadius = w * 0.195f
        drawArc(
            color = TerracotaCoral,
            startAngle = 188f,
            sweepAngle = 164f,
            useCenter = false,
            topLeft = Offset(w * 0.5f - haloRadius, sunCenterY - haloRadius),
            size = Size(haloRadius * 2f, haloRadius * 2f),
            style = Stroke(width = (w * 0.032f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
        )

        // Puente estilizado blanco con doble arcada
        val bridgePath = Path().apply {
            val left = w * 0.22f
            val right = w * 0.78f
            val deckTop = h * 0.45f
            val pierBottom = h * 0.69f
            val archPeakY = h * 0.525f
            val archSpringY = h * 0.61f

            moveTo(left, deckTop)
            lineTo(right, deckTop)
            lineTo(right, pierBottom)
            lineTo(w * 0.71f, pierBottom)
            lineTo(w * 0.71f, archSpringY)
            cubicTo(
                w * 0.71f, archPeakY,
                w * 0.54f, archPeakY,
                w * 0.54f, archSpringY
            )
            lineTo(w * 0.54f, pierBottom)
            lineTo(w * 0.46f, pierBottom)
            lineTo(w * 0.46f, archSpringY)
            cubicTo(
                w * 0.46f, archPeakY,
                w * 0.29f, archPeakY,
                w * 0.29f, archSpringY
            )
            lineTo(w * 0.29f, pierBottom)
            lineTo(left, pierBottom)
            close()
        }
        drawPath(path = bridgePath, color = Color.White)

        // Detalle cobalto mínimo sobre el pretil
        drawLine(
            color = CobaltoElectricoDark.copy(alpha = 0.55f),
            start = Offset(w * 0.28f, h * 0.485f),
            end = Offset(w * 0.72f, h * 0.485f),
            strokeWidth = (w * 0.02f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )

        // Onda menta del río Tajo bajo el puente
        val riverPath = Path().apply {
            val waveY = h * 0.77f
            moveTo(w * 0.22f, waveY)
            cubicTo(w * 0.32f, waveY - h * 0.045f, w * 0.39f, waveY + h * 0.045f, w * 0.50f, waveY)
            cubicTo(w * 0.61f, waveY - h * 0.045f, w * 0.68f, waveY + h * 0.045f, w * 0.78f, waveY)
        }
        drawPath(
            path = riverPath,
            color = VerdeTajoMentaDark,
            style = Stroke(width = (w * 0.048f).coerceAtLeast(2f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Cabecera editorial protagonista "TalaGo" (fusión Stitch "TalaGo - Inicio Editorial Premium"):
 * Nombre de la app en gran formato editorial Serif con punto cerámico dorado en Ocre Alfarero (#D4A338),
 * despejado de iconos pequeños y chips climáticos, con subtítulo comarcal debajo.
 */
@Composable
fun TalaGoEditorialHeroWordmark(
    subtitle: String = "TIERRAS DE TALAVERA • ACTUALIDAD Y RUTAS",
    modifier: Modifier = Modifier
) {
    // En la atmósfera cobalto-ámbar del atardecer, TalaGo luce en marfil dorado brillante
    val brandColor = Color(0xFFF7E7CE)
    val subtitleColor = Color(0xFFD4C5A9)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TalaGoCeramicEmblem(
            size = 38.dp
        )

        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "TalaGo",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        letterSpacing = (-0.5).sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = brandColor
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFFD4A338), CircleShape)
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = subtitleColor
            )
        }
    }
}

/**
 * Bloque compacto emblema + logotipo "TalaGo" reutilizable en cabecera y bienvenida.
 */
@Composable
fun TalaGoBrandLockup(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 32.dp,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineSmall
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TalaGoCeramicEmblem(size = emblemSize)
        Text(
            text = "TalaGo",
            style = textStyle,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Preview(name = "Emblema TalaGo Claro", showBackground = true)
@Composable
private fun TalaGoEmblemLightPreview() {
    TalaveraCityTheme(darkTheme = false) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TalaGoCeramicEmblem(size = 84.dp)
                TalaGoBrandLockup()
            }
        }
    }
}

@Preview(name = "Emblema TalaGo Oscuro", showBackground = true)
@Composable
private fun TalaGoEmblemDarkPreview() {
    TalaveraCityTheme(darkTheme = true) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TalaGoCeramicEmblem(size = 84.dp)
                TalaGoBrandLockup()
            }
        }
    }
}
