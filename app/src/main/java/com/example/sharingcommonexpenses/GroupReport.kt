package com.example.sharingcommonexpenses

internal fun groupReport(group: ExpenseGroup): String {
    val balances = balances(group)
    val transfers = suggestedTransfers(group)
    val names = group.members.associate { it.id to it.name }

    return buildString {
        appendLine(group.name)
        appendLine("Всего расходов — ${money(group.expenses.sumOf { it.amount })}")
        if (group.expenses.isEmpty() && group.repayments.isEmpty()) {
            append("В группе пока нет записей.")
            return@buildString
        }

        if (transfers.isEmpty()) {
            appendLine("Долгов нет.")
        } else {
            appendLine("Осталось вернуть — ${money(transfers.sumOf { it.amount })}")
            appendLine()
            appendLine("Как рассчитаться")
            transfers.forEach { transfer ->
                appendLine("${money(transfer.amount)} · Отправитель: ${names.getValue(transfer.fromId)} · Получатель: ${names.getValue(transfer.toId)}")
            }
        }

        group.members.forEach { member ->
            val paid = group.expenses.sumOf { if (it.payerId == member.id) it.amount else 0L }
            val share = group.expenses.sumOf { it.shares[member.id] ?: 0L }
            val sent = group.repayments.sumOf { if (it.fromId == member.id) it.amount else 0L }
            val received = group.repayments.sumOf { if (it.toId == member.id) it.amount else 0L }
            val balance = balances.getValue(member.id)

            appendLine()
            appendLine(member.name)
            appendLine("Оплачено покупок — ${money(paid)}")
            appendLine("Своя доля — ${money(share)}")
            if (sent > 0) appendLine("Уже возвращено другим — ${money(sent)}")
            if (received > 0) appendLine("Получено от других — ${money(received)}")
            appendLine(when {
                balance > 0 -> "Осталось получить — ${money(balance)}"
                balance < 0 -> "Осталось вернуть — ${money(-balance)}"
                else -> "Всё оплачено"
            })
        }
    }.trimEnd()
}
