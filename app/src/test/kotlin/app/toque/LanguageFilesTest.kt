package app.toque

import app.toque.core.i18n.I18n
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = ScreenshotApp::class)
class LanguageFilesTest {
    private val app = RuntimeEnvironment.getApplication() as ScreenshotApp

    @Test fun bundledPortugueseIsOptInSoAutomaticKeepsTheExistingCatalogueLanguage() {
        assertEquals("en", LanguageFiles.resolve(I18n.AUTO, "pt-PT").code)
        assertEquals("pt-PT", LanguageFiles.resolve("pt-PT", "pt-PT").code)
    }

    @Test fun automaticKeepsUsingAnInstalledPortuguesePack() {
        val dir = checkNotNull(app.getExternalFilesDir("lang"))
        val brazil = File(dir, "pt-BR.json")
        val portugal = File(dir, "pt-PT.json")
        try {
            brazil.writeText("""{"_name":"Português do Brasil"}""")
            LanguageFiles.install(app, app.log)
            assertEquals("pt-BR", LanguageFiles.resolve(I18n.AUTO, "pt-BR").code)
            assertEquals("pt-BR", LanguageFiles.resolve(I18n.AUTO, "pt-PT").code)

            portugal.writeText("""{"_name":"Português personalizado"}""")
            LanguageFiles.install(app, app.log)
            assertEquals("pt-BR", LanguageFiles.resolve(I18n.AUTO, "pt-BR").code)
            assertEquals("Português personalizado", LanguageFiles.resolve(I18n.AUTO, "pt-PT").name)
        } finally {
            brazil.delete()
            portugal.delete()
            LanguageFiles.install(app, app.log)
        }
    }
}
