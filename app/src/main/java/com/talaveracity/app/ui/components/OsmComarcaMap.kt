package com.talaveracity.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.theme.AmarilloAlfarero
import com.talaveracity.app.ui.theme.CobaltoElectrico
import com.talaveracity.app.ui.theme.TerracotaCoral
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

/**
 * Visor cartográfico OpenStreetMap sin clave comercial para Talavera de la Reina y su Comarca.
 * Sincroniza marcadores neo-cerámicos, encuadre animado por zona/POI y ciclo de vida en Compose.
 */
@Composable
fun OsmComarcaMap(
    puntos: List<PuntoInteres>,
    puntoSeleccionado: PuntoInteres?,
    selectedZona: ZonaGuia,
    onPoiSelected: (PuntoInteres) -> Unit,
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Mapa OpenStreetMap (${puntos.size} lugares)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = isSystemInDarkTheme()
    val latestOnPoiSelected by rememberUpdatedState(onPoiSelected)

    remember(context) {
        configureOsmClient(context)
        true
    }

    val normalPinDrawable = remember(context) { createNeoCeramicPin(context, isSelected = false) }
    val selectedPinDrawable = remember(context) { createNeoCeramicPin(context, isSelected = true) }

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var lastRenderedMarkerKey by remember { mutableStateOf<Pair<List<String>, String?>?>(null) }
    var lastAnimatedZona by remember { mutableStateOf<ZonaGuia?>(null) }
    var lastAnimatedPoiId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner, mapViewRef) {
        val mapView = mapViewRef ?: return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(mapViewRef, selectedZona) {
        val mapView = mapViewRef ?: return@LaunchedEffect
        if (lastAnimatedZona != selectedZona) {
            lastAnimatedZona = selectedZona
            mapView.controller.animateTo(
                GeoPoint(selectedZona.centerCoords.latitude, selectedZona.centerCoords.longitude),
                selectedZona.defaultZoom,
                700L
            )
        }
    }

    LaunchedEffect(mapViewRef, puntoSeleccionado?.id) {
        val mapView = mapViewRef ?: return@LaunchedEffect
        val targetId = puntoSeleccionado?.id
        if (targetId == null) {
            lastAnimatedPoiId = null
            return@LaunchedEffect
        }
        if (lastAnimatedPoiId != targetId) {
            lastAnimatedPoiId = targetId
            mapView.controller.animateTo(
                GeoPoint(puntoSeleccionado.coords.latitude, puntoSeleccionado.coords.longitude),
                14.8,
                650L
            )
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize().clipToBounds(),
        factory = { viewContext ->
            MapView(viewContext).apply {
                clipChildren = true
                clipToPadding = true
                // Evita destruir el motor de teselas si Navigation 3 reubica o desacopla temporalmente la vista
                setDestroyMode(false)
                setTileSource(TileSourceFactory.MAPNIK)
                setUseDataConnection(true)
                setMultiTouchControls(true)
                isTilesScaledToDpi = true
                minZoomLevel = 8.5
                maxZoomLevel = 18.5
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                controller.setZoom(selectedZona.defaultZoom)
                controller.setCenter(
                    GeoPoint(
                        selectedZona.centerCoords.latitude,
                        selectedZona.centerCoords.longitude
                    )
                )
                lastAnimatedZona = selectedZona
                mapViewRef = this
            }
        },
        onRelease = { mapView ->
            mapView.onPause()
            mapView.onDetach()
            if (mapViewRef === mapView) {
                mapViewRef = null
            }
        },
        update = { mapView ->
            val nightFilter = if (isDark) {
                ColorMatrixColorFilter(
                    ColorMatrix().apply { setScale(0.74f, 0.78f, 0.86f, 1f) }
                )
            } else {
                null
            }
            mapView.overlayManager.tilesOverlay.setColorFilter(nightFilter)

            val desiredKey = puntos.map { it.id } to puntoSeleccionado?.id
            if (lastRenderedMarkerKey != desiredKey) {
                lastRenderedMarkerKey = desiredKey
                mapView.overlays.removeAll { it is Marker }

                puntos.forEach { punto ->
                    val isSelected = punto.id == puntoSeleccionado?.id
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(punto.coords.latitude, punto.coords.longitude)
                        title = punto.titulo
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        icon = if (isSelected) selectedPinDrawable else normalPinDrawable
                        infoWindow = null
                        setOnMarkerClickListener { _, _ ->
                            latestOnPoiSelected(punto)
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }
        }
    )
}

private fun configureOsmClient(context: Context) {
    val appCtx = context.applicationContext
    val config = Configuration.getInstance()
    config.load(
        appCtx,
        appCtx.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
    )
    config.userAgentValue = "Tuvera/1.0 (${appCtx.packageName})"
    val baseDir = File(appCtx.cacheDir, "osmdroid")
    val tileDir = File(baseDir, "tiles")
    if (!tileDir.exists()) {
        tileDir.mkdirs()
    }
    config.osmdroidBasePath = baseDir
    config.osmdroidTileCache = tileDir
}

private fun createNeoCeramicPin(context: Context, isSelected: Boolean): Drawable {
    val density = context.resources.displayMetrics.density
    val widthPx = ((if (isSelected) 40f else 32f) * density).toInt()
    val heightPx = ((if (isSelected) 50f else 40f) * density).toInt()
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = widthPx / 2f
    val circleRadius = widthPx * 0.40f
    val cy = circleRadius + density * 2f

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) TerracotaCoral.toArgb() else CobaltoElectrico.toArgb()
        style = Paint.Style.FILL
    }
    val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) AmarilloAlfarero.toArgb() else android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }

    val outerPath = Path().apply {
        addCircle(cx, cy, circleRadius + density * 1.8f, Path.Direction.CW)
        moveTo(cx - circleRadius * 0.65f, cy + circleRadius * 0.55f)
        lineTo(cx, heightPx.toFloat() - density)
        lineTo(cx + circleRadius * 0.65f, cy + circleRadius * 0.55f)
        close()
    }
    canvas.drawPath(outerPath, borderPaint)

    val innerPath = Path().apply {
        addCircle(cx, cy, circleRadius, Path.Direction.CW)
        moveTo(cx - circleRadius * 0.52f, cy + circleRadius * 0.45f)
        lineTo(cx, heightPx.toFloat() - density * 3f)
        lineTo(cx + circleRadius * 0.52f, cy + circleRadius * 0.45f)
        close()
    }
    canvas.drawPath(innerPath, fillPaint)
    canvas.drawCircle(cx, cy, circleRadius * 0.36f, centerPaint)

    return BitmapDrawable(context.resources, bitmap)
}
