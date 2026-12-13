package com.talaveracity.app.ui.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.talaveracity.app.ui.theme.AmarilloEsmalte
import com.talaveracity.app.ui.theme.CobaltoHairlineWidth
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.CobaltoUltramar
import com.talaveracity.app.ui.theme.ExpressiveMotion
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.OnAmarilloEsmalte
import com.talaveracity.app.ui.theme.PapelPiedra
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.StampBadgeShape
import com.talaveracity.app.ui.theme.TintaManganeso
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.theme.VerdeCobreFanzine

/**
 * Emblema cerámico oficial de Tuverah ("Cobalto Fanzine"):
 * baldosa cuadrada con partición cobalto/amarillo/verde cobre,
 * juntas manganeso y monograma "T" facetado.
 */
@Composable
fun TuveraCeramicEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.22f
        val tilePath = Path().apply { addRoundRect(RoundRect(0f, 0f, w, h, corner, corner)) }
        val strokePx = (w * 0.042f).coerceAtLeast(1.5.dp.toPx())
        val bevelPx = (w * 0.026f).coerceAtLeast(1.dp.toPx())

        clipPath(tilePath) {
            drawRect(color = CobaltoUltramar)
            drawRect(AmarilloEsmalte, topLeft = Offset(w * 0.5f, 0f), size = Size(w * 0.5f, h * 0.54f))
            drawPolygon(AmarilloEsmalte, Offset(0f, h), Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h))
            drawPolygon(VerdeCobreFanzine, Offset(0f, h * 0.68f), Offset(w * 0.32f, h), Offset(0f, h))

            listOf(
                Offset(w * 0.5f, 0f) to Offset(w * 0.5f, h),
                Offset(0f, h) to Offset(w, 0f),
                Offset(0f, h * 0.68f) to Offset(w * 0.32f, h)
            ).forEach { (start, end) -> drawLine(TintaManganeso, start, end, bevelPx) }

            drawFacetedT(w, h, strokePx, bevelPx)
        }
        drawPath(path = tilePath, color = TintaManganeso, style = Stroke(width = strokePx))
    }
}

private fun DrawScope.drawFacetedT(w: Float, h: Float, strokePx: Float, bevelPx: Float) {
    val tL = w * 0.24f; val tR = w * 0.76f; val tTop = h * 0.24f; val tBarB = h * 0.38f
    val stemL = w * 0.43f; val stemR = w * 0.57f; val stemB = h * 0.77f
    val ridgeY = h * 0.31f; val ridgeL = w * 0.31f; val ridgeR = w * 0.69f; val capY = h * 0.70f; val midX = w * 0.5f

    drawPolygon(AmarilloEsmalte, Offset(tL, tTop), Offset(tR, tTop), Offset(ridgeR, ridgeY), Offset(ridgeL, ridgeY))
    drawPolygon(Color(0xFFFDE047), Offset(tL, tTop), Offset(ridgeL, ridgeY), Offset(tL, tBarB))
    drawPolygon(AmarilloEsmalte, Offset(tL, tBarB), Offset(ridgeL, ridgeY), Offset(midX, ridgeY), Offset(stemL, tBarB))
    drawPolygon(Color(0xFF0F2CB8), Offset(tR, tTop), Offset(tR, tBarB), Offset(ridgeR, ridgeY))
    drawPolygon(CobaltoUltramar, Offset(midX, ridgeY), Offset(ridgeR, ridgeY), Offset(tR, tBarB), Offset(stemR, tBarB))
    drawPolygon(AmarilloEsmalte, Offset(stemL, tBarB), Offset(midX, ridgeY), Offset(midX, capY), Offset(stemL, stemB))
    drawPolygon(CobaltoUltramar, Offset(midX, ridgeY), Offset(stemR, tBarB), Offset(stemR, stemB), Offset(midX, capY))
    drawPolygon(Color(0xFF0D2599), Offset(stemL, stemB), Offset(midX, capY), Offset(stemR, stemB))

    val outline = Path().apply {
        moveTo(tL, tTop); lineTo(tR, tTop); lineTo(tR, tBarB); lineTo(stemR, tBarB)
        lineTo(stemR, stemB); lineTo(stemL, stemB); lineTo(stemL, tBarB); lineTo(tL, tBarB); close()
    }
    drawPath(outline, TintaManganeso, style = Stroke(strokePx * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    listOf(
        Offset(tL, tTop) to Offset(ridgeL, ridgeY), Offset(tL, tBarB) to Offset(ridgeL, ridgeY),
        Offset(tR, tTop) to Offset(ridgeR, ridgeY), Offset(tR, tBarB) to Offset(ridgeR, ridgeY),
        Offset(ridgeL, ridgeY) to Offset(ridgeR, ridgeY), Offset(midX, ridgeY) to Offset(midX, capY),
        Offset(stemL, tBarB) to Offset(midX, ridgeY), Offset(stemR, tBarB) to Offset(midX, ridgeY),
        Offset(stemL, stemB) to Offset(midX, capY), Offset(stemR, stemB) to Offset(midX, capY)
    ).forEach { (start, end) -> drawLine(TintaManganeso, start, end, bevelPx) }
}

private fun DrawScope.drawPolygon(color: Color, p0: Offset, p1: Offset, p2: Offset, p3: Offset? = null) {
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        if (p3 != null) lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Tarjeta base del sistema Cobalto Fanzine: superficie nítida, elevación plana
 * y junta de azulejo de 1.5.dp.
 */
@Composable
fun CeramicStampCard(
    modifier: Modifier = Modifier,
    shape: Shape = TuveraShapes.medium,
    containerColor: Color = LocalTuveraColors.current.cardSurface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = BorderStroke(CobaltoHairlineWidth, borderColor)
    val body: @Composable () -> Unit = { Column(Modifier.padding(contentPadding), content = content) }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = border,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            content = body
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = border,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            content = body
        )
    }
}

/**
 * Chip en píldora con borde manganeso 1.5.dp, física spring y área táctil >= 48.dp.
 */
@Composable
fun CeramicPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) selectedContainerColor else LocalTuveraColors.current.cardSurface,
        animationSpec = ExpressiveMotion.SnappyColorSpring,
        label = "chipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) selectedContentColor else MaterialTheme.colorScheme.onSurface,
        animationSpec = ExpressiveMotion.SnappyColorSpring,
        label = "chipContent"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .semantics { this.selected = selected },
        shape = PillShape,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(
            CobaltoHairlineWidth,
            if (selected) selectedContainerColor else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

enum class StampBadgeStyle {
    ENAMEL_YELLOW,
    COPPER_GREEN,
    COBALT,
    INK,
    NEUTRAL
}

/**
 * Sello tipo ticket en Space Mono mayúsculas ("HOY · 20:30", "GRATIS", "25 MIN EN COCHE").
 */
@Composable
fun StampMonoBadge(
    text: String,
    modifier: Modifier = Modifier,
    style: StampBadgeStyle = StampBadgeStyle.ENAMEL_YELLOW,
    leadingIcon: ImageVector? = null
) {
    val (containerColor, contentColor) = when (style) {
        StampBadgeStyle.ENAMEL_YELLOW -> AmarilloEsmalte to OnAmarilloEsmalte
        StampBadgeStyle.COPPER_GREEN -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.onTertiary
        StampBadgeStyle.COBALT -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        StampBadgeStyle.INK -> TintaManganeso to PapelPiedra
        StampBadgeStyle.NEUTRAL -> MaterialTheme.colorScheme.surfaceContainerLow to MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = StampBadgeShape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingIcon != null) {
                Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(12.dp))
            }
            Text(
                text = text.uppercase(),
                style = MonoTagStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Control segmentado estilo Fanzine (Mapa / Lista o Para hacer / Rutas / Lecturas)
 * con borde 1.5.dp, transición spring y altura táctil >= 48.dp.
 */
@Composable
fun <T> SegmentedFanzineToggle(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = TuveraShapes.medium,
        color = LocalTuveraColors.current.cardSurface,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = ExpressiveMotion.SnappyColorSpring,
                    label = "segmentBg"
                )
                val txtColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    animationSpec = ExpressiveMotion.SnappyColorSpring,
                    label = "segmentText"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .clickable(role = Role.Tab) { onOptionSelected(option) }
                        .semantics { selected = isSelected }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(option),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = txtColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(name = "CeramicStampComponents Light", showBackground = true)
@Composable
private fun CeramicStampComponentsLightPreview() {
    TuveraTheme(darkTheme = false) { CeramicStampPreviewContent() }
}

@Preview(name = "CeramicStampComponents Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CeramicStampComponentsDarkPreview() {
    TuveraTheme(darkTheme = true) { CeramicStampPreviewContent() }
}

@Preview(name = "CeramicStampComponents FontScale 1.3", showBackground = true, fontScale = 1.3f)
@Composable
private fun CeramicStampComponentsLargeFontPreview() {
    TuveraTheme(darkTheme = false) { CeramicStampPreviewContent() }
}

@Composable
private fun CeramicStampPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TuveraCeramicEmblem(size = 44.dp)
                StampMonoBadge(text = "HOY · 20:30", style = StampBadgeStyle.ENAMEL_YELLOW, leadingIcon = Icons.Rounded.Bolt)
                StampMonoBadge(text = "25 MIN EN COCHE", style = StampBadgeStyle.COPPER_GREEN, leadingIcon = Icons.Rounded.Landscape)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CeramicPillChip(label = "Hoy", selected = true, onClick = {})
                CeramicPillChip(label = "Esta noche", selected = false, onClick = {})
            }
            SegmentedFanzineToggle(options = listOf("Mapa", "Lista"), selectedOption = "Mapa", onOptionSelected = {}, labelProvider = { it })
            CeramicStampCard(onClick = {}) {
                Text(text = "Acústico en el Puente Romano", style = MaterialTheme.typography.titleMedium)
                Text(text = "Entrada libre desde las 20:30 junto al Tajo.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
