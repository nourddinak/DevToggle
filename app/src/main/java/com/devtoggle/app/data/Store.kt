package com.devtoggle.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

data class Snapshot(
    val onboarded: Boolean = false,
    val autoUpdateCheck: Boolean = true,
)

data class Release(val version: String, val apkUrl: String, val pageUrl: String, val notes: String)

class Store private constructor(ctx: Context) {
    private val prefs = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val _snap = MutableStateFlow(load(ctx))
    val snapshot: StateFlow<Snapshot> = _snap
    val now get() = _snap.value

    @Synchronized
    fun update(f: (Snapshot) -> Snapshot) {
        val s = f(_snap.value)
        prefs.edit()
            .putBoolean("onboarded", s.onboarded)
            .putBoolean("autoUpdateCheck", s.autoUpdateCheck)
            .apply()
        _snap.value = s
    }

    fun lastUpdateCheck(): Long = prefs.getLong("lastUpdateCheck", 0)

    fun markUpdateCheck(r: Release) = prefs.edit()
        .putLong("lastUpdateCheck", System.currentTimeMillis())
        .putString(
            "lastRelease",
            JSONObject()
                .put("v", r.version)
                .put("apk", r.apkUrl)
                .put("page", r.pageUrl)
                .put("notes", r.notes)
                .toString(),
        )
        .apply()

    fun lastRelease(): Release? = runCatching {
        val o = JSONObject(prefs.getString("lastRelease", null)!!)
        Release(o.getString("v"), o.getString("apk"), o.getString("page"), o.optString("notes"))
    }.getOrNull()

    fun notifiedVersion(): String? = prefs.getString("notifiedVersion", null)
    fun markNotified(version: String) = prefs.edit().putString("notifiedVersion", version).apply()

    private fun load(ctx: Context): Snapshot {
        if (!prefs.contains("onboarded")) {
            val legacy = ctx.getSharedPreferences(LEGACY_FILE, Context.MODE_PRIVATE)
            if (legacy.contains("has_completed_onboarding")) {
                val onboarded = legacy.getBoolean("has_completed_onboarding", false)
                prefs.edit().putBoolean("onboarded", onboarded).putBoolean("autoUpdateCheck", true).apply()
                return Snapshot(onboarded = onboarded, autoUpdateCheck = true)
            }
        }
        return Snapshot(
            onboarded = prefs.getBoolean("onboarded", false),
            autoUpdateCheck = prefs.getBoolean("autoUpdateCheck", true),
        )
    }

    companion object {
        private const val FILE = "devtoggle2"
        private const val LEGACY_FILE = "dev_toggle_prefs"
        @Volatile private var instance: Store? = null
        fun get(ctx: Context) = instance ?: synchronized(this) {
            instance ?: Store(ctx.applicationContext).also { instance = it }
        }
    }
}
