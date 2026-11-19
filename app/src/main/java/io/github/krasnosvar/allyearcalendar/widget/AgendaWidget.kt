package io.github.krasnosvar.allyearcalendar.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import io.github.krasnosvar.allyearcalendar.AppSettings
import io.github.krasnosvar.allyearcalendar.Event
import io.github.krasnosvar.allyearcalendar.EventStore
import io.github.krasnosvar.allyearcalendar.MainActivity
import io.github.krasnosvar.allyearcalendar.RainbowColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class AgendaWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        EventStore.init(context)
        AppSettings.init(context)
        val today = LocalDate.now()

        val events = (0..6).flatMap {
            EventStore.eventsFor(today.plusDays(it.toLong()))
        }

        val night = when (AppSettings.themeMode.value) {
            "Dark" -> true
            "Light" -> false
            else -> (context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        }

        val accentIndex = AppSettings.accentColorIndex.intValue
        val accentColor = RainbowColors.getOrElse(accentIndex) { RainbowColors[0] }

        provideContent {
            GlanceTheme {
                AgendaContent(today, events, accentColor, night)
            }
        }
    }

    @Composable
    private fun AgendaContent(
        today: LocalDate,
        events: List<Event>,
        accentColor: Color,
        night: Boolean,
    ) {
        val bgColor = if (night) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)
        val textColor = if (night) Color(0xFFFFFFFF) else Color(0xFF1C1C1E)
        val dimColor = Color(0xFF8E8E93)
        val todayLabel = today.format(
            DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(bgColor))
                .clickable(actionStartActivity<MainActivity>())
                .padding(16.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Upcoming Events",
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ColorProvider(textColor),
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = todayLabel,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ColorProvider(accentColor),
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(10.dp))
            if (events.isEmpty()) {
                Text(
                    text = "No events in the next 7 days.",
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = ColorProvider(dimColor),
                    ),
                )
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                    items(events) { ev ->
                        EventRow(ev, accentColor, textColor, dimColor)
                    }
                }
            }
        }
    }

    @Composable
    private fun EventRow(
        event: Event,
        accentColor: Color,
        textColor: Color,
        dimColor: Color,
    ) {
        val date = LocalDate.ofEpochDay(event.epochDay)
        val locale = Locale.getDefault()
        val dateStr = date.format(DateTimeFormatter.ofPattern("MMM d", locale))
        val timeStr = String.format(locale, "%02d:%02d", event.hour, event.minute)

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.width(52.dp)) {
                Text(
                    text = dateStr,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorProvider(accentColor),
                    ),
                )
                Text(
                    text = timeStr,
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = ColorProvider(dimColor),
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = event.title.ifBlank { "(untitled)" },
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorProvider(textColor),
                    ),
                )
            }
        }
    }
}
