package com.example.speakit

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.speakit.model.Language
import com.example.speakit.screens.SettingsContent
import com.example.speakit.viewmodel.SettingsViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsContentTest {

    // Gives each test an empty screen to put composables on
    @get:Rule
    val composeRule = createComposeRule()

    // Finds the toggleable settings row that contains the given label
    private fun switchFor(label: String) =
        composeRule.onNode(isToggleable() and hasText(label))

    @Test
    fun switches_showTheValuesPassedIn() {
        // Arrange
        composeRule.setContent {
            SettingsContent(
                sourceLanguage = Language.ENGLISH,
                targetLanguage = Language.ITALIAN,
                autoPlayTranslation = true,
                suggestForms = false,
                dailyPracticeReminder = true,
                onAutoPlaySwitch = {},
                onSuggestFormsSwitch = {},
                onDailyPracticeSwitch = {},
                onSourceLanguageChange = {},
                onTargetLanguageChange = {},
                playbackSpeed = 1f,
                onPlaybackSpeedClick = {},
                onLogout = {},
                uiState = SettingsViewModel.SettingsUiState.Idle
            )
        }

        // Assert
        switchFor("Auto-play translation").assertIsOn()
        switchFor("Suggest related forms").assertIsOff()
        switchFor("Daily practice reminder").assertIsOn()
    }

    @Test
    fun clickingSwitches_sendsFlippedValueToCallback() {
        // Arrange
        var suggestFormsReceived: Boolean? = null
        var autoPlayReceived: Boolean? = null
        composeRule.setContent {
            SettingsContent(
                sourceLanguage = Language.ENGLISH,
                targetLanguage = Language.ITALIAN,
                autoPlayTranslation = true,
                suggestForms = false,
                dailyPracticeReminder = true,
                onAutoPlaySwitch = { autoPlayReceived = it },
                onSuggestFormsSwitch = { suggestFormsReceived = it },
                onDailyPracticeSwitch = {},
                onSourceLanguageChange = {},
                onTargetLanguageChange = {},
                playbackSpeed = 1f,
                onPlaybackSpeedClick = {},
                onLogout = {},
                uiState = SettingsViewModel.SettingsUiState.Idle
            )
        }

        // Act
        switchFor("Suggest related forms").performClick()
        switchFor("Auto-play translation").performClick()

        // Assert
        assertEquals(true, suggestFormsReceived)
        assertEquals(false, autoPlayReceived)
    }
}
