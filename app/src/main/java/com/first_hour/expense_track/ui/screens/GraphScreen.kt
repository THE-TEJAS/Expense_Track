package com.first_hour.expense_track.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.first_hour.expense_track.data.ExpenseTransaction
import com.first_hour.expense_track.data.TransactionType
import com.first_hour.expense_track.viewmodel.AppUiState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun GraphScreen(
    state: AppUiState,
    graphType: String,
) {
    val type = if (graphType.lowercase() == "lending") GraphType.LENDING else GraphType.EXPENSE
    var period by remember { mutableStateOf(GraphPeriod.MONTH) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showPicker by remember { mutableStateOf(false) }

    val data = remember(state.transactions, type, period, selectedDate) {
        buildChartData(state.transactions, type, period, selectedDate)
    }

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
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = "${type.label} Graph",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFFE4E7FF),
                fontWeight = FontWeight.SemiBold
            )
            GraphPeriodToggle(
                selected = period,
                onSelected = { period = it }
            )
            PeriodDatePickerRow(
                period = period,
                selectedDate = selectedDate,
                onPick = { showPicker = true }
            )
            NeonCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${type.label} (${period.label})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFB7C2FF)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (period == GraphPeriod.DAY) {
                        SingleBar(value = data.firstOrNull()?.value ?: 0.0, accent = type.accent)
                    } else {
                        LineChart(
                            data = data,
                            accent = type.accent,
                            period = period
                        )
                    }
                }
            }
        }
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

private enum class GraphType(val label: String, val accent: Color) {
    EXPENSE("Expense", Color(0xFF7C4DFF)),
    LENDING("Lending", Color(0xFF00E5FF)),
}

private enum class GraphPeriod(val label: String) {
    DAY("Day"),
    MONTH("Month"),
    YEAR("Year"),
}

@Composable
private fun GraphPeriodToggle(
    selected: GraphPeriod,
    onSelected: (GraphPeriod) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GraphPeriod.values().forEach { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelected(period) },
                label = { Text(period.label) }
            )
        }
    }
}

@Composable
private fun PeriodDatePickerRow(
    period: GraphPeriod,
    selectedDate: LocalDate,
    onPick: () -> Unit,
) {
    val label = when (period) {
        GraphPeriod.DAY -> "Pick Day"
        GraphPeriod.MONTH -> "Pick Month"
        GraphPeriod.YEAR -> "Pick Year"
    }
    val dateLabel = when (period) {
        GraphPeriod.DAY -> selectedDate.toString()
        GraphPeriod.MONTH -> "${selectedDate.month} ${selectedDate.year}"
        GraphPeriod.YEAR -> "${selectedDate.year}"
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        Text(text = dateLabel, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF8B98C9))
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

private data class ChartPoint(
    val label: String,
    val value: Double,
)

private fun buildChartData(
    transactions: List<ExpenseTransaction>,
    type: GraphType,
    period: GraphPeriod,
    selectedDate: LocalDate,
): List<ChartPoint> {
    val zone = ZoneId.systemDefault()
    return when (period) {
        GraphPeriod.DAY -> {
            val sum = transactions.filter { txn ->
                val date = Instant.ofEpochMilli(txn.createdAt).atZone(zone).toLocalDate()
                date == selectedDate && matchesType(txn, type)
            }.sumOf { chartAmount(it, type) }
            listOf(ChartPoint(selectedDate.dayOfMonth.toString(), sum))
        }
        GraphPeriod.MONTH -> {
            val days = selectedDate.lengthOfMonth()
            (1..days).map { day ->
                val sum = transactions.filter { txn ->
                    val date = Instant.ofEpochMilli(txn.createdAt).atZone(zone).toLocalDate()
                    date.year == selectedDate.year &&
                        date.month == selectedDate.month &&
                        date.dayOfMonth == day &&
                        matchesType(txn, type)
                }.sumOf { chartAmount(it, type) }
                ChartPoint(day.toString(), sum)
            }
        }
        GraphPeriod.YEAR -> {
            (1..12).map { month ->
                val sum = transactions.filter { txn ->
                    val date = Instant.ofEpochMilli(txn.createdAt).atZone(zone).toLocalDate()
                    date.year == selectedDate.year &&
                        date.monthValue == month &&
                        matchesType(txn, type)
                }.sumOf { chartAmount(it, type) }
                ChartPoint(month.toString(), sum)
            }
        }
    }
}

private fun matchesType(txn: ExpenseTransaction, type: GraphType): Boolean {
    return when (type) {
        GraphType.EXPENSE -> txn.type == TransactionType.EXPENSE
        GraphType.LENDING -> txn.type == TransactionType.LEND
    }
}

private fun chartAmount(txn: ExpenseTransaction, type: GraphType): Double {
    return when (type) {
        GraphType.EXPENSE -> txn.amount
        GraphType.LENDING -> (txn.amount - txn.paidAmount).coerceAtLeast(0.0)
    }
}

@Composable
private fun LineChart(
    data: List<ChartPoint>,
    accent: Color,
    period: GraphPeriod,
) {
    val max = data.maxOfOrNull { it.value }?.takeIf { it > 0 } ?: 1.0
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val chartHeight = 220.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YAxisLabels(max = max, height = chartHeight)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(chartHeight)
                    .border(1.dp, Color(0xFF22304F), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(data) {
                            detectTapGestures { offset ->
                                if (data.isNotEmpty()) {
                                    val stepX = if (data.size <= 1) 0f else size.width / (data.size - 1).toFloat()
                                    val index = ((offset.x / stepX).roundToInt()).coerceIn(0, data.size - 1)
                                    selectedIndex = index
                                }
                            }
                        }
                ) {
                    val stepX = if (data.size <= 1) 0f else size.width / (data.size - 1).toFloat()
                    val gridLines = 4
                    repeat(gridLines + 1) { i ->
                        val y = size.height * i / gridLines
                        drawLine(
                            color = Color(0xFF1E2846),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                    }

                val points = data.mapIndexed { index, point ->
                    val x = stepX * index
                    val y = size.height - (point.value / max).toFloat() * size.height
                    Offset(x, y)
                }

                val path = Path()
                if (points.isNotEmpty()) {
                    path.moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val controlX = (p0.x + p1.x) / 2f
                        path.cubicTo(
                            controlX, p0.y,
                            controlX, p1.y,
                            p1.x, p1.y
                        )
                    }
                }

                drawPath(
                    path = path,
                    color = accent,
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )

                points.forEachIndexed { index, point ->
                    drawCircle(color = accent, radius = 4f, center = point)
                    if (selectedIndex == index) {
                        drawCircle(color = Color.White, radius = 6f, center = point)
                    }
                }
                }
            }
        }

        XAxisLabels(
            data = data,
            period = period,
            selectedIndex = selectedIndex
        )

        selectedIndex?.let { idx ->
            val point = data[idx]
            Text(
                text = "Selected: ${point.label} -> Rs ${formatAmount(point.value)}",
                color = Color(0xFFE6EBFF)
            )
        }
    }
}

@Composable
private fun YAxisLabels(
    max: Double,
    height: androidx.compose.ui.unit.Dp,
) {
    val labels = listOf(max, max / 2, 0.0)
    Column(
        modifier = Modifier.height(height),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { label ->
            Text(
                text = String.format(Locale.getDefault(), "%.0f", label),
                color = Color(0xFF7F8AB8),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.End,
                modifier = Modifier.width(40.dp)
            )
        }
    }
}

@Composable
private fun XAxisLabels(
    data: List<ChartPoint>,
    period: GraphPeriod,
    selectedIndex: Int?,
) {
    val xLabels = when (period) {
        GraphPeriod.MONTH -> listOf(1, data.size / 2, data.size).distinct()
        GraphPeriod.YEAR -> listOf(1, 6, 12)
        else -> listOf(1)
    }
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        data.forEachIndexed { index, point ->
            val show = xLabels.contains(index + 1) || selectedIndex == index
            Text(
                text = if (show) point.label else "",
                color = if (selectedIndex == index) Color(0xFFE6EBFF) else Color(0xFF7F8AB8),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SingleBar(
    value: Double,
    accent: Color,
) {
    val max = if (value <= 0.0) 1.0 else value
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Total",
                modifier = Modifier.width(60.dp),
                color = Color(0xFF8B98C9),
                textAlign = TextAlign.End
            )
            Box(
                modifier = Modifier
                    .height(10.dp)
                    .fillMaxWidth()
                    .background(Color(0xFF1A2340), RoundedCornerShape(50))
            ) {
                Box(
                    modifier = Modifier
                        .height(10.dp)
                        .fillMaxWidth((value / max).toFloat())
                        .background(accent, RoundedCornerShape(50))
                )
            }
        }
        Text(
            text = "Rs ${formatAmount(value)}",
            color = Color(0xFFE6EBFF)
        )
    }
}

private fun formatAmount(value: Double): String =
    String.format(Locale.getDefault(), "%.2f", value)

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
