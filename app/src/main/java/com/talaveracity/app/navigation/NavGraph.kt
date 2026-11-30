package com.talaveracity.app.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.screens.EventDetailScreen
import com.talaveracity.app.ui.screens.ExplorationScreen
import com.talaveracity.app.ui.screens.FeedbackScreen
import com.talaveracity.app.ui.screens.HoyScreen
import com.talaveracity.app.ui.screens.NewsServicesScreen
import com.talaveracity.app.ui.screens.PlanDetailScreen
import com.talaveracity.app.ui.screens.PoiDetailScreen
import com.talaveracity.app.ui.screens.SavedPlansScreen
import com.talaveracity.app.ui.screens.SplashScreen
import com.talaveracity.app.ui.screens.WelcomeScreen
import com.talaveracity.app.ui.viewmodel.EventDetailViewModel
import com.talaveracity.app.ui.viewmodel.ExplorationViewModel
import com.talaveracity.app.ui.viewmodel.FeedbackViewModel
import com.talaveracity.app.ui.viewmodel.HoyViewModel
import com.talaveracity.app.ui.viewmodel.NewsServicesViewModel
import com.talaveracity.app.ui.viewmodel.PlanDetailViewModel
import com.talaveracity.app.ui.viewmodel.SavedPlansViewModel
import com.talaveracity.app.ui.viewmodel.StartupDestination
import com.talaveracity.app.ui.viewmodel.StartupViewModel
import com.talaveracity.app.util.IntentUtils

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun TuveraNavGraph(
    isDarkTheme: Boolean = false,
    onToggleTheme: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val startupViewModel: StartupViewModel = hiltViewModel()
    val startupState by startupViewModel.uiState.collectAsStateWithLifecycle()

    var startupCompleted by rememberSaveable { mutableStateOf(false) }
    var activeSection by rememberSaveable { mutableStateOf(NavSection.HOY) }

    val onboardingStack = rememberNavBackStack(Route.Splash)
    val hoyStack = rememberNavBackStack(Route.Hoy)
    val explorarStack = rememberNavBackStack(Route.Explorar)
    val actualidadStack = rememberNavBackStack(Route.ActualidadServicios)
    val misPlanesStack = rememberNavBackStack(Route.MisPlanes)

    fun stackFor(section: NavSection) = when (section) {
        NavSection.HOY -> hoyStack
        NavSection.EXPLORAR -> explorarStack
        NavSection.ACTUALIDAD -> actualidadStack
        NavSection.MIS_PLANES -> misPlanesStack
    }

    fun popToRoot(section: NavSection) {
        val stack = stackFor(section)
        while (stack.size > 1) {
            stack.removeAt(stack.size - 1)
        }
    }

    fun navigateToSection(targetSection: NavSection) {
        if (activeSection == targetSection) {
            popToRoot(targetSection)
        } else {
            activeSection = targetSection
        }
    }

    if (!startupCompleted) {
        SharedTransitionLayout {
            NavDisplay(
                backStack = onboardingStack,
                onBack = { if (onboardingStack.size > 1) onboardingStack.removeAt(onboardingStack.size - 1) },
                modifier = modifier,
                entryProvider = entryProvider {
                    entry<Route.Splash> {
                        AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                            SplashScreen(
                                resolvedDestination = startupState.resolvedDestination,
                                onDestinationResolved = { destination ->
                                    when (destination) {
                                        StartupDestination.WELCOME -> {
                                            onboardingStack.add(Route.Welcome)
                                            if (onboardingStack.size > 1) onboardingStack.removeAt(0)
                                        }
                                        StartupDestination.MAP -> {
                                            activeSection = NavSection.EXPLORAR
                                            startupCompleted = true
                                        }
                                        StartupDestination.HOME -> {
                                            activeSection = NavSection.HOY
                                            startupCompleted = true
                                        }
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
                                activeSection = if (destination == StartupDestination.MAP) {
                                    NavSection.EXPLORAR
                                } else {
                                    NavSection.HOY
                                }
                                startupCompleted = true
                            }
                        }
                        AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                            WelcomeScreen(
                                isFinishingOnboarding = startupState.isFinishingOnboarding,
                                selectedInterests = startupState.selectedInterests,
                                selectedZone = startupState.selectedZone,
                                onToggleInterest = startupViewModel::toggleInterest,
                                onSelectZone = startupViewModel::selectZone,
                                onStartNow = { startupViewModel.completeOnboarding(goToMap = false) },
                                onExploreMap = { startupViewModel.completeOnboarding(goToMap = true) },
                                onSkip = startupViewModel::skipOnboarding,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this
                            )
                        }
                    }
                }
            )
        }
        return
    }

    val hoyViewModel: HoyViewModel = hiltViewModel()
    val explorationViewModel: ExplorationViewModel = hiltViewModel()
    val newsServicesViewModel: NewsServicesViewModel = hiltViewModel()
    val savedPlansViewModel: SavedPlansViewModel = hiltViewModel()

    val currentStack = stackFor(activeSection)

    BackHandler(enabled = activeSection != NavSection.HOY && currentStack.size == 1) {
        activeSection = NavSection.HOY
    }

    SharedTransitionLayout {
        NavDisplay(
            backStack = currentStack,
            onBack = {
                if (currentStack.size > 1) {
                    currentStack.removeAt(currentStack.size - 1)
                } else if (activeSection != NavSection.HOY) {
                    activeSection = NavSection.HOY
                }
            },
            modifier = modifier,
            entryProvider = entryProvider {
                entry<Route.Hoy> {
                    HoyScreen(
                        viewModel = hoyViewModel,
                        isDarkTheme = isDarkTheme,
                        onThemeToggleClick = onToggleTheme,
                        onPlanClick = { id -> currentStack.add(Route.PlanDetail(id)) },
                        onPoiClick = { poiId -> currentStack.add(Route.PoiDetail(poiId)) },
                        onEventClick = { id -> currentStack.add(Route.EventDetail(id)) },
                        onNavigateToNewsServices = { navigateToSection(NavSection.ACTUALIDAD) },
                        onNavigateToExplorar = { navigateToSection(NavSection.EXPLORAR) },
                        onOpenFeedback = { currentStack.add(Route.Feedback) },
                        bottomBar = {
                            FloatingExpressiveNavBar(
                                currentSection = NavSection.HOY,
                                onSectionSelected = ::navigateToSection
                            )
                        }
                    )
                }

                entry<Route.Explorar> {
                    ExplorationScreen(
                        viewModel = explorationViewModel,
                        onBack = { activeSection = NavSection.HOY },
                        onNavigateSection = ::navigateToSection,
                        onOpenPoiDetail = { poiId -> currentStack.add(Route.PoiDetail(poiId)) },
                        onFeedbackClick = { currentStack.add(Route.Feedback) },
                        onThemeToggleClick = onToggleTheme
                    )
                }

                entry<Route.ActualidadServicios> {
                    NewsServicesScreen(
                        viewModel = newsServicesViewModel,
                        onNavigateSection = ::navigateToSection,
                        onEventClick = { id -> currentStack.add(Route.EventDetail(id)) },
                        onFeedbackClick = { currentStack.add(Route.Feedback) },
                        onThemeToggleClick = onToggleTheme
                    )
                }

                entry<Route.MisPlanes> {
                    SavedPlansScreen(
                        viewModel = savedPlansViewModel,
                        onNavigateSection = ::navigateToSection,
                        onPlanClick = { id -> currentStack.add(Route.PlanDetail(id)) },
                        onPoiClick = { poiId -> currentStack.add(Route.PoiDetail(poiId)) },
                        onEventClick = { id -> currentStack.add(Route.EventDetail(id)) },
                        onFeedbackClick = { currentStack.add(Route.Feedback) },
                        onThemeToggleClick = onToggleTheme
                    )
                }

                entry<Route.PlanDetail> { key ->
                    val planDetailViewModel: PlanDetailViewModel = hiltViewModel()
                    PlanDetailScreen(
                        planId = key.planId,
                        viewModel = planDetailViewModel,
                        onBack = { if (currentStack.size > 1) currentStack.removeAt(currentStack.size - 1) }
                    )
                }

                entry<Route.EventDetail> { key ->
                    val detailViewModel: EventDetailViewModel = hiltViewModel()
                    AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                        EventDetailScreen(
                            eventId = key.eventId,
                            viewModel = detailViewModel,
                            onBack = { if (currentStack.size > 1) currentStack.removeAt(currentStack.size - 1) },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this
                        )
                    }
                }

                entry<Route.PoiDetail> { key ->
                    PoiDetailScreen(
                        poiId = key.poiId,
                        onBack = { if (currentStack.size > 1) currentStack.removeAt(currentStack.size - 1) },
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
                            popToRoot(NavSection.EXPLORAR)
                            activeSection = NavSection.EXPLORAR
                        }
                    )
                }

                entry<Route.Feedback> {
                    val feedbackViewModel: FeedbackViewModel = hiltViewModel()
                    FeedbackScreen(
                        viewModel = feedbackViewModel,
                        onBack = { if (currentStack.size > 1) currentStack.removeAt(currentStack.size - 1) }
                    )
                }
            }
        )
    }
}
