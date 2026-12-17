package cz.zlamp

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

/** App-owned locale; neither Bluetooth identifiers nor saved user data are translated. */
object Language {
    private lateinit var resources: Resources
    fun code(context: Context): String =
        context.getSharedPreferences("language", Context.MODE_PRIVATE).getString("code", "cs")
            .let { if (it == "en") "en" else "cs" }
    fun chosen(context: Context) = context.getSharedPreferences("language", Context.MODE_PRIVATE).contains("code")
    fun wrap(context: Context): Context {
        // Override only language; keep display metrics and other host settings inherited.
        val config = Configuration()
        config.setLocale(Locale.forLanguageTag(code(context)))
        return context.createConfigurationContext(config)
    }
    fun refresh(context: Context) { resources = wrap(context).resources }
    fun set(context: Context, code: String) {
        require(code == "cs" || code == "en")
        context.getSharedPreferences("language", Context.MODE_PRIVATE).edit().putString("code", code).apply()
        refresh(context)
    }
    fun text(id: Int, vararg args: Any?): String =
        if (args.isEmpty()) resources.getString(id) else resources.getString(id, *args)
}

internal fun tr(id: Int, vararg args: Any?): String = Language.text(id, *args)
