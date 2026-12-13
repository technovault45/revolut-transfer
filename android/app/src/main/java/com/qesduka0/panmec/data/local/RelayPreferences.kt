package com.qesduka0.panmec.data.local

import android.content.Context
import android.content.SharedPreferences

class RelayPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    fun readString(key: String): String? = store.getString(key, null)

    fun writeString(key: String, value: String?) {
        store.edit().putString(key, value).apply()
    }

    fun clearProgress() {
        store.edit()
            .remove(KEY_BEST_SCORE)
            .remove(KEY_HIGHEST_LEVEL)
            .remove(KEY_LIFETIME_DELIVERIES)
            .remove(KEY_COMPLETED_RUNS)
            .remove(KEY_LAST_VERDICT)
            .remove(KEY_LAST_SCORE)
            .apply()
    }

    companion object {
        private const val STORE_NAME = "relay_store"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_HIGHEST_LEVEL = "highest_level"
        const val KEY_LIFETIME_DELIVERIES = "lifetime_deliveries"
        const val KEY_COMPLETED_RUNS = "completed_runs"
        const val KEY_LAST_VERDICT = "last_verdict"
        const val KEY_LAST_SCORE = "last_score"
        const val KEY_PREVIEW_LABELS = "preview_labels"
        const val KEY_BEAT_SPEED = "beat_speed"
        const val KEY_REDUCE_GLOW = "reduce_glow"
        const val KEY_STRICT_RELAY = "strict_relay"
    }
}
