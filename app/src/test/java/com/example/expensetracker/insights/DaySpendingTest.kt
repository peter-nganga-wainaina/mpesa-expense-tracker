package com.example.expensetracker.insights

import com.example.expensetracker.categorize.Category
import com.example.expensetracker.data.StoredTransaction
import com.example.expensetracker.manual.PaymentSource
import com.example.expensetracker.sms.MpesaTransaction
import com.example.expensetracker.sms.MpesaTransactionType
import com.example.expensetracker.sms.MpesaTransactionType.FULIZA_DRAWDOWN
import com.example.expensetracker.sms.MpesaTransactionType.MANUAL
import com.example.expensetracker.sms.MpesaTransactionType.PAID
import com.example.expensetracker.sms.MpesaTransactionType.RECEIVED
import com.example.expensetracker.sms.MpesaTransactionType.WITHDRAW
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DaySpendingTest {

    private val food = Category(1, "Food")
    private var nextCode = 0

    private fun stored(cents: Long, type: MpesaTransactionType = PAID, fee: Long = 0, category: Category? = food) = StoredTransaction(
        transaction = MpesaTransaction(
            code = "TX%08d".format(nextCode++),
            type = type,
            amountCents = cents,
            costCents = fee,
            counterparty = "SHOP",
            phone = null,
            reference = null,
            occurredAt = LocalDateTime.of(2026, 10, 18, 12, 0),
        ),
        category = category,
        originalMessage = "",
        source = PaymentSource.MPESA,
    )

    @Test
    fun `money out is added up, manual entries included`() {
        assertEquals(1_250_00L, daySpending(listOf(stored(800_00), stored(450_00, type = MANUAL))).totalCents)
    }

    @Test
    fun `spending not yet categorized still counts`() {
        assertEquals(300_00L, daySpending(listOf(stored(300_00, category = null))).totalCents)
    }

    @Test
    fun `money received and withdrawals are not spending`() {
        assertEquals(100_00L, daySpending(listOf(stored(100_00), stored(2_000_00, type = RECEIVED), stored(1_000_00, type = WITHDRAW))).totalCents)
    }

    @Test
    fun `fees are included in the total and also reported on their own`() {
        val spending = daySpending(listOf(stored(1_100_00, fee = 23_00), stored(2_000_00, type = WITHDRAW, fee = 29_00)))

        assertEquals(DaySpending(totalCents = 1_152_00L, feesCents = 52_00L), spending)
    }

    @Test
    fun `the Fuliza access fee is not a fee here, since the repayment includes it`() {
        assertEquals(DaySpending(totalCents = 0L, feesCents = 0L), daySpending(listOf(stored(948_44, type = FULIZA_DRAWDOWN, fee = 9_49))))
    }

    @Test
    fun `a day with only money received spent nothing`() {
        assertEquals(DaySpending(totalCents = 0L, feesCents = 0L), daySpending(listOf(stored(500_00, type = RECEIVED))))
    }
}
