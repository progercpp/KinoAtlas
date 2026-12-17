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
import org.jetbrains.compose.resources.stringResource
import ru.kinoatlas.ui.*
import ru.kinoatlas.ui.resources.*

@Composable
internal fun Header(demo: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtlasIcon(AtlasSymbol.Mark, Modifier.size(26.dp), MaterialTheme.colorScheme.primary)
        Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (demo) {
            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Text(stringResource(Res.string.demo_label), Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun Sections(section: NavKey, select: (NavKey) -> Unit) {
    NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
        NavigationBarItem(
            selected = section == Catalog, onClick = { select(Catalog) },
            icon = { AtlasIcon(AtlasSymbol.Catalog) },
            label = { Text(stringResource(Res.string.atlas_catalog)) },
            modifier = Modifier.testTag("nav_catalog")
        )
        NavigationBarItem(
            selected = section == Favorites, onClick = { select(Favorites) },
            icon = { AtlasIcon(if (section == Favorites) AtlasSymbol.Saved else AtlasSymbol.Bookmark) },
            label = { Text(stringResource(Res.string.atlas_favorites)) },
            modifier = Modifier.testTag("nav_favorites")
        )
        NavigationBarItem(
            selected = section == Profile, onClick = { select(Profile) },
            icon = { AtlasIcon(AtlasSymbol.Profile) },
            label = { Text(stringResource(Res.string.profile_title)) },
            modifier = Modifier.testTag("nav_profile")
        )
    }
}
