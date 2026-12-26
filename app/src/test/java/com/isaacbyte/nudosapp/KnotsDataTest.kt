package com.isaacbyte.nudosapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KnotsDataTest {
    @Test
    fun has100Knots() {
        assertEquals(100, knots.size)
    }

    @Test
    fun categoriesBalanced() {
        val byCat = knots.groupBy { it.category }
        assertEquals(5, byCat.size)
        byCat.values.forEach { assertEquals(20, it.size) }
    }

    @Test
    fun namesUniqueAndStepsComplete() {
        assertEquals(knots.size, knots.map { it.name }.distinct().size)
        assertTrue(knots.all { it.steps.size >= 3 })
        assertTrue(knots.all { it.use.isNotBlank() })
    }
}
