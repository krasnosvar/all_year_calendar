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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.github.krasnosvar.allyearcalendar.Event
import io.github.krasnosvar.allyearcalendar.EventStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class TodayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        EventStore.init(context)
        io.github.krasnosvar.allyearcalendar.AppSettings.init(context)
        val today = LocalDate.now()
        val events = EventStore.eventsFor(today)
        val accentIndex = io.github.krasnosvar.allyearcalendar.AppSettings.accentColorIndex.intValue
        val accentColor = io.github.krasnosvar.allyearcalendar.RainbowColors.getOrElse(accentIndex) { io.github.krasnosvar.allyearcalendar.RainbowColors[0] }
        
        provideContent {
            GlanceTheme {
                TodayContent(today, events, accentColor)
            }
        }
    }

    @Composable
    private fun TodayContent(date: LocalDate, events: List<Event>, accentColor: Color) {
        val monthStr = date.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()).uppercase()
        val dayOfWeek = date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Month + Accent Background (like a calendar icon)
            Column(
                modifier = GlanceModifier.fillMaxWidth().background(accentColor).padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = monthStr,
                    style = TextStyle(color = androidx.glance.color.ColorProvider(day = Color.White, night = Color.White), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                )
            }
            // Day number
            Text(
                text = date.dayOfMonth.toString(),
                style = TextStyle(color = androidx.glance.color.ColorProvider(day = Color.Black, night = Color.White), fontSize = 36.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = dayOfWeek,
                style = TextStyle(color = androidx.glance.color.ColorProvider(day = Color.Gray, night = Color.Gray), fontSize = 12.sp)
            )
            
        }
    }
}
