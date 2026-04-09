package com.first_hour.expense_track.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import com.first_hour.expense_track.data.ExpenseTransaction
import com.first_hour.expense_track.data.TransactionStatus
import com.first_hour.expense_track.data.TransactionType
import com.first_hour.expense_track.viewmodel.AppUiState
import java.util.Locale
import java.time.LocalDate
import java.time.ZoneId
import java.time.Instant

@Composable
fun FriendDetailScreen(
    state: AppUiState,
    friendId: String,
    onAddReceived: (Double, String) -> Unit,
) {
    val friend = state.friends.firstOrNull { it.id == friendId }
    var period by remember { mutableStateOf(FriendPeriod.MONTH) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showPicker by remember { mutableStateOf(false) }
    val allFriendTransactions = state.transactions.filter { it.friendId == friendId }
    val startMillis = friendPeriodStartMillis(period, selectedDate)
    val endMillis = friendPeriodEndMillis(period, selectedDate)
    val filteredTransactions = allFriendTransactions
        .filter { it.createdAt in startMillis until endMillis }
    val lendingSummary = buildLendingSummary(filteredTransactions)

    var showReceivedDialog by remember { mutableStateOf(false) }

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
    ) {
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = friend?.name ?: "Friend",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFE4E7FF),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = friend?.phone ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8B98C9)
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
                NeonCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Total Lent (${period.label}): Rs ${formatAmount(lendingSummary.totalLent)}", color = Color(0xFFE6EBFF))
                        Text(text = "Received (${period.label}): Rs ${formatAmount(lendingSummary.totalReceived)}", color = Color(0xFF8B98C9))
                        Text(text = "Pending (${period.label}): Rs ${formatAmount(lendingSummary.pendingAmount)}", color = Color(0xFFFF6B6B))
                    }
                }
            }
            item {
                NeonCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "Recovery", style = MaterialTheme.typography.titleMedium, color = Color(0xFFB7C2FF))
                        RecoveryProgress(
                            percent = lendingSummary.percentReceived,
                            totalLent = lendingSummary.totalLent,
                            totalReceived = lendingSummary.totalReceived,
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { showReceivedDialog = true }) {
                        Text("Mark Received")
                    }
                }
            }
            items(filteredTransactions, key = { it.id }) { txn ->
                TransactionRow(txn = txn)
            }
        }
    }

    if (showReceivedDialog) {
        ReceivedDialog(
            onDismiss = { showReceivedDialog = false },
            onSave = { amount, purpose ->
                onAddReceived(amount, purpose)
                showReceivedDialog = false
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
private fun TransactionRow(txn: ExpenseTransaction) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF10172B))
            .border(1.dp, Color(0xFF233055), shape)
            .padding(12.dp)
    ) {
        Text(text = "${txn.purpose} - Rs ${formatAmount(txn.amount)}", color = Color(0xFFE6EBFF))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = txn.type,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8B98C9)
            )
            if (txn.type == TransactionType.LEND) {
                val statusText = when (txn.status) {
                    TransactionStatus.PAID -> "PAID"
                    TransactionStatus.PARTIAL -> "PARTIAL"
                    else -> "PENDING"
                }
                val statusColor = when (txn.status) {
                    TransactionStatus.PAID -> Color(0xFF4CAF50)
                    TransactionStatus.PARTIAL -> Color(0xFFFFC107)
                    else -> Color(0xFFFF5252)
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor
                )
            }
        }
    }
}

@Composable
private fun ReceivedDialog(
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit,
) {
    var amount by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("Received") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val value = amount.toDoubleOrNull() ?: 0.0
                if (value > 0) onSave(value, purpose)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatAmount(value: Double): String = String.format(Locale.getDefault(), "%.2f", value)

@Composable
private fun RecoveryProgress(
    percent: Double,
    totalLent: Double,
    totalReceived: Double,
) {
    val clamped = percent.coerceIn(0.0, 100.0)
    val progress = (clamped / 100.0).toFloat()
    val color = when {
        clamped <= 0.0 -> MaterialTheme.colorScheme.error
        clamped >= 100.0 -> Color(0xFF2E7D32)
        else -> Color(0xFF2E7D32)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .height(96.dp)
                .width(96.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = progress,
                color = color,
                strokeWidth = 8.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = "${formatAmount(clamped)}%", color = Color(0xFFE6EBFF))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "Lent: Rs ${formatAmount(totalLent)}", color = Color(0xFF9AA6E8))
            Text(text = "Received: Rs ${formatAmount(totalReceived)}", color = Color(0xFF9AA6E8))
        }
    }
}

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

private data class LendingSummary(
    val totalLent: Double,
    val totalReceived: Double,
    val pendingAmount: Double,
    val percentReceived: Double,
)

private fun buildLendingSummary(transactions: List<ExpenseTransaction>): LendingSummary {
    val lends = transactions.filter { it.type == TransactionType.LEND }.sortedBy { it.createdAt }

    val totalLent = lends.sumOf { it.amount }
    val totalReceived = lends.sumOf { it.paidAmount }
    val pendingAmount = lends.sumOf { (it.amount - it.paidAmount).coerceAtLeast(0.0) }
    val percentReceived = if (totalLent <= 0.0) 0.0 else (totalReceived / totalLent) * 100.0

    return LendingSummary(
        totalLent = totalLent,
        totalReceived = totalReceived,
        pendingAmount = pendingAmount,
        percentReceived = percentReceived,
    )
}

private enum class FriendPeriod(val label: String) {
    DAY("Day"),
    MONTH("Month"),
    YEAR("Year"),
}

@Composable
private fun PeriodToggle(
    selected: FriendPeriod,
    onSelected: (FriendPeriod) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FriendPeriod.values().forEach { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelected(period) },
                label = { Text(period.label) }
            )
        }
    }
}

private fun friendPeriodStartMillis(period: FriendPeriod, selectedDate: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val start = when (period) {
        FriendPeriod.DAY -> selectedDate.atStartOfDay()
        FriendPeriod.MONTH -> selectedDate.withDayOfMonth(1).atStartOfDay()
        FriendPeriod.YEAR -> selectedDate.withDayOfYear(1).atStartOfDay()
    }
    return start.atZone(zone).toInstant().toEpochMilli()
}

private fun friendPeriodEndMillis(period: FriendPeriod, selectedDate: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val end = when (period) {
        FriendPeriod.DAY -> selectedDate.plusDays(1).atStartOfDay()
        FriendPeriod.MONTH -> selectedDate.withDayOfMonth(1).plusMonths(1).atStartOfDay()
        FriendPeriod.YEAR -> selectedDate.withDayOfYear(1).plusYears(1).atStartOfDay()
    }
    return end.atZone(zone).toInstant().toEpochMilli()
}

@Composable
private fun PeriodDatePickerRow(
    period: FriendPeriod,
    selectedDate: LocalDate,
    onPick: () -> Unit,
) {
    val label = when (period) {
        FriendPeriod.DAY -> "Pick Day"
        FriendPeriod.MONTH -> "Pick Month"
        FriendPeriod.YEAR -> "Pick Year"
    }
    val dateLabel = when (period) {
        FriendPeriod.DAY -> selectedDate.toString()
        FriendPeriod.MONTH -> "${selectedDate.month} ${selectedDate.year}"
        FriendPeriod.YEAR -> "${selectedDate.year}"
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
