package com.trackingapp.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes using Kotlin Serialization
 */
sealed interface Route {
    
    @Serializable
    data object Camera : Route
    
    @Serializable
    data object Capture : Route
    
    @Serializable
    data object Upload : Route
    
    @Serializable
    data object Timeline : Route
    
    @Serializable
    data object Calendar : Route
    
    @Serializable
    data object Profile : Route
    
    @Serializable
    data class MediaDetail(val mediaId: String) : Route
    
    @Serializable
    data class CollectionDetail(val collectionId: String) : Route
    
    @Serializable
    data object Settings : Route
    
    @Serializable
    data object Search : Route
    
    @Serializable
    data object Collections : Route
    
    @Serializable
    data class EditMedia(val mediaId: String) : Route
}

/**
 * Bottom navigation items
 */
enum class BottomNavItem(
    val route: Route,
    val title: String,
    val icon: String // Will be replaced with actual icons in composable
) {
    CAPTURE(Route.Capture, "Capture", "camera"),
    UPLOAD(Route.Upload, "Upload", "upload"),
    TIMELINE(Route.Timeline, "Timeline", "photo_library"),
    CALENDAR(Route.Calendar, "Calendar", "calendar_today"),
    PROFILE(Route.Profile, "Profile", "person")
}
