package com.example.sharingcommonexpenses

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class LedgerStore(private val context: Context) {
    private val file get() = AtomicFile(context.filesDir.resolve("ledger.json"))

    fun load(): List<ExpenseGroup> = try {
        val array = JSONArray(file.openRead().bufferedReader().use { it.readText() })
        (0 until array.length()).map { index ->
            val group = array.getJSONObject(index)
            ExpenseGroup(
                id = group.getString("id"),
                name = group.getString("name"),
                members = group.getJSONArray("members").objects().map {
                    Member(it.getString("id"), it.getString("name"))
                },
                expenses = group.getJSONArray("expenses").objects().map {
                    val shares = it.getJSONObject("shares")
                    Expense(
                        id = it.getString("id"), title = it.getString("title"),
                        amount = it.getLong("amount"), date = it.getString("date"),
                        payerId = it.getString("payerId"),
                        shares = shares.keys().asSequence()
                            .associateWith { key -> shares.getLong(key) },
                        receipt = if (it.isNull("receipt")) null else it.optString("receipt")
                            .takeIf { path -> path.isNotBlank() }
                    )
                },
                repayments = group.getJSONArray("repayments").objects().map {
                    Repayment(
                        it.getString("id"), it.getString("fromId"),
                        it.getString("toId"), it.getLong("amount"), it.getString("date")
                    )
                }
            )
        }
    } catch (_: java.io.FileNotFoundException) {
        emptyList()
    }

    fun save(groups: List<ExpenseGroup>) {
        val array = JSONArray()
        groups.forEach { group ->
            array.put(JSONObject().apply {
                put("id", group.id); put("name", group.name)
                put("members", JSONArray().apply {
                    group.members.forEach { member ->
                        put(JSONObject().put("id", member.id).put("name", member.name))
                    }
                })
                put("expenses", JSONArray().apply {
                    group.expenses.forEach { expense ->
                        put(JSONObject().apply {
                            put("id", expense.id); put("title", expense.title)
                            put("amount", expense.amount); put("date", expense.date)
                            put("payerId", expense.payerId); put("receipt", expense.receipt)
                            put(
                                "shares",
                                JSONObject().apply {
                                    expense.shares.forEach { (id, amount) ->
                                        put(
                                            id,
                                            amount
                                        )
                                    }
                                })
                        })
                    }
                })
                put("repayments", JSONArray().apply {
                    group.repayments.forEach { repayment ->
                        put(JSONObject().apply {
                            put("id", repayment.id); put("fromId", repayment.fromId)
                            put("toId", repayment.toId); put("amount", repayment.amount)
                            put("date", repayment.date)
                        })
                    }
                })
            })
        }
        val target = file
        val output = target.startWrite()
        try {
            output.write(array.toString().toByteArray(Charsets.UTF_8))
            target.finishWrite(output)
        } catch (error: Exception) {
            target.failWrite(output)
            throw error
        }
    }

    fun removeReceiptsOf(group: ExpenseGroup, remaining: List<ExpenseGroup>) {
        val retained = remaining.flatMap { it.expenses }.mapNotNull { it.receipt }.toSet()
        val directory = context.filesDir.canonicalFile
        val receiptDirectory = File(directory, "receipts").canonicalFile
        group.expenses.mapNotNull { it.receipt }.filterNot { it in retained }.forEach { path ->
            runCatching {
                val receipt = File(path).canonicalFile
                if (receipt.parentFile in setOf(directory, receiptDirectory) &&
                    receipt.name.startsWith("receipt-")) receipt.delete()
            }
        }
    }
}

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
