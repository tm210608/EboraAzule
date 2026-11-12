package com.talaveracity.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.ui.components.TalaGoGlassTokens
import com.talaveracity.app.ui.theme.PillShape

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
