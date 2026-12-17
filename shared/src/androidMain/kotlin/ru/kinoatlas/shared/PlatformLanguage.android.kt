package ru.kinoatlas.shared

import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
internal actual fun PlatformLanguage(tag: String, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val current = LocalConfiguration.current
    val locale = remember(tag) { Locale.forLanguageTag(tag) }

    // Compose Resources reads the first entry from LocaleList.getDefault() on API 24+.
    // Android may reset the process locale when the device configuration changes.
    if (LocaleList.getDefault()[0] != locale || Locale.getDefault() != locale) {
        LocaleList.setDefault(LocaleList(locale))
    }

    val configuration = remember(current, locale) {
        Configuration(current).apply { setLocale(locale) }
    }
    val localizedContext = remember(context, configuration) {
        object : ContextWrapper(context) {
            private val localized = context.createConfigurationContext(configuration).resources
            override fun getResources(): Resources = localized
        }
    }
    CompositionLocalProvider(
        LocalConfiguration provides configuration,
        LocalContext provides localizedContext,
        content = content,
    )
}
