package ru.kinoatlas.desktop

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import ru.kinoatlas.shared.App

class LaunchTest {
    @get:Rule val compose = createComposeRule()

    @Test fun appOpens() {
        compose.setContent { App() }
        compose.onNodeWithText("Киноатлас").assertIsDisplayed()
    }
}
