package com.talaveracity.app.data.local

import com.talaveracity.app.data.remote.RemotePlanDto
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.ZonaGuia
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class EvergreenPlansDeserializationTest {

    private val json = Json {
        ignoreUnknownKeys = false
        coerceInputValues = false
    }

    private fun locateAssetFile(): File {
        val candidates = listOf(
            File("src/main/assets/evergreen_plans.json"),
            File("app/src/main/assets/evergreen_plans.json")
        )
        return candidates.first { it.exists() }
    }

    private fun locateCatalogFile(): File {
        val candidates = listOf(
            File("../catalog/plans.json"),
            File("catalog/plans.json")
        )
        return candidates.first { it.exists() }
    }

    @Test
    fun `evergreen_plans json deserializa completo con al menos 16 planes repartidos en ciudad y 3 comarcas`() {
        val file = locateAssetFile()
        val dtos = json.decodeFromString<List<RemotePlanDto>>(file.readText(Charsets.UTF_8))

        assertTrue(dtos.size >= 16, "Se esperan >= 16 planes embebidos, encontrados: ${dtos.size}")

        val plans = dtos.map { it.toDomain(PlanOrigen.EVERGREEN) }
        val ids = plans.map { it.id }
        assertEquals(ids.size, ids.distinct().size, "Los IDs de evergreen_plans.json deben ser únicos")

        plans.forEach { plan ->
            assertTrue(plan.title.isNotBlank(), "Título vacío en ${plan.id}")
            assertTrue(plan.summary.isNotBlank(), "Resumen vacío en ${plan.id}")
            assertTrue(plan.description.isNotBlank(), "Descripción vacía en ${plan.id}")
            assertTrue(plan.vibras.isNotEmpty(), "Vibras vacías en ${plan.id}")
            assertTrue(plan.durationLabel.isNotBlank(), "Duración vacía en ${plan.id}")
            assertTrue(plan.scheduleLabel.isNotBlank(), "Horario vacío en ${plan.id}")
            assertNotNull(plan.coordinates, "Faltan coordenadas en ${plan.id}")
            assertTrue(
                LocalPlanImageResolver.isKnownKey(plan.localImageKey),
                "localImageKey inválida '${plan.localImageKey}' en ${plan.id}"
            )
            assertNotNull(plan.localImageRes, "No se resolvió drawable local para ${plan.id}")
            assertFalse(
                plan.title.contains("TalaveraCity", ignoreCase = true) ||
                    plan.title.contains("TalaGo", ignoreCase = true) ||
                    plan.sourceName.contains("Tuverá"),
                "Resto de marca antigua en ${plan.id}"
            )
        }

        val zonasPresentes = plans.map { it.zona }.toSet()
        assertTrue(ZonaGuia.TALAVERA_CIUDAD in zonasPresentes)
        assertTrue(ZonaGuia.SIERRA_SAN_VICENTE in zonasPresentes)
        assertTrue(ZonaGuia.LA_JARA in zonasPresentes)
        assertTrue(ZonaGuia.CAMPANA_OROPESA in zonasPresentes)
    }

    @Test
    fun `catalog plans json remoto deserializa estricto con Tuverah y las 4 zonas`() {
        val file = locateCatalogFile()
        val dtos = json.decodeFromString<List<RemotePlanDto>>(file.readText(Charsets.UTF_8))

        assertTrue(dtos.size >= 4, "Se esperan >= 4 planes remotos en catalog/plans.json")

        val plans = dtos.map { it.toDomain(PlanOrigen.CURADO_REMOTO) }
        val ids = plans.map { it.id }
        assertEquals(ids.size, ids.distinct().size, "Los IDs de catalog/plans.json deben ser únicos")

        plans.forEach { plan ->
            assertTrue(plan.id.startsWith("remote_"), "ID remoto inesperado: ${plan.id}")
            assertTrue(plan.title.isNotBlank(), "Título vacío en ${plan.id}")
            assertTrue(plan.summary.isNotBlank(), "Resumen vacío en ${plan.id}")
            assertTrue(plan.description.isNotBlank(), "Descripción vacía en ${plan.id}")
            assertTrue(plan.vibras.isNotEmpty(), "Vibras vacías en ${plan.id}")
            assertNotNull(plan.coordinates, "Faltan coordenadas en ${plan.id}")
            assertTrue(
                LocalPlanImageResolver.isKnownKey(plan.localImageKey),
                "localImageKey inválida '${plan.localImageKey}' en ${plan.id}"
            )
            assertNotNull(plan.localImageRes, "No se resolvió drawable local para ${plan.id}")
            assertTrue(plan.sourceName.contains("Tuverah"), "Debe usar branding Tuverah en ${plan.id}")
            assertFalse(
                plan.sourceName.contains("Tuverá") ||
                    plan.title.contains("TalaveraCity", ignoreCase = true) ||
                    plan.title.contains("TalaGo", ignoreCase = true),
                "Resto de marca antigua en ${plan.id}"
            )
        }

        val zonasPresentes = plans.map { it.zona }.toSet()
        assertTrue(ZonaGuia.TALAVERA_CIUDAD in zonasPresentes)
        assertTrue(ZonaGuia.SIERRA_SAN_VICENTE in zonasPresentes)
        assertTrue(ZonaGuia.LA_JARA in zonasPresentes)
        assertTrue(ZonaGuia.CAMPANA_OROPESA in zonasPresentes)
    }
}
