package io.github.krasnosvar.allyearcalendar.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import io.github.krasnosvar.allyearcalendar.MainActivity
import io.github.krasnosvar.allyearcalendar.R
import io.github.krasnosvar.allyearcalendar.WidgetRenderer

class TwoMonthsWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val size = LocalSize.current
            val widthDp = size.width.value.toInt().let { if (it > 0) it else 360 }
            val heightDp = size.height.value.toInt().let { if (it > 0) it else 180 }
            val bitmap = WidgetRenderer.renderTwoMonths(context, widthDp, heightDp)
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = context.getString(
                    R.string.widget_two_months_label
                ),
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>()),
            )
        }
    }
}
