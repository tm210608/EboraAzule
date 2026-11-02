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
}
