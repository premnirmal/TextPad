package com.github.premnirmal.textpad.widget

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.github.premnirmal.textpad.MainActivity
import com.github.premnirmal.textpad.R
import com.github.premnirmal.textpad.data.Cache

/**
 * Home screen widget that mirrors the current note with a compact header, the shared
 * Compose app's surface/onSurface palette (Material 3 light/dark), and 14sp body text.
 */
class TextPadWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        val prefs = context.getSharedPreferences(
            "${context.packageName}_preferences",
            Context.MODE_PRIVATE,
        )
        provideContent {
            val note by produceState(initialValue = readNote(prefs), key1 = prefs) {
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                    if (key == Cache.KEY_NOTE || key == null) {
                        value = readNote(prefs)
                    }
                }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                value = readNote(prefs)
                awaitDispose {
                    prefs.unregisterOnSharedPreferenceChangeListener(listener)
                }
            }
            WidgetContent(note)
        }
    }

    private fun readNote(prefs: SharedPreferences): String {
        return prefs.getString(Cache.KEY_NOTE, "").orEmpty().trim()
    }
}

@androidx.compose.runtime.Composable
private fun WidgetContent(note: String) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(surfaceColor)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(
            modifier = GlanceModifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                provider = ImageProvider(R.mipmap.ic_launcher),
                contentDescription = null,
                modifier = GlanceModifier.size(20.dp),
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = "TextPad",
                style = TextStyle(
                    color = onSurfaceColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
            item {
                Text(
                    text = note.ifEmpty { "No text yet" },
                    style = TextStyle(
                        color = if (note.isEmpty()) onSurfaceVariantColor else onSurfaceColor,
                        fontSize = 14.sp,
                    ),
                    modifier = GlanceModifier.fillMaxSize()
                        .padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                )
            }
        }
    }
}

private val surfaceColor = ColorProvider(
    day = Color(0xFFFBF8FF),
    night = Color(0xFF121318),
)
private val onSurfaceColor = ColorProvider(
    day = Color(0xFF1B1B21),
    night = Color(0xFFE3E1E9),
)
private val onSurfaceVariantColor = ColorProvider(
    day = Color(0xFF45464F),
    night = Color(0xFFC6C5D0),
)
