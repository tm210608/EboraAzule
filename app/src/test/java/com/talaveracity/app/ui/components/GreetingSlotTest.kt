package com.talaveracity.app.ui.components

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GreetingSlotTest {

    @Test
    fun `horas de manana 06 a 12 devuelven MORNING`() {
        assertEquals(GreetingSlot.MORNING, resolveGreetingSlot(6))
        assertEquals(GreetingSlot.MORNING, resolveGreetingSlot(9))
        assertEquals(GreetingSlot.MORNING, resolveGreetingSlot(12))
    }

    @Test
    fun `horas de tarde 13 a 20 devuelven AFTERNOON`() {
        assertEquals(GreetingSlot.AFTERNOON, resolveGreetingSlot(13))
        assertEquals(GreetingSlot.AFTERNOON, resolveGreetingSlot(17))
        assertEquals(GreetingSlot.AFTERNOON, resolveGreetingSlot(20))
    }

    @Test
    fun `horas nocturnas 21 a 05 devuelven NIGHT`() {
        assertEquals(GreetingSlot.NIGHT, resolveGreetingSlot(21))
        assertEquals(GreetingSlot.NIGHT, resolveGreetingSlot(23))
        assertEquals(GreetingSlot.NIGHT, resolveGreetingSlot(0))
        assertEquals(GreetingSlot.NIGHT, resolveGreetingSlot(5))
    }
}
