package ru.kinoatlas.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable data object Profile : NavKey
@Serializable data object Catalog : NavKey
@Serializable data object Favorites : NavKey
@Serializable data class Details(val movieId: Int) : NavKey

@Composable
internal fun rememberRoutes(): NavBackStack<NavKey> {
    val config = remember {
        SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Profile::class, Profile.serializer())
                    subclass(Catalog::class, Catalog.serializer())
                    subclass(Favorites::class, Favorites.serializer())
                    subclass(Details::class, Details.serializer())
                }
            }
        }
    }
    return rememberNavBackStack(config, Catalog)
}

internal class Navigator(val stack: NavBackStack<NavKey>) {
    val section: NavKey get() = stack.last { it !is Details }

    fun select(route: NavKey) {
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
        if (route != Catalog) stack.add(route)
    }

    fun open(id: Int) {
        val route = Details(id)
        if (stack.last() == route) return
        if (stack.last() is Details) stack[stack.lastIndex] = route
        else stack.add(route)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
}
