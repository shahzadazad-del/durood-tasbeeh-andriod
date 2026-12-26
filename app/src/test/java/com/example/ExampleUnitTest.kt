package com.example

import com.example.data.DuroodCatalog
import com.example.data.TasbeehRepository
import com.example.ui.components.formatIntervalValue
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun formatIntervalDisplaysCleanDecimals() {
        assertEquals("0.2", formatIntervalValue(0.2f))
        assertEquals("1", formatIntervalValue(1.0f))
        assertEquals("2.5", formatIntervalValue(2.5f))
        assertEquals("60", formatIntervalValue(60.0f))
    }

    @Test
    fun intervalBoundsMatchSpecification() {
        assertEquals(0.2f, TasbeehRepository.MIN_INTERVAL_SECONDS, 0.001f)
        assertEquals(60.0f, TasbeehRepository.MAX_INTERVAL_SECONDS, 0.001f)
    }

    @Test
    fun findByIdFallsBackSafely() {
        val fallback = DuroodCatalog.findById("non_existent_id")
        assertEquals(DuroodCatalog.items.first().id, fallback.id)
    }
}
