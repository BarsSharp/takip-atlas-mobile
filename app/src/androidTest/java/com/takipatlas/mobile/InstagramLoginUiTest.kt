package com.takipatlas.mobile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real emulator UI test. Covers the reported defect:
 * pressing the Instagram login button must reveal a working browser surface.
 * It does not authenticate to Instagram or enter any credentials.
 */
@RunWith(AndroidJUnit4::class)
class InstagramLoginUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun loginButtonShowsBrowserAndReturnButtonWorks() {
        compose.onNodeWithContentDescription("Instagram tarayıcısını aç ve giriş yap").assertIsDisplayed()
        compose.onNodeWithContentDescription("Instagram tarayıcısını aç ve giriş yap").performClick()
        compose.onNodeWithText("INSTAGRAM TARAYICISI").assertIsDisplayed()
        compose.onNodeWithContentDescription("Instagram giriş formunu doğrudan aç").assertIsDisplayed().performClick()
        compose.onNodeWithText("Bitir").performClick()
        compose.onNodeWithText("BAĞLANTI MERKEZİ").assertIsDisplayed()
        compose.onNodeWithContentDescription("Instagram tarayıcısını aç ve giriş yap").performClick()
        compose.onNodeWithText("INSTAGRAM TARAYICISI").assertIsDisplayed()
    }
    @Test fun diagnosticsPanelAndOfflineMotorTestAreAvailable() {
        compose.onNodeWithContentDescription("Instagram tarayıcısını aç ve giriş yap").performClick()
        compose.onNodeWithText("INSTAGRAM TARAYICISI").assertIsDisplayed()
        compose.onNodeWithText("Tanı").performClick()
        compose.onNodeWithText("TARAYICI TANI PANELİ").assertIsDisplayed()
        compose.onNodeWithText("Motor testi").performClick()
        compose.onNodeWithText("Çevrimdışı motor testi").assertIsDisplayed()
        compose.onNodeWithText("Ölç").performClick()
    }

}
