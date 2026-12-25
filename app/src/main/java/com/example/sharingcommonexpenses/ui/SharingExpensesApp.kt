package com.example.sharingcommonexpenses.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sharingcommonexpenses.*
import androidx.compose.ui.platform.LocalContext
import com.example.sharingcommonexpenses.ui.screens.*

@Composable
internal fun SharingExpensesApp() {
    val context = LocalContext.current
    val store = remember { LedgerStore(context) }
    val initialLoad = remember { runCatching { store.load() } }
    val groups = remember {
        mutableStateListOf<ExpenseGroup>().apply {
            addAll(
                initialLoad.getOrDefault(emptyList())
            )
        }
    }
    var error by remember { mutableStateOf<String?>(null) }
    var page by rememberSaveable { mutableStateOf("groups") }
    var groupId by rememberSaveable { mutableStateOf<String?>(null) }
    var expenseId by rememberSaveable { mutableStateOf<String?>(null) }
    var repaymentFrom by rememberSaveable { mutableStateOf<String?>(null) }
    var repaymentTo by rememberSaveable { mutableStateOf<String?>(null) }
    var repaymentAmount by rememberSaveable { mutableStateOf(0L) }
    if (initialLoad.isFailure) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text("Не удалось прочитать сохранённые данные.")
            Text("Закройте и снова откройте приложение. Ваши данные не перезаписаны.")
        }
        return
    }
    val group = groups.firstOrNull { it.id == groupId }
    fun update(value: ExpenseGroup): Boolean {
        val updated = groups.toMutableList()
        val index = updated.indexOfFirst { it.id == value.id }
        if (index < 0) updated.add(0, value) else updated[index] = value
        return try {
            store.save(updated)
            groups.clear()
            groups.addAll(updated)
            true
        } catch (_: Exception) {
            error = "Не удалось сохранить изменения. Проверьте свободное место и попробуйте снова."
            false
        }
    }
    fun deleteGroup(id: String): Boolean {
        val removed = groups.firstOrNull { it.id == id } ?: return false
        val updated = groups.filterNot { it.id == id }
        return try {
            store.save(updated)
            groups.clear()
            groups.addAll(updated)
            store.removeReceiptsOf(removed, updated)
            if (groupId == id) { groupId = null; page = "groups" }
            true
        } catch (_: Exception) {
            error = "Не удалось удалить группу. Попробуйте снова."
            false
        }
    }

    fun back() {
        page = if (page == "group" || page == "newGroup") "groups" else "group"
    }
    BackHandler(enabled = page != "groups", onBack = ::back)
    error?.let { message ->
        AlertDialog(
            onDismissRequest = { error = null },
            title = { Text("Ошибка сохранения") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { error = null }) { Text("Понятно") } }
        )
    }
    Scaffold(topBar = {
        Column(
            Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            if (page != "groups") TextButton(onClick = ::back) { Text("Назад") }
            Text(
                when (page) {
                    "groups" -> "Мои группы"; "newGroup" -> "Новая группа"
                    "group" -> group?.name
                        ?: "Группа"; "expense" -> if (expenseId == null) "Новый расход" else "Изменить расход"
                    "repayment" -> "Возврат денег"; else -> "Расчёты"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
    }) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .imePadding()
        ) {
            when (page) {
                "groups" -> GroupsPage(
                    groups = groups,
                    onCreateGroup = { page = "newGroup" },
                    onOpenGroup = { groupId = it; page = "group" },
                    onDeleteGroup = ::deleteGroup
                )

                "newGroup" -> NewGroup { name, names ->
                    val created =
                        ExpenseGroup(name = name, members = names.map { Member(name = it) })
                    if (update(created)) {
                        groupId = created.id; page = "group"
                    }
                }

                "group" -> if (group != null) GroupPage(
                    group,
                    addExpense = { expenseId = null; page = "expense" },
                    editExpense = { expenseId = it; page = "expense" },
                    addRepayment = { repaymentFrom = null; repaymentTo = null; repaymentAmount = 0; page = "repayment" }, showBalances = { page = "balances" },
                    deleteExpense = { id -> update(group.copy(expenses = group.expenses.filterNot { it.id == id })) },
                    deleteRepayment = { id -> update(group.copy(repayments = group.repayments.filterNot { it.id == id })) })

                "expense" -> if (group != null) ExpensePage(
                    group,
                    group.expenses.firstOrNull { it.id == expenseId }) { expense ->
                    if (update(group.copy(expenses = group.expenses.filterNot { it.id == expense.id } + expense))) page =
                        "group"
                }

                "repayment" -> if (group != null) RepaymentPage(group, suggested = if (repaymentFrom != null && repaymentTo != null) Transfer(repaymentFrom!!, repaymentTo!!, repaymentAmount) else null) {
                    if (update(group.copy(repayments = group.repayments + it))) page = "group"
                }

                "balances" -> if (group != null) BalancesPage(group, onRepay = { transfer ->
                    repaymentFrom = transfer.fromId
                    repaymentTo = transfer.toId
                    repaymentAmount = transfer.amount
                    page = "repayment"
                })
            }
        }
    }
}
