package com.first_hour.expense_track.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import com.first_hour.expense_track.data.ExpenseTransaction
import com.first_hour.expense_track.data.Friend
import com.first_hour.expense_track.data.TransactionType
import com.first_hour.expense_track.viewmodel.AppUiState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun DashboardScreen(
    state: AppUiState,
    onAddTransaction: (ExpenseTransaction) -> Unit,
    onOpenGraph: (String) -> Unit,
) {
    var period by remember { mutableStateOf(Period.DAY) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showPicker by remember { mutableStateOf(false) }
    val totals by remember(state.transactions, period, selectedDate) {
        mutableStateOf(calculateTotals(state.transactions, period, selectedDate))
    }
    var showDialog by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val recentItems = remember(state.transactions) {
        state.transactions.take(20).map { txn ->
            UiTxn(
                id = txn.id.ifBlank { "${txn.createdAt}-${txn.amount}" },
                title = "${txn.purpose} - Rs ${formatAmount(txn.amount)}",
                subtitle = "${txn.type}${txn.friendName?.let { " - $it" } ?: ""} - ${dateFormatter.format(Date(txn.createdAt))}"
            )
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Dashboard",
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
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        NeonStatCard(
                            label = "Expenses (${period.label})",
                            value = "Rs ${totals.totalExpense}",
                            accent = Color(0xFF7C4DFF),
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenGraph("expense") }
                        )
                        NeonStatCard(
                            label = "Lent Pending",
                            value = "Rs ${totals.totalLentPending}",
                            accent = Color(0xFF00E5FF),
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenGraph("lending") }
                        )
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Recent",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFB7C2FF)
                    )
                }
                items(recentItems, key = { it.id }) { txn ->
                    TransactionRow(title = txn.title, subtitle = txn.subtitle)
                }
            }
        }
    }

    if (showDialog) {
        ManualEntryDialog(
            friends = state.friends,
            onDismiss = { showDialog = false },
            onSave = { transaction ->
                onAddTransaction(transaction)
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

private data class Totals(
    val totalExpense: String,
    val totalLentPending: String,
)

private fun calculateTotals(transactions: List<ExpenseTransaction>, period: Period, selectedDate: LocalDate): Totals {
    val startMillis = periodStartMillis(period, selectedDate)
    val endMillis = periodEndMillis(period, selectedDate)
    val expense = transactions
        .filter { it.type == TransactionType.EXPENSE && it.createdAt in startMillis until endMillis }
        .sumOf { it.amount }

    val lentPending = transactions
        .filter { it.type == TransactionType.LEND }
        .sumOf { (it.amount - it.paidAmount).coerceAtLeast(0.0) }
    return Totals(
        totalExpense = formatAmount(expense),
        totalLentPending = formatAmount(lentPending),
    )
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Text(text = value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun NeonStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF121A2E))
            .border(1.dp, accent.copy(alpha = 0.5f), shape)
            .let { base ->
                if (onClick != null) base.clickable(onClick = onClick) else base
            }
            .padding(14.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF9AA6E8))
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = Color(0xFFEFF2FF))
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .height(4.dp)
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent,
                            Color.Transparent
                        )
                    ),
                    RoundedCornerShape(50)
                )
        )
    }
}

@Composable
private fun TransactionRow(title: String, subtitle: String) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF10172B))
            .border(1.dp, Color(0xFF233055), shape)
            .padding(12.dp)
    ) {
        Text(text = title, color = Color(0xFFE6EBFF))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF8B98C9)
        )
    }
}

private fun formatAmount(value: Double): String = String.format(Locale.getDefault(), "%.2f", value)

private data class UiTxn(
    val id: String,
    val title: String,
    val subtitle: String,
)

@Composable
private fun NeonCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF121A2E))
            .border(1.dp, Color(0xFF2B3A63), shape)
    ) {
        content()
    }
}


private enum class Period(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year"),
}

@Composable
private fun PeriodToggle(
    selected: Period,
    onSelected: (Period) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Period.values().forEach { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelected(period) },
                label = { Text(period.label) }
            )
        }
    }
}

private fun periodStartMillis(period: Period, selectedDate: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val start = when (period) {
        Period.DAY -> selectedDate.atStartOfDay()
        Period.WEEK -> {
            val today = selectedDate
            val startOfWeek = today.with(DayOfWeek.MONDAY)
            startOfWeek.atStartOfDay()
        }
        Period.MONTH -> selectedDate.withDayOfMonth(1).atStartOfDay()
        Period.YEAR -> selectedDate.withDayOfYear(1).atStartOfDay()
    }
    return start.atZone(zone).toInstant().toEpochMilli()
}

private fun periodEndMillis(period: Period, selectedDate: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val end = when (period) {
        Period.DAY -> selectedDate.plusDays(1).atStartOfDay()
        Period.WEEK -> selectedDate.with(DayOfWeek.MONDAY).plusWeeks(1).atStartOfDay()
        Period.MONTH -> selectedDate.withDayOfMonth(1).plusMonths(1).atStartOfDay()
        Period.YEAR -> selectedDate.withDayOfYear(1).plusYears(1).atStartOfDay()
    }
    return end.atZone(zone).toInstant().toEpochMilli()
}


@Composable
private fun PeriodDatePickerRow(
    period: Period,
    selectedDate: LocalDate,
    onPick: () -> Unit,
) {
    val label = when (period) {
        Period.DAY -> "Pick Day"
        Period.WEEK -> "Pick Week"
        Period.MONTH -> "Pick Month"
        Period.YEAR -> "Pick Year"
    }
    val dateLabel = when (period) {
        Period.DAY -> selectedDate.toString()
        Period.WEEK -> "Week of ${selectedDate.with(DayOfWeek.MONDAY)}"
        Period.MONTH -> "${selectedDate.month} ${selectedDate.year}"
        Period.YEAR -> "${selectedDate.year}"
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

@Composable
private fun ManualEntryDialog(
    friends: List<Friend>,
    onDismiss: () -> Unit,
    onSave: (ExpenseTransaction) -> Unit,
) {
    var amount by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedFriendId by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = { Text("Purpose") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    RadioButton(
                        selected = type == TransactionType.EXPENSE,
                        onClick = { type = TransactionType.EXPENSE }
                    )
                    Text("Expense")
                    Spacer(modifier = Modifier.width(12.dp))
                    RadioButton(
                        selected = type == TransactionType.LEND,
                        onClick = { type = TransactionType.LEND }
                    )
                    Text("Lend")
                    Spacer(modifier = Modifier.width(12.dp))
                    RadioButton(
                        selected = type == TransactionType.RECEIVE,
                        onClick = { type = TransactionType.RECEIVE }
                    )
                    Text("Received")
                }

                if (type != TransactionType.EXPENSE) {
                    FriendDropdown(
                        friends = friends,
                        selectedFriendId = selectedFriendId,
                        onSelected = { selectedFriendId = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val value = amount.toDoubleOrNull() ?: 0.0
                val friend = friends.firstOrNull { it.id == selectedFriendId }
                if (value > 0 && (type == TransactionType.EXPENSE || friend != null)) {
                    onSave(
                        ExpenseTransaction(
                            amount = value,
                            type = type,
                            purpose = if (purpose.isBlank()) "Manual Entry" else purpose,
                            friendId = if (type == TransactionType.EXPENSE) null else friend?.id,
                            friendName = friend?.name,
                            createdAt = System.currentTimeMillis(),
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun FriendDropdown(
    friends: List<Friend>,
    selectedFriendId: String?,
    onSelected: (String?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = friends.firstOrNull { it.id == selectedFriendId }?.name ?: "Select Friend"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Friend") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            friends.forEach { friend ->
                DropdownMenuItem(
                    text = { Text(friend.name) },
                    onClick = {
                        onSelected(friend.id)
                        expanded = false
                    }
                )
            }
        }
    }
}
