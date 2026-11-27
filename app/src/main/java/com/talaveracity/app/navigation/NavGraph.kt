package com.talaveracity.app.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.screens.CulturalEventsScreen
import com.talaveracity.app.ui.screens.EventDetailScreen
import com.talaveracity.app.ui.screens.ExplorationScreen
import com.talaveracity.app.ui.screens.FeedbackScreen
import com.talaveracity.app.ui.screens.PoiDetailScreen
import com.talaveracity.app.ui.screens.SavedNewsScreen
import com.talaveracity.app.ui.screens.SplashScreen
import com.talaveracity.app.ui.screens.WelcomeScreen
import com.talaveracity.app.ui.viewmodel.EventDetailViewModel
import com.talaveracity.app.ui.viewmodel.EventsViewModel
import com.talaveracity.app.ui.viewmodel.ExplorationViewModel
import com.talaveracity.app.ui.viewmodel.FeedbackViewModel
import com.talaveracity.app.ui.viewmodel.SavedViewModel
import com.talaveracity.app.ui.viewmodel.StartupDestination
import com.talaveracity.app.ui.viewmodel.StartupViewModel
import com.talaveracity.app.util.IntentUtils

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun TalaveraCityNavGraph(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val backStack = rememberNavBackStack(Route.Splash)
    val startupViewModel: StartupViewModel = hiltViewModel()
    val startupState by startupViewModel.uiState.collectAsStateWithLifecycle()

    fun replaceBackStack(vararg routes: Route) {
        val targets = routes.toList()
        if (targets.isEmpty()) return
        backStack.addAll(targets)
        while (backStack.size > targets.size) {
            backStack.removeAt(0)
        }
    }

    fun navigateToSection(targetSection: NavSection) {
        val currentRoute = backStack.lastOrNull()
        when (targetSection) {
            NavSection.HOY,
            NavSection.AGENDA -> {
                if (currentRoute == Route.CulturalEvents) return
                while (backStack.size > 1) {
                    backStack.removeAt(backStack.size - 1)
                }
            }
            NavSection.MAPA -> {
                if (currentRoute == Route.Exploration) return
                while (backStack.size > 1) {
                    backStack.removeAt(backStack.size - 1)
                }
                backStack.add(Route.Exploration)
            }
            NavSection.GUARDADOS -> {
                if (currentRoute == Route.SavedNews) return
                while (backStack.size > 1) {
                    backStack.removeAt(backStack.size - 1)
                }
                backStack.add(Route.SavedNews)
            }
        }
    }

    SharedTransitionLayout {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
            modifier = modifier,
            entryProvider = entryProvider {
                entry<Route.Splash> {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        SplashScreen(
                            resolvedDestination = startupState.resolvedDestination,
                            onDestinationResolved = { destination ->
                                when (destination) {
                                    StartupDestination.WELCOME -> replaceBackStack(Route.Welcome)
                                    StartupDestination.MAP -> replaceBackStack(
                                        Route.CulturalEvents,
                                        Route.Exploration
                                    )
                                    StartupDestination.HOME -> replaceBackStack(Route.CulturalEvents)
                                }
                            },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this
                        )
                    }
                }

                entry<Route.Welcome> {
                    LaunchedEffect(startupViewModel) {
                        startupViewModel.navigationEvents.collect { destination ->
                            when (destination) {
                                StartupDestination.MAP -> replaceBackStack(
                                    Route.CulturalEvents,
                                    Route.Exploration
                                )
                                StartupDestination.HOME,
                                StartupDestination.WELCOME -> replaceBackStack(Route.CulturalEvents)
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        WelcomeScreen(
                            isFinishingOnboarding = startupState.isFinishingOnboarding,
                            onStartNow = { startupViewModel.completeOnboarding(goToMap = false) },
                            onExploreMap = { startupViewModel.completeOnboarding(goToMap = true) },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this
                        )
                    }
                }

                entry<Route.CulturalEvents> {
                    val eventsViewModel: EventsViewModel = hiltViewModel()
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        CulturalEventsScreen(
                            viewModel = eventsViewModel,
                            onNavigateSection = { section ->
                                when (section) {
                                    NavSection.HOY -> {
                                        eventsViewModel.seleccionarFiltro(NewsCategoryFilter.TODO)
                                        navigateToSection(NavSection.HOY)
                                    }
                                    NavSection.AGENDA -> {
                                        eventsViewModel.seleccionarFiltro(NewsCategoryFilter.AGENDA)
                                        navigateToSection(NavSection.AGENDA)
                                    }
                                    else -> navigateToSection(section)
                                }
                            },
                            onEventClick = { id -> backStack.add(Route.EventDetail(id)) },
                            onPoiClick = { poiId -> backStack.add(Route.PoiDetail(poiId)) },
                            onFeedbackClick = { backStack.add(Route.Feedback) }
                        )
                    }
                }

                entry<Route.EventDetail> { key ->
                    val detailViewModel: EventDetailViewModel = hiltViewModel()
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        EventDetailScreen(
                            eventId = key.eventId,
                            viewModel = detailViewModel,
                            onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this
                        )
                    }
                }

                entry<Route.PoiDetail> { key ->
                    PoiDetailScreen(
                        poiId = key.poiId,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
                        onSharePoi = { title, text ->
                            IntentUtils.shareContent(context = context, title = title, text = text)
                        },
                        onOpenMap = { lat, lng, label ->
                            IntentUtils.openMapLocation(
                                context = context,
                                latitude = lat,
                                longitude = lng,
                                label = label
                            )
                        },
                        onViewOnMap = {
                            if (backStack.dropLast(1).lastOrNull() == Route.Exploration) {
                                backStack.removeAt(backStack.size - 1)
                            } else {
                                navigateToSection(NavSection.MAPA)
                            }
                        }
                    )
                }

                entry<Route.Exploration> {
                    val explorationViewModel: ExplorationViewModel = hiltViewModel()
                    ExplorationScreen(
                        viewModel = explorationViewModel,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
                        onNavigateSection = ::navigateToSection,
                        onOpenPoiDetail = { poiId -> backStack.add(Route.PoiDetail(poiId)) },
                        onFeedbackClick = { backStack.add(Route.Feedback) }
                    )
                }

                entry<Route.Feedback> {
                    val feedbackViewModel: FeedbackViewModel = hiltViewModel()
                    FeedbackScreen(
                        viewModel = feedbackViewModel,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) }
                    )
                }

                entry<Route.SavedNews> {
                    val savedViewModel: SavedViewModel = hiltViewModel()
                    SavedNewsScreen(
                        viewModel = savedViewModel,
                        onNavigateSection = ::navigateToSection,
                        onEventClick = { id -> backStack.add(Route.EventDetail(id)) }
                    )
                }
            }
        )
    }
}
