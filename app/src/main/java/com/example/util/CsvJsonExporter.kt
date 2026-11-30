package com.example.util

import com.example.data.model.CashyTransaction
import com.example.data.model.CategoryBudget
import com.example.data.model.SavingsGoal
import org.json.JSONArray
import org.json.JSONObject

object CsvJsonExporter {
    fun exportTransactionsCsv(transactions: List<CashyTransaction>): String {
        val sb = StringBuilder("id,type,amount,category,note,dateMillis,recurring,roundUpAdded\n")
        transactions.forEach { tx ->
            val safeNote = tx.note.replace("\"", "\"\"")
            sb.append("${tx.id},${tx.type},${tx.amount},\"${tx.category}\",\"$safeNote\",${tx.dateMillis},${tx.recurring},${tx.roundUpAdded}\n")
        }
        return sb.toString()
    }

    fun exportAllJson(
        goals: List<SavingsGoal>,
        transactions: List<CashyTransaction>,
        budgets: List<CategoryBudget>
    ): String {
        val root = JSONObject()
        root.put("exportedAtMillis", System.currentTimeMillis())

        val goalsArr = JSONArray()
        goals.forEach { g ->
            goalsArr.put(
                JSONObject().apply {
                    put("name", g.name)
                    put("targetAmount", g.targetAmount)
                    put("savedAmount", g.savedAmount)
                    put("deadlineMillis", g.deadlineMillis)
                    put("category", g.category)
                    put("iconName", g.iconName)
                    put("photoPreset", g.photoPreset ?: "")
                    put("completed", g.completed)
                }
            )
        }
        root.put("goals", goalsArr)

        val txArr = JSONArray()
        transactions.forEach { t ->
            txArr.put(
                JSONObject().apply {
                    put("type", t.type)
                    put("amount", t.amount)
                    put("category", t.category)
                    put("note", t.note)
                    put("dateMillis", t.dateMillis)
                    put("recurring", t.recurring)
                    put("roundUpAdded", t.roundUpAdded)
                }
            )
        }
        root.put("transactions", txArr)

        val budgetsArr = JSONArray()
        budgets.forEach { b ->
            budgetsArr.put(
                JSONObject().apply {
                    put("category", b.category)
                    put("monthlyLimit", b.monthlyLimit)
                }
            )
        }
        root.put("budgets", budgetsArr)

        return root.toString(2)
    }

    data class ImportedData(
        val goals: List<SavingsGoal>,
        val transactions: List<CashyTransaction>,
        val budgets: List<CategoryBudget>
    )

    fun parseImportedJson(jsonString: String): ImportedData {
        val root = JSONObject(jsonString)
        val goalsList = mutableListOf<SavingsGoal>()
        val goalsArr = root.optJSONArray("goals") ?: JSONArray()
        for (i in 0 until goalsArr.length()) {
            val o = goalsArr.getJSONObject(i)
            val name = o.optString("name", "").trim()
            val target = o.optDouble("targetAmount", 0.0)
            if (name.isNotBlank() && target > 0) {
                goalsList.add(
                    SavingsGoal(
                        name = name.take(80),
                        targetAmount = target,
                        savedAmount = o.optDouble("savedAmount", 0.0).coerceAtLeast(0.0),
                        deadlineMillis = o.optLong("deadlineMillis", System.currentTimeMillis() + 90L * 86400_000L),
                        category = o.optString("category", "Other").take(40),
                        iconName = o.optString("iconName", "star").take(40),
                        photoPreset = o.optString("photoPreset", "").ifBlank { null },
                        completed = o.optBoolean("completed", false)
                    )
                )
            }
        }

        val txList = mutableListOf<CashyTransaction>()
        val txArr = root.optJSONArray("transactions") ?: JSONArray()
        for (i in 0 until txArr.length()) {
            val o = txArr.getJSONObject(i)
            val amount = o.optDouble("amount", 0.0)
            if (amount > 0) {
                val rawType = o.optString("type", "EXPENSE")
                val safeType = if (rawType == "INCOME") "INCOME" else "EXPENSE"
                val rawRec = o.optString("recurring", "NONE")
                val safeRec = if (rawRec in listOf("NONE", "WEEKLY", "MONTHLY")) rawRec else "NONE"
                txList.add(
                    CashyTransaction(
                        type = safeType,
                        amount = amount,
                        category = o.optString("category", "Other").take(40),
                        note = o.optString("note", "").take(200),
                        dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                        recurring = safeRec,
                        roundUpAdded = o.optDouble("roundUpAdded", 0.0).coerceAtLeast(0.0)
                    )
                )
            }
        }

        val budgetList = mutableListOf<CategoryBudget>()
        val bArr = root.optJSONArray("budgets") ?: JSONArray()
        for (i in 0 until bArr.length()) {
            val o = bArr.getJSONObject(i)
            val limit = o.optDouble("monthlyLimit", 0.0)
            val cat = o.optString("category", "").trim()
            if (cat.isNotBlank() && limit > 0) {
                budgetList.add(CategoryBudget(category = cat.take(40), monthlyLimit = limit))
            }
        }

        return ImportedData(goalsList, txList, budgetList)
    }
}
