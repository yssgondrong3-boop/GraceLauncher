package com.galaxyrio.gracelauncher.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxyrio.gracelauncher.data.LauncherApp
import com.galaxyrio.gracelauncher.ui.LauncherUiState
import com.galaxyrio.gracelauncher.ui.components.AppIcon
import com.galaxyrio.gracelauncher.ui.theme.frostGlass
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.YearMonth
import java.util.Locale

/**
 * Layar utama gaya grid kaca: jam besar, kalender, folder, grid ikon,
 * dan dock di bawah. Belum dipasang ke LauncherScreen.
 */
@Composable
fun FrostHomeScreen(
    uiState: LauncherUiState,
    onLaunchApp: (LauncherApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val now by produceState(initialValue = LocalDateTime.now()) {
        while (true) {
            value = LocalDateTime.now()
            delay(1000L)
        }
    }
    val favorites = uiState.favoriteApps
    val dock = favorites.take(4)
    val gridApps = favorites.drop(4).take(8)
    val folders = uiState.folders.take(2)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 48.dp),
        ) {
            Text(
                text = "%02d:%02d".format(now.hour, now.minute),
                color = Color.White,
                fontSize = 88.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CalendarCard(now, Modifier.weight(1f).height(220.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    folders.forEach { folder ->
                        FolderCard(
                            name = folder.name,
                            count = folder.appKeys.size,
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            gridApps.chunked(4).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    row.forEach { app -> AppCell(app, onLaunchApp) }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.92f)
                .padding(bottom = 24.dp)
                .frostGlass(androidx.compose.foundation.shape.RoundedCornerShape(32.dp))
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            dock.forEach { app -> AppCell(app, onLaunchApp) }
        }
    }
}

@Composable
private fun AppCell(app: LauncherApp, onLaunchApp: (LauncherApp) -> Unit) {
    Box(modifier = Modifier.clickable { onLaunchApp(app) }) {
        AppIcon(app = app, size = 56.dp)
    }
}

@Composable
private fun CalendarCard(today: LocalDateTime, modifier: Modifier = Modifier) {
    val month = YearMonth.from(today)
    val offset = month.atDay(1).dayOfWeek.value - 1
    val days = month.lengthOfMonth()
    val cells: List<Int?> = List(offset) { null } + (1..days).toList()
    val weeks = cells.chunked(7).map { week -> week + List(7 - week.size) { null } }
    val monthName = month.month.getDisplayName(java.time.format.TextStyle.FULL, Locale("id", "ID"))

    Column(
        modifier = modifier
            .frostGlass(androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
            .padding(14.dp),
    ) {
        Text(
            text = monthName,
            color = Color(0xFFFF453A),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Text(
                        text = day?.toString() ?: "",
                        color = if (day == today.dayOfMonth) Color(0xFFFF453A) else Color.White,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderCard(name: String, count: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .frostGlass(androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
            .padding(14.dp),
    ) {
        Text(text = name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Text(text = "$count aplikasi", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}
