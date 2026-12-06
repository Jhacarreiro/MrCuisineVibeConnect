package app.toque

import android.content.Context
import app.toque.core.i18n.I18n
import app.toque.core.i18n.Language
import java.io.File
import java.util.Locale

/**
 * Charge les langues : un fichier `<code>.json` par langue.
 * - fournis avec l'appli : `app/src/main/assets/lang/` ;
 * - ajoutés sur l'appareil, sans recompiler : `Android/data/app.toque/files/lang/` (prioritaires).
 */
object LanguageFiles {
    private const val PORTUGUESE = "pt-PT"
    private var customPortuguese = false

    fun resolve(setting: String, systemLanguage: String = Locale.getDefault().toLanguageTag()): Language {
        val language = I18n.resolve(setting, systemLanguage)
        if (setting != I18n.AUTO || language.code != PORTUGUESE || customPortuguese) return language

        // Keep the new built-in pack opt-in: automatic UI changes also switch the Lidl catalogue.
        return I18n.languages.firstOrNull { it.locale.language == "pt" && it.code != PORTUGUESE }
            ?: I18n.resolve(I18n.AUTO, "en")
    }

    fun install(context: Context, log: Logbook) {
        val found = ArrayList<Language>()
        try {
            for (name in context.assets.list("lang").orEmpty().sorted()) {
                if (!name.endsWith(".json")) continue
                read(name, log) { context.assets.open("lang/$name").bufferedReader().use { it.readText() } }?.let { found += it }
            }
        } catch (e: Exception) {
            log.write("langue", "langues intégrées illisibles : $e")
        }
        val dir: File? = try { context.getExternalFilesDir("lang") } catch (_: Exception) { null }
        customPortuguese = false
        for (f in dir?.listFiles().orEmpty().sortedBy { it.name }) {
            if (!f.name.endsWith(".json")) continue
            val language = read(f.name, log) { f.readText() } ?: continue
            if (language.code == PORTUGUESE) customPortuguese = true
            found += language
        }
        I18n.install(found)
    }

    private fun read(fileName: String, log: Logbook, text: () -> String): Language? = try {
        I18n.parse(fileName.removeSuffix(".json"), text())
    } catch (e: Exception) {
        log.write("langue", "fichier $fileName ignoré : ${e.message}")
        null
    }
}
