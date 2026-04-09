package com.first_hour.expense_track.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.first_hour.expense_track.data.ExpenseTransaction
import com.first_hour.expense_track.data.FirebaseRepository
import com.first_hour.expense_track.data.Friend
import com.first_hour.expense_track.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuickAddUiState(
    val amount: String = "",
    val payee: String = "",
    val purpose: String = "",
    val type: String = TransactionType.EXPENSE,
    val friends: List<Friend> = emptyList(),
    val selectedFriendId: String? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

class QuickAddViewModel(
    private val repository: FirebaseRepository = FirebaseRepository(),
) : ViewModel() {
    private val _state = MutableStateFlow(QuickAddUiState())
    val state: StateFlow<QuickAddUiState> = _state.asStateFlow()

    private var uid: String? = null

    init {
        viewModelScope.launch {
            uid = repository.ensureSignedIn()
            repository.friendsFlow(uid!!).collect { friends ->
                _state.update { it.copy(friends = friends) }
            }
        }
    }

    fun updateAmount(value: String) {
        _state.update { it.copy(amount = value) }
    }

    fun updatePayee(value: String) {
        _state.update { it.copy(payee = value) }
    }

    fun updatePurpose(value: String) {
        _state.update { it.copy(purpose = value) }
    }

    fun updateType(value: String) {
        _state.update { it.copy(type = value) }
    }

    fun updateSelectedFriendId(value: String?) {
        _state.update { it.copy(selectedFriendId = value) }
    }

    fun prefill(amount: Double?, payee: String?) {
        _state.update {
            it.copy(
                amount = amount?.toString() ?: it.amount,
                payee = payee ?: it.payee,
            )
        }
    }

    fun save() {
        val current = _state.value
        val amount = current.amount.toDoubleOrNull() ?: 0.0
        if (amount <= 0) {
            _state.update { it.copy(error = "Enter a valid amount.") }
            return
        }
        if (current.type != TransactionType.EXPENSE && current.selectedFriendId == null) {
            _state.update { it.copy(error = "Select a friend for this entry.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            val userId = uid ?: repository.ensureSignedIn()

            val friend = current.friends.firstOrNull { it.id == current.selectedFriendId }
            val transaction = ExpenseTransaction(
                amount = amount,
                type = current.type,
                purpose = current.purpose.ifBlank { "Payment" },
                friendId = if (current.type == TransactionType.LEND || current.type == TransactionType.RECEIVE) friend?.id else null,
                friendName = friend?.name,
                createdAt = System.currentTimeMillis(),
            )
            repository.addTransactionWithCredit(userId, transaction)
            _state.update { it.copy(isSaving = false, saved = true) }
        }
    }
}
