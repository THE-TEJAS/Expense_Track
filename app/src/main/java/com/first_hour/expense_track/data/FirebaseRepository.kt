package com.first_hour.expense_track.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    suspend fun ensureSignedIn(): String {
        val current = auth.currentUser
        if (current != null) return current.uid
        val result = auth.signInAnonymously().await()
        return result.user?.uid ?: error("Unable to sign in.")
    }

    fun friendsFlow(uid: String): Flow<List<Friend>> = callbackFlow {
        val registration = firestore.collection("users")
            .document(uid)
            .collection("friends")
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val friends = snapshot?.documents?.map { doc ->
                    Friend(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        phone = doc.getString("phone") ?: "",
                        creditBalance = doc.getDouble("creditBalance") ?: 0.0,
                    )
                } ?: emptyList()
                trySend(friends)
            }
        awaitClose { registration.remove() }
    }

    fun transactionsFlow(uid: String): Flow<List<ExpenseTransaction>> = callbackFlow {
        val registration = firestore.collection("users")
            .document(uid)
            .collection("transactions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.map { doc ->
                    ExpenseTransaction(
                        id = doc.id,
                        amount = doc.getDouble("amount") ?: 0.0,
                        type = doc.getString("type") ?: TransactionType.EXPENSE,
                        purpose = doc.getString("purpose") ?: "",
                        friendId = doc.getString("friendId"),
                        friendName = doc.getString("friendName"),
                        status = doc.getString("status") ?: TransactionStatus.EXPENSE,
                        paidAmount = doc.getDouble("paidAmount") ?: 0.0,
                        createdAt = doc.getLong("createdAt") ?: 0L,
                    )
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addFriend(uid: String, friend: Friend) {
        val doc = firestore.collection("users")
            .document(uid)
            .collection("friends")
            .document(friend.id.ifBlank { FriendId.newId() })
        doc.set(
            mapOf(
                "name" to friend.name,
                "phone" to friend.phone,
                "creditBalance" to friend.creditBalance,
            )
        ).await()
    }

    suspend fun addTransaction(uid: String, transaction: ExpenseTransaction) {
        val doc = firestore.collection("users")
            .document(uid)
            .collection("transactions")
            .document(transaction.id.ifBlank { ExpenseTransaction.newId() })
        doc.set(
            mapOf(
                "amount" to transaction.amount,
                "type" to transaction.type,
                "purpose" to transaction.purpose,
                "friendId" to transaction.friendId,
                "friendName" to transaction.friendName,
                "status" to transaction.status,
                "paidAmount" to transaction.paidAmount,
                "createdAt" to transaction.createdAt,
            )
        ).await()
    }

    suspend fun getFriend(uid: String, friendId: String): Friend? {
        val doc = firestore.collection("users")
            .document(uid)
            .collection("friends")
            .document(friendId)
            .get()
            .await()
        if (!doc.exists()) return null
        return Friend(
            id = doc.id,
            name = doc.getString("name") ?: "",
            phone = doc.getString("phone") ?: "",
            creditBalance = doc.getDouble("creditBalance") ?: 0.0,
        )
    }

    suspend fun updateFriendCredit(uid: String, friendId: String, creditBalance: Double) {
        firestore.collection("users")
            .document(uid)
            .collection("friends")
            .document(friendId)
            .update("creditBalance", creditBalance)
            .await()
    }

    suspend fun addTransactionWithCredit(uid: String, transaction: ExpenseTransaction) {
        val friendId = transaction.friendId
        if (transaction.type == TransactionType.EXPENSE || friendId == null) {
            addTransaction(uid, transaction)
            return
        }

        val friend = getFriend(uid, friendId)
        val currentCredit = friend?.creditBalance ?: 0.0

        if (transaction.type == TransactionType.RECEIVE) {
            val updated = transaction.copy(
                status = TransactionStatus.RECEIVE,
                paidAmount = 0.0,
            )
            addTransaction(uid, updated)
            val remaining = applyReceiveToLends(uid, friendId, transaction.amount)
            updateFriendCredit(uid, friendId, currentCredit + remaining)
            return
        }

        if (transaction.type == TransactionType.LEND) {
            val applied = minOf(currentCredit, transaction.amount)
            val remainingCredit = (currentCredit - applied).coerceAtLeast(0.0)
            val status = when {
                applied >= transaction.amount - 0.0001 -> TransactionStatus.PAID
                applied > 0.0 -> TransactionStatus.PARTIAL
                else -> TransactionStatus.UNPAID
            }
            val updated = transaction.copy(
                status = status,
                paidAmount = applied,
            )
            addTransaction(uid, updated)
            updateFriendCredit(uid, friendId, remainingCredit)
        }
    }

    private suspend fun applyReceiveToLends(uid: String, friendId: String, amount: Double): Double {
        var remaining = amount
        val lendsSnapshot = firestore.collection("users")
            .document(uid)
            .collection("transactions")
            .whereEqualTo("friendId", friendId)
            .whereEqualTo("type", TransactionType.LEND)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .get()
            .await()

        for (doc in lendsSnapshot.documents) {
            if (remaining <= 0) break
            val lendAmount = doc.getDouble("amount") ?: 0.0
            val paidAmount = doc.getDouble("paidAmount") ?: 0.0
            val unpaid = (lendAmount - paidAmount).coerceAtLeast(0.0)
            if (unpaid <= 0) continue

            val applied = minOf(unpaid, remaining)
            val newPaid = paidAmount + applied
            val status = when {
                newPaid + 0.0001 >= lendAmount -> TransactionStatus.PAID
                newPaid > 0.0 -> TransactionStatus.PARTIAL
                else -> TransactionStatus.UNPAID
            }
            doc.reference.update(
                mapOf(
                    "paidAmount" to newPaid,
                    "status" to status
                )
            ).await()
            remaining -= applied
        }
        return remaining
    }
}

object FriendId {
    fun newId(): String = java.util.UUID.randomUUID().toString()
}
