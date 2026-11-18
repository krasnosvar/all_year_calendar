package io.github.krasnosvar.allyearcalendar

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableIntStateOf
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * A single scheduled item on a given day and time.
 */
data class Event(
    val id: Long,
    val epochDay: Long,
    val hour: Int,
    val minute: Int,
    val title: String,
    val description: String,
    val remind: Boolean,
    val remindBeforeMinutes: Int,
    val externalId: String? = null,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("epochDay", epochDay)
        put("hour", hour)
        put("minute", minute)
        put("title", title)
        put("description", description)
        put("remind", remind)
        put("remindBeforeMinutes", remindBeforeMinutes)
        put("externalId", externalId ?: JSONObject.NULL)
    }

    companion object {
        fun fromJson(o: JSONObject) = Event(
            id = o.getLong("id"),
            epochDay = o.getLong("epochDay"),
            hour = o.getInt("hour"),
            minute = o.getInt("minute"),
            title = o.getString("title"),
            description = o.optString("description", ""),
            remind = o.getBoolean("remind"),
            remindBeforeMinutes = o.optInt("remindBeforeMinutes", 60),
            externalId = if (o.isNull("externalId")) null else o.getString("externalId"),
        )
    }
}

/**
 * Very small persistence layer backed by SharedPreferences (events stored as JSON).
 * Exposes a [version] counter that Compose observes to recompose after changes.
 */
object EventStore {
    private const val PREFS = "events"
    private const val KEY_EVENTS = "all_events"
    private const val KEY_NEXT_ID = "next_id"

    private lateinit var prefs: SharedPreferences

    /** Bumped on every mutation so composables reading it recompose. */
    val version = mutableIntStateOf(0)

    fun init(context: Context) {
        if (!::prefs.isInitialized) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    private fun loadAll(): MutableList<Event> {
        val raw = prefs.getString(KEY_EVENTS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val out = ArrayList<Event>(arr.length())
        for (i in 0 until arr.length()) {
            out.add(Event.fromJson(arr.getJSONObject(i)))
        }
        return out
    }

    private fun saveAll(events: List<Event>) {
        val arr = JSONArray()
        events.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_EVENTS, arr.toString()).apply()
        version.intValue++
    }

    fun eventsFor(date: LocalDate): List<Event> {
        val day = date.toEpochDay()
        return loadAll()
            .filter { it.epochDay == day }
            .sortedWith(compareBy({ it.hour }, { it.minute }))
    }

    /** Count of events per epochDay, used to render dots on the year grid. */
    fun countsByDay(): Map<Long, Int> =
        loadAll().groupingBy { it.epochDay }.eachCount()

    fun nextId(): Long {
        val id = prefs.getLong(KEY_NEXT_ID, 1L)
        prefs.edit().putLong(KEY_NEXT_ID, id + 1).apply()
        return id
    }

    fun add(event: Event) {
        val all = loadAll()
        all.add(event)
        saveAll(all)
    }

    fun addOrUpdateExternal(event: Event) {
        val all = loadAll()
        val idx = all.indexOfFirst { it.externalId != null && it.externalId == event.externalId }
        if (idx >= 0) {
            all[idx] = event.copy(id = all[idx].id)
        } else {
            all.add(event)
        }
        saveAll(all)
    }

    fun update(event: Event) {
        val all = loadAll()
        val idx = all.indexOfFirst { it.id == event.id }
        if (idx >= 0) all[idx] = event else all.add(event)
        saveAll(all)
    }

    fun delete(event: Event) {
        val all = loadAll()
        all.removeAll { it.id == event.id }
        saveAll(all)
    }

    /** All events that still have a reminder in the future — used to reschedule after reboot. */
    fun futureReminders(nowEpochDay: Long): List<Event> =
        loadAll().filter { it.remind && it.epochDay >= nowEpochDay }
}
