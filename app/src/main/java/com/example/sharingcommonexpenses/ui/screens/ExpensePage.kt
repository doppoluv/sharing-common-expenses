package com.example.sharingcommonexpenses.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sharingcommonexpenses.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.FileProvider
import java.io.File
import java.time.LocalDate

import java.util.UUID

@Composable
internal fun ExpensePage(group: ExpenseGroup, existing: Expense?, onSave: (Expense) -> Unit) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val dismissKeyboardOnDone = KeyboardActions(onDone = {
        focusManager.clearFocus()
        keyboard?.hide()
    })
    val decimalKeyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done)
    var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var amountText by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.amount?.let {
            moneyInput(it)
        } ?: "")
    }
    var chosenDate by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.date)
    }
    var payerId by rememberSaveable(existing?.id) {
        mutableStateOf(
            existing?.payerId ?: group.members.first().id
        )
    }
    var selected by rememberSaveable(existing?.id) {
        mutableStateOf(
            existing?.shares?.keys?.toList() ?: group.members.map { it.id })
    }
    var manual by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.let {
            it.shares != equalShares(
                it.amount,
                group.members.map { member -> member.id }.filter { id -> id in it.shares })
        } ?: false)
    }
    var shareInputs by rememberSaveable(existing?.id) {
        mutableStateOf(hashMapOf<String, String>().apply {
            existing?.shares?.forEach { (id, value) ->
                put(
                    id,
                    moneyInput(value)
                )
            }
        })
    }
    var receipt by rememberSaveable(existing?.id) { mutableStateOf(existing?.receipt) }
    var pendingCameraPath by rememberSaveable(existing?.id) { mutableStateOf<String?>(null) }
    var viewingReceipt by remember { mutableStateOf(false) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) runCatching {
            val file = File(context.filesDir, "receipt-${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)
                ?.use { input -> file.outputStream().use { input.copyTo(it) } }
            if (file.length() > 0) receipt = file.absolutePath
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        pendingCameraPath?.let { path ->
            val file = File(path)
            if (captured && file.length() > 0) receipt = path else file.delete()
        }
        pendingCameraPath = null
    }
    val amount = parseMoney(amountText)
    val shares = if (amount != null && selected.isNotEmpty()) {
        if (manual) selected.associateWith { parseMoney(shareInputs[it].orEmpty()) ?: 0L }
        else equalShares(amount, group.members.map { it.id }.filter { it in selected })
    } else emptyMap()
    val valid =
        title.isNotBlank() && amount != null &&
                selected.isNotEmpty() && shares.values.sum() == amount && (!manual || shares.values.all { it > 0 })
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            OutlinedTextField(
                title,
                { title = it },
                label = { Text("Название покупки") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = dismissKeyboardOnDone
            )
            OutlinedTextField(
                amountText,
                { amountText = it },
                label = { Text("Сумма, ₽") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = decimalKeyboard,
                keyboardActions = dismissKeyboardOnDone,
                isError = amountText.isNotBlank() && amount == null,
                supportingText = { Text("Положительная сумма, не более двух знаков после запятой") })
            DateField(chosenDate) { chosenDate = it }
        }
        item { MemberDropdown("Кто оплатил", group.members, payerId) { payerId = it } }
        item {
            Text("Для кого покупка", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(manual, onCheckedChange = { enabled ->
                    if (enabled) {
                        shareInputs = HashMap(shares.mapValues { moneyInput(it.value) })
                    }
                    manual = enabled
                })
                Text("Задать доли вручную")
            }
        }
        items(group.members) { member ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    member.id in selected,
                    onCheckedChange = {
                        selected = if (it) selected + member.id else selected - member.id
                    })
                Text(member.name, modifier = Modifier.weight(1f))
                if (!manual && member.id in selected) {
                    Text(money(shares[member.id] ?: 0L), color = MaterialTheme.colorScheme.primary)
                }
                if (manual && member.id in selected) OutlinedTextField(
                    shareInputs[member.id].orEmpty(),
                    { shareInputs = HashMap(shareInputs).apply { put(member.id, it) } },
                    label = { Text("Доля, ₽") },
                    modifier = Modifier.width(130.dp),
                    singleLine = true,
                    keyboardOptions = decimalKeyboard,
                    keyboardActions = dismissKeyboardOnDone
                )
            }
        }
        item {
            if (manual && amount != null) Text(
                "Сумма долей: ${money(shares.values.sum())} из ${
                    money(
                        amount
                    )
                }"
            )
            if (selected.isEmpty()) Text("Выберите хотя бы одного участника покупки.")
            if (manual && amount != null && shares.values.sum() != amount)
                Text(
                    "Сумма долей должна совпадать с суммой покупки.",
                    color = MaterialTheme.colorScheme.error
                )
            Row {
                TextButton(onClick = { gallery.launch("image/*") }) { Text("Галерея") }
                TextButton(onClick = {
                    val directory = File(context.filesDir, "receipts")
                    if (!directory.exists() && !directory.mkdirs()) return@TextButton
                    val file = File(directory, "receipt-${UUID.randomUUID()}.jpg")
                    runCatching {
                        val uri = FileProvider.getUriForFile(context,
                            "${context.packageName}.fileprovider", file)
                        pendingCameraPath = file.absolutePath
                        camera.launch(uri)
                    }.onFailure { pendingCameraPath = null; file.delete() }
                }) { Text("Камера") }
            }
            receipt?.let { path ->
                remember(path) { loadReceipt(path, 800) }?.let {
                    Image(
                        it.asImageBitmap(), "Фото чека",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clickable { viewingReceipt = true },
                        contentScale = ContentScale.Fit
                    )
                }
                TextButton(onClick = { viewingReceipt = true }) { Text("Посмотреть фото") }
                TextButton(onClick = { receipt = null }) { Text("Убрать фото") }
            }
            Button(modifier = Modifier.fillMaxWidth(), onClick = {
                onSave(
                    Expense(
                        existing?.id ?: UUID.randomUUID().toString(), title.trim(),
                        amount!!, chosenDate ?: LocalDate.now().toString(), payerId, shares, receipt
                    )
                )
            }, enabled = valid) { Text("Сохранить расход") }
        }
    }
    if (viewingReceipt) receipt?.let { ReceiptViewer(it, onClose = { viewingReceipt = false }) }
}
