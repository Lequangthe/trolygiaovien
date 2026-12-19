package com.trolygiaovien.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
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
import androidx.glance.unit.ColorProvider
import java.time.LocalDate

class TodayScheduleWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                TodayScheduleWidgetContent()
            }
        }
    }
}

@Composable
fun TodayScheduleWidgetContent() {
    val dateStr = LocalDate.now().toString()

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF6A3DE8)))
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📅 LỊCH DẠY HÔM NAY",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFFFFFF)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = "Lớp 3A6 • $dateStr",
            style = TextStyle(
                color = ColorProvider(Color(0xE6FFFFFF)),
                fontSize = 12.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(12.dp))

        // Widget Period Preview Item
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(Color(0xFFFFFFFF)))
                .padding(10.dp)
        ) {
            Text(
                text = "Tiết 1 (07:30): Toán",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF1F1F1F)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Bài: Ôn tập các số đến 1000",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF666666)),
                    fontSize = 11.sp
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(Color(0xFFFFFFFF)))
                .padding(10.dp)
        ) {
            Text(
                text = "Tiết 2 (08:15): Tiếng Việt",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF1F1F1F)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Bài: Tập đọc - Cậu học sinh mới",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF666666)),
                    fontSize = 11.sp
                )
            )
        }
    }
}

class TodayScheduleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayScheduleWidget()
}
