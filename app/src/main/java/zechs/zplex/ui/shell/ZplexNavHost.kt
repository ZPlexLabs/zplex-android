package zechs.zplex.ui.shell

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import zechs.zplex.feature_home.home.HomeRoute
import zechs.zplex.feature_downloads.downloads.DownloadsRoute
import zechs.zplex.feature_movies.browse.MoviesBrowseRoute
import zechs.zplex.feature_movies.browse.ShowsBrowseRoute
import zechs.zplex.feature_movies.detail.DetailRoute
import zechs.zplex.feature_player.PlayerActivity
import zechs.zplex.feature_search.search.SearchRoute
import zechs.zplex.feature_settings.account.AccountRoute
import zechs.zplex.feature_settings.profiles.ProfilesRoute
import zechs.zplex.feature_settings.kids.KidsModeSetupRoute
import zechs.zplex.feature_settings.history.HistoryRoute
import zechs.zplex.feature_admin.users.AdminUsersRoute
import zechs.zplex.feature_admin.edit.AdminEditRoute
import zechs.zplex.zplex_api.data.remote.api.enums.MediaType

private const val TRANSITION_DURATION_MS = 260

/** Navigation-Compose graph wiring the top-level and shared destinations. */
@Composable
fun ZplexNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(tween(TRANSITION_DURATION_MS)) { it / 5 } +
                fadeIn(tween(TRANSITION_DURATION_MS))
        },
        exitTransition = { fadeOut(tween(TRANSITION_DURATION_MS / 2)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_DURATION_MS)) },
        popExitTransition = {
            slideOutHorizontally(tween(TRANSITION_DURATION_MS)) { it / 5 } +
                fadeOut(tween(TRANSITION_DURATION_MS))
        }
    ) {
        composable(TopLevelDestination.HOME.route) {
            HomeRoute(
                onOpenDetail = { mediaType, tmdbId ->
                    navController.navigate(ZplexRoutes.detail(mediaType.name.lowercase(), tmdbId))
                }
            )
        }
        composable(TopLevelDestination.MOVIES.route) {
            MoviesBrowseRoute(
                onOpenDetail = { mediaType, tmdbId ->
                    navController.navigate(ZplexRoutes.detail(mediaType.name.lowercase(), tmdbId))
                },
                onOpenPlayer = { args -> context.startActivity(PlayerActivity.newIntent(context, args)) },
                detailContent = { mediaType, tmdbId, onOpenPlayer ->
                    DetailRoute(
                        mediaType = mediaType,
                        tmdbId = tmdbId,
                        onPlay = onOpenPlayer,
                        onBack = {},
                        embedded = true,
                        viewModel = hiltViewModel(key = "detail_${mediaType.name}_${tmdbId}")
                    )
                }
            )
        }
        composable(TopLevelDestination.SHOWS.route) {
            ShowsBrowseRoute(
                onOpenDetail = { mediaType, tmdbId ->
                    navController.navigate(ZplexRoutes.detail(mediaType.name.lowercase(), tmdbId))
                },
                onOpenPlayer = { args -> context.startActivity(PlayerActivity.newIntent(context, args)) },
                detailContent = { mediaType, tmdbId, onOpenPlayer ->
                    DetailRoute(
                        mediaType = mediaType,
                        tmdbId = tmdbId,
                        onPlay = onOpenPlayer,
                        onBack = {},
                        embedded = true,
                        viewModel = hiltViewModel(key = "detail_${mediaType.name}_${tmdbId}")
                    )
                }
            )
        }
        composable(TopLevelDestination.SEARCH.route) {
            SearchRoute(
                onOpenDetail = { mediaType, tmdbId ->
                    navController.navigate(ZplexRoutes.detail(mediaType.name.lowercase(), tmdbId))
                }
            )
        }
        composable(TopLevelDestination.DOWNLOADS.route) {
            DownloadsRoute(
                onOpenPlayer = { args -> context.startActivity(PlayerActivity.newIntent(context, args)) }
            )
        }
        composable(TopLevelDestination.ACCOUNT.route) {
            AccountRoute(
                onOpenHistory = { navController.navigate(ZplexRoutes.HISTORY) },
                onOpenAdmin = { navController.navigate(ZplexRoutes.ADMIN) },
                onOpenProfiles = { navController.navigate(ZplexRoutes.PROFILES) },
                onOpenKidsMode = { navController.navigate(ZplexRoutes.KIDS_MODE) }
            )
        }
        composable(ZplexRoutes.PROFILES) { ProfilesRoute() }
        composable(ZplexRoutes.KIDS_MODE) {
            KidsModeSetupRoute(
                onEnabled = {
                    navController.navigate(TopLevelDestination.HOME.route) {
                        popUpTo(navController.graph.id) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(ZplexRoutes.HISTORY) { HistoryRoute() }
        composable(ZplexRoutes.ADMIN) {
            AdminUsersRoute(
                onOpenUser = { username -> navController.navigate(ZplexRoutes.adminEdit(username)) }
            )
        }
        composable(
            route = ZplexRoutes.ADMIN_EDIT,
            arguments = listOf(navArgument("username") { type = NavType.StringType })
        ) {
            AdminEditRoute(onBack = { navController.popBackStack() })
        }

        composable(
            route = ZplexRoutes.DETAIL,
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("tmdbId") { type = NavType.IntType }
            )
        ) { entry ->
            val mediaType = entry.arguments?.getString("mediaType").orEmpty()
            val tmdbId = entry.arguments?.getInt("tmdbId") ?: 0
            DetailRoute(
                mediaType = MediaType.valueOf(mediaType.uppercase()),
                tmdbId = tmdbId,
                onPlay = { args -> context.startActivity(PlayerActivity.newIntent(context, args)) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
