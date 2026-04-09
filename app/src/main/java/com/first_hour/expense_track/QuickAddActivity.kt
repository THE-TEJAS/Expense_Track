package com.first_hour.expense_track

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.first_hour.expense_track.data.TransactionType
import com.first_hour.expense_track.ui.theme.Expense_TrackTheme
import com.first_hour.expense_track.viewmodel.QuickAddViewModel

class QuickAddActivity : ComponentActivity() {
    private val viewModel: QuickAddViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val amount = intent.getDoubleExtra(EXTRA_AMOUNT, -1.0).takeIf { it > 0 }
        val payee = intent.getStringExtra(EXTRA_PAYEE)
        viewModel.prefill(amount, payee)

        setContent {
            Expense_TrackTheme {
                QuickAddScreen(
                    viewModel = viewModel,
                    onClose = { finish() }
                )
            }
        }
    }

    companion object {
        const val EXTRA_AMOUNT = "extra_amount"
        const val EXTRA_PAYEE = "extra_payee"
    }
}

@Composable
private fun QuickAddScreen(
    viewModel: QuickAddViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onClose()
    }

    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Quick Add", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = state.amount,
            onValueChange = viewModel::updateAmount,
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.purpose,
            onValueChange = viewModel::updatePurpose,
            label = { Text("Purpose") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            RadioButton(
                selected = state.type == TransactionType.EXPENSE,
                onClick = { viewModel.updateType(TransactionType.EXPENSE) }
            )
            Text(text = "Expense")
            Spacer(modifier = Modifier.width(12.dp))
            RadioButton(
                selected = state.type == TransactionType.LEND,
                onClick = { viewModel.updateType(TransactionType.LEND) }
            )
            Text(text = "Lend")
            Spacer(modifier = Modifier.width(12.dp))
            RadioButton(
                selected = state.type == TransactionType.RECEIVE,
                onClick = { viewModel.updateType(TransactionType.RECEIVE) }
            )
            Text(text = "Received")
        }

        if (state.type != TransactionType.EXPENSE) {
            FriendDropdown(
                friends = state.friends,
                selectedFriendId = state.selectedFriendId,
                onSelected = viewModel::updateSelectedFriendId
            )
        } else if (state.payee.isNotBlank()) {
            Text(text = "Paid to: ${state.payee}", style = MaterialTheme.typography.bodyMedium)
        }

        if (state.error != null) {
            Text(text = state.error ?: "", color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onClose) { Text("Cancel") }
            Button(
                onClick = { viewModel.save() },
                enabled = !state.isSaving
            ) {
                Text(if (state.isSaving) "Saving..." else "Save")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FriendDropdown(
    friends: List<com.first_hour.expense_track.data.Friend>,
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
                androidx.compose.material3.DropdownMenuItem(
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
