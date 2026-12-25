package com.example.sharingcommonexpenses

import org.junit.Assert.assertTrue
import org.junit.Test

class GroupReportTest {
    @Test fun reportAccountsForBothPurchasesAndThePartialRepayment() {
        val members = listOf("Альфа", "Бета", "Гамма", "Дельта").map { Member(id = it, name = it) }
        val ids = members.map { it.id }
        val group = ExpenseGroup(
            name = "Учебный пикник", members = members,
            expenses = listOf(
                Expense(title = "Напитки", amount = 120000, date = "2024-06-01",
                    payerId = "Альфа", shares = equalShares(120000, ids)),
                Expense(title = "Угощение", amount = 200000, date = "2024-06-02",
                    payerId = "Бета", shares = equalShares(200000, ids))
            ),
            repayments = listOf(Repayment(fromId = "Дельта", toId = "Альфа",
                amount = 10000, date = "2024-06-03"))
        )
        val report = groupReport(group)
        assertTrue(report.contains("Всего расходов — 3200,00 ₽"))
        assertTrue(report.contains("Осталось вернуть — 1500,00 ₽"))
        val recipient = report.substringAfter("\n\nАльфа\n", "").substringBefore("\n\n")
        assertTrue(recipient.contains("Своя доля — 800,00 ₽"))
        assertTrue(recipient.contains("Получено от других — 100,00 ₽"))
        assertTrue(recipient.contains("Осталось получить — 300,00 ₽"))
        val sender = report.substringAfter("\n\nДельта\n", "").substringBefore("\n\n")
        assertTrue(sender.contains("Уже возвращено другим — 100,00 ₽"))
        assertTrue(sender.contains("Осталось вернуть — 700,00 ₽"))
    }
}
