package com.example.codasuaka.util

/**
 * ClickHelper menyediakan utilitas untuk mencegah spam click (debouncing).
 *
 * Debounce dilacak per-key (default: "global"), bukan satu timestamp
 * bersama untuk seluruh aplikasi — supaya klik pada satu tombol tidak
 * ikut menahan klik pada tombol lain yang tidak terkait.
 */
object ClickHelper {
    private val lastClickTimes = mutableMapOf<String, Long>()
    private const val DEBOUNCE_TIME = 500L // 0.5 detik
    private const val GLOBAL_KEY = "global"

    /**
     * Mengecek apakah klik diperbolehkan berdasarkan interval waktu untuk [key].
     */
    fun canClick(key: String = GLOBAL_KEY): Boolean {
        val currentTime = System.currentTimeMillis()
        val lastClickTime = lastClickTimes[key] ?: 0
        if (currentTime - lastClickTime < DEBOUNCE_TIME) {
            return false
        }
        lastClickTimes[key] = currentTime
        return true
    }
}

