package com.example.sharingcommonexpenses.ui.screens

import com.example.sharingcommonexpenses.ExpenseGroup

internal fun ExpenseGroup.nameOf(id: String): String =
    members.firstOrNull { it.id == id }?.name ?: "Участник"
