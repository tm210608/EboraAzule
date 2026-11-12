package com.talaveracity.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.TalaGoGlassTokens
import com.talaveracity.app.ui.theme.PillShape

/**
 * Cabecera superior editorial translúcida para Comarcas y Rutas.
 */
@Composable
fun ComarcasTopHeader(
    selectedZona: ZonaGuia,
    totalLugares: Int,
    onZonaSelected: (ZonaGuia) -> Unit,
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xCC08111E),
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val titleAnnotated = buildAnnotatedString {
                        append("Comarcas")
                        withStyle(SpanStyle(color = TalaGoGlassTokens.GoldAmberOchre)) {
                            append(".")
                        }
                    }
                    Text(
                        text = titleAnnotated,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FontFamily.Serif,
                            letterSpacing = (-0.5).sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = TalaGoGlassTokens.TextWarmIvory
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "TIERRAS DEL TAJO • $totalLugares RUTAS ACTIVAS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        fontWeight = FontWeight.Bold,
                        color = TalaGoGlassTokens.GoldAmberOchre
                    )
                }

                // Botón circular translúcido para reiniciar filtros
                IconButton(
                    onClick = onResetFilter,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = TalaGoGlassTokens.GlassSurfaceMedium
                    ),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Ver todas las comarcas",
                        tint = TalaGoGlassTokens.TextWarmIvory
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ZonaGuia.values()) { zona ->
                    val isSelected = zona == selectedZona
                    FilterChip(
                        selected = isSelected,
                        onClick = { onZonaSelected(zona) },
                        label = {
                            Text(
                                text = zona.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        },
                        shape = PillShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TalaGoGlassTokens.GoldAmberOchre,
                            selectedLabelColor = Color(0xFF09121F),
                            containerColor = TalaGoGlassTokens.GlassSurfaceDark,
                            labelColor = TalaGoGlassTokens.TextWarmIvory.copy(alpha = 0.85f)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = TalaGoGlassTokens.GlassBorderSubtle,
                            selectedBorderColor = TalaGoGlassTokens.GoldAmberOchre
                        )
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = TalaGoGlassTokens.GlassBorderSubtle
            )
        }
    }
}

/**
 * Carrusel horizontal de tarjetas de rutas comarcales en cristal esmerilado translúcido.
 */
@Composable
fun PoiMapCarousel(
    puntos: List<PuntoInteres>,
    onPoiClick: (PuntoInteres) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(puntos, key = { it.id }) { punto ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xE60A1424),
                border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderSubtle),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .width(310.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onPoiClick(punto) }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp)
                    ) {
                        AsyncImage(
                            model = punto.imageRes,
                            contentDescription = punto.titulo,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        Surface(
                            shape = PillShape,
                            color = Color(0xCC09121E),
                            border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderAmber),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "RUTA PATRIMONIAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.6.sp
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = TalaGoGlassTokens.GoldAmberOchre,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = punto.titulo,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif),
                            fontWeight = FontWeight.Bold,
                            color = TalaGoGlassTokens.TextWarmIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = "${punto.municipio} • ${punto.duracionRuta} • ${punto.dificultad}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TalaGoGlassTokens.TextWarmIvory.copy(alpha = 0.70f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onPoiClick(punto) },
                            shape = PillShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TalaGoGlassTokens.GoldAmberOchre,
                                contentColor = Color(0xFF09121F)
                            ),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                        ) {
                            Text(
                                text = "Ver en Mapa y Ficha",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Mini-Reproductor flotante persistente ("Susurros del Tajo") en cristal esmerilado.
 */
@Composable
fun FloatingAudioMiniPlayer(
    punto: PuntoInteres,
    estaReproduciendo: Boolean,
    progreso: Float,
    onExpand: () -> Unit,
    onToggleAudio: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xF00A1526),
        border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderAmber),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onExpand)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleAudio,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = TalaGoGlassTokens.GoldAmberOchre
                    )
                ) {
                    Icon(
                        imageVector = if (estaReproduciendo) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Reproducir o pausar",
                        tint = Color(0xFF09121F),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = punto.titulo,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TalaGoGlassTokens.TextWarmIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Audio-Guía activa • Toca para abrir",
                        style = MaterialTheme.typography.labelSmall,
                        color = TalaGoGlassTokens.GoldAmberOchre
                    )
                }

                IconButton(
                    onClick = onStop,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Detener audio",
                        tint = TalaGoGlassTokens.TextWarmIvory.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape),
                color = TalaGoGlassTokens.GoldAmberOchre,
                trackColor = Color(0x33D4A338)
            )
        }
    }
}
