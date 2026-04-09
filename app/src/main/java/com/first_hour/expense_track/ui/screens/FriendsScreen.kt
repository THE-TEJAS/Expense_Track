package com.first_hour.expense_track.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.first_hour.expense_track.data.TransactionType
import com.first_hour.expense_track.viewmodel.AppUiState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import java.util.Locale
import java.time.LocalDate
import java.time.ZoneId
import java.time.Instant
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

@Composable
fun FriendsScreen(
    state: AppUiState,
    onAddFriend: (String, String) -> Unit,
    onSelectFriend: (String) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    var period by remember { mutableStateOf(FriendsPeriod.DAY) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showPicker by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.PersonAdd, contentDescription = null)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0F1E),
                            Color(0xFF0B1228),
                            Color(0xFF0F0F1A)
                        )
                    )
                )
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Friends",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFE4E7FF),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                item {
                    PeriodToggle(
                        selected = period,
                        onSelected = { period = it }
                    )
                }
                item {
                    PeriodDatePickerRow(
                        period = period,
                        selectedDate = selectedDate,
                        onPick = { showPicker = true }
                    )
                }
                items(state.friends, key = { it.id }) { friend ->
                    val startMillis = friendsPeriodStartMillis(period, selectedDate)
                    val endMillis = friendsPeriodEndMillis(period, selectedDate)
                    val balance = state.transactions
                        .filter { it.friendId == friend.id && it.createdAt in startMillis until endMillis }
                        .let { txns ->
                            txns.filter { it.type == TransactionType.LEND }
                                .sumOf { (it.amount - it.paidAmount).coerceAtLeast(0.0) }
                        }
                    FriendRow(
                        name = friend.name,
                        phone = friend.phone,
                        balance = balance,
                        onClick = { onSelectFriend(friend.id) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        AddFriendDialog(
            onDismiss = { showDialog = false },
            onSave = { name, phone ->
                onAddFriend(name, phone)
                showDialog = false
            }
        )
    }

    if (showPicker) {
        PeriodDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showPicker = false },
            onConfirm = {
                selectedDate = it
                showPicker = false
            }
        )
    }
}

@Composable
private fun FriendRow(
    name: String,
    phone: String,
    balance: Double,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF10172B))
            .border(1.dp, Color(0xFF2B3A63), shape)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(text = name, style = MaterialTheme.typography.titleMedium, color = Color(0xFFE6EBFF))
        Text(text = phone, style = MaterialTheme.typography.bodySmall, color = Color(0xFF8B98C9))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (balance > 0) "Pending Rs ${formatAmount(balance)}" else "Settled",
            style = MaterialTheme.typography.bodyMedium,
            color = if (balance > 0) Color(0xFFFF6B6B) else Color(0xFF4CAF50)
        )
    }
}

@Composable
private fun AddFriendDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Friend") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, phone) }, enabled = name.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatAmount(value: Double): String = String.format(Locale.getDefault(), "%.2f", value)

private enum class FriendsPeriod(val label: String) {
    DAY("Day"),
    MONTH("Month"),
    YEAR("Year"),
}

@Composable
private fun PeriodToggle(
    selected: FriendsPeriod,
    onSelected: (FriendsPeriod) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FriendsPeriod.values().forEach { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelected(period) },
                label = { Text(period.label) }
            )
        }
    }
}

private fun friendsPeriodStartMillis(period: FriendsPeriod, selectedDate: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val start = when (period) {
        FriendsPeriod.DAY -> selectedDate.atStartOfDay()
        FriendsPeriod.MONTH -> selectedDate.withDayOfMonth(1).atStartOfDay()
        FriendsPeriod.YEAR -> selectedDate.withDayOfYear(1).atStartOfDay()
    }
    return start.atZone(zone).toInstant().toEpochMilli()
}

private fun friendsPeriodEndMillis(period: FriendsPeriod, selectedDate: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val end = when (period) {
        FriendsPeriod.DAY -> selectedDate.plusDays(1).atStartOfDay()
        FriendsPeriod.MONTH -> selectedDate.withDayOfMonth(1).plusMonths(1).atStartOfDay()
        FriendsPeriod.YEAR -> selectedDate.withDayOfYear(1).plusYears(1).atStartOfDay()
    }
    return end.atZone(zone).toInstant().toEpochMilli()
}

@Composable
private fun PeriodDatePickerRow(
    period: FriendsPeriod,
    selectedDate: LocalDate,
    onPick: () -> Unit,
) {
    val label = when (period) {
        FriendsPeriod.DAY -> "Pick Day"
        FriendsPeriod.MONTH -> "Pick Month"
        FriendsPeriod.YEAR -> "Pick Year"
    }
    val dateLabel = when (period) {
        FriendsPeriod.DAY -> selectedDate.toString()
        FriendsPeriod.MONTH -> "${selectedDate.month} ${selectedDate.year}"
        FriendsPeriod.YEAR -> "${selectedDate.year}"
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        Text(text = dateLabel, style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onPick) { Text(label) }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PeriodDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
) {
    val zone = ZoneId.systemDefault()
    val initialMillis = initialDate.atStartOfDay(zone).toInstant().toEpochMilli()
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = state.selectedDateMillis ?: initialMillis
                val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
                onConfirm(date)
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = state)
    }
}
