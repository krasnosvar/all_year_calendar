package io.github.krasnosvar.allyearcalendar

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.NumberPicker
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private const val MIN_YEAR = 1985
private const val MAX_YEAR = 2065

/* --------------------------- Theme / palette ----------------------------- */

private data class Palette(
    val bg: Color,
    val onBg: Color,
    val dim: Color,
    val accent: Color,
    val monthHeader: Color,
    val eventBg: Color,
    val hourEmpty: Color,
    val gridLine: Color,
    val dialogBg: Color,
    val stepperBg: Color,
)

private val LightPalette = Palette(
    bg = Color(0xFFFFFFFF),
    onBg = Color(0xFF000000),
    dim = Color(0xFF8E8E93),
    accent = Color(0xFFFF3B30),
    monthHeader = Color(0xFFFF3B30),
    eventBg = Color(0xFFF2F2F7),
    hourEmpty = Color(0xFFF2F2F7),
    gridLine = Color(0xFFE5E5EA),
    dialogBg = Color(0xFFFFFFFF),
    stepperBg = Color(0xFFE5E5EA),
)

private val DarkPalette = Palette(
    bg = Color(0xFF000000),
    onBg = Color(0xFFFFFFFF),
    dim = Color(0xFF8E8E93),
    accent = Color(0xFFFF453A),
    monthHeader = Color(0xFFFFFFFF),
    eventBg = Color(0xFF1C1C1E),
    hourEmpty = Color(0xFF161618),
    gridLine = Color(0xFF2C2C2E),
    dialogBg = Color(0xFF1C1C1E),
    stepperBg = Color(0xFF2C2C2E),
)

private val LocalPalette = staticCompositionLocalOf { DarkPalette }

/* ------------------------------ Navigation ------------------------------- */

private sealed interface Screen {
    data object Year : Screen
    data object Settings : Screen
    data class Month(val year: Int, val month: Int) : Screen
    data class Day(val date: LocalDate, val from: Month) : Screen
}

class MainActivity : ComponentActivity() {

    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventStore.init(this)
        AppSettings.init(this)
        Monetization.init(this)
        Reminders.ensureChannel(this)
        maybeAskNotifications()
        setContent { App() }
    }

    private fun maybeAskNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun App() {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (AppSettings.themeMode.value) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemDark
    }
    val accentIndex = AppSettings.accentColorIndex.intValue
    val customAccent = RainbowColors.getOrElse(accentIndex) { RainbowColors[0] }
    
    val basePalette = if (isDark) DarkPalette else LightPalette
    val palette = basePalette.copy(
        accent = customAccent,
        monthHeader = if (isDark) Color.White else customAccent
    )

    var screen by remember { mutableStateOf<Screen>(Screen.Year) }

    CompositionLocalProvider(LocalPalette provides palette) {
        Box(Modifier.fillMaxSize().background(palette.bg).systemBarsPadding()) {
            when (val s = screen) {
                is Screen.Year -> YearScreen(
                    onMonthClick = { y, m -> screen = Screen.Month(y, m) },
                    onOpenSettings = { screen = Screen.Settings },
                )
                is Screen.Settings -> SettingsScreen(onBack = { screen = Screen.Year })
                is Screen.Month -> MonthScreen(
                    year = s.year,
                    month = s.month,
                    onBack = { screen = Screen.Year },
                    onDayClick = { date -> screen = Screen.Day(date, s) },
                )
                is Screen.Day -> DayScreen(
                    date = s.date,
                    onBack = { screen = s.from },
                )
            }
        }
    }
}

/* ------------------------------- Year view ------------------------------- */

@Composable
private fun YearScreen(onMonthClick: (Int, Int) -> Unit, onOpenSettings: () -> Unit) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val startYear = today.year.coerceIn(MIN_YEAR, MAX_YEAR)
    val pageCount = MAX_YEAR - MIN_YEAR + 1
    val pagerState = rememberPagerState(initialPage = startYear - MIN_YEAR) { pageCount }
    val scope = rememberCoroutineScope()
    val shownYear = MIN_YEAR + pagerState.currentPage

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = shownYear.toString(),
                color = p.onBg,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } },
            ) { Icon(Icons.Filled.ChevronLeft, "Previous year", tint = p.accent) }
            TextButton(
                onClick = { scope.launch { pagerState.animateScrollToPage(startYear - MIN_YEAR) } },
            ) { Text("Today", color = p.accent, fontSize = 16.sp) }
            IconButton(
                onClick = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(pageCount - 1)) } },
            ) { Icon(Icons.Filled.ChevronRight, "Next year", tint = p.accent) }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, "Settings", tint = p.accent)
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            YearPage(year = MIN_YEAR + page, onMonthClick = onMonthClick)
        }
    }
}

@Composable
private fun YearPage(year: Int, onMonthClick: (Int, Int) -> Unit) {
    val version by EventStore.version
    val counts = remember(version) { EventStore.countsByDay() }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        for (row in 0 until 4) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0 until 3) {
                    val month = row * 3 + col + 1
                    Box(Modifier.weight(1f).padding(horizontal = 3.dp)) {
                        MiniMonth(year, month, counts) { onMonthClick(year, month) }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Compact, tappable month used on the year overview. */
@Composable
private fun MiniMonth(
    year: Int,
    month: Int,
    counts: Map<Long, Int>,
    onClick: () -> Unit,
) {
    val p = LocalPalette.current
    val ym = YearMonth.of(year, month)
    val monthName = ym.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    val daysInMonth = ym.lengthOfMonth()
    val today = LocalDate.now()
    val mondayFirst = AppSettings.firstDayMonday.value
    val showWeekday = AppSettings.showWeekday.value
    val firstDow = leadingOffset(ym.atDay(1), mondayFirst)

    Column(Modifier.clickable(onClick = onClick)) {
        Text(
            text = monthName,
            color = p.monthHeader,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = if (showWeekday) 2.dp else 5.dp),
        )
        if (showWeekday) {
            Row(Modifier.fillMaxWidth()) {
                weekdayInitials(mondayFirst).forEach { d ->
                    Text(
                        text = d,
                        color = p.dim,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 3.dp),
                thickness = 1.dp,
                color = p.gridLine,
            )
        }
        val rows = (firstDow + daysInMonth + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val cellIndex = r * 7 + c
                        val day = cellIndex - firstDow + 1
                        Box(
                            modifier = Modifier.weight(1f).height(15.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (day in 1..daysInMonth) {
                                val date = ym.atDay(day)
                                val isToday = date == today
                                val hasEvents = (counts[date.toEpochDay()] ?: 0) > 0
                                if (isToday) {
                                    Box(
                                        Modifier.size(15.dp).background(p.accent, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            day.toString(),
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                } else {
                                    Text(
                                        text = day.toString(),
                                        color = if (hasEvents) p.accent else p.onBg,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (hasEvents) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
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

/* ------------------------------ Month view ------------------------------- */

@Composable
private fun MonthScreen(
    year: Int,
    month: Int,
    onBack: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
) {
    val p = LocalPalette.current
    val version by EventStore.version
    val counts = remember(version) { EventStore.countsByDay() }

    val mondayFirst = AppSettings.firstDayMonday.value
    val showWeekday = AppSettings.showWeekday.value
    var current by remember { mutableStateOf(YearMonth.of(year, month)) }
    val today = LocalDate.now()
    val daysInMonth = current.lengthOfMonth()
    val firstDow = leadingOffset(current.atDay(1), mondayFirst)
    val title = current.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        .replaceFirstChar { it.uppercase() } + " " + current.year

    Column(Modifier.fillMaxSize().background(p.bg)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 20.dp, start = 4.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = p.accent)
            }
            Text(
                text = title,
                color = p.onBg,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            val canPrev = current.isAfter(YearMonth.of(MIN_YEAR, 1))
            val canNext = current.isBefore(YearMonth.of(MAX_YEAR, 12))
            IconButton(onClick = { if (canPrev) current = current.minusMonths(1) }) {
                Icon(Icons.Filled.ChevronLeft, "Previous month",
                    tint = if (canPrev) p.accent else p.dim)
            }
            IconButton(onClick = { if (canNext) current = current.plusMonths(1) }) {
                Icon(Icons.Filled.ChevronRight, "Next month",
                    tint = if (canNext) p.accent else p.dim)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (showWeekday) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                weekdayInitials(mondayFirst).forEach { d ->
                    Text(
                        text = d,
                        color = p.dim,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 8.dp),
                thickness = 1.dp,
                color = p.gridLine,
            )
            Spacer(Modifier.height(8.dp))
        } else {
            Spacer(Modifier.height(2.dp))
        }

        val rows = (firstDow + daysInMonth + 6) / 7
        Column(Modifier.padding(horizontal = 8.dp)) {
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val cellIndex = r * 7 + c
                        val day = cellIndex - firstDow + 1
                        Box(
                            modifier = Modifier.weight(1f).aspectRatio(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (day in 1..daysInMonth) {
                                val date = current.atDay(day)
                                val isToday = date == today
                                val hasEvents = (counts[date.toEpochDay()] ?: 0) > 0
                                BigDayCell(day, isToday, hasEvents) { onDayClick(date) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BigDayCell(day: Int, isToday: Boolean, hasEvents: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(
        modifier = Modifier.fillMaxSize().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .then(if (isToday) Modifier.background(p.accent, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = day.toString(),
                color = if (isToday) Color.White else p.onBg,
                fontSize = 17.sp,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            )
        }
        Box(
            Modifier
                .padding(top = 2.dp)
                .size(5.dp)
                .background(
                    if (hasEvents && !isToday) p.accent else Color.Transparent,
                    CircleShape,
                ),
        )
    }
}

/* ------------------------------- Day view -------------------------------- */

@Composable
private fun DayScreen(date: LocalDate, onBack: () -> Unit) {
    val p = LocalPalette.current
    val version by EventStore.version
    val events = remember(version, date) { EventStore.eventsFor(date) }
    var editor by remember { mutableStateOf<EditorState?>(null) }

    val title = date.format(
        java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
    )
    val defaultHour =
        if (date == LocalDate.now()) java.time.LocalTime.now().hour.coerceIn(0, 23) else 9

    Column(Modifier.fillMaxSize().background(p.bg)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 20.dp, start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = p.accent)
            }
            Text(
                text = title,
                color = p.onBg,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { editor = EditorState(hour = defaultHour) }) {
                Icon(Icons.Filled.Add, "New event", tint = p.accent)
            }
        }

        if (events.isEmpty()) {
            EmptyDay(onCreate = { editor = EditorState(hour = defaultHour) })
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            ) {
                items(events, key = { it.id }) { ev ->
                    EventItem(ev) { editor = EditorState(existing = ev) }
                }
            }
        }
    }

    editor?.let { state ->
        EventDialog(date = date, state = state, onDismiss = { editor = null })
    }
}

@Composable
private fun EmptyDay(onCreate: () -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxSize().padding(bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.CalendarMonth,
            contentDescription = null,
            tint = p.dim,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text("No events for this day", color = p.dim, fontSize = 16.sp)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onCreate,
            colors = ButtonDefaults.buttonColors(containerColor = p.accent),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(6.dp))
            Text("New event", color = Color.White)
        }
    }
}

@Composable
private fun EventItem(ev: Event, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .background(p.eventBg, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = String.format("%02d:%02d", ev.hour, ev.minute),
            color = p.accent,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(64.dp),
        )
        Text(
            text = ev.title.ifBlank { "(untitled)" },
            color = p.onBg,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f),
        )
        if (ev.remind) {
            Icon(
                Icons.Filled.Notifications,
                contentDescription = "Reminder on",
                tint = p.dim,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/* ------------------------------- Editor ---------------------------------- */

private class EditorState(
    val existing: Event? = null,
    hour: Int = existing?.hour ?: 9,
) {
    val hour: Int = existing?.hour ?: hour
}

@Composable
private fun EventDialog(date: LocalDate, state: EditorState, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var title by remember { mutableStateOf(state.existing?.title ?: "") }
    var description by remember { mutableStateOf(state.existing?.description ?: "") }
    var hour by remember { mutableStateOf(state.hour) }
    var minute by remember { mutableStateOf(state.existing?.minute ?: 0) }
    var remind by remember { mutableStateOf(state.existing?.remind ?: true) }
    var remindBeforeMinutes by remember { mutableStateOf(state.existing?.remindBeforeMinutes ?: 60) }
    var remindMenuExpanded by remember { mutableStateOf(false) }
    
    val remindOptions = mapOf(
        0 to "At event time",
        5 to "5 min before",
        15 to "15 min before",
        30 to "30 min before",
        60 to "1 hour before",
        120 to "2 hours before",
        1440 to "1 day before"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.dialogBg,
        title = { Text(if (state.existing == null) "New item" else "Edit item", color = p.onBg) },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text("Time", color = p.dim, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NumberPickerWheel(value = hour, range = 0..23, onValueChange = { hour = it })
                    Text(" : ", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = p.onBg)
                    NumberPickerWheel(value = minute, range = 0..59, step = 5, onValueChange = { minute = it })
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Remind me", color = p.onBg, modifier = Modifier.weight(1f))
                    Switch(checked = remind, onCheckedChange = { remind = it })
                }
                if (remind) {
                    Spacer(Modifier.height(8.dp))
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { remindMenuExpanded = true }
                                .padding(vertical = 8.dp)
                        ) {
                            Text("Alert: ", color = p.dim, fontSize = 14.sp)
                            Text(
                                remindOptions[remindBeforeMinutes] ?: "$remindBeforeMinutes min before",
                                color = p.onBg,
                                fontSize = 16.sp,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End
                            )
                        }
                        DropdownMenu(
                            expanded = remindMenuExpanded,
                            onDismissRequest = { remindMenuExpanded = false }
                        ) {
                            remindOptions.forEach { (m, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        remindBeforeMinutes = m
                                        remindMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val ev = Event(
                    id = state.existing?.id ?: EventStore.nextId(),
                    epochDay = date.toEpochDay(),
                    hour = hour,
                    minute = minute,
                    title = title.trim(),
                    description = description.trim(),
                    remind = remind,
                    remindBeforeMinutes = remindBeforeMinutes,
                )
                EventStore.update(ev)
                Reminders.reapply(ctx, ev)
                Widgets.refresh(ctx)
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (state.existing != null) {
                    TextButton(onClick = {
                        Reminders.cancel(ctx, state.existing)
                        EventStore.delete(state.existing)
                        Widgets.refresh(ctx)
                        onDismiss()
                    }) {
                        Icon(Icons.Filled.Delete, "Delete", tint = p.accent)
                        Spacer(Modifier.width(4.dp))
                        Text("Delete", color = p.accent)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel", color = p.dim) }
            }
        },
    )
}

/* ------------------------------ Settings --------------------------------- */

@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    val p = LocalPalette.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val activity = ctx as? Activity
    val mondayFirst = AppSettings.firstDayMonday.value
    val showWeekday = AppSettings.showWeekday.value
    val proFeatures = remember { ProFeaturesImpl() }
    val isProUnlocked by Monetization.manager.isProUnlocked.collectAsState()
    val donationLinks = Monetization.manager.externalDonationLinks
    val scope = rememberCoroutineScope()
    
    val themeMode = AppSettings.themeMode.value
    val accentIndex = AppSettings.accentColorIndex.intValue
    var themeMenuExpanded by remember { mutableStateOf(false) }
    var colorMenuExpanded by remember { mutableStateOf(false) }
    val themeOptions = listOf("Auto", "Light", "Dark")
    val colorNames = listOf("Red", "Orange", "Yellow", "Green", "Blue", "Indigo", "Violet", "Pink")

    Column(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 20.dp, start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = p.accent)
            }
            Text(
                text = "Settings",
                color = p.onBg,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(16.dp))

        SettingRow(
            title = "Start week on Monday",
            subtitle = if (mondayFirst) "Monday first" else "Sunday first",
            checked = mondayFirst,
        ) {
            AppSettings.setFirstDayMonday(it)
            Widgets.refresh(ctx)
        }
        HorizontalDivider(color = p.gridLine, thickness = 1.dp)
        SettingRow(
            title = "Show weekday labels",
            subtitle = "The S M T W… row under a month",
            checked = showWeekday,
        ) {
            AppSettings.setShowWeekday(it)
            Widgets.refresh(ctx)
        }
        HorizontalDivider(color = p.gridLine, thickness = 1.dp)

        if (isProUnlocked) {
            Box {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { themeMenuExpanded = true }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Theme Mode", color = p.onBg, fontSize = 16.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(themeMode, color = p.dim, fontSize = 13.sp)
                    }
                }
                DropdownMenu(expanded = themeMenuExpanded, onDismissRequest = { themeMenuExpanded = false }) {
                    themeOptions.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode) },
                            onClick = {
                                AppSettings.setThemeMode(mode)
                                Widgets.refresh(ctx)
                                themeMenuExpanded = false
                            }
                        )
                    }
                }
            }
            HorizontalDivider(color = p.gridLine, thickness = 1.dp)

            Box {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { colorMenuExpanded = true }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Accent Color", color = p.onBg, fontSize = 16.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(colorNames.getOrElse(accentIndex) { "Red" }, color = p.dim, fontSize = 13.sp)
                    }
                }
                DropdownMenu(expanded = colorMenuExpanded, onDismissRequest = { colorMenuExpanded = false }) {
                    colorNames.forEachIndexed { index, name ->
                        DropdownMenuItem(
                            text = { Text(name, color = RainbowColors[index]) },
                            onClick = {
                                AppSettings.setAccentColorIndex(index)
                                Widgets.refresh(ctx)
                                colorMenuExpanded = false
                            }
                        )
                    }
                }
            }
            HorizontalDivider(color = p.gridLine, thickness = 1.dp)
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        activity?.let {
                            Monetization.manager.triggerUpgradeOrSupport(it)
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Theme & Colors (Pro)",
                        color = p.onBg,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Tap to unlock Pro features",
                        color = p.dim,
                        fontSize = 13.sp,
                    )
                }
            }
            HorizontalDivider(color = p.gridLine, thickness = 1.dp)
        }

        if (isProUnlocked) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { scope.launch { proFeatures.syncEvents(ctx) } }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Sync with Device Calendars", color = p.onBg, fontSize = 16.sp)
                    Spacer(Modifier.height(2.dp))
                    Text("Syncs Google, Outlook, iCloud, CalDAV, etc.", color = p.dim, fontSize = 13.sp)
                }
            }
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        activity?.let {
                            Monetization.manager.triggerUpgradeOrSupport(it)
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Sync with Device Calendars (Pro)",
                        color = p.onBg,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Tap to unlock Pro features",
                        color = p.dim,
                        fontSize = 13.sp,
                    )
                }
            }
        }
        HorizontalDivider(color = p.gridLine, thickness = 1.dp)

        if (!isProUnlocked) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        activity?.let {
                            Monetization.manager.triggerUpgradeOrSupport(it)
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Upgrade to Pro",
                        color = p.accent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Unlock custom themes, calendar sync, widgets",
                        color = p.dim,
                        fontSize = 13.sp,
                    )
                }
            }
            HorizontalDivider(color = p.gridLine, thickness = 1.dp)
        }

        if (donationLinks.isNotEmpty()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        activity?.let {
                            Monetization.manager.triggerUpgradeOrSupport(it)
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Support Development / Donate",
                        color = p.accent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Support this free open-source calendar",
                        color = p.dim,
                        fontSize = 13.sp,
                    )
                }
            }
            HorizontalDivider(color = p.gridLine, thickness = 1.dp)
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = p.onBg, fontSize = 16.sp)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = p.dim, fontSize = 13.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun Stepper(label: String, onStep: (Int) -> Unit) {
    val p = LocalPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.background(p.stepperBg, RoundedCornerShape(8.dp)),
    ) {
        TextButton(onClick = { onStep(-1) }) { Text("–", color = p.onBg, fontSize = 18.sp) }
        Text(label, color = p.onBg, modifier = Modifier.width(48.dp), textAlign = TextAlign.Center)
        TextButton(onClick = { onStep(1) }) { Text("+", color = p.onBg, fontSize = 18.sp) }
    }
}

@Composable
private fun NumberPickerWheel(
    value: Int,
    range: IntRange,
    step: Int = 1,
    onValueChange: (Int) -> Unit
) {
    AndroidView(
        modifier = Modifier.width(64.dp),
        factory = { context ->
            NumberPicker(context).apply {
                val valuesList = range.filter { it % step == 0 }
                minValue = 0
                maxValue = valuesList.size - 1
                val displayStrings = valuesList.map { String.format("%02d", it) }.toTypedArray()
                displayedValues = displayStrings
                this.value = valuesList.indexOf(value).coerceAtLeast(0)
                wrapSelectorWheel = true
                setOnValueChangedListener { _, _, newVal ->
                    onValueChange(valuesList[newVal])
                }
            }
        },
        update = { picker ->
            val valuesList = range.filter { it % step == 0 }
            picker.value = valuesList.indexOf(value).coerceAtLeast(0)
        }
    )
}

