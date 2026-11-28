package app.toque

import app.toque.core.i18n.I18n
import app.toque.core.look.ColourWheel
import app.toque.ui.ThemePalettes
import app.toque.ui.Ui
import android.graphics.drawable.GradientDrawable
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Palette contract and legacy behaviour; no preferences or hardware are involved. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = ScreenshotApp::class)
class ThemePaletteTest {
    @After fun reset() {
        Ui.setTheme(false)
        Ui.setAccent(Ui.ACCENTS[0])
        I18n.select("fr")
    }

    @Test fun legacyThemeSwitchKeepsAccentAndExactBaseColours() {
        Ui.setTheme(false)
        Ui.setAccent(Ui.ACCENTS[4])
        val accent = Ui.ACCENT
        val onAccent = Ui.ON_ACCENT
        Ui.setTheme(true)
        assertEquals(0xFFF3F5F8.toInt(), Ui.BG)
        assertEquals(0xFFFFFFFF.toInt(), Ui.SURFACE)
        assertEquals(0xFF1A2332.toInt(), Ui.TEXT)
        assertEquals(accent, Ui.ACCENT)
        assertEquals(onAccent, Ui.ON_ACCENT)
        assertArrayEquals(intArrayOf(0xFFE8D5C4.toInt(), 0xFFE4CCD2.toInt()), Ui.placeholderPair(0))
        Ui.setTheme(false)
        assertEquals(0xFF0A1322.toInt(), Ui.BG)
        assertEquals(0xFF131D2E.toInt(), Ui.SURFACE)
        assertEquals(accent, Ui.ACCENT)
        assertEquals(accent, Ui.ACCENT_INK)
        assertEquals(0f, Ui.theme.cardElevation, 0.001f)
    }

    @Test fun namedSelectionResetsAccentAndUnknownIdFallsBack() {
        Ui.setTheme("christmas")
        assertEquals(ThemePalettes.christmas.accent, Ui.ACCENT)
        Ui.setAccent(Ui.ACCENTS[4])
        assertEquals("christmas", Ui.theme.id)
        Ui.setTheme("missing")
        assertEquals("original", Ui.theme.id)
        assertEquals(Ui.ACCENTS[0], Ui.ACCENT)
    }

    @Test fun newThemesRemainReadableAcrossGradientAndSurfaceColours() {
        for (theme in listOf(ThemePalettes.flatDark, ThemePalettes.christmas)) {
            Ui.setTheme(theme.id)
            val backs = listOf(theme.bg, theme.surface, theme.surface2, theme.surface3) +
                theme.bgGradient + theme.surfaceGradient
            for (back in backs) {
                for (text in listOf(theme.text, theme.text2, theme.text3, Ui.ACCENT_INK))
                    assertTrue("${theme.id}: text contrast", ColourWheel.contrast(text, back) >= 4.5)
            }
            assertTrue(ColourWheel.contrast(Ui.ON_ACCENT, Ui.ACCENT) >= 4.5)
            assertNotEquals(theme.danger, theme.ok)
            assertNotEquals(theme.danger, theme.warn)
        }
    }

    @Test fun cardEffectsAreOptionalAndDoNotChangePadding() {
        Ui.setTheme("original")
        val context = RuntimeEnvironment.getApplication()
        val original = Ui.card(context)
        Ui.setTheme("christmas")
        val festive = Ui.card(context)
        assertEquals(original.paddingLeft, festive.paddingLeft)
        assertEquals(original.paddingTop, festive.paddingTop)
        assertEquals(0f, original.elevation, 0.001f)
        assertEquals(Ui.uf(2f), festive.elevation, 0.001f)
        assertTrue(festive.background is GradientDrawable)
        Ui.setTheme("flat-dark")
        assertEquals(0f, Ui.card(context).elevation, 0.001f)
    }
}
