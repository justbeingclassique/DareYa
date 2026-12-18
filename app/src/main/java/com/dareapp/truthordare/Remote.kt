package com.dareapp.truthordare

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

object Config {
    // GitHub Actions replaces this with your "owner/repo" during the build.
    const val REPO = "__REPO__"
    val cardsUrl: String get() = "https://raw.githubusercontent.com/$REPO/main/cards.json"
}

object RemoteCards {
    private const val FILE = "remote_cards.json"

    fun refresh(ctx: Context): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = URL(Config.cardsUrl + "?t=" + System.currentTimeMillis()).openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            if (conn.responseCode != 200) return false
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(text) // make sure it parses before saving
            ctx.openFileOutput(FILE, Context.MODE_PRIVATE).use { it.write(text.toByteArray()) }
            true
        } catch (e: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    fun load(ctx: Context): Pair<Map<String, List<String>>, Map<String, List<String>>> {
        val empty = emptyMap<String, List<String>>() to emptyMap<String, List<String>>()
        val text: String = try {
            ctx.openFileInput(FILE).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            try {
                ctx.assets.open("cards.json").bufferedReader().use { it.readText() }
            } catch (e2: Exception) {
                return empty
            }
        }
        return try {
            val o = JSONObject(text)
            parse(o.optJSONObject("truths")) to parse(o.optJSONObject("dares"))
        } catch (e: Exception) {
            empty
        }
    }

    private fun parse(o: JSONObject?): Map<String, List<String>> {
        if (o == null) return emptyMap()
        val out = mutableMapOf<String, List<String>>()
        for (k in o.keys()) {
            val a = o.getJSONArray(k)
            out[k] = List(a.length()) { a.getString(it) }
        }
        return out
    }
}

class RefreshWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        RemoteCards.refresh(applicationContext)
        return Result.success()
    }
}

fun scheduleRefresh(ctx: Context) {
    val request = PeriodicWorkRequestBuilder<RefreshWorker>(12, TimeUnit.HOURS)
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .build()
    WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
        "cards_refresh",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}
