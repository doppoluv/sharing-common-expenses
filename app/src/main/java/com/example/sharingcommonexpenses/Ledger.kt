package com.example.sharingcommonexpenses

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

data class Member(val id: String = UUID.randomUUID().toString(), val name: String)
data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Long,
    val date: String,
    val payerId: String,
    val shares: Map<String, Long>,
    val receipt: String? = null
)

data class Repayment(
    val id: String = UUID.randomUUID().toString(),
    val fromId: String,
    val toId: String,
    val amount: Long,
    val date: String
)

data class ExpenseGroup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val members: List<Member>,
    val expenses: List<Expense> = emptyList(),
    val repayments: List<Repayment> = emptyList()
)

data class Transfer(val fromId: String, val toId: String, val amount: Long)

fun parseMoney(input: String): Long? {
    val value = input.trim().replace(',', '.')
    return try {
        val cents = BigDecimal(value).movePointRight(2).setScale(0, RoundingMode.UNNECESSARY)
            .longValueExact()
        cents.takeIf { it > 0 }
    } catch (_: Exception) {
        null
    }
}

fun moneyInput(amount: Long): String = BigDecimal.valueOf(amount, 2).toPlainString()

fun money(amount: Long): String = moneyInput(amount).replace('.', ',') + " ₽"

fun equalShares(amount: Long, memberIds: List<String>): Map<String, Long> {
    require(amount > 0 && memberIds.isNotEmpty() && memberIds.distinct().size == memberIds.size)
    val each = amount / memberIds.size
    val extra = (amount % memberIds.size).toInt()
    return memberIds.mapIndexed { index, id -> id to each + if (index < extra) 1 else 0 }.toMap()
}

fun balances(group: ExpenseGroup): Map<String, Long> {
    val result = group.members.associate { it.id to 0L }.toMutableMap()
    group.expenses.forEach { expense ->
        result[expense.payerId] = result.getValue(expense.payerId) + expense.amount
        expense.shares.forEach { (id, share) -> result[id] = result.getValue(id) - share }
    }
    group.repayments.forEach { repayment ->
        result[repayment.fromId] = result.getValue(repayment.fromId) + repayment.amount
        result[repayment.toId] = result.getValue(repayment.toId) - repayment.amount
    }
    return result
}

fun suggestedTransfers(group: ExpenseGroup): List<Transfer> {
    val balance = balances(group)
    val debtors = balance.filterValues { it < 0 }.map { it.key to -it.value }.toMutableList()
    val creditors = balance.filterValues { it > 0 }.map { it.key to it.value }.toMutableList()
    val transfers = mutableListOf<Transfer>()
    var debtor = 0
    var creditor = 0
    while (debtor < debtors.size && creditor < creditors.size) {
        val amount = minOf(debtors[debtor].second, creditors[creditor].second)
        transfers += Transfer(debtors[debtor].first, creditors[creditor].first, amount)
        debtors[debtor] = debtors[debtor].copy(second = debtors[debtor].second - amount)
        creditors[creditor] = creditors[creditor].copy(second = creditors[creditor].second - amount)
        if (debtors[debtor].second == 0L) debtor++
        if (creditors[creditor].second == 0L) creditor++
    }
    return transfers
}
