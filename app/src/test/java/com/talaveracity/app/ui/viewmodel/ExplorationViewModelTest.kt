package com.talaveracity.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.DurationBucket
import com.talaveracity.app.domain.model.PlanExperienceType
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ExplorationViewModelTest {

    private val application: Application = mockk(relaxed = true)

    @Test
    fun `estado inicial no tiene punto seleccionado y zona es TODAS con 18 rutas y destinos`() {
        val state = ExploracionUiState()
        assertNull(state.puntoInteresSeleccionado)
        assertNull(state.puntoAudioActivo)
        assertEquals(ZonaGuia.TODAS, state.selectedZona)
        assertEquals(ExplorationViewMode.MAPA, state.viewMode)
        assertFalse(state.estaReproduciendoAudio)
        assertEquals(18, state.puntosFiltrados.size)
    }

    @Test
    fun `cuando se filtra por SIERRA_SAN_VICENTE devuelve las rutas serranas`() {
        val state = ExploracionUiState(selectedZona = ZonaGuia.SIERRA_SAN_VICENTE)
        val sierraList = state.puntosFiltrados

        assertEquals(4, sierraList.size)
        assertTrue(sierraList.all { it.zona == ZonaGuia.SIERRA_SAN_VICENTE })
        assertTrue(sierraList.any { it.id == "poi_bayuela" })
        assertTrue(sierraList.any { it.id == "poi_pielago" })
        assertTrue(sierraList.any { it.id == "poi_cazalegas" })
    }

    @Test
    fun `cuando se filtra por LA_JARA devuelve las rutas de la comarca de La Jara`() {
        val state = ExploracionUiState(selectedZona = ZonaGuia.LA_JARA)
        val jaraList = state.puntosFiltrados

        assertEquals(4, jaraList.size)
        assertTrue(jaraList.all { it.zona == ZonaGuia.LA_JARA })
        assertTrue(jaraList.any { it.id == "poi_jara" })
        assertTrue(jaraList.any { it.id == "poi_puente_arzobispo" })
        assertTrue(jaraList.any { it.id == "poi_ciudad_vascos" })
    }

    @Test
    fun `cuando se filtra por CAMPANA_OROPESA devuelve los destinos de Oropesa y Lagartera`() {
        val state = ExploracionUiState(selectedZona = ZonaGuia.CAMPANA_OROPESA)
        val oropesaList = state.puntosFiltrados

        assertEquals(3, oropesaList.size)
        assertTrue(oropesaList.all { it.zona == ZonaGuia.CAMPANA_OROPESA })
        assertTrue(oropesaList.any { it.id == "poi_oropesa" })
        assertTrue(oropesaList.any { it.id == "poi_lagartera" })
    }

    @Test
    fun `cuando se filtra por TALAVERA_CIUDAD devuelve los monumentos urbanos y ribera`() {
        val state = ExploracionUiState(selectedZona = ZonaGuia.TALAVERA_CIUDAD)
        val ciudadList = state.puntosFiltrados

        assertEquals(7, ciudadList.size)
        assertTrue(ciudadList.all { it.zona == ZonaGuia.TALAVERA_CIUDAD })
        assertTrue(ciudadList.any { it.id == "poi_puente" })
        assertTrue(ciudadList.any { it.id == "poi_basilica" })
        assertTrue(ciudadList.any { it.id == "poi_murales" })
    }

    @Test
    fun `filtros combinados de duracion, experiencia y busqueda sin tildes devuelven coincidencias exactas`() {
        val viewModel = ExplorationViewModel(application)
        viewModel.seleccionarZona(ZonaGuia.SIERRA_SAN_VICENTE)
        viewModel.seleccionarDuracion(DurationBucket.DIA_COMPLETO)
        viewModel.seleccionarExperiencia(PlanExperienceType.NATURALEZA_RUTA)
        viewModel.actualizarBusqueda("pielago")

        val filtrados = viewModel.uiState.value.puntosFiltrados
        assertEquals(listOf(PuntoInteres.PielagoSanVicente), filtrados)

        // Toggle del mismo filtro de duración lo desactiva
        viewModel.seleccionarDuracion(DurationBucket.DIA_COMPLETO)
        assertNull(viewModel.uiState.value.selectedDuration)
    }

    @Test
    fun `cambiarVista y filtros persisten en SavedStateHandle ante recreacion`() {
        val savedStateHandle = SavedStateHandle()
        val vm1 = ExplorationViewModel(application, savedStateHandle)
        vm1.cambiarVista(ExplorationViewMode.LISTA)
        vm1.seleccionarZona(ZonaGuia.LA_JARA)
        vm1.seleccionarDuracion(DurationBucket.DIA_COMPLETO)
        vm1.actualizarBusqueda("jara")

        val vm2 = ExplorationViewModel(application, savedStateHandle)
        assertEquals(ExplorationViewMode.LISTA, vm2.uiState.value.viewMode)
        assertEquals(ZonaGuia.LA_JARA, vm2.uiState.value.selectedZona)
        assertEquals(DurationBucket.DIA_COMPLETO, vm2.uiState.value.selectedDuration)
        assertEquals("jara", vm2.uiState.value.searchQuery)
        assertEquals(listOf(PuntoInteres.ViaVerdeJara), vm2.uiState.value.puntosFiltrados)
    }

    @Test
    fun `permiso de ubicacion denegado muestra aviso no bloqueante sin vaciar rutas`() {
        val viewModel = ExplorationViewModel(application)
        viewModel.onLocationPermissionResult(granted = false)

        val state = viewModel.uiState.value
        assertTrue(state.locationPermissionDenied)
        assertTrue(state.showLocationBanner)
        assertEquals(18, state.puntosFiltrados.size)

        viewModel.dismissLocationBanner()
        assertFalse(viewModel.uiState.value.showLocationBanner)

        viewModel.onLocationPermissionResult(
            granted = true,
            location = CoordenadaGeo(39.9575, -4.8315)
        )
        assertFalse(viewModel.uiState.value.locationPermissionDenied)
        assertEquals(PuntoInteres.PuenteViejo, viewModel.uiState.value.puntoInteresSeleccionado)
    }

    @Test
    fun `todos los POIs tienen coordenadas validas, duracion, dificultad e imagen local dentro de Tierras de Talavera`() {
        PuntoInteres.values().forEach { poi ->
            assertTrue(poi.coords.latitude in 39.6..40.3, "Latitud fuera de rango en ${poi.id}")
            assertTrue(poi.coords.longitude in -5.4..-4.6, "Longitud fuera de rango en ${poi.id}")
            assertTrue(poi.duracionRuta.isNotBlank(), "Duración vacía en ${poi.id}")
            assertTrue(poi.dificultad.isNotBlank(), "Dificultad vacía en ${poi.id}")
            assertTrue(poi.imageRes != 0, "Recurso local inválido en ${poi.id}")
            assertEquals(poi, PuntoInteres.fromId(poi.id), "fromId debe resolver ${poi.id}")
        }
        assertNull(PuntoInteres.fromId("poi_inexistente"))
        ZonaGuia.values().forEach { zona ->
            assertTrue(zona.defaultZoom in 9.0..16.0, "Zoom fuera de rango en $zona")
        }
    }

    @Test
    fun `minimizarFichaPoi mantiene audio activo en MiniPlayer hasta detenerlo`() {
        val viewModel = ExplorationViewModel(application)
        viewModel.seleccionarPuntoInteres(PuntoInteres.PuenteViejo)
        viewModel.conmutarAudio()

        assertTrue(viewModel.uiState.value.estaReproduciendoAudio)
        assertEquals(PuntoInteres.PuenteViejo, viewModel.uiState.value.puntoAudioActivo)

        viewModel.minimizarFichaPoi()
        assertNull(viewModel.uiState.value.puntoInteresSeleccionado)
        assertEquals(PuntoInteres.PuenteViejo, viewModel.uiState.value.puntoAudioActivo)

        viewModel.detenerAudio()
        assertFalse(viewModel.uiState.value.estaReproduciendoAudio)
        assertNull(viewModel.uiState.value.puntoAudioActivo)
    }

    @Test
    fun `seleccionarZona actualiza el filtro manteniendo intacta la seleccion de comarca`() {
        val viewModel = ExplorationViewModel(application)
        viewModel.seleccionarZona(ZonaGuia.SIERRA_SAN_VICENTE)

        assertEquals(ZonaGuia.SIERRA_SAN_VICENTE, viewModel.uiState.value.selectedZona)
        assertTrue(viewModel.uiState.value.puntosFiltrados.all { it.zona == ZonaGuia.SIERRA_SAN_VICENTE })
    }
}
