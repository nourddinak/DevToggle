package com.devtoggle.app.core

enum class DevSetting(val key: String, val minApi: Int = 26) {
    DEV_OPTIONS("development_settings_enabled"),
    USB_DEBUGGING("adb_enabled"),
    WIRELESS_DEBUGGING("adb_wifi_enabled", minApi = 30),
}

data class DevStates(
    val dev: Boolean = false,
    val usb: Boolean = false,
    val wifi: Boolean = false,
) {
    operator fun get(s: DevSetting): Boolean = when (s) {
        DevSetting.DEV_OPTIONS -> dev
        DevSetting.USB_DEBUGGING -> usb
        DevSetting.WIRELESS_DEBUGGING -> wifi
    }

    fun activeCount(wifiSupported: Boolean): Int =
        (if (dev) 1 else 0) + (if (usb) 1 else 0) + (if (wifiSupported && wifi) 1 else 0)

    fun anyOn(wifiSupported: Boolean): Boolean = activeCount(wifiSupported) > 0
}

enum class Issue { NO_PERMISSION }

fun issues(hasPermission: Boolean): List<Issue> =
    if (hasPermission) emptyList() else listOf(Issue.NO_PERMISSION)

/** True if dotted version [a] (e.g. "2.10.0") is newer than [b]. Suffixes like "-beta" are ignored. */
fun isNewer(a: String, b: String): Boolean {
    fun parts(v: String) = v.trim().removePrefix("v").substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
    val x = parts(a)
    val y = parts(b)
    for (i in 0 until maxOf(x.size, y.size)) {
        val d = x.getOrElse(i) { 0 } - y.getOrElse(i) { 0 }
        if (d != 0) return d > 0
    }
    return false
}

private val mdMarks = Regex("""\*\*|__|`""")
private val mdLink = Regex("""\[([^\]]+)]\([^)]*\)""")

/** GitHub release notes are Markdown; show them as plain text with bullets. */
fun plainNotes(md: String): String = md.lines().map { it.trim() }.filter { it.isNotBlank() }.take(40).joinToString("\n") { line ->
    val l = line.trimStart('#', ' ').replace(mdMarks, "").replace(mdLink, "\$1")
    if (l.startsWith("- ") || l.startsWith("* ")) "•  " + l.drop(2) else l
}
