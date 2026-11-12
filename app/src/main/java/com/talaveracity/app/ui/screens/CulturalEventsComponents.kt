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
import com.talaveracity.app.util.ComarcaImageResolver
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
                    model = ComarcaImageResolver.resolveEventImage(hero),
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

