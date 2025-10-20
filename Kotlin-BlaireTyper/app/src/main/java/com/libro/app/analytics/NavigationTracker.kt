package com.libro.app.analytics

import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavOptions
import androidx.navigation.Navigator

/**
 * Extension functions for NavController to automatically track navigation events
 * This provides LogRocket-like navigation tracking capabilities
 */

/**
 * Navigate to a destination and track the navigation event
 */
fun NavController.navigateWithTracking(
    route: String,
    navOptions: NavOptions? = null,
    navigatorExtras: Navigator.Extras? = null
) {
    // Track navigation event before navigating
    trackEvent("navigation", mapOf(
        "from_route" to (currentDestination?.route ?: "unknown"),
        "to_route" to route,
        "navigation_type" to "navigate"
    ))
    
    // Perform the actual navigation
    navigate(route, navOptions, navigatorExtras)
}

/**
 * Pop back stack and track the navigation event
 */
fun NavController.popBackStackWithTracking(
    route: String? = null,
    inclusive: Boolean = false,
    saveState: Boolean = false
): Boolean {
    val fromRoute = currentDestination?.route ?: "unknown"
    val toRoute = route ?: "back"
    
    // Track navigation event before popping
    trackEvent("navigation", mapOf(
        "from_route" to fromRoute,
        "to_route" to toRoute,
        "navigation_type" to "pop_back",
        "inclusive" to inclusive,
        "save_state" to saveState
    ))
    
    // Perform the actual pop
    return if (route == null) {
        // Pop to previous destination
        popBackStack()
    } else {
        // Pop to a named route
        popBackStack(route, inclusive, saveState)
    }
}

/**
 * Set up automatic navigation tracking for a NavController
 * Call this once when the NavController is created to automatically track all navigation
 */
fun NavController.setupNavigationTracking() {
    // Add a listener to track destination changes
    addOnDestinationChangedListener { _, destination, _ ->
        trackScreenNavigation(destination)
    }
}

/**
 * Track screen navigation when destination changes
 */
private fun trackScreenNavigation(destination: NavDestination) {
    val route = destination.route ?: "unknown"
    val arguments = destination.arguments?.let { args ->
        args.map { (key, value) ->
            key to (value?.toString() ?: "null")
        }.toMap()
    } ?: emptyMap()
    
    // No-op for analytics-disabled build
    
    // Track navigation event with additional context
    trackEvent("screen_navigation", mapOf(
        "route" to route,
        "arguments" to arguments,
        "destination_id" to destination.id,
        "navigation_timestamp" to System.currentTimeMillis()
    ))
}

/**
 * Track deep link navigation
 */
fun NavController.navigateWithDeepLinkTracking(
    deepLink: String,
    navOptions: NavOptions? = null
) {
    trackEvent("deep_link_navigation", mapOf(
        "from_route" to (currentDestination?.route ?: "unknown"),
        "deep_link" to deepLink,
        "navigation_type" to "deep_link"
    ))
    
    navigate(deepLink, navOptions)
}

/**
 * Track bottom navigation clicks
 */
fun trackBottomNavigationClick(
    selectedRoute: String,
    previousRoute: String? = null
) {
    trackEvent("bottom_navigation_click", mapOf(
        "selected_route" to selectedRoute,
        "previous_route" to (previousRoute ?: "unknown"),
        "navigation_type" to "bottom_navigation"
    ))
}

/**
 * Track tab navigation
 */
fun trackTabNavigation(
    selectedTab: String,
    previousTab: String? = null
) {
    trackEvent("tab_navigation", mapOf(
        "selected_tab" to selectedTab,
        "previous_tab" to (previousTab ?: "unknown"),
        "navigation_type" to "tab"
    ))
}
