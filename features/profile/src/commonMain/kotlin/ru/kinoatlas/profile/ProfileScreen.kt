package ru.kinoatlas.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import ru.kinoatlas.ui.AtlasIcon
import ru.kinoatlas.ui.AtlasSymbol
import ru.kinoatlas.ui.resources.*

@Composable
fun ProfileScreen(
    state: ProfileState,
    onLanguage: (String) -> Unit,
    onDark: (Boolean) -> Unit,
    demo: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                stringResource(Res.string.profile_title),
                modifier = Modifier.semantics { heading() },
                style = type.headlineMedium,
                color = colors.onBackground,
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surface),
            ) {
                Column(
                    Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        stringResource(Res.string.profile_language),
                        style = type.titleMedium,
                        color = colors.onSurface,
                    )
                    Row(
                        Modifier.fillMaxWidth().selectableGroup()
                            .background(colors.surfaceVariant, RoundedCornerShape(16.dp)).padding(4.dp),
                    ) {
                        LanguageOption(
                            label = stringResource(Res.string.profile_russian),
                            selected = state.language == "ru",
                            onClick = { onLanguage("ru") },
                            modifier = Modifier.weight(1f).testTag("language_ru"),
                        )
                        LanguageOption(
                            label = stringResource(Res.string.profile_english),
                            selected = state.language == "en",
                            onClick = { onLanguage("en") },
                            modifier = Modifier.weight(1f).testTag("language_en"),
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = colors.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("dark_theme")
                        .toggleable(value = state.dark, role = Role.Switch, onValueChange = onDark)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(Res.string.profile_dark),
                        modifier = Modifier.weight(1f),
                        style = type.titleMedium,
                        color = colors.onSurface,
                    )
                    Switch(checked = state.dark, onCheckedChange = null)
                }
            }
            Row(
                Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(20.dp)).padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    Modifier.size(42.dp).background(colors.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    AtlasIcon(AtlasSymbol.Mark, Modifier.size(21.dp), tint = colors.onPrimaryContainer)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        stringResource(if (demo) Res.string.profile_demo else Res.string.profile_live),
                        style = type.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        stringResource(if (demo) Res.string.profile_demo_info else Res.string.profile_live_info),
                        style = type.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primary else colors.surfaceVariant)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) colors.onPrimary else colors.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}
