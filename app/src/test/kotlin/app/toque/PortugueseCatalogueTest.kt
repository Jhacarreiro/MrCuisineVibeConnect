package app.toque

import android.content.Context
import app.toque.core.i18n.I18n
import app.toque.recipes.OnlineSync
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = ScreenshotApp::class)
class PortugueseCatalogueTest {
    private val app = RuntimeEnvironment.getApplication() as ScreenshotApp
    private val sync = OnlineSync(app, app.prefs, app.recipes, app.log)

    @Before fun resetUpgradeFixture() {
        app.getSharedPreferences("toque", Context.MODE_PRIVATE).edit().remove("portugueseCatalogueChecked").apply()
    }

    @Test fun anExistingCatalogueKeepsItsLanguageUntilTheUserChangesIt() {
        app.prefs.language = I18n.AUTO
        File(app.filesDir, "recettes-en-ligne.json")
            .writeText("""{"language":"en-US|MC3.0","parser":1,"recipes":{"42":"example"}}""")

        sync.preserveCatalogueForAutomaticPortugueseUi("pt-PT")
        assertEquals("en-US", app.prefs.recipeLanguage)

        app.prefs.recipeLanguage = "auto"
        sync.preserveCatalogueForAutomaticPortugueseUi("pt-PT")
        assertEquals("auto", app.prefs.recipeLanguage)
    }

    @Test fun aLaterSystemLanguageChangeStillFollowsAutomaticSelection() {
        app.prefs.language = I18n.AUTO
        sync.preserveCatalogueForAutomaticPortugueseUi("en")
        File(app.filesDir, "recettes-en-ligne.json")
            .writeText("""{"language":"en-US","parser":1,"recipes":{"42":"example"}}""")

        sync.preserveCatalogueForAutomaticPortugueseUi("pt-PT")
        assertEquals("auto", app.prefs.recipeLanguage)
    }

    @Test fun aFreshInstallationKeepsAutomaticCatalogueSelection() {
        app.prefs.language = I18n.AUTO
        sync.preserveCatalogueForAutomaticPortugueseUi("pt-PT")
        assertEquals("auto", app.prefs.recipeLanguage)
    }
}
