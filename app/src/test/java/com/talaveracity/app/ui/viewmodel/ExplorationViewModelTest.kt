package com.talaveracity.app.ui.viewmodel

import android.app.Application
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
