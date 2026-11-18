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
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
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
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import io.github.krasnosvar.allyearcalendar.EventStore
import io.github.krasnosvar.allyearcalendar.leadingOffset
import io.github.krasnosvar.allyearcalendar.weekdayInitials
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

class TwoMonthsWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        EventStore.init(context)
        io.github.krasnosvar.allyearcalendar.AppSettings.init(context)
        val today = LocalDate.now()
        val currentMonth = YearMonth.of(today.year, today.month)
        val nextMonth = currentMonth.plusMonths(1)
        val counts = EventStore.countsByDay()
        
        val accentIndex = io.github.krasnosvar.allyearcalendar.AppSettings.accentColorIndex.intValue
        val accentColor = io.github.krasnosvar.allyearcalendar.RainbowColors.getOrElse(accentIndex) { io.github.krasnosvar.allyearcalendar.RainbowColors[0] }
        
        provideContent {
            GlanceTheme {
                TwoMonthsContent(currentMonth, nextMonth, today, counts, accentColor)
            }
        }
    }

    @Composable
    private fun TwoMonthsContent(month1: YearMonth, month2: YearMonth, today: LocalDate, counts: Map<Long, Int>, accentColor: Color) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = GlanceModifier.defaultWeight()) {
                MiniMonthGlance(month1, today, counts, accentColor)
            }
            Spacer(modifier = GlanceModifier.width(16.dp))
            Box(modifier = GlanceModifier.defaultWeight()) {
                MiniMonthGlance(month2, today, counts, accentColor)
            }
        }
    }

    @Composable
    private fun MiniMonthGlance(ym: YearMonth, today: LocalDate, counts: Map<Long, Int>, accentColor: Color) {
        val monthName = ym.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()).uppercase() + " " + ym.year
        val daysInMonth = ym.lengthOfMonth()
        val mondayFirst = true // Simplify for widget
        val firstDow = leadingOffset(ym.atDay(1), mondayFirst)
        val accentColorProvider = androidx.glance.color.ColorProvider(day = accentColor, night = accentColor)
        val blackColor = androidx.glance.color.ColorProvider(day = Color.Black, night = Color.White)
        val grayColor = androidx.glance.color.ColorProvider(day = Color.Gray, night = Color.Gray)

        Column(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = monthName,
                style = TextStyle(color = accentColorProvider, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            
            // Weekdays
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                weekdayInitials(mondayFirst).forEach { d ->
                    Text(
                        text = d,
                        style = TextStyle(color = grayColor, fontSize = 8.sp, textAlign = TextAlign.Center),
                        modifier = GlanceModifier.defaultWeight()
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(4.dp))

            val rows = (firstDow + daysInMonth + 6) / 7
            Column {
                for (r in 0 until rows) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val day = cellIndex - firstDow + 1
                            Box(
                                modifier = GlanceModifier.defaultWeight().height(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day in 1..daysInMonth) {
                                    val date = ym.atDay(day)
                                    val isToday = date == today
                                    val hasEvents = (counts[date.toEpochDay()] ?: 0) > 0
                                    
                                    val textColor = if (isToday) accentColorProvider else if (hasEvents) blackColor else grayColor
                                    val weight = if (hasEvents || isToday) FontWeight.Bold else FontWeight.Normal
                                    
                                    Text(
                                        text = day.toString(),
                                        style = TextStyle(color = textColor, fontSize = 8.sp, fontWeight = weight, textAlign = TextAlign.Center)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
