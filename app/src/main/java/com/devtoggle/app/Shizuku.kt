package com.devtoggle.app

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import rikka.shizuku.Shizuku as Rikka
import java.util.concurrent.TimeUnit

/**
 * One-time helper via Shizuku. Once DevToggle grants itself WRITE_SECURE_SETTINGS, Android keeps
 * that permission across reboots even when Shizuku stops running.
 */
object Shizuku {
    const val PACKAGE = "moe.shizuku.privileged.api"
    private const val TAG = "DevToggle"

    enum class State { NOT_INSTALLED, NOT_RUNNING, NO_PERMISSION, READY }

    class Listeners(
        val received: Rikka.OnBinderReceivedListener,
        val dead: Rikka.OnBinderDeadListener,
        val perm: Rikka.OnRequestPermissionResultListener,
    )

    fun state(ctx: Context): State {
        val s = state0()
        val installed = runCatching { ctx.packageManager.getPackageInfo(PACKAGE, 0) }.isSuccess
        return if (s == State.NOT_RUNNING && !installed) State.NOT_INSTALLED else s
    }

    fun ready(ctx: Context) = state(ctx) == State.READY

    fun requestPermission() = runCatching { Rikka.requestPermission(100) }

    fun observe(onChange: () -> Unit): Listeners {
        val r = Rikka.OnBinderReceivedListener { onChange() }
        val d = Rikka.OnBinderDeadListener { onChange() }
        val p = Rikka.OnRequestPermissionResultListener { _, _ -> onChange() }
        runCatching {
            Rikka.addBinderReceivedListener(r)
            Rikka.addBinderDeadListener(d)
            Rikka.addRequestPermissionResultListener(p)
        }
        return Listeners(r, d, p)
    }

    fun remove(l: Listeners) = runCatching {
        Rikka.removeBinderReceivedListener(l.received)
        Rikka.removeBinderDeadListener(l.dead)
        Rikka.removeRequestPermissionResultListener(l.perm)
    }

    /** Grants permanent WRITE_SECURE_SETTINGS (and WRITE_SETTINGS appop) to [pkg]. */
    fun grant(pkg: String): Boolean {
        val ok = ok(listOf("pm", "grant", pkg, "android.permission.WRITE_SECURE_SETTINGS"))
        ok(listOf("appops", "set", pkg, "WRITE_SETTINGS", "allow"))
        return ok
    }

    /** Fallback write through Shizuku shell if native Settings.Global write was denied. */
    fun putGlobal(key: String, value: Int): Boolean =
        ok(listOf("settings", "put", "global", key, value.toString()))

    private fun ok(args: List<String>) = run(args)?.let { (code, out) ->
        code == 0 && !out.contains("exception", ignoreCase = true) && !out.contains("error", ignoreCase = true)
    } == true

    private fun run(args: List<String>): Pair<Int, String>? = runCatching {
        if (state0() != State.READY) return null
        val m = Rikka::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java,
        ).apply { isAccessible = true }
        val p = m.invoke(null, args.toTypedArray(), null, null) as Process
        val out = p.inputStream.bufferedReader().readText() + p.errorStream.bufferedReader().readText()
        if (!p.waitFor(10, TimeUnit.SECONDS)) { p.destroy(); return null }
        p.exitValue() to out
    }.onFailure { Log.w(TAG, "shizuku command failed: ${it.javaClass.simpleName}") }.getOrNull()

    private fun state0() = when {
        !runCatching { Rikka.pingBinder() }.getOrDefault(false) -> State.NOT_RUNNING
        runCatching { Rikka.checkSelfPermission() }.getOrDefault(-1) != PackageManager.PERMISSION_GRANTED -> State.NO_PERMISSION
        else -> State.READY
    }
}
