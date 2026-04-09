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

data class AppUiState(
    val isLoading: Boolean = true,
    val userId: String? = null,
    val friends: List<Friend> = emptyList(),
    val transactions: List<ExpenseTransaction> = emptyList(),
    val error: String? = null,
)

class AppViewModel(
    private val repository: FirebaseRepository = FirebaseRepository(),
) : ViewModel() {
    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val uid = repository.ensureSignedIn()
                _state.update { it.copy(userId = uid, isLoading = false) }
                repository.friendsFlow(uid).collect { friends ->
                    _state.update { it.copy(friends = friends) }
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message, isLoading = false) }
            }
        }

        viewModelScope.launch {
            val uid = repository.ensureSignedIn()
            repository.transactionsFlow(uid).collect { transactions ->
                _state.update { it.copy(transactions = transactions) }
            }
        }
    }

    fun addFriend(name: String, phone: String) {
        val uid = _state.value.userId ?: return
        viewModelScope.launch {
            repository.addFriend(uid, Friend(name = name, phone = phone, creditBalance = 0.0))
        }
    }

    fun addTransaction(transaction: ExpenseTransaction) {
        val uid = _state.value.userId ?: return
        viewModelScope.launch {
            repository.addTransactionWithCredit(uid, transaction)
        }
    }

    fun friendBalance(friendId: String): Double {
        val txns = _state.value.transactions.filter { it.friendId == friendId }
        val lent = txns.filter { it.type == TransactionType.LEND }.sumOf { it.amount }
        val received = txns.filter { it.type == TransactionType.RECEIVE }.sumOf { it.amount }
        return lent - received
    }
}
