package com.humantype.keyboard.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DestinationTest {

    @Test
    fun routes_areUnique() {
        val routes = Destination.all.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun routes_areNotBlank() {
        assertTrue(Destination.all.all { it.route.isNotBlank() })
    }

    @Test
    fun startDestination_isHome() {
        assertEquals(Destination.Home, Destination.startDestination)
    }

    @Test
    fun allDestinations_includesEveryScreen() {
        assertEquals(
            setOf(Destination.Home, Destination.Settings, Destination.About),
            Destination.all.toSet(),
        )
    }
}
