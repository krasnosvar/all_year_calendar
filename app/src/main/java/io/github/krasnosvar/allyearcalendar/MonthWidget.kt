package io.github.krasnosvar.allyearcalendar

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min

/** Home-screen widget: the current month in a 2x2 frame. */
class MonthWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        AppSettings.init(context)
        EventStore.init(context)
        ids.forEach { id -> updateOne(context, mgr, id) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        mgr: AppWidgetManager,
        id: Int,
        newOptions: android.os.Bundle,
    ) {
        AppSettings.init(context)
        EventStore.init(context)
        updateOne(context, mgr, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(
                    ComponentName(context, MonthWidgetProvider::class.java)
                )
                if (ids.isNotEmpty()) onUpdate(context, mgr, ids)
            }
        }
    }

    private fun updateOne(context: Context, mgr: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.month_widget)
        val bmp = WidgetRenderer.render(context)
        views.setImageViewBitmap(R.id.widget_image, bmp)

        var flags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags = flags or PendingIntent.FLAG_IMMUTABLE
        }
        val pi = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), flags
        )
        views.setOnClickPendingIntent(R.id.widget_root, pi)
        mgr.updateAppWidget(id, views)
    }
}

/** Draws the month to a Bitmap so the widget can style circles, dividers, etc. freely. */
object WidgetRenderer {

    private const val W = 440f
    private const val H = 440f

    fun render(context: Context): Bitmap {
        AppSettings.init(context)
        EventStore.init(context)

        val night = (context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        val card = if (night) Color.parseColor("#1C1C1E") else Color.WHITE
        val ink = if (night) Color.WHITE else Color.parseColor("#1C1C1E")
        val dim = Color.parseColor("#8E8E93")
        val line = if (night) Color.parseColor("#3A3A3C") else Color.parseColor("#E5E5EA")
        val accent = if (night) Color.parseColor("#FF453A") else Color.parseColor("#FF3B30")
        val weekend = Color.parseColor("#FF7A70")

        val bmp = Bitmap.createBitmap(W.toInt(), H.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = card }
        val margin = 14f
        c.drawRoundRect(RectF(margin, margin, W - margin, H - margin), 44f, 44f, bg)

        val today = LocalDate.now()
        val ym = YearMonth.from(today)
        val mondayFirst = AppSettings.firstDayMonday.value
        val showWeekday = AppSettings.showWeekday.value
        val counts = EventStore.countsByDay()

        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

        // Month title
        text.color = accent
        text.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        text.textSize = 34f
        val monthName = ym.month
            .getDisplayName(TextStyle.FULL, Locale.getDefault())
            .uppercase(Locale.getDefault())
        drawCentered(c, monthName, W / 2f, 58f, text)

        val gridLeft = 34f
        val gridRight = W - 34f
        val colW = (gridRight - gridLeft) / 7f

        var gridTop = 92f
        if (showWeekday) {
            text.color = dim
            text.typeface = Typeface.DEFAULT
            text.textSize = 18f
            val labels = weekdayInitials(mondayFirst)
            for (i in 0 until 7) {
                val cx = gridLeft + i * colW + colW / 2f
                drawCentered(c, labels[i], cx, 104f, text)
            }
            val div = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = line
                strokeWidth = 2f
            }
            c.drawLine(gridLeft, 120f, gridRight, 120f, div)
            gridTop = 138f
        }

        val gridBottom = H - 30f
        val daysInMonth = ym.lengthOfMonth()
        val offset = leadingOffset(ym.atDay(1), mondayFirst)
        val rows = (offset + daysInMonth + 6) / 7
        val rowH = (gridBottom - gridTop) / rows
        val radius = min(colW, rowH) / 2f - 5f

        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 21f
        }
        val circle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }

        for (idx in 0 until rows * 7) {
            val day = idx - offset + 1
            if (day < 1 || day > daysInMonth) continue
            val r = idx / 7
            val col = idx % 7
            val cx = gridLeft + col * colW + colW / 2f
            val cy = gridTop + r * rowH + rowH / 2f
            val date = ym.atDay(day)
            val isToday = date == today
            val isWeekend = date.dayOfWeek.value >= 6
            val hasEvents = (counts[date.toEpochDay()] ?: 0) > 0

            if (isToday) {
                c.drawCircle(cx, cy, radius, circle)
                dayPaint.color = Color.WHITE
                dayPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            } else {
                dayPaint.color = if (isWeekend) weekend else ink
                dayPaint.typeface = Typeface.DEFAULT
            }
            drawCentered(c, day.toString(), cx, cy, dayPaint)

            if (hasEvents && !isToday) {
                c.drawCircle(cx, cy + rowH / 2f - 6f, 3f, dot)
            }
        }
        return bmp
    }

    private fun drawCentered(c: Canvas, s: String, cx: Float, cy: Float, p: Paint) {
        val fm = p.fontMetrics
        c.drawText(s, cx, cy - (fm.ascent + fm.descent) / 2f, p)
    }
}
