package com.first_hour.expense_track.data

import java.util.UUID

data class Friend(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val creditBalance: Double = 0.0,
)

object TransactionType {
    const val EXPENSE = "expense"
    const val LEND = "lend"
    const val RECEIVE = "receive"
}

object TransactionStatus {
    const val UNPAID = "unpaid"
    const val PARTIAL = "partial"
    const val PAID = "paid"
    const val RECEIVE = "receive"
    const val EXPENSE = "expense"
}

data class ExpenseTransaction(
    val id: String = "",
    val amount: Double = 0.0,
    val type: String = TransactionType.EXPENSE,
    val purpose: String = "",
    val friendId: String? = null,
    val friendName: String? = null,
    val status: String = TransactionStatus.EXPENSE,
    val paidAmount: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        fun newId(): String = UUID.randomUUID().toString()
    }
}
