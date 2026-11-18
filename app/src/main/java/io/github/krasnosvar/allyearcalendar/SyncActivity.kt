package io.github.krasnosvar.allyearcalendar

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.time.Instant
import java.time.ZoneId

data class CalendarInfo(val id: Long, val name: String, val account: String, val accountType: String)

/** Human-readable info about a calendar service group */
data class CalendarService(
    val serviceLabel: String,    // "Google Calendar", "Outlook / Exchange", etc.
    val accountEmail: String,
    val iconColor: Color,
    val calendars: List<CalendarInfo>
)

class SyncActivity : ComponentActivity() {
    private val PERM_REQ = 100
    private var calendars = mutableStateListOf<CalendarInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CALENDAR), PERM_REQ)
        } else {
            loadCalendars()
        }

        setContent {
            var selectedIds by remember { mutableStateOf(setOf<Long>()) }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF8F9FA)) {
                    Column(Modifier.fillMaxSize()) {
                        // Header
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        ) {
                            Column {
                                Text(
                                    "Sync Calendars",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = Color(0xFF1A1A2E)
                                )
                                Text(
                                    "Choose calendars to import events from",
                                    fontSize = 14.sp,
                                    color = Color(0xFF888888),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFFEEEEEE))

                        if (calendars.isEmpty()) {
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            val services = buildServices(calendars)
                            val expandedStates = remember { mutableStateMapOf<String, Boolean>().apply {
                                services.forEach { put(it.accountEmail, true) }
                            }}

                            LazyColumn(
                                Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                services.forEach { service ->
                                    val expanded = expandedStates[service.accountEmail] ?: true
                                    val allSelected = service.calendars.all { selectedIds.contains(it.id) }
                                    val someSelected = service.calendars.any { selectedIds.contains(it.id) }

                                    item {
                                        // Service header card
                                        Card(
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color.White),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                        ) {
                                            Row(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .clickable { expandedStates[service.accountEmail] = !expanded }
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Service color badge
                                                Box(
                                                    Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(service.iconColor),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = service.serviceLabel.first().toString(),
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 18.sp
                                                    )
                                                }

                                                Spacer(Modifier.width(14.dp))

                                                Column(Modifier.weight(1f)) {
                                                    Text(
                                                        service.serviceLabel,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 16.sp,
                                                        color = Color(0xFF1A1A2E)
                                                    )
                                                    Text(
                                                        service.accountEmail,
                                                        fontSize = 13.sp,
                                                        color = Color(0xFF888888)
                                                    )
                                                }

                                                // "Select all" checkbox for this service
                                                TriStateCheckbox(
                                                    state = when {
                                                        allSelected -> ToggleableState.On
                                                        someSelected -> ToggleableState.Indeterminate
                                                        else -> ToggleableState.Off
                                                    },
                                                    onClick = {
                                                        selectedIds = if (allSelected) {
                                                            selectedIds - service.calendars.map { it.id }.toSet()
                                                        } else {
                                                            selectedIds + service.calendars.map { it.id }.toSet()
                                                        }
                                                    }
                                                )

                                                Icon(
                                                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                    contentDescription = null,
                                                    tint = Color(0xFF888888)
                                                )
                                            }

                                            // Individual calendar list (collapsible)
                                            AnimatedVisibility(visible = expanded) {
                                                Column(Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                                                    HorizontalDivider(
                                                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        color = Color(0xFFEEEEEE)
                                                    )
                                                    service.calendars.forEach { cal ->
                                                        val isSelected = selectedIds.contains(cal.id)
                                                        Row(
                                                            Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .clickable {
                                                                    selectedIds = if (isSelected)
                                                                        selectedIds - cal.id
                                                                    else
                                                                        selectedIds + cal.id
                                                                }
                                                                .padding(horizontal = 8.dp, vertical = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            // Small color dot
                                                            Box(
                                                                Modifier
                                                                    .size(10.dp)
                                                                    .clip(CircleShape)
                                                                    .background(service.iconColor.copy(alpha = 0.6f))
                                                            )
                                                            Spacer(Modifier.width(12.dp))
                                                            Text(
                                                                cal.name,
                                                                Modifier.weight(1f),
                                                                fontSize = 15.sp,
                                                                color = Color(0xFF333333)
                                                            )
                                                            Checkbox(
                                                                checked = isSelected,
                                                                onCheckedChange = { checked ->
                                                                    selectedIds = if (checked)
                                                                        selectedIds + cal.id
                                                                    else
                                                                        selectedIds - cal.id
                                                                },
                                                                colors = CheckboxDefaults.colors(
                                                                    checkedColor = service.iconColor
                                                                )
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

                        // Bottom action bar
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectedIds.isNotEmpty()) {
                                Text(
                                    "${selectedIds.size} calendar${if (selectedIds.size > 1) "s" else ""} selected",
                                    color = Color(0xFF888888),
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                            OutlinedButton(onClick = { finish() }) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = { performSync(selectedIds) },
                                enabled = selectedIds.isNotEmpty()
                            ) {
                                Text("Sync")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun buildServices(cals: List<CalendarInfo>): List<CalendarService> {
        val serviceColors = listOf(
            Color(0xFF4285F4), // Google Blue
            Color(0xFF0072C6), // Outlook Blue
            Color(0xFF00A1F1), // Microsoft Blue
            Color(0xFF34A853), // Green
            Color(0xFFFF6D00), // Orange
            Color(0xFF9C27B0), // Purple
            Color(0xFF607D8B), // Blue Grey
        )
        var colorIndex = 0
        return cals.groupBy { it.account }.map { (account, calList) ->
            val typeStr = calList.first().accountType.lowercase()
            val serviceLabel = when {
                typeStr.contains("google") -> "Google Calendar"
                typeStr.contains("exchange") || typeStr.contains("eas") -> "Outlook / Exchange"
                typeStr.contains("icloud") || typeStr.contains("apple") -> "iCloud Calendar"
                typeStr.contains("caldav") -> "CalDAV Calendar"
                typeStr.contains("local") || account.isBlank() -> "On This Device"
                else -> "Calendar ($account)"
            }
            val color = if (typeStr.contains("google")) Color(0xFF4285F4)
                else if (typeStr.contains("exchange") || typeStr.contains("eas")) Color(0xFF0072C6)
                else if (typeStr.contains("local") || account.isBlank()) Color(0xFF607D8B)
                else serviceColors[colorIndex++ % serviceColors.size]

            CalendarService(
                serviceLabel = serviceLabel,
                accountEmail = account.ifBlank { "Local storage" },
                iconColor = color,
                calendars = calList
            )
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERM_REQ && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadCalendars()
        } else {
            Toast.makeText(this, "Calendar permission denied", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadCalendars() {
        calendars.clear()
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE
        )
        contentResolver.query(CalendarContract.Calendars.CONTENT_URI, projection, null, null, null)?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = it.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            val accIdx = it.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
            val typeIdx = it.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)
            while (it.moveToNext()) {
                calendars.add(
                    CalendarInfo(
                        id = it.getLong(idIdx),
                        name = it.getString(nameIdx) ?: "Unknown",
                        account = it.getString(accIdx) ?: "",
                        accountType = it.getString(typeIdx) ?: ""
                    )
                )
            }
        }
    }

    private fun performSync(selectedIds: Set<Long>) {
        if (selectedIds.isEmpty()) return
        Toast.makeText(this, "Syncing...", Toast.LENGTH_SHORT).show()
        Thread {
            try {
                val now = System.currentTimeMillis()
                val startTime = now - 30L * 24 * 60 * 60 * 1000
                val endTime = now + 365L * 24 * 60 * 60 * 1000

                val projection = arrayOf(
                    CalendarContract.Events._ID,
                    CalendarContract.Events.TITLE,
                    CalendarContract.Events.DESCRIPTION,
                    CalendarContract.Events.DTSTART,
                    CalendarContract.Events.HAS_ALARM,
                    CalendarContract.Events.CALENDAR_ID
                )

                val idPlaceholders = selectedIds.joinToString(",") { "?" }
                val selection = "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} <= ? AND ${CalendarContract.Events.CALENDAR_ID} IN ($idPlaceholders)"
                val selectionArgs = mutableListOf(startTime.toString(), endTime.toString())
                selectedIds.forEach { selectionArgs.add(it.toString()) }

                var syncedCount = 0
                contentResolver.query(CalendarContract.Events.CONTENT_URI, projection, selection, selectionArgs.toTypedArray(), null)?.use {
                    val idIdx = it.getColumnIndex(CalendarContract.Events._ID)
                    val titleIdx = it.getColumnIndex(CalendarContract.Events.TITLE)
                    val descIdx = it.getColumnIndex(CalendarContract.Events.DESCRIPTION)
                    val dtstartIdx = it.getColumnIndex(CalendarContract.Events.DTSTART)
                    val alarmIdx = it.getColumnIndex(CalendarContract.Events.HAS_ALARM)
                    val calIdIdx = it.getColumnIndex(CalendarContract.Events.CALENDAR_ID)
                    while (it.moveToNext()) {
                        val calId = it.getLong(calIdIdx)
                        val externalId = "${calId}_${it.getString(idIdx)}"
                        val dtstart = it.getLong(dtstartIdx)
                        val zdt = Instant.ofEpochMilli(dtstart).atZone(ZoneId.systemDefault())
                        val event = Event(
                            id = EventStore.nextId(),
                            epochDay = zdt.toLocalDate().toEpochDay(),
                            hour = zdt.hour,
                            minute = zdt.minute,
                            title = it.getString(titleIdx) ?: "Event",
                            description = it.getString(descIdx) ?: "",
                            remind = it.getInt(alarmIdx) > 0,
                            remindBeforeMinutes = 60,
                            externalId = externalId
                        )
                        EventStore.addOrUpdateExternal(event)
                        syncedCount++
                    }
                }

                runOnUiThread {
                    Toast.makeText(this, "✓ Synced $syncedCount events", Toast.LENGTH_SHORT).show()
                    Widgets.refresh(this)
                    finish()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Sync failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }.start()
    }
}
