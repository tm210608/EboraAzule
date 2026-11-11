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
    fun `estado inicial no tiene punto seleccionado y zona es TODAS con 13 lugares`() {
        val state = ExploracionUiState()
        assertNull(state.puntoInteresSeleccionado)
        assertNull(state.puntoAudioActivo)
        assertEquals(ZonaGuia.TODAS, state.selectedZona)
        assertFalse(state.estaReproduciendoAudio)
        assertEquals(13, state.puntosFiltrados.size)
    }

    @Test
    fun `cuando se filtra por COMARCA_ESCAPADAS devuelve solo los puntos comarcales`() {
        val state = ExploracionUiState(selectedZona = ZonaGuia.COMARCA_ESCAPADAS)
        val comarcaList = state.puntosFiltrados

        assertTrue(comarcaList.isNotEmpty())
        assertTrue(comarcaList.all { it.zona == ZonaGuia.COMARCA_ESCAPADAS })
        assertTrue(comarcaList.any { it.id == "poi_cazalegas" })
        assertTrue(comarcaList.any { it.id == "poi_oropesa" })
    }

    @Test
    fun `cuando se filtra por TALAVERA_CIUDAD devuelve los monumentos urbanos incluyendo Murales y Teatros`() {
        val state = ExploracionUiState(selectedZona = ZonaGuia.TALAVERA_CIUDAD)
        val ciudadList = state.puntosFiltrados

        assertTrue(ciudadList.isNotEmpty())
        assertTrue(ciudadList.all { it.zona == ZonaGuia.TALAVERA_CIUDAD })
        assertTrue(ciudadList.any { it.id == "poi_puente" })
        assertTrue(ciudadList.any { it.id == "poi_basilica" })
        assertTrue(ciudadList.any { it.id == "poi_murales" })
        assertTrue(ciudadList.any { it.id == "poi_teatros" })
    }

    @Test
    fun `todos los POIs tienen coordenadas validas dentro de Tierras de Talavera`() {
        PuntoInteres.values().forEach { poi ->
            assertTrue(poi.coords.latitude in 39.7..40.3, "Latitud fuera de rango en ${poi.id}")
            assertTrue(poi.coords.longitude in -5.4..-4.6, "Longitud fuera de rango en ${poi.id}")
        }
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
    fun `seleccionarZona actualiza el filtro manteniendo intacta la seleccion de zona`() {
        val viewModel = ExplorationViewModel(application)
        viewModel.seleccionarZona(ZonaGuia.NATURALEZA_TAJO)

        assertEquals(ZonaGuia.NATURALEZA_TAJO, viewModel.uiState.value.selectedZona)
        assertTrue(viewModel.uiState.value.puntosFiltrados.all { it.zona == ZonaGuia.NATURALEZA_TAJO })
    }
}
