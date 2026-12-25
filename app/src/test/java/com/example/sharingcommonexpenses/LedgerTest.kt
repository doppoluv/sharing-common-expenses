package com.example.sharingcommonexpenses

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LedgerTest {
    @Test
    fun formattingPreservesEveryKopeck() {
        assertEquals("92233720368547758.07", moneyInput(Long.MAX_VALUE))
        assertEquals(Long.MAX_VALUE, parseMoney(moneyInput(Long.MAX_VALUE)))
        assertEquals("-0,01 ₽", money(-1))
    }

    @Test
    fun splittingOneKopeckKeepsTheTotal() {
        assertEquals(mapOf("a" to 1L, "b" to 0L), equalShares(1, listOf("a", "b")))
    }

    @Test
    fun moneyRequiresExactKopecks() {
        assertEquals(1234L, parseMoney("12,34"))
        assertNull(parseMoney("12.345"))
        assertNull(parseMoney("0"))
    }

    @Test
    fun equalSplitDistributesRemainder() {
        assertEquals(
            mapOf("a" to 34L, "b" to 33L, "c" to 33L),
            equalShares(100, listOf("a", "b", "c"))
        )
    }

    @Test
    fun repaymentReducesDebt() {
        val group = ExpenseGroup(
            name = "Поездка", members = listOf(Member("a", "Анна"), Member("b", "Борис")),
            expenses = listOf(
                Expense(
                    title = "Такси", amount = 10000, date = "2026-10-30",
                    payerId = "a", shares = mapOf("a" to 5000, "b" to 5000)
                )
            ),
            repayments = listOf(
                Repayment(
                    fromId = "b",
                    toId = "a",
                    amount = 2000,
                    date = "2026-10-30"
                )
            )
        )
        assertEquals(mapOf("a" to 3000L, "b" to -3000L), balances(group))
        assertEquals(listOf(Transfer("b", "a", 3000)), suggestedTransfers(group))
    }
}
