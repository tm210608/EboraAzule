package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.LocalUtilityItem
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.UtilityActionType
import com.talaveracity.app.ui.components.BrandTopBar
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.NewsServicesUiState
import com.talaveracity.app.ui.viewmodel.NewsServicesViewModel
import com.talaveracity.app.util.IntentUtils

@Composable
fun NewsServicesScreen(
    viewModel: NewsServicesViewModel,
    onNavigateSection: (NavSection) -> Unit,
    onEventClick: (String) -> Unit,
    onFeedbackClick: () -> Unit,
    onThemeToggleClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()

    NewsServicesContent(
        uiState = uiState,
        onNavigateSection = onNavigateSection,
        onUtilityClick = { item ->
            when (item.actionType) {
                UtilityActionType.INTERNAL_FEEDBACK -> onFeedbackClick()
                UtilityActionType.EXTERNAL_URL -> {
                    IntentUtils.openInAppBrowser(
                        context = context,
                        url = item.target,
                        toolbarColorArgb = primaryArgb
                    )
                }
            }
        },
        onFilterSelected = viewModel::selectFilter,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onResetFilters = viewModel::resetFilters,
        onRefresh = viewModel::refreshNews,
        onReadInApp = { event -> onEventClick(event.id) },
        onOpenOriginal = { event ->
            IntentUtils.openInAppBrowser(
                context = context,
                url = event.sourceUrl,
                toolbarColorArgb = primaryArgb
            )
        },
        onToggleSave = viewModel::toggleSaveNews,
        onShare = { event ->
            val shareText = IntentUtils.formatShareContent(
                title = event.title,
                text = event.description,
                url = event.sourceUrl.takeIf { it.isNotBlank() }
            )
            IntentUtils.shareContent(context = context, title = event.title, text = shareText)
        },
        onFeedbackClick = onFeedbackClick,
        onThemeToggleClick = onThemeToggleClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsServicesContent(
    uiState: NewsServicesUiState,
    onNavigateSection: (NavSection) -> Unit,
    onUtilityClick: (LocalUtilityItem) -> Unit,
    onFilterSelected: (NewsCategoryFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onResetFilters: () -> Unit,
    onRefresh: () -> Unit,
    onReadInApp: (CulturalEvent) -> Unit,
    onOpenOriginal: (CulturalEvent) -> Unit,
    onToggleSave: (CulturalEvent) -> Unit,
    onShare: (CulturalEvent) -> Unit,
    onFeedbackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onThemeToggleClick: (() -> Unit)? = null
) {
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    val filteredNews = remember(
        uiState.allNews,
        uiState.savedNewsIds,
        uiState.selectedFilter,
        uiState.searchQuery,
        uiState.referenceNowMillis
    ) { uiState.filteredNews }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BrandTopBar(
                subtitle = "ACTUALIDAD Y SERVICIOS",
                isOffline = uiState.isOfflineFallback,
                onLogoClick = {
                    isSearchExpanded = false
                    onResetFilters()
                },
                onSearchClick = { isSearchExpanded = !isSearchExpanded },
                onThemeToggleClick = onThemeToggleClick,
                onInboxClick = onFeedbackClick
            )
        },
        bottomBar = {
            FloatingExpressiveNavBar(
                currentSection = NavSection.ACTUALIDAD,
                onSectionSelected = onNavigateSection
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    UtilitiesTalaveraGrid(
                        utilities = uiState.utilities,
                        onUtilityClick = onUtilityClick
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary)
                            )
                            Text(
                                text = stringResource(R.string.section_news).uppercase(),
                                style = MonoTagStyle,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        StampMonoBadge(
                            text = "${filteredNews.size} CRÓNICAS",
                            style = StampBadgeStyle.NEUTRAL
                        )
                    }
                }

                item {
                    AnimatedVisibility(visible = isSearchExpanded || uiState.searchQuery.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            NewsSearchField(
                                query = uiState.searchQuery,
                                onQueryChange = onSearchQueryChange
                            )
                        }
                    }
                    NewsFilterChipsRow(
                        selectedFilter = uiState.selectedFilter,
                        onFilterSelected = onFilterSelected
                    )
                }

                if (uiState.isLoading && filteredNews.isEmpty()) {
                    item {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else if (filteredNews.isEmpty()) {
                    item {
                        val isError = uiState.errorMessage != null && uiState.allNews.isEmpty()
                        NewsServicesEmptyCard(
                            isOfflineError = isError,
                            onActionClick = { if (isError) onRefresh() else onResetFilters() }
                        )
                    }
                } else {
                    items(filteredNews, key = { it.id }) { article ->
                        FanzineNewsCard(
                            article = article,
                            isSaved = article.id in uiState.savedNewsIds,
                            onReadInApp = { onReadInApp(article) },
                            onOpenOriginal = { onOpenOriginal(article) },
                            onToggleSave = { onToggleSave(article) },
                            onShare = { onShare(article) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

private val PreviewNewsItems = listOf(
    CulturalEvent(
        id = "n1",
        title = "Talavera acoge el encuentro de ilustradores jóvenes y fanzines en El Salvador",
        date = "Hoy",
        location = "Talavera de la Reina",
        imageUrl = "",
        description = "Más de 20 creadores locales exponen cerámica ilustrada, fanzines y obra gráfica.",
        sourceName = "La Voz del Tajo",
        sourceUrl = "https://www.lavozdeltajo.com",
        categoryTag = "CULTURA",
        publishedTimestamp = System.currentTimeMillis()
    ),
    CulturalEvent(
        id = "n2",
        title = "Abre una nueva terraza acústica en la ribera sur frente al Puente Romano",
        date = "Ayer",
        location = "Talavera de la Reina",
        imageUrl = "",
        description = "Música acústica al atardecer y tardeo tranquilo junto al río Tajo.",
        sourceName = "LOVE Talavera",
        sourceUrl = "https://www.lovetalavera.com",
        categoryTag = "OCIO_GASTRO",
        publishedTimestamp = System.currentTimeMillis() - 86_400_000L
    )
)

@Preview(name = "Actualidad y Servicios Light", showBackground = true, heightDp = 820)
@Composable
private fun NewsServicesLightPreview() {
    TuveraTheme(darkTheme = false) {
        NewsServicesContent(
            uiState = NewsServicesUiState(isLoading = false, allNews = PreviewNewsItems),
            onNavigateSection = {},
            onUtilityClick = {},
            onFilterSelected = {},
            onSearchQueryChange = {},
            onResetFilters = {},
            onRefresh = {},
            onReadInApp = {},
            onOpenOriginal = {},
            onToggleSave = {},
            onShare = {},
            onFeedbackClick = {}
        )
    }
}

@Preview(
    name = "Actualidad y Servicios Dark",
    showBackground = true,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun NewsServicesDarkPreview() {
    TuveraTheme(darkTheme = true) {
        NewsServicesContent(
            uiState = NewsServicesUiState(isLoading = false, allNews = PreviewNewsItems),
            onNavigateSection = {},
            onUtilityClick = {},
            onFilterSelected = {},
            onSearchQueryChange = {},
            onResetFilters = {},
            onRefresh = {},
            onReadInApp = {},
            onOpenOriginal = {},
            onToggleSave = {},
            onShare = {},
            onFeedbackClick = {}
        )
    }
}
