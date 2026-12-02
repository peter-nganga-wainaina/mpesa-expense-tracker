package com.example.expensetracker.insights

import com.example.expensetracker.data.StoredTransaction

/** What a day spent, as History's day heading shows it: [totalCents] already includes [feesCents]. */
data class DaySpending(val totalCents: Long, val feesCents: Long)

/**
 * A day's money out plus its M-Pesa fees, counted the way Insights counts money out (withdrawals and
 * money received aren't spending; a withdrawal's fee is). Unlike Insights, it includes transactions
 * still waiting for a category: the money left either way, and a day's list shows them.
 */
fun daySpending(entries: List<StoredTransaction>): DaySpending {
    val feesCents = entries.sumOf { it.feeCents }
    val amountsCents = entries.filter { it.direction == Direction.OUT }.sumOf { it.transaction.amountCents }
    return DaySpending(totalCents = amountsCents + feesCents, feesCents = feesCents)
}
