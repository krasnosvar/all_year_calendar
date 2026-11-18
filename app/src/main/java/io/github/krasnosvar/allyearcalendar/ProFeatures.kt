package io.github.krasnosvar.allyearcalendar

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import io.github.krasnosvar.allyearcalendar.widget.AgendaWidget
import io.github.krasnosvar.allyearcalendar.widget.TodayWidget
import io.github.krasnosvar.allyearcalendar.widget.TwoMonthsWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Interface for Pro features.
 */
interface ProFeatures {
    /** Whether sync is available for the current unlock state. */
    val isSyncAvailable: Boolean

    /** Whether custom themes are available for the current unlock state. */
    val isThemesAvailable: Boolean

    /** Sync events with external device calendars. */
    suspend fun syncEvents(context: Context): Result<Unit>

    /** Force refresh any Glance widgets. */
    fun refreshWidgets(context: Context)

    /** Get the list of available color themes. */
    fun getAvailableThemes(): List<String>
}

/**
 * Unified ProFeatures implementation backed by MonetizationManager.
 */
class ProFeaturesImpl : ProFeatures {
    override val isSyncAvailable: Boolean
        get() = Monetization.manager.isProUnlocked.value

    override val isThemesAvailable: Boolean
        get() = Monetization.manager.isProUnlocked.value

    override suspend fun syncEvents(context: Context): Result<Unit> {
        if (!isSyncAvailable) {
            return Result.failure(
                UnsupportedOperationException(
                    "Sync requires Pro unlock"
                )
            )
        }
        val intent = Intent(context, SyncActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return Result.success(Unit)
    }

    override fun refreshWidgets(context: Context) {
        Monetization.init(context)
        if (!Monetization.manager.isProUnlocked.value) return
        CoroutineScope(Dispatchers.IO).launch {
            AgendaWidget().updateAll(context)
            TodayWidget().updateAll(context)
            TwoMonthsWidget().updateAll(context)
        }
    }

    override fun getAvailableThemes(): List<String> {
        return if (isThemesAvailable) {
            listOf("Default", "Ocean", "Forest", "Sunset", "Dark Mode+")
        } else {
            listOf("Default")
        }
    }
}
