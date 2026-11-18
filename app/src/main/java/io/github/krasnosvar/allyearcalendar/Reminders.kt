package io.github.krasnosvar.allyearcalendar

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.ZoneId

object Reminders {
    const val CHANNEL_ID = "reminders"
    private const val EXTRA_TITLE = "title"
    private const val EXTRA_TIME = "time"
    private const val EXTRA_ID = "id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Schedule reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = "Reminders for scheduled items" }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun triggerAtMillis(event: Event): Long {
        val date = LocalDate.ofEpochDay(event.epochDay)
        return date.atTime(event.hour, event.minute)
            .minusMinutes(event.remindBeforeMinutes.toLong())
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    private fun pendingIntent(context: Context, event: Event): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, event.title)
            putExtra(EXTRA_ID, event.id)
            putExtra(EXTRA_TIME, String.format("%02d:%02d", event.hour, event.minute))
        }
        var flags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags = flags or PendingIntent.FLAG_IMMUTABLE
        }
        return PendingIntent.getBroadcast(context, event.id.toInt(), intent, flags)
    }

    fun schedule(context: Context, event: Event) {
        if (!event.remind) return
        val whenMs = triggerAtMillis(event)
        if (whenMs <= System.currentTimeMillis()) return // don't schedule in the past
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context, event)
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else true
        if (canExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMs, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMs, pi)
        }
    }

    fun cancel(context: Context, event: Event) {
        val am = context.getSystemService(AlarmManager::class.java)
        am.cancel(pendingIntent(context, event))
    }

    /** Re-apply an event's reminder: cancel any previous alarm then schedule if needed. */
    fun reapply(context: Context, event: Event) {
        cancel(context, event)
        schedule(context, event)
    }

    fun show(context: Context, id: Long, title: String, time: String) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title.ifBlank { "Reminder" })
            .setContentText("Scheduled for $time")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.notify(id.toInt(), builder.build())
    }

    fun extras(intent: Intent): Triple<Long, String, String> = Triple(
        intent.getLongExtra(EXTRA_ID, 0L),
        intent.getStringExtra(EXTRA_TITLE) ?: "Reminder",
        intent.getStringExtra(EXTRA_TIME) ?: "",
    )
}

/** Fired by AlarmManager when a reminder is due. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.ensureChannel(context)
        val (id, title, time) = Reminders.extras(intent)
        Reminders.show(context, id, title, time)
    }
}

/** Re-schedules future reminders after the device reboots (alarms don't survive reboot). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        EventStore.init(context)
        Reminders.ensureChannel(context)
        val today = LocalDate.now().toEpochDay()
        EventStore.futureReminders(today).forEach { Reminders.schedule(context, it) }
    }
}
