package com.example.sharingcommonexpenses.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sharingcommonexpenses.Expense
import com.example.sharingcommonexpenses.ExpenseGroup
import com.example.sharingcommonexpenses.Member
import com.example.sharingcommonexpenses.ui.theme.SharingCommonExpensesTheme

private val previewGroup = ExpenseGroup(
    name = "Выходные на Алтае",
    members = listOf(Member("a", "Анна"), Member("b", "Семён"), Member("c", "Маша")),
    expenses = listOf(
        Expense(
            title = "Продукты к ужину", amount = 345000,
            date = "2026-10-30", payerId = "a",
            shares = mapOf("a" to 115000L, "b" to 115000L, "c" to 115000L)
        )
    )
)

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun GroupsPreview() {
    SharingCommonExpensesTheme {
        Surface { Box(Modifier.padding(20.dp)) { GroupsPage(listOf(previewGroup), {}, {}, { true }) } }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun GroupDarkPreview() {
    SharingCommonExpensesTheme(darkTheme = true) {
        Surface { Box(Modifier.padding(20.dp)) { GroupPage(previewGroup, {}, {}, {}, {}, {}, {}) } }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BalancesPreview() {
    SharingCommonExpensesTheme {
        Surface { Box(Modifier.padding(20.dp)) { BalancesPage(previewGroup) {} } }
    }
}
