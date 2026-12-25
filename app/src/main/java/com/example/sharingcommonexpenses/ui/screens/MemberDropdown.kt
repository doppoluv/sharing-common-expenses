package com.example.sharingcommonexpenses.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sharingcommonexpenses.Member

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MemberDropdown(
    label: String,
    members: List<Member>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val optionHeight = 48.dp
    val menuHeight = optionHeight * 3 + 16.dp

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = members.firstOrNull { it.id == selectedId }?.name.orEmpty(),
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = menuHeight)
        ) {
            members.forEach { member ->
                val isSelected = member.id == selectedId
                DropdownMenuItem(
                    text = {
                        Text(member.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    onClick = {
                        expanded = false
                        onSelect(member.id)
                    },
                    modifier = Modifier.height(optionHeight).semantics { selected = isSelected },
                    colors = if (isSelected) {
                        MenuDefaults.itemColors(textColor = MaterialTheme.colorScheme.primary)
                    } else {
                        MenuDefaults.itemColors()
                    }
                )
            }
        }
    }
}
