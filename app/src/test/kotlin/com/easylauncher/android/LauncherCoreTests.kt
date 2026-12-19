package com.easylauncher.android

import android.view.KeyEvent
import com.easylauncher.android.data.AppLanguage
import com.easylauncher.android.data.ControllerAction
import com.easylauncher.android.data.ControllerButtonLayout
import com.easylauncher.android.data.ControllerSettings
import com.easylauncher.android.data.RetroAchievementsClient
import com.easylauncher.android.data.ScrapingApiKeys
import com.easylauncher.android.ui.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class LauncherCoreTests {

    @Test
    fun controllerSettings_xboxDefaultsAndSwapAB() {
        val def = ControllerSettings()
        assertEquals(ControllerButtonLayout.XBOX, def.layout)
        assertEquals("A", def.badgeFor(ControllerAction.CONFIRM))
        assertEquals("B", def.badgeFor(ControllerAction.BACK))
        assertEquals("X", def.badgeFor(ControllerAction.SEARCH_RANDOM))
        assertEquals("Y", def.badgeFor(ControllerAction.LIST_GRID))
        assertEquals("XBOX_VIEW", def.badgeFor(ControllerAction.FILTERS))
        assertEquals("≡", def.badgeFor(ControllerAction.SETTINGS))

        val swapped = def.copy(swapAB = true)
        assertEquals("B", swapped.badgeFor(ControllerAction.CONFIRM))
        assertEquals("A", swapped.badgeFor(ControllerAction.BACK))
    }

    @Test
    fun controllerSettings_playstationBadgesAndRemap() {
        val ps = ControllerSettings(layout = ControllerButtonLayout.PLAYSTATION)
        assertEquals("✕", ps.badgeFor(ControllerAction.CONFIRM))
        assertEquals("○", ps.badgeFor(ControllerAction.BACK))
        assertEquals("□", ps.badgeFor(ControllerAction.SEARCH_RANDOM))
        assertEquals("△", ps.badgeFor(ControllerAction.LIST_GRID))
        assertEquals("PS_TOUCH", ps.badgeFor(ControllerAction.FILTERS))
        assertEquals("PS_OPT", ps.badgeFor(ControllerAction.SETTINGS))

        val remapped = ps.copy(
            keyBindings = mapOf(ControllerAction.CONFIRM.name to KeyEvent.KEYCODE_BUTTON_X)
        )
        assertEquals("□", remapped.badgeFor(ControllerAction.CONFIRM))
    }

    @Test
    fun retroAchievements_consoleResolution() {
        assertEquals(4, RetroAchievementsClient.resolveConsoleId("Game Boy"))
        assertEquals(6, RetroAchievementsClient.resolveConsoleId("Game Boy Color"))
        assertEquals(5, RetroAchievementsClient.resolveConsoleId("GBA"))
        assertEquals(3, RetroAchievementsClient.resolveConsoleId("Super Nintendo"))
        assertEquals(12, RetroAchievementsClient.resolveConsoleId("Sony PlayStation"))
        assertEquals(21, RetroAchievementsClient.resolveConsoleId("PS2"))
        assertEquals(41, RetroAchievementsClient.resolveConsoleId("PSP"))
        assertNull(RetroAchievementsClient.resolveConsoleId("Android"))
    }

    @Test
    fun retroAchievements_md5AndTitleSimilarity() {
        val md5 = RetroAchievementsClient.computeStreamMd5(ByteArrayInputStream("abc".toByteArray()))
        assertEquals("900150983cd24fb0d6963f7d28e17f72", md5)

        val exact = RetroAchievementsClient.titleSimilarity("Super Mario World (USA)", "Super Mario World")
        assertTrue("Expected high similarity, got $exact", exact >= 0.90)

        val diff = RetroAchievementsClient.titleSimilarity("Tetris", "Final Fantasy VII")
        assertTrue("Expected low similarity, got $diff", diff < 0.50)
    }

    @Test
    fun scrapingApiKeys_retroAchievementsFlag() {
        assertFalse(ScrapingApiKeys().hasRetroAchievements())
        assertFalse(ScrapingApiKeys(raUsername = "matteo").hasRetroAchievements())
        assertTrue(ScrapingApiKeys(raUsername = "matteo", raApiKey = "secret123").hasRetroAchievements())
    }

    @Test
    fun appStrings_allFiveLanguagesComplete() {
        val langs = AppLanguage.entries.map { stringsFor(it) }
        for (s in langs) {
            assertNotNull(s.raTitle)
            assertTrue(s.raSyncBtn.isNotBlank())
            assertTrue(s.raViewBtn.isNotBlank())
            assertTrue(s.raNotConfigured.isNotBlank())
            assertTrue(s.controllerLayoutNone.isNotBlank())
            assertTrue(s.ctrlActionConfirm.isNotBlank())
            assertTrue(s.hiddenGamesTitle(3).contains("3"))
        }
    }
}
