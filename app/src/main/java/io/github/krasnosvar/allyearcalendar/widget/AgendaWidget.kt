package io.github.krasnosvar.allyearcalendar.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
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
import io.github.krasnosvar.allyearcalendar.Event
import io.github.krasnosvar.allyearcalendar.EventStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class AgendaWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        EventStore.init(context)
        io.github.krasnosvar.allyearcalendar.AppSettings.init(context)
        val today = LocalDate.now()
        
        val events = (0..6).flatMap {
            EventStore.eventsFor(today.plusDays(it.toLong()))
        }
        
        val accentIndex = io.github.krasnosvar.allyearcalendar.AppSettings.accentColorIndex.intValue
        val accentColor = io.github.krasnosvar.allyearcalendar.RainbowColors.getOrElse(accentIndex) { io.github.krasnosvar.allyearcalendar.RainbowColors[0] }
        
        provideContent {
            GlanceTheme {
                AgendaContent(events, accentColor)
            }
        }
    }

    @Composable
    private fun AgendaContent(events: List<Event>, accentColor: Color) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text(
                text = "Upcoming Events",
                style = TextStyle(
                    fontWeight = FontWeight.Bold, 
                    fontSize = 18.sp, 
                    color = androidx.glance.color.ColorProvider(day = Color.Black, night = Color.White)
                )
            )
            Spacer(modifier = GlanceModifier.height(12.dp))
            if (events.isEmpty()) {
                Text(
                    text = "No events in the next 7 days.",
                    style = TextStyle(
                        fontSize = 14.sp, 
                        color = androidx.glance.color.ColorProvider(day = Color.Gray, night = Color.Gray)
                    )
                )
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                    items(events) { ev ->
                        EventRow(ev, accentColor)
                    }
                }
            }
        }
    }

    @Composable
    private fun EventRow(event: Event, accentColor: Color) {
        val date = LocalDate.ofEpochDay(event.epochDay)
        val dateStr = date.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))
        val timeStr = String.format("%02d:%02d", event.hour, event.minute)

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.width(45.dp)) {
                Text(
                    text = dateStr,
                    style = TextStyle(fontSize = 12.sp, color = androidx.glance.color.ColorProvider(day = accentColor, night = accentColor))
                )
                Text(
                    text = timeStr,
                    style = TextStyle(fontSize = 12.sp, color = androidx.glance.color.ColorProvider(day = Color.Gray, night = Color.Gray))
                )
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = event.title.ifBlank { "(untitled)" },
                    style = TextStyle(
                        fontSize = 14.sp, 
                        fontWeight = FontWeight.Medium, 
                        color = androidx.glance.color.ColorProvider(day = Color.Black, night = Color.White)
                    )
                )
            }
        }
    }
}
