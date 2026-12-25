package com.example.sharingcommonexpenses.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

@Composable
internal fun NewGroup(onSave: (String, List<String>) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var memberFields by rememberSaveable { mutableStateOf(arrayListOf("", "")) }
    var fieldToFocus by remember { mutableStateOf<Int?>(null) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val names = memberFields.map { it.trim() }.filter { it.isNotEmpty() }
    val hasDuplicateNames = names.distinctBy { it.lowercase() }.size != names.size

    LaunchedEffect(fieldToFocus) {
        if (fieldToFocus != null) {
            focusRequester.requestFocus()
            fieldToFocus = null
        }
    }

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название группы") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Участники", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        memberFields.forEachIndexed { index, memberName ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = memberName,
                    onValueChange = { value ->
                        memberFields = ArrayList(memberFields).apply { set(index, value) }
                    },
                    label = { Text("Участник ${index + 1}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.weight(1f).then(
                        if (fieldToFocus == index) Modifier.focusRequester(focusRequester) else Modifier
                    )
                )
                if (index >= 2) {
                    TextButton(onClick = {
                        focusManager.clearFocus()
                        memberFields = ArrayList(memberFields).apply { removeAt(index) }
                    }) { Text("Убрать") }
                }
            }
        }
        TextButton(onClick = {
            val newIndex = memberFields.size
            memberFields = ArrayList(memberFields).apply { add("") }
            fieldToFocus = newIndex
        }) { Text("+ Добавить участника") }
        if (hasDuplicateNames) {
            Text(
                "У участников должны быть разные имена.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onSave(name.trim(), names) },
            enabled = name.isNotBlank() && names.size >= 2 && !hasDuplicateNames
        ) { Text("Создать") }
    }
}
