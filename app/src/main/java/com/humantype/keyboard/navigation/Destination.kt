package com.humantype.keyboard.navigation

/**
 * Every screen reachable through navigation. To add a screen, add an entry here,
 * add it to [all], and register it in [HumanTypeNavHost].
 */
sealed interface Destination {
    val route: String

    data object Home : Destination {
        override val route: String = "home"
    }

    data object Settings : Destination {
        override val route: String = "settings"
    }

    data object About : Destination {
        override val route: String = "about"
    }

    companion object {
        val startDestination: Destination = Home
        val all: List<Destination> = listOf(Home, Settings, About)
    }
}
