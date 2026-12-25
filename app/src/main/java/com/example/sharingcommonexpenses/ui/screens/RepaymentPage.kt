package com.example.sharingcommonexpenses.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sharingcommonexpenses.*
import java.time.LocalDate

@Composable
internal fun RepaymentPage(group: ExpenseGroup, suggested: Transfer? = null, onSave: (Repayment) -> Unit) {
    var from by rememberSaveable { mutableStateOf(suggested?.fromId ?: group.members.first().id) }
    var to by rememberSaveable { mutableStateOf(suggested?.toId ?: group.members.last().id) }
    var amountText by rememberSaveable { mutableStateOf(suggested?.amount?.let(::moneyInput) ?: "") }
    var chosenDate by rememberSaveable { mutableStateOf<String?>(null) }
    val amount = parseMoney(amountText)
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MemberDropdown("Кто вернул", group.members, from) { from = it }
        MemberDropdown("Кому вернул", group.members, to) { to = it }
        if (from == to) Text("Отправитель и получатель должны быть разными.")
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Сумма, ₽") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                focusManager.clearFocus()
                keyboard?.hide()
            }),
            isError = amountText.isNotBlank() && amount == null,
            supportingText = { Text("Положительная сумма, не более двух знаков после запятой") }
        )
        DateField(chosenDate) { chosenDate = it }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (amount != null) {
                    onSave(Repayment(fromId = from, toId = to, amount = amount,
                        date = chosenDate ?: LocalDate.now().toString()))
                }
            },
            enabled = from != to && amount != null
        ) {
            Text("Сохранить возврат")
        }
    }
}

