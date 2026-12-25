package com.example.sharingcommonexpenses.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sharingcommonexpenses.ExpenseGroup
import com.example.sharingcommonexpenses.money
import com.example.sharingcommonexpenses.suggestedTransfers

@Composable
internal fun GroupsPage(
    groups: List<ExpenseGroup>,
    onCreateGroup: () -> Unit,
    onOpenGroup: (String) -> Unit,
    onDeleteGroup: (String) -> Boolean
) {
    var menuGroup by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<ExpenseGroup?>(null) }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                FilledTonalButton(onClick = onCreateGroup) { Text("Создать группу") }
            }
        }
        if (groups.isEmpty()) item {
            EmptyCard(
                "Нет групп",
                "Создайте группу, чтобы добавить участников и записывать расходы."
            )
        }
        items(groups, key = { it.id }) { group ->
            var membersExpanded by rememberSaveable { mutableStateOf(false) }
            val remainingDebt = remember(group) { suggestedTransfers(group).sumOf { it.amount } }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(Modifier.clickable { onOpenGroup(group.id) }.padding(horizontal = 12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(group.name, modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Box {
                            TextButton(onClick = { menuGroup = group.id }, contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.widthIn(min = 48.dp)) { Text("⋮") }
                            DropdownMenu(expanded = menuGroup == group.id, onDismissRequest = { menuGroup = null }) {
                                DropdownMenuItem(text = { Text("Удалить группу") }, onClick = { menuGroup = null; pendingDelete = group })
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (remainingDebt == 0L) "Долгов нет" else "Осталось вернуть",
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            money(remainingDebt),
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(horizontal = 12.dp))
                TextButton(
                    onClick = { membersExpanded = !membersExpanded },
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(if (membersExpanded) "Скрыть участников" else "Участники (${group.members.size})")
                }
                if (membersExpanded) {
                    Column(
                        Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        group.members.forEach { member ->
                            Text(member.name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
    pendingDelete?.let { group -> AlertDialog(
        onDismissRequest = { pendingDelete = null },
        title = { Text("Удалить «${group.name}»?") },
        text = { Text("Расходы, возвраты и расчёты этой группы будут удалены.") },
        confirmButton = { TextButton(onClick = { if (onDeleteGroup(group.id)) pendingDelete = null }) { Text("Удалить") } },
        dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Отмена") } }
    ) }
}
