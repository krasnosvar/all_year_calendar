package io.github.krasnosvar.allyearcalendar

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import java.time.LocalDate

val RainbowColors = listOf(
    Color(0xFFFF3B30), // Red (Default)
    Color(0xFFFF9500), // Orange
    Color(0xFFFFCC00), // Yellow
    Color(0xFF34C759), // Green
    Color(0xFF007AFF), // Blue
    Color(0xFF5856D6), // Indigo
    Color(0xFFAF52DE), // Violet
    Color(0xFFFF2D55)  // Pink
)

/**
 * User preferences, persisted in SharedPreferences and exposed as Compose state
 * so screens recompose when they change.
 */
object AppSettings {
    private const val PREFS = "settings"
    private const val K_MONDAY = "first_day_monday"
    private const val K_WEEKDAY = "show_weekday"
    private const val K_THEME_MODE = "theme_mode"
    private const val K_ACCENT = "accent_color"

    private lateinit var prefs: SharedPreferences

    /** First day of the week: true = Monday (default), false = Sunday. */
    val firstDayMonday = mutableStateOf(true)

    /** Whether to show the weekday labels row under a month. */
    val showWeekday = mutableStateOf(true)

    val themeMode = mutableStateOf("Auto")
    val accentColorIndex = mutableIntStateOf(0)

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        firstDayMonday.value = prefs.getBoolean(K_MONDAY, true)
        showWeekday.value = prefs.getBoolean(K_WEEKDAY, true)
        themeMode.value = prefs.getString(K_THEME_MODE, "Auto") ?: "Auto"
        accentColorIndex.intValue = prefs.getInt(K_ACCENT, 0)
    }

    fun setFirstDayMonday(value: Boolean) {
        firstDayMonday.value = value
        prefs.edit().putBoolean(K_MONDAY, value).apply()
    }

    fun setShowWeekday(value: Boolean) {
        showWeekday.value = value
        prefs.edit().putBoolean(K_WEEKDAY, value).apply()
    }

    fun setThemeMode(value: String) {
        themeMode.value = value
        prefs.edit().putString(K_THEME_MODE, value).apply()
    }

    fun setAccentColorIndex(value: Int) {
        accentColorIndex.intValue = value
        prefs.edit().putInt(K_ACCENT, value).apply()
    }
}

/* ---------------------------- Calendar helpers --------------------------- */

/** Number of empty leading cells before day 1, honouring the first-day setting. */
fun leadingOffset(firstOfMonth: LocalDate, mondayFirst: Boolean): Int {
    val dow = firstOfMonth.dayOfWeek.value // Monday = 1 .. Sunday = 7
    return if (mondayFirst) dow - 1 else dow % 7
}

/** Single-letter weekday headers in the order dictated by the first-day setting. */
fun weekdayInitials(mondayFirst: Boolean): List<String> =
    if (mondayFirst) listOf("M", "T", "W", "T", "F", "S", "S")
    else listOf("S", "M", "T", "W", "T", "F", "S")

/* ------------------------------- Widgets --------------------------------- */

object Widgets {
    /** Ask every placed month widget to redraw (after an event or setting changes). */
    fun refresh(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, MonthWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            val intent = Intent(context, MonthWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
        
        // Update Pro widgets (Jetpack Glance)
        ProFeaturesImpl().refreshWidgets(context)
    }
}
