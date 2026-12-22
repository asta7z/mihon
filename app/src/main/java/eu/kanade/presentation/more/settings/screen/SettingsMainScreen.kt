package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.PixelSearchBarPill
import eu.kanade.presentation.more.settings.screen.about.getVersionName
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import kotlinx.serialization.Serializable
import mihon.core.navigation.AboutRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.Navigator
import mihon.core.navigation.SettingsSearchRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ChromeReaderMode
import mihon.icons.materialsymbols.rounded.Code
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.Palette
import mihon.icons.materialsymbols.rounded.Security
import mihon.icons.materialsymbols.rounded.Storage
import mihon.icons.materialsymbols.rounded.Sync
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.SegmentedGroupDefaults

@Serializable
data object SettingsMainScreen : NavKey {

    @Composable
    fun Content() {
        val navigator = LocalNavigator.current
        val twoPane = isTabletUi()
        val containerColor = if (twoPane) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.background
        }
        val topBarState = rememberTopAppBarState()
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topBarState)

        Scaffold(
            topBarScrollBehavior = scrollBehavior,
            topBar = { behavior ->
                AppBar(
                    title = stringResource(MR.strings.label_settings),
                    backgroundColor = containerColor,
                    navigateUp = {
                        navigator.popTo { it == SettingsMainScreen }
                        navigator.pop()
                    },
                    scrollBehavior = behavior,
                    large = true,
                )
            },
            containerColor = containerColor,
            content = { contentPadding ->
                val state = rememberLazyListState()
                val flatItems = groups.flatten()
                val selectedScreen = if (twoPane) {
                    navigator.routes.takeLastWhile { it != SettingsMainScreen }.firstOrNull()
                } else {
                    null
                }
                if (twoPane && selectedScreen != null) {
                    val indexSelected = flatItems.indexOfFirst { it.screen == selectedScreen }
                    if (indexSelected > -1) {
                        LaunchedEffect(Unit) {
                            state.animateScrollToItem(indexSelected + 1)
                            if (indexSelected > 0) {
                                topBarState.contentOffset = topBarState.heightOffsetLimit
                            }
                        }
                    }
                }

                LazyColumn(
                    state = state,
                    contentPadding = PaddingValues(
                        top = contentPadding.calculateTopPadding() + 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(SegmentedGroupDefaults.ItemSpacing),
                ) {
                    item(key = "search_bar") {
                        PixelSearchBarPill(
                            placeholderText = stringResource(MR.strings.action_search_settings),
                            onClick = { navigator.navigate(SettingsSearchRoute, twoPane) },
                            modifier = Modifier.padding(
                                start = SegmentedGroupDefaults.HorizontalPadding,
                                end = SegmentedGroupDefaults.HorizontalPadding,
                                bottom = 14.dp,
                            ),
                        )
                    }

                    groups.forEachIndexed { groupIndex, groupItems ->
                        groupItems.forEachIndexed { itemIndex, item ->
                            item(key = item.titleRes.toString()) {
                                val selected = twoPane && selectedScreen == item.screen
                                val cardColor = if (selected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                }
                                val contentColor = if (selected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                                val (iconContainerColor, iconTint) = item.accent.colors(selected)

                                Surface(
                                    modifier = Modifier.padding(horizontal = SegmentedGroupDefaults.HorizontalPadding),
                                    shape = SegmentedGroupDefaults.itemShape(itemIndex, groupItems.size),
                                    color = cardColor,
                                    contentColor = contentColor,
                                ) {
                                    CompositionLocalProvider(LocalContentColor provides contentColor) {
                                        TextPreferenceWidget(
                                            title = stringResource(item.titleRes),
                                            subtitle = item.formatSubtitle(),
                                            icon = item.icon,
                                            iconContainerColor = iconContainerColor,
                                            iconTint = iconTint,
                                            onPreferenceClick = { navigator.navigate(item.screen, twoPane) },
                                        )
                                    }
                                }
                            }
                        }

                        if (groupIndex < groups.lastIndex) {
                            item(key = "spacer_$groupIndex") {
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            },
        )
    }

    private fun Navigator.navigate(screen: NavKey, twoPane: Boolean) {
        if (twoPane) popTo { it == SettingsMainScreen }
        push(screen)
    }

    private enum class IconAccent {
        Primary,
        Secondary,
        Tertiary,
        ;

        @Composable
        fun colors(selected: Boolean): Pair<Color, Color> {
            if (selected) {
                return MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f) to
                    MaterialTheme.colorScheme.onSecondaryContainer
            }
            return when (this) {
                Primary ->
                    MaterialTheme.colorScheme.primaryContainer to
                        MaterialTheme.colorScheme.onPrimaryContainer
                Secondary ->
                    MaterialTheme.colorScheme.secondaryContainer to
                        MaterialTheme.colorScheme.onSecondaryContainer
                Tertiary ->
                    MaterialTheme.colorScheme.tertiaryContainer to
                        MaterialTheme.colorScheme.onTertiaryContainer
            }
        }
    }

    private data class Item(
        val titleRes: StringResource,
        val subtitleRes: StringResource? = null,
        val formatSubtitle: @Composable () -> String? = { subtitleRes?.let { stringResource(it) } },
        val icon: ImageVector,
        val accent: IconAccent,
        val screen: NavKey,
    )

    private val groups = listOf(
        listOf(
            Item(
                titleRes = MR.strings.pref_category_appearance,
                subtitleRes = MR.strings.pref_appearance_summary,
                icon = MaterialSymbols.Rounded.Palette,
                accent = IconAccent.Primary,
                screen = SettingsAppearanceScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_library,
                subtitleRes = MR.strings.pref_library_summary,
                icon = MaterialSymbols.Rounded.CollectionsBookmark,
                accent = IconAccent.Primary,
                screen = SettingsLibraryScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_reader,
                subtitleRes = MR.strings.pref_reader_summary,
                icon = MaterialSymbols.AutoMirroredRounded.ChromeReaderMode,
                accent = IconAccent.Primary,
                screen = SettingsReaderScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.pref_category_downloads,
                subtitleRes = MR.strings.pref_downloads_summary,
                icon = MaterialSymbols.Rounded.Download,
                accent = IconAccent.Tertiary,
                screen = SettingsDownloadScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_tracking,
                subtitleRes = MR.strings.pref_tracking_summary,
                icon = MaterialSymbols.Rounded.Sync,
                accent = IconAccent.Tertiary,
                screen = SettingsTrackingScreen,
            ),
            Item(
                titleRes = MR.strings.browse,
                subtitleRes = MR.strings.pref_browse_summary,
                icon = MaterialSymbols.Rounded.Explore,
                accent = IconAccent.Tertiary,
                screen = SettingsBrowseScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.label_data_storage,
                subtitleRes = MR.strings.pref_backup_summary,
                icon = MaterialSymbols.Rounded.Storage,
                accent = IconAccent.Secondary,
                screen = SettingsDataScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_security,
                subtitleRes = MR.strings.pref_security_summary,
                icon = MaterialSymbols.Rounded.Security,
                accent = IconAccent.Secondary,
                screen = SettingsSecurityScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_advanced,
                subtitleRes = MR.strings.pref_advanced_summary,
                icon = MaterialSymbols.Rounded.Code,
                accent = IconAccent.Secondary,
                screen = SettingsAdvancedScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.pref_category_about,
                formatSubtitle = {
                    "${stringResource(MR.strings.app_name)} ${getVersionName(buildTime = null)}"
                },
                icon = MaterialSymbols.Rounded.Info,
                accent = IconAccent.Secondary,
                screen = AboutRoute,
            ),
        ),
    )
}

/**
 * Opens settings at [screen], or at the main screen if null. In two panes, reuses open settings as the list pane and
 * shows Appearance when no [screen] is given.
 */
fun Navigator.openSettings(screen: NavKey? = null, twoPane: Boolean) {
    if (!twoPane) {
        push(screen ?: SettingsMainScreen)
        return
    }
    if (!popTo { it == SettingsMainScreen }) push(SettingsMainScreen)
    push(screen ?: SettingsAppearanceScreen)
}
