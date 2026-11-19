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
import android.text.TextPaint
import android.text.TextUtils
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max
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
        val options = mgr.getAppWidgetOptions(id)
        val widthDp = options
            .getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
            .let { if (it > 0) it else 180 }
        val heightDp = options
            .getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180)
            .let { if (it > 0) it else 180 }

        val views = RemoteViews(context.packageName, R.layout.month_widget)
        val bmp = WidgetRenderer.renderMonth(context, widthDp, heightDp)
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

/**
 * Renders calendar widgets to Bitmaps for crisp typography, circles,
 * and consistent card sizing across launchers.
 */
object WidgetRenderer {

    private const val PX_PER_DP = 440f / 180f
    private const val CARD_RADIUS = 48f

    private data class Palette(
        val card: Int,
        val ink: Int,
        val dim: Int,
        val line: Int,
        val accent: Int,
        val weekend: Int,
    )

    fun render(context: Context): Bitmap = renderMonth(context)

    fun renderMonth(
        context: Context,
        widthDp: Int = 180,
        heightDp: Int = 180,
    ): Bitmap {
        val pal = resolvePalette(context)
        val (bmp, c, size) = createCardCanvas(widthDp, heightDp, pal.card)
        val (w, h) = size

        val today = LocalDate.now()
        val ym = YearMonth.from(today)
        val counts = EventStore.countsByDay()

        drawMonthBlock(
            canvas = c,
            ym = ym,
            today = today,
            counts = counts,
            pal = pal,
            left = 28f,
            right = w - 28f,
            top = 24f,
            bottom = h - 22f,
            fixedRows = null,
        )
        return bmp
    }

    fun renderToday(
        context: Context,
        widthDp: Int = 180,
        heightDp: Int = 180,
    ): Bitmap {
        val pal = resolvePalette(context)
        val (bmp, c, size) = createCardCanvas(widthDp, heightDp, pal.card)
        val (w, h) = size

        val today = LocalDate.now()
        val events = EventStore.eventsFor(today)
        val locale = Locale.getDefault()
        val pad = 32f
        val scale = min(w, h) / 440f

        val dow = today.dayOfWeek
            .getDisplayName(TextStyle.FULL, locale)
            .uppercase(locale)
        val mon = today.month
            .getDisplayName(TextStyle.SHORT, locale)
            .uppercase(locale)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.accent
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 22f * scale
        }
        val headerAvail = w - pad * 2f
        val headerStr = TextUtils.ellipsize(
            "$dow, $mon",
            TextPaint(headerPaint),
            headerAvail,
            TextUtils.TruncateAt.END,
        ).toString()
        c.drawText(headerStr, pad, pad + 22f * scale, headerPaint)

        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.ink
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            textSize = 112f * scale
        }
        c.drawText(today.dayOfMonth.toString(), pad - 4f, pad + 126f * scale, dayPaint)

        val divY = max(pad + 148f * scale, h * 0.48f)
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.line
            strokeWidth = 2f
        }
        c.drawLine(pad, divY, w - pad, divY, divPaint)

        val listTop = divY + 28f * scale
        val bottomPad = 24f * scale
        if (events.isEmpty()) {
            val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.dim
                textSize = 22f * scale
            }
            c.drawText("No events today", pad, listTop + 20f * scale, emptyPaint)
            return bmp
        }

        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.accent
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 20f * scale
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.ink
            textSize = 20f * scale
        }
        val timeColW = timePaint.measureText("00:00") + 14f * scale
        val titleMaxW = (w - pad * 2f - timeColW).coerceAtLeast(40f)
        val shown = events.take(3)
        val stepY = min(50f * scale, (h - bottomPad - listTop) / 3f)

        shown.forEachIndexed { idx, ev ->
            val y = listTop + 18f * scale + idx * stepY
            val timeStr = String.format(locale, "%02d:%02d", ev.hour, ev.minute)
            val titleRaw = ev.title.ifBlank { "(untitled)" }
            val titleStr = TextUtils.ellipsize(
                titleRaw,
                TextPaint(titlePaint),
                titleMaxW,
                TextUtils.TruncateAt.END,
            ).toString()
            c.drawText(timeStr, pad, y, timePaint)
            c.drawText(titleStr, pad + timeColW, y, titlePaint)
        }
        return bmp
    }

    fun renderTwoMonths(
        context: Context,
        widthDp: Int = 360,
        heightDp: Int = 180,
    ): Bitmap {
        val pal = resolvePalette(context)
        val (bmp, c, size) = createCardCanvas(widthDp, heightDp, pal.card)
        val (w, h) = size

        val today = LocalDate.now()
        val m1 = YearMonth.from(today)
        val m2 = m1.plusMonths(1)
        val counts = EventStore.countsByDay()

        val mondayFirst = AppSettings.firstDayMonday.value
        val rows1 = monthRowCount(m1, mondayFirst)
        val rows2 = monthRowCount(m2, mondayFirst)
        val sharedRows = max(rows1, rows2)

        val midX = w / 2f
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.line
            strokeWidth = 2f
        }
        c.drawLine(midX, 28f, midX, h - 28f, divPaint)

        drawMonthBlock(
            canvas = c,
            ym = m1,
            today = today,
            counts = counts,
            pal = pal,
            left = 26f,
            right = midX - 20f,
            top = 20f,
            bottom = h - 20f,
            fixedRows = sharedRows,
        )
        drawMonthBlock(
            canvas = c,
            ym = m2,
            today = today,
            counts = counts,
            pal = pal,
            left = midX + 20f,
            right = w - 26f,
            top = 20f,
            bottom = h - 20f,
            fixedRows = sharedRows,
        )
        return bmp
    }

    private fun resolvePalette(context: Context): Palette {
        AppSettings.init(context)
        EventStore.init(context)

        val night = when (AppSettings.themeMode.value) {
            "Dark" -> true
            "Light" -> false
            else -> (context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        }
        val composeAccent = RainbowColors.getOrElse(
            AppSettings.accentColorIndex.intValue
        ) { RainbowColors[0] }
        val accent = Color.argb(
            (composeAccent.alpha * 255f + 0.5f).toInt().coerceIn(0, 255),
            (composeAccent.red * 255f + 0.5f).toInt().coerceIn(0, 255),
            (composeAccent.green * 255f + 0.5f).toInt().coerceIn(0, 255),
            (composeAccent.blue * 255f + 0.5f).toInt().coerceIn(0, 255),
        )
        return Palette(
            card = if (night) Color.parseColor("#1C1C1E") else Color.WHITE,
            ink = if (night) Color.WHITE else Color.parseColor("#1C1C1E"),
            dim = Color.parseColor("#8E8E93"),
            line = if (night) Color.parseColor("#3A3A3C") else Color.parseColor("#E5E5EA"),
            accent = accent,
            weekend = Color.parseColor("#FF7A70"),
        )
    }

    private fun createCardCanvas(
        widthDp: Int,
        heightDp: Int,
        cardColor: Int,
    ): Triple<Bitmap, Canvas, Pair<Float, Float>> {
        val w = widthDp.coerceIn(100, 600) * PX_PER_DP
        val h = heightDp.coerceIn(100, 600) * PX_PER_DP
        val bmp = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardColor }
        c.drawRoundRect(RectF(0f, 0f, w, h), CARD_RADIUS, CARD_RADIUS, bg)
        return Triple(bmp, c, w to h)
    }

    private fun monthRowCount(ym: YearMonth, mondayFirst: Boolean): Int {
        val offset = leadingOffset(ym.atDay(1), mondayFirst)
        return (offset + ym.lengthOfMonth() + 6) / 7
    }

    private fun drawMonthBlock(
        canvas: Canvas,
        ym: YearMonth,
        today: LocalDate,
        counts: Map<Long, Int>,
        pal: Palette,
        left: Float,
        right: Float,
        top: Float,
        bottom: Float,
        fixedRows: Int?,
    ) {
        val blockW = right - left
        val blockH = bottom - top
        val scale = min(blockW / 380f, blockH / 380f)
        val mondayFirst = AppSettings.firstDayMonday.value
        val showWeekday = AppSettings.showWeekday.value
        val locale = Locale.getDefault()

        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }
        val monthName = ym.month
            .getDisplayName(TextStyle.FULL, locale)
            .uppercase(locale)

        text.color = pal.accent
        text.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        var titleSize = 30f * scale
        text.textSize = titleSize
        while (text.measureText(monthName) > blockW - 8f && titleSize > 14f) {
            titleSize -= 1f
            text.textSize = titleSize
        }
        drawCentered(canvas, monthName, (left + right) / 2f, top + 24f * scale, text)

        val colW = blockW / 7f
        var gridTop = top + 58f * scale
        if (showWeekday) {
            text.color = pal.dim
            text.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            text.textSize = 16f * scale
            val labels = weekdayInitials(mondayFirst)
            val wdY = top + 60f * scale
            for (i in 0 until 7) {
                val cx = left + i * colW + colW / 2f
                drawCentered(canvas, labels[i], cx, wdY, text)
            }
            val divY = top + 76f * scale
            val div = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.line
                strokeWidth = 2f
            }
            canvas.drawLine(left, divY, right, divY, div)
            gridTop = top + 88f * scale
        }

        val offset = leadingOffset(ym.atDay(1), mondayFirst)
        val daysInMonth = ym.lengthOfMonth()
        val rows = fixedRows ?: (offset + daysInMonth + 6) / 7
        val rowH = (bottom - gridTop) / rows
        val radius = min(colW, rowH) / 2f - 4f

        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = min(21f * scale, rowH * 0.45f)
        }
        val circle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.accent }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.accent }

        for (idx in 0 until ((offset + daysInMonth + 6) / 7) * 7) {
            val day = idx - offset + 1
            if (day < 1 || day > daysInMonth) continue
            val r = idx / 7
            val col = idx % 7
            val cx = left + col * colW + colW / 2f
            val cy = gridTop + r * rowH + rowH / 2f
            val date = ym.atDay(day)
            val isToday = date == today
            val isWeekend = date.dayOfWeek.value >= 6
            val hasEvents = (counts[date.toEpochDay()] ?: 0) > 0

            if (isToday) {
                canvas.drawCircle(cx, cy, radius, circle)
                dayPaint.color = Color.WHITE
                dayPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            } else {
                dayPaint.color = if (isWeekend) pal.weekend else pal.ink
                dayPaint.typeface = Typeface.DEFAULT
            }
            drawCentered(canvas, day.toString(), cx, cy, dayPaint)

            if (hasEvents && !isToday) {
                canvas.drawCircle(cx, cy + rowH / 2f - 4f, 3f, dot)
            }
        }
    }

    private fun drawCentered(c: Canvas, s: String, cx: Float, cy: Float, p: Paint) {
        val fm = p.fontMetrics
        c.drawText(s, cx, cy - (fm.ascent + fm.descent) / 2f, p)
    }
}
