package com.devtoggle.app

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

data class Lang(val tag: String, val native: String, val english: String)

/** 80 languages. Tag "" = follow the phone. */
object Loc {
    val languages = listOf(
        Lang("en", "English", "English"),
        Lang("ru", "Русский", "Russian"),
        Lang("ar", "العربية", "Arabic"),
        Lang("es", "Español", "Spanish"),
        Lang("es-MX", "Español (México)", "Spanish (Mexico)"),
        Lang("fr", "Français", "French"),
        Lang("fr-CA", "Français (Canada)", "French (Canada)"),
        Lang("de", "Deutsch", "German"),
        Lang("pt-BR", "Português (Brasil)", "Portuguese (Brazil)"),
        Lang("pt-PT", "Português (Portugal)", "Portuguese (Portugal)"),
        Lang("zh-CN", "简体中文", "Chinese (Simplified)"),
        Lang("zh-TW", "繁體中文", "Chinese (Traditional)"),
        Lang("zh-HK", "繁體中文（香港）", "Chinese (Hong Kong)"),
        Lang("ja", "日本語", "Japanese"),
        Lang("ko", "한국어", "Korean"),
        Lang("hi", "हिन्दी", "Hindi"),
        Lang("it", "Italiano", "Italian"),
        Lang("tr", "Türkçe", "Turkish"),
        Lang("nl", "Nederlands", "Dutch"),
        Lang("pl", "Polski", "Polish"),
        Lang("uk", "Українська", "Ukrainian"),
        Lang("id", "Bahasa Indonesia", "Indonesian"),
        Lang("vi", "Tiếng Việt", "Vietnamese"),
        Lang("th", "ไทย", "Thai"),
        Lang("fa", "فارسی", "Persian"),
        Lang("ur", "اردو", "Urdu"),
        Lang("bn", "বাংলা", "Bengali"),
        Lang("he", "עברית", "Hebrew"),
        Lang("el", "Ελληνικά", "Greek"),
        Lang("cs", "Čeština", "Czech"),
        Lang("ro", "Română", "Romanian"),
        Lang("hu", "Magyar", "Hungarian"),
        Lang("sv", "Svenska", "Swedish"),
        Lang("da", "Dansk", "Danish"),
        Lang("fi", "Suomi", "Finnish"),
        Lang("nb", "Norsk", "Norwegian"),
        Lang("sk", "Slovenčina", "Slovak"),
        Lang("bg", "Български", "Bulgarian"),
        Lang("sr", "Српски", "Serbian"),
        Lang("hr", "Hrvatski", "Croatian"),
        Lang("sl", "Slovenščina", "Slovenian"),
        Lang("lt", "Lietuvių", "Lithuanian"),
        Lang("lv", "Latviešu", "Latvian"),
        Lang("et", "Eesti", "Estonian"),
        Lang("ca", "Català", "Catalan"),
        Lang("eu", "Euskara", "Basque"),
        Lang("gl", "Galego", "Galician"),
        Lang("is", "Íslenska", "Icelandic"),
        Lang("ga", "Gaeilge", "Irish"),
        Lang("cy", "Cymraeg", "Welsh"),
        Lang("sq", "Shqip", "Albanian"),
        Lang("mk", "Македонски", "Macedonian"),
        Lang("bs", "Bosanski", "Bosnian"),
        Lang("be", "Беларуская", "Belarusian"),
        Lang("mt", "Malti", "Maltese"),
        Lang("ms", "Bahasa Melayu", "Malay"),
        Lang("tl", "Filipino", "Filipino"),
        Lang("ta", "தமிழ்", "Tamil"),
        Lang("te", "తెలుగు", "Telugu"),
        Lang("mr", "मराठी", "Marathi"),
        Lang("gu", "ગુજરાતી", "Gujarati"),
        Lang("kn", "ಕನ್ನಡ", "Kannada"),
        Lang("ml", "മലയാളം", "Malayalam"),
        Lang("pa", "ਪੰਜਾਬੀ", "Punjabi"),
        Lang("ne", "नेपाली", "Nepali"),
        Lang("si", "සිංහල", "Sinhala"),
        Lang("my", "မြန်မာ", "Burmese"),
        Lang("km", "ខ្មែរ", "Khmer"),
        Lang("lo", "ລາວ", "Lao"),
        Lang("ka", "ქართული", "Georgian"),
        Lang("hy", "Հայերեն", "Armenian"),
        Lang("az", "Azərbaycan", "Azerbaijani"),
        Lang("kk", "Қазақша", "Kazakh"),
        Lang("uz", "Oʻzbek", "Uzbek"),
        Lang("mn", "Монгол", "Mongolian"),
        Lang("sw", "Kiswahili", "Swahili"),
        Lang("am", "አማርኛ", "Amharic"),
        Lang("af", "Afrikaans", "Afrikaans"),
        Lang("zu", "isiZulu", "Zulu"),
        Lang("ps", "پښتو", "Pashto"),
    )

    private fun norm(t: String): String = when (t.lowercase()) {
        "in" -> "id"
        "iw" -> "he"
        "no" -> "nb"
        else -> t
    }

    /** The picked tag, or "" for system. */
    fun current(): String {
        val raw = AppCompatDelegate.getApplicationLocales().toLanguageTags().substringBefore(',')
        if (raw.isEmpty()) return ""
        val t = norm(raw)
        return languages.firstOrNull { it.tag.equals(t, true) }?.tag
            ?: languages.firstOrNull { it.tag.substringBefore('-').equals(norm(t.substringBefore('-')), true) }?.tag
            ?: ""
    }

    fun set(tag: String) = AppCompatDelegate.setApplicationLocales(
        if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)
    )

    /** Below Android 13 only activities follow the picked language; this gives services the same strings. */
    fun ctx(c: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return c
        val l = AppCompatDelegate.getApplicationLocales()
        if (l.isEmpty) return c
        val conf = Configuration(c.resources.configuration)
        conf.setLocales(android.os.LocaleList.forLanguageTags(l.toLanguageTags()))
        return c.createConfigurationContext(conf)
    }
}
