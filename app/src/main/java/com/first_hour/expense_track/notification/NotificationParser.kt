package com.first_hour.expense_track.notification

data class ParsedPayment(
    val amount: Double?,
    val payee: String?,
)

object NotificationParser {
    private val amountRegex = Regex("""(?:Rs\.?|INR)\s?([0-9]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE)
    private val toRegex = Regex("""\bto\s+([A-Za-z0-9 ._@-]{2,})""", RegexOption.IGNORE_CASE)

    fun parse(title: String?, text: String?): ParsedPayment? {
        val content = listOfNotNull(title, text).joinToString(" ").trim()
        if (content.isBlank()) return null
        val amount = amountRegex.find(content)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val payee = toRegex.find(content)?.groupValues?.getOrNull(1)?.trim()
        if (amount == null && payee == null) return null
        return ParsedPayment(amount = amount, payee = payee)
    }
}
