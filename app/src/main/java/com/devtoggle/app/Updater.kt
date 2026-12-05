package com.devtoggle.app

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.devtoggle.app.core.isNewer
import com.devtoggle.app.data.Release
import com.devtoggle.app.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

/**
 * Asks GitHub Releases for a newer DevToggle: when the app opens (at most every 6 h) and in
 * the background every 12 h. Sends nothing about the user or the phone. Can be turned off.
 */
object Updater {
    private const val API = "https://api.github.com/repos/nourddinak/DevToggle/releases/latest"
    private const val WORK = "devtoggle2-updates"
    private const val OPEN_EVERY_MS = 6 * 60 * 60 * 1000L

    private val _available = MutableStateFlow<Release?>(null)
    val available: StateFlow<Release?> = _available

    fun installed(ctx: Context): String =
        ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "0"

    private suspend fun fetchLatest(): Release = withContext(Dispatchers.IO) {
        val c = URL(API).openConnection() as HttpURLConnection
        c.connectTimeout = 10_000
        c.readTimeout = 10_000
        c.useCaches = false
        c.setRequestProperty("Accept", "application/vnd.github+json")
        c.setRequestProperty("User-Agent", "DevToggle")
        try {
            val o = JSONObject(c.inputStream.bufferedReader().readText())
            val assets = o.optJSONArray("assets")
            val list = (0 until (assets?.length() ?: 0)).map { assets!!.getJSONObject(it) }
            val apk = (list.firstOrNull { it.optString("name") == "DevToggle.apk" }
                ?: list.firstOrNull { it.optString("name").endsWith(".apk", ignoreCase = true) })
                ?.optString("browser_download_url")
            val page = o.getString("html_url")
            Release(o.getString("tag_name").removePrefix("v"), apk ?: page, page, o.optString("body").trim())
        } finally {
            c.disconnect()
        }
    }

    /** Checks now. Returns the newer release, or null if up to date. Throws if GitHub can't be reached. */
    suspend fun check(ctx: Context): Release? {
        val r = fetchLatest()
        Store.get(ctx).markUpdateCheck(r)
        val newer = r.takeIf { isNewer(it.version, installed(ctx)) }
        _available.value = newer
        return newer
    }

    /** On app open: checks if it's been a while, else reuses the last answer. Quiet on failure. */
    suspend fun checkOnOpen(ctx: Context) {
        val store = Store.get(ctx)
        if (!store.now.autoUpdateCheck) return
        if (System.currentTimeMillis() - store.lastUpdateCheck() < OPEN_EVERY_MS) {
            _available.value = store.lastRelease()?.takeIf { isNewer(it.version, installed(ctx)) }
            return
        }
        runCatching { check(ctx) }
    }

    fun schedule(ctx: Context) {
        val wm = WorkManager.getInstance(ctx)
        if (!Store.get(ctx).now.autoUpdateCheck) {
            wm.cancelUniqueWork(WORK)
            return
        }
        wm.enqueueUniquePeriodicWork(
            WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<UpdateWorker>(12, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build(),
        )
    }
}

/** Background check; notifies once per new version. */
class UpdateWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val store = Store.get(ctx)
        if (!store.now.autoUpdateCheck) return Result.success()
        val r = runCatching { Updater.check(ctx) }.getOrElse { return Result.retry() } ?: return Result.success()
        if (store.notifiedVersion() != r.version) {
            Notices.createChannels(ctx)
            Notices.update(ctx, r.version)
            store.markNotified(r.version)
        }
        return Result.success()
    }
}
