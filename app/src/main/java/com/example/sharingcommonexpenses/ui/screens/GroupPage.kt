package com.example.sharingcommonexpenses.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sharingcommonexpenses.*

@Composable
internal fun GroupPage(
    group: ExpenseGroup, addExpense: () -> Unit, editExpense: (String) -> Unit,
    addRepayment: () -> Unit, showBalances: () -> Unit, deleteExpense: (String) -> Unit,
    deleteRepayment: (String) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var filter by rememberSaveable { mutableStateOf(0) }
    val expenses = group.expenses.associateBy { it.id }
    val repayments = group.repayments.associateBy { it.id }
    val records = (group.expenses.map { Triple(it.date, it.id, true) } +
        group.repayments.map { Triple(it.date, it.id, false) })
        .filter { filter == 0 || (filter == 1) == it.third }
        .sortedByDescending { it.first }
    val remainingDebt = remember(group) { suggestedTransfers(group).sumOf { it.amount } }
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryLine("Всего расходов", money(group.expenses.sumOf { it.amount }))
                SummaryLine("Осталось вернуть", money(remainingDebt))
                HorizontalDivider()
            }
        }
        item {
            val buttonPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = addExpense, modifier = Modifier.weight(1f), contentPadding = buttonPadding) {
                    Text("Расход", textAlign = TextAlign.Center)
                }
                FilledTonalButton(onClick = addRepayment, modifier = Modifier.weight(1f), contentPadding = buttonPadding) {
                    Text("Возврат", textAlign = TextAlign.Center)
                }
                OutlinedButton(onClick = showBalances, modifier = Modifier.weight(1f), contentPadding = buttonPadding) {
                    Text("Расчёты", textAlign = TextAlign.Center)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Все", "Расходы", "Возвраты").forEachIndexed { index, label ->
                    FilterChip(selected = filter == index, onClick = { filter = index }, label = { Text(label) })
                }
            }
        }
        if (records.isEmpty()) item {
            Text(
                "Нет записей",
                modifier = Modifier.padding(vertical = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        records.forEach { (date, id, isExpense) ->
            item(key = id) {
                var menu by remember { mutableStateOf(false) }
                val expense = expenses[id]
                val repayment = repayments[id]
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (isExpense) expense!!.title else "Возврат",
                            style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (isExpense) "$date · ${group.nameOf(expense!!.payerId)}"
                            else "$date · ${group.nameOf(repayment!!.fromId)} вернул(а) ${group.nameOf(repayment.toId)}",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isExpense && expense?.receipt != null) TextButton(
                            onClick = { photoPath = expense.receipt }, contentPadding = PaddingValues(0.dp)
                        ) { Text("Посмотреть фото") }
                    }
                    Text(money(if (isExpense) expense!!.amount else repayment!!.amount),
                        style = MaterialTheme.typography.titleSmall)
                    Box {
                        TextButton(onClick = { menu = true }, contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.widthIn(min = 48.dp)) { Text("⋮") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            if (isExpense) DropdownMenuItem(text = { Text("Изменить") }, onClick = { menu = false; editExpense(id) })
                            DropdownMenuItem(text = { Text("Удалить") }, onClick = { menu = false; pendingDelete = id to isExpense })
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }
    pendingDelete?.let { (id, expense) ->
        AlertDialog(onDismissRequest = { pendingDelete = null }, title = { Text("Удалить запись?") },
            text = { Text("Балансы будут пересчитаны.") },
            confirmButton = { TextButton(onClick = {
                if (expense) deleteExpense(id) else deleteRepayment(id)
                pendingDelete = null
            }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Отмена") } })
    }
    photoPath?.let { ReceiptViewer(it, onClose = { photoPath = null }) }
}
