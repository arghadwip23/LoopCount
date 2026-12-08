package io.github.arghadwip23.tracker
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CountStore(context: Context) {
    private val prefs = context.getSharedPreferences("loopcount", Context.MODE_PRIVATE)

    // A new date gives a new key, so each day starts at 0
    private fun todayKey() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun today(): Int = prefs.getInt(todayKey(), 0)

    fun addOne() {
        prefs.edit().putInt(todayKey(), today() + 1).apply()
    }
}