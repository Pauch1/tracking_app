package com.trackingapp.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.trackingapp.presentation.screens.calendar.CalendarScreen
import com.trackingapp.presentation.screens.camera.CameraScreen
import com.trackingapp.presentation.screens.collections.CollectionsScreen
import com.trackingapp.presentation.screens.detail.MediaDetailScreen
import com.trackingapp.presentation.screens.profile.ProfileScreen
import com.trackingapp.presentation.screens.search.SearchScreen
import com.trackingapp.presentation.screens.settings.SettingsScreen
import com.trackingapp.presentation.screens.timeline.TimelineScreen
import com.trackingapp.presentation.screens.upload.UploadScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: Route = Route.Timeline
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        }
    ) {
        // Bottom navigation destinations
        composable<Route.Camera> {
            CameraScreen(
                onMediaCaptured = { mediaId ->
                    navController.navigate(Route.MediaDetail(mediaId))
                }
            )
        }

        composable<Route.Capture> {
            CameraScreen(
                onMediaCaptured = { mediaId ->
                    navController.navigate(Route.MediaDetail(mediaId))
                }
            )
        }
        
        composable<Route.Upload> {
            UploadScreen(
                onMediaSelected = { mediaId ->
                    navController.navigate(Route.MediaDetail(mediaId))
                }
            )
        }
        
        composable<Route.Timeline> {
            TimelineScreen(
                onMediaClick = { mediaId ->
                    navController.navigate(Route.MediaDetail(mediaId))
                },
                onSearchClick = {
                    navController.navigate(Route.Search)
                }
            )
        }
        
        composable<Route.Calendar> {
            CalendarScreen(
                onDateClick = { date -> 
                    // Could navigate to date's media if needed
                },
                onMediaClick = { mediaId ->
                    navController.navigate(Route.MediaDetail(mediaId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable<Route.Profile> {
            ProfileScreen(
                onSettingsClick = {
                    navController.navigate(Route.Settings)
                },
                onCollectionsClick = {
                    navController.navigate(Route.Collections)
                }
            )
        }
        
        // Detail screens
        composable<Route.MediaDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.MediaDetail>()
            MediaDetailScreen(
                mediaId = route.mediaId,
                onBackClick = { navController.popBackStack() },
                onEditClick = { mediaId ->
                    navController.navigate(Route.EditMedia(mediaId))
                }
            )
        }
        
        composable<Route.CollectionDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.CollectionDetail>()
            // CollectionDetailScreen - to be implemented
        }
        
        composable<Route.Settings> {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable<Route.Search> {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onMediaClick = { mediaId ->
                    navController.navigate(Route.MediaDetail(mediaId))
                }
            )
        }
        
        composable<Route.Collections> {
            CollectionsScreen(
                onBackClick = { navController.popBackStack() },
                onCollectionClick = { collectionId ->
                    navController.navigate(Route.CollectionDetail(collectionId))
                }
            )
        }
        
        composable<Route.EditMedia> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.EditMedia>()
            // EditMediaScreen - to be implemented
        }
    }
}
