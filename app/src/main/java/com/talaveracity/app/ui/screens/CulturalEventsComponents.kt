package com.talaveracity.app.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.ui.components.TalaGoGlassTokens
import com.talaveracity.app.ui.components.extractDayAndMonth
import com.talaveracity.app.ui.theme.PillShape

/**
 * Tarjeta Hero de Portada (Opción 2 de Stitch: Atardecer Cerámico Translúcido).
 * Con contenedor de cristal esmerilado, distintivos "TIERRAS DEL TAJO • Patrimonio Vivo",
 * sello postal dashed "BITÁCORA 11 NOV", imagen con insignia "Taller Alfarero de San Ginés"
 * y acción rápida "Explorar crónica →".
 */
@Composable
fun BentoDailySummary(
    heroNews: CulturalEvent?,
    onNewsClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val hero = heroNews ?: return
    val (dayNum, monthCode) = extractDayAndMonth(hero.date)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = TalaGoGlassTokens.elevatedGlassColor(),
        border = TalaGoGlassTokens.heroBorder(),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable { onNewsClick(hero.id) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Fila superior: Badges de territorio + Sello postal Bitácora
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = PillShape,
                        color = Color(0xFF0A2B5E).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.50f))
                    ) {
                        Text(
                            text = hero.location.ifBlank { "TIERRAS DEL TAJO" }.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF7E7CE),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFFD4A338), CircleShape)
                        )
                        Text(
                            text = "Patrimonio Vivo",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFF7E7CE)
                        )
                    }
                }

                // Sello Postal de Bitácora (Opción 2)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF2A1B0E).copy(alpha = 0.60f),
                    border = BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "BITÁCORA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                letterSpacing = 1.2.sp
                            ),
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFD4A338)
                        )
                        Text(
                            text = "$dayNum $monthCode",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 12.sp,
                                lineHeight = 13.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF7E7CE)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Titular y abstract
            Text(
                text = hero.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    lineHeight = 27.sp
                ),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (hero.description.isNotBlank() && hero.description.trim().length > 12 && !hero.description.trim().equals("Leer", ignoreCase = true)) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = hero.description,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = Color(0xFFF7E7CE).copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fotografía panorámica con viñeta y badge de artesano
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.35f)), RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = hero.imageUrl,
                    contentDescription = hero.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.65f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = Color(0xFFD4A338),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = hero.sourceName.ifBlank { "Talavera y Comarca" },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pie: Duración y botón de lectura
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFD4A338),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Lectura ${hero.readingTimeMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF7E7CE).copy(alpha = 0.85f)
                    )
                }

                Surface(
                    shape = PillShape,
                    color = Color(0xFF0A2B5E).copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.50f)),
                    modifier = Modifier.clickable { onNewsClick(hero.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Explorar crónica",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF7E7CE)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFFD4A338),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Carrusel horizontal "Expediciones por Comarcas" (Opción 2 de Stitch):
 * Tarjetas en formato billete/pasaporte de viaje con altitud, tiempo en coche,
 * título en Serif y distintivo "SELLO #01", "SELLO #02", "SELLO #03".
 */
@Composable
fun ComarcasExpeditionsCarousel(
    puntosComarca: List<PuntoInteres>,
    onPoiClick: (PuntoInteres) -> Unit,
    onViewMapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Cabecera de sección
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Expediciones por Comarcas",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF7E7CE)
                )
                Text(
                    text = "Rutas con encanto y pasaporte de viaje",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD4A338).copy(alpha = 0.85f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onViewMapClick)
            ) {
                Text(
                    text = "Ver mapa",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD4A338)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFFD4A338),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val samplePuntos = if (puntosComarca.isNotEmpty()) puntosComarca else emptyList()
            items(samplePuntos.take(6)) { punto ->
                val stampIndex = (samplePuntos.indexOf(punto) % 3) + 1
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = TalaGoGlassTokens.cardContainerColor(),
                    border = TalaGoGlassTokens.cardBorder(),
                    modifier = Modifier
                        .width(250.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onPoiClick(punto) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        // Imagen con badges superiores
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(115.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.25f)), RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = punto.imageUrl,
                                contentDescription = punto.titulo,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Altitud / Distancia badge
                            Surface(
                                shape = PillShape,
                                color = Color(0xFF0A2B5E).copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.40f)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = punto.dificultad.ifBlank { "Ruta Comarcal" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF7E7CE),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            // Tiempo badge
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DirectionsCar,
                                        contentDescription = null,
                                        tint = Color(0xFFD4A338),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = punto.duracionRuta.ifBlank { "25 min" },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = punto.titulo,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.Landscape,
                                contentDescription = null,
                                tint = Color(0xFFD4A338),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = punto.descripcion,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                            color = Color(0xFFF7E7CE).copy(alpha = 0.75f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Fila inferior de sello de viaje
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(BorderStroke(0.5.dp, Color(0xFFD4A338).copy(alpha = 0.20f)))
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SELLO #0$stampIndex",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD4A338)
                            )

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD4A338).copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFFF7E7CE),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Lema Cultural UNESCO de Talavera de la Reina (Opción 2 de Stitch).
 */
@Composable
fun TalaveraUnescoBanner(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TalaGoGlassTokens.cardContainerColor(),
        border = BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.30f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "\"Donde el Tajo abraza el barro y la loza se viste de cielo y oro.\"",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp
                ),
                color = Color(0xFFF7E7CE),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "CIUDAD DE LA CERÁMICA • PATRIMONIO INMATERIAL UNESCO",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp
                ),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD4A338)
            )
        }
    }
}

/**
 * Buscador Desplegable en Cristal Translúcido.
 */
@Composable
fun SearchBarExpressive(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                "Buscar noticias, rutas, municipios o comarcas...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFF7E7CE).copy(alpha = 0.70f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Buscar",
                tint = Color(0xFFD4A338)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = "Limpiar búsqueda",
                        tint = Color(0xFFF7E7CE)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF0F264A).copy(alpha = 0.85f),
            unfocusedContainerColor = Color(0xFF0C2242).copy(alpha = 0.75f),
            focusedBorderColor = Color(0xFFD4A338),
            unfocusedBorderColor = Color(0xFFD4A338).copy(alpha = 0.35f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color(0xFFF7E7CE)
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 4.dp)
    )
}

/**
 * Fila de Filtros de Noticias en Cristal Translúcido y Ámbar Alfarero.
 */
@Composable
fun CategoryChipsRow(
    selectedFilter: NewsCategoryFilter,
    onFilterSelected: (NewsCategoryFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(NewsCategoryFilter.values()) { filter ->
            val isSelected = filter == selectedFilter
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelected(filter) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .background(Color(0xFFD4A338), CircleShape)
                            )
                        }
                    }
                },
                shape = PillShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF0A2B5E),
                    selectedLabelColor = Color(0xFFF7E7CE),
                    containerColor = Color(0xFF0C2242).copy(alpha = 0.60f),
                    labelColor = Color(0xFFD6C8AC)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Color(0xFFD4A338).copy(alpha = 0.28f),
                    selectedBorderColor = Color(0xFFD4A338).copy(alpha = 0.75f)
                )
            )
        }
    }
}

@Composable
fun EmptyFilteredState(
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = TalaGoGlassTokens.cardContainerColor(),
        border = TalaGoGlassTokens.cardBorder(),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Sin crónicas en esta sección",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No hay noticias que coincidan con el filtro actual.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFF7E7CE).copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onResetClick,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4A338))
            ) {
                Text("Ver toda la actualidad", color = Color(0xFF0A2B5E), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ErrorContent(
    mensaje: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No se pudieron cargar las noticias",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFF7E7CE)
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRetry,
            shape = PillShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4A338))
        ) {
            Text("Reintentar", color = Color(0xFF0A2B5E), fontWeight = FontWeight.Bold)
        }
    }
}
