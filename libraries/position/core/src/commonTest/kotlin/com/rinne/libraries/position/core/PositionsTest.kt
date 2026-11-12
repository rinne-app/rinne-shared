package com.rinne.libraries.position.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PositionsTest {

    @Test
    fun `a key falls between its neighbours`() {
        val first = Positions.between(null, null)
        val last = Positions.between(first, null)
        val middle = Positions.between(first, last)
        val beforeAll = Positions.between(null, first)

        assertTrue(beforeAll < first && first < middle && middle < last, "$beforeAll $first $middle $last")
    }

    @Test
    fun `there is always room between two keys`() {
        val random = Random(7)
        val keys = mutableListOf(Positions.between(null, null))
        repeat(2_000) {
            val index = random.nextInt(keys.size + 1)
            val key = Positions.between(keys.getOrNull(index - 1), keys.getOrNull(index))
            keys.add(index, key)
        }

        assertEquals(keys.sorted(), keys)
        assertEquals(keys.size, keys.toSet().size)
        assertTrue(keys.none { it.endsWith('0') })
    }
}
