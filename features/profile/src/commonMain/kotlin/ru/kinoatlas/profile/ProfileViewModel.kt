package ru.kinoatlas.profile

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

data class ProfileState(val language: String = "ru", val dark: Boolean = true)

interface ProfileSettings {
    fun read(): ProfileState
    fun write(value: ProfileState)
}

@Composable
expect fun rememberSettings(): ProfileSettings

class ProfileRepository(private val settings: ProfileSettings) {
    private val current = MutableStateFlow(settings.read())
    val state = current.asStateFlow()

    fun save(value: ProfileState) {
        if (value == current.value) return
        settings.write(value)
        current.value = value
    }
}

class ProfilePreferences(private val repository: ProfileRepository) {
    val state = repository.state

    fun changeLanguage(tag: String) {
        if (tag == "ru" || tag == "en") repository.save(state.value.copy(language = tag))
    }

    fun changeTheme(dark: Boolean) {
        repository.save(state.value.copy(dark = dark))
    }
}

class ProfileViewModel(private val preferences: ProfilePreferences) : ViewModel() {
    val state: StateFlow<ProfileState> = preferences.state

    fun setLanguage(tag: String) = preferences.changeLanguage(tag)
    fun setDark(value: Boolean) = preferences.changeTheme(value)
}

fun profileModule(settings: ProfileSettings): Module = module {
    single<ProfileSettings> { settings }
    single { ProfileRepository(get()) }
    factory { ProfilePreferences(get()) }
    viewModel { ProfileViewModel(get()) }
}
