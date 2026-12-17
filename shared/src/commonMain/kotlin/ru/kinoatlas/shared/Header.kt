package ru.kinoatlas.shared

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import ru.kinoatlas.ui.*
import ru.kinoatlas.ui.resources.*

private data class Tab(val route: NavKey, val tag: String, val label: StringResource, val icon: AtlasSymbol)

private val tabs = listOf(
    Tab(Catalog, "nav_catalog", Res.string.atlas_catalog, AtlasSymbol.Catalog),
    Tab(Favorites, "nav_favorites", Res.string.atlas_favorites, AtlasSymbol.Bookmark),
    Tab(Profile, "nav_profile", Res.string.profile_title, AtlasSymbol.Profile),
)

@Composable
internal fun Header(demo: Boolean, expanded: Boolean, nav: Navigator) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(horizontal = if (expanded) 28.dp else 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtlasIcon(AtlasSymbol.Mark, Modifier.size(26.dp), colors.primary)
        Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold)
        if (demo) {
            Surface(shape = RoundedCornerShape(6.dp), color = colors.surfaceContainerHigh) {
                Text(stringResource(Res.string.demo_label), Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
        if (expanded) {
            Spacer(Modifier.weight(1f))
            tabs.forEach { tab ->
                val active = tab.route == nav.section
                TextButton(
                    onClick = { nav.select(tab.route) },
                    modifier = Modifier.testTag(tab.tag),
                    colors = if (active) ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer,
                    ) else ButtonDefaults.textButtonColors(contentColor = colors.onSurfaceVariant),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    AtlasIcon(tab.icon, Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(tab.label))
                }
            }
        }
    }
    if (expanded) HorizontalDivider(color = colors.outlineVariant)
}

@Composable
internal fun BottomTabs(nav: Navigator) {
    NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = nav.section == tab.route,
                onClick = { nav.select(tab.route) },
                icon = { AtlasIcon(tab.icon) },
                label = { Text(stringResource(tab.label)) },
                modifier = Modifier.testTag(tab.tag),
            )
        }
    }
}
