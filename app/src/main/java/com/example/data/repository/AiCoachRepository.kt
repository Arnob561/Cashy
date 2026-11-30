package com.example.data.repository

import android.util.Log
import com.example.data.model.CashyTransaction
import com.example.data.model.CategoryBudget
import com.example.data.model.CoachAdvice
import com.example.data.model.CoachGoalPrediction
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "AiCoachRepository"

class AiCoachRepository {
    private val coachSchema = Schema.obj(
        properties = mapOf(
            "spendingInsight" to Schema.string(description = "A concise 1-2 sentence insight about recent spending patterns"),
            "goalPredictions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "goalName" to Schema.string(),
                        "suggestedWeeklySaving" to Schema.double(),
                        "willMeetOnTime" to Schema.boolean(),
                        "reason" to Schema.string()
                    )
                ),
                description = "Predictions and weekly saving targets for each active savings goal"
            ),
            "actionableTips" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 friendly, specific, actionable money-saving tips"
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = coachSchema
            }
        )
    }

    suspend fun getSmartCoachAdvice(
        currency: String,
        transactions: List<CashyTransaction>,
        budgets: List<CategoryBudget>,
        goals: List<SavingsGoal>
    ): Result<CoachAdvice> {
        return try {
            val prompt = buildAnonymizedPrompt(currency, transactions, budgets, goals)
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Gemini returned an empty response.")
            val json = JSONObject(rawJson)
            val insight = json.getString("spendingInsight")

            val predArray = json.getJSONArray("goalPredictions")
            val predictions = (0 until predArray.length()).map { i ->
                val obj = predArray.getJSONObject(i)
                CoachGoalPrediction(
                    goalName = obj.getString("goalName"),
                    suggestedWeeklySaving = obj.optDouble("suggestedWeeklySaving", 25.0),
                    willMeetOnTime = obj.optBoolean("willMeetOnTime", true),
                    reason = obj.optString("reason", "")
                )
            }

            val tipsArray = json.getJSONArray("actionableTips")
            val tips = (0 until tipsArray.length()).map { i -> tipsArray.getString(i) }

            Result.success(
                CoachAdvice(
                    spendingInsight = insight,
                    goalPredictions = predictions,
                    actionableTips = tips,
                    isOfflineFallback = false
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini Smart Coach timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini Smart Coach failed", e)
            Result.failure(e)
        }
    }

    private fun buildAnonymizedPrompt(
        currency: String,
        transactions: List<CashyTransaction>,
        budgets: List<CategoryBudget>,
        goals: List<SavingsGoal>
    ): String {
        val totalIncome = transactions.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
        val expenses = transactions.filter { it.parsedType == TransactionType.EXPENSE }
        val totalExpense = expenses.sumOf { it.amount }
        val categoryTotals = expenses.groupBy { it.category }.mapValues { (_, list) -> list.sumOf { it.amount } }
        val now = System.currentTimeMillis()

        val goalsSummary = goals.filter { !it.completed }.joinToString("; ") { g ->
            val daysLeft = max(1L, (g.deadlineMillis - now) / 86400_000L)
            "${g.name}: saved=${g.savedAmount} of ${g.targetAmount} $currency, daysLeft=$daysLeft"
        }.ifBlank { "No active goals" }

        val budgetSummary = budgets.joinToString("; ") { b ->
            val spent = categoryTotals[b.category] ?: 0.0
            "${b.category}: spent=$spent / limit=${b.monthlyLimit} $currency"
        }.ifBlank { "No budgets set" }

        val spendingSummary = categoryTotals.entries.joinToString(", ") { "${it.key}=${it.value}" }.ifBlank { "None" }

        return """
            You are Cashy's friendly Smart Saver Coach. Analyze this anonymized personal finance snapshot and return structured JSON.
            Currency: $currency
            Recent Income: $totalIncome
            Recent Expenses: $totalExpense
            Expense Breakdown by Category: $spendingSummary
            Monthly Budgets: $budgetSummary
            Active Savings Goals: $goalsSummary
            Provide:
            1. A concise, encouraging spending insight.
            2. For each active savings goal, compute a realistic suggestedWeeklySaving, whether it willMeetOnTime based on current cashflow, and a short reason.
            3. 2-3 friendly, actionable tips tailored to the highest spending categories and budgets.
        """.trimIndent()
    }

    fun buildRuleBasedFallback(
        currency: String,
        transactions: List<CashyTransaction>,
        budgets: List<CategoryBudget>,
        goals: List<SavingsGoal>
    ): CoachAdvice {
        val income = transactions.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
        val expenses = transactions.filter { it.parsedType == TransactionType.EXPENSE }
        val totalExpense = expenses.sumOf { it.amount }
        val topCategory = expenses.groupBy { it.category }
            .mapValues { (_, l) -> l.sumOf { it.amount } }
            .maxByOrNull { it.value }

        val savingsRate = if (income > 0) (((income - totalExpense) / income) * 100).roundToInt() else 0
        val insight = if (topCategory != null) {
            "Your top spending category is ${topCategory.key}, and your current net savings rate is ${savingsRate.coerceAtLeast(0)}%."
        } else {
            "Start logging expenses to unlock personalized spending patterns and savings forecasts."
        }

        val now = System.currentTimeMillis()
        val monthlySurplus = max(50.0, income - totalExpense)
        val weeklyCapacity = monthlySurplus / 4.3

        val predictions = goals.filter { !it.completed }.map { g ->
            val remaining = max(0.0, g.targetAmount - g.savedAmount)
            val weeksLeft = max(1.0, ((g.deadlineMillis - now).toDouble() / (7.0 * 86400_000.0)))
            val neededWeekly = (remaining / weeksLeft * 100).roundToInt() / 100.0
            val onTime = neededWeekly <= weeklyCapacity
            CoachGoalPrediction(
                goalName = g.name,
                suggestedWeeklySaving = neededWeekly,
                willMeetOnTime = onTime,
                reason = if (onTime) "Fits comfortably within your current weekly surplus." else "Needs an extra push or slightly longer deadline."
            )
        }

        val overBudget = budgets.firstOrNull { b ->
            val spent = expenses.filter { it.category == b.category }.sumOf { it.amount }
            spent > b.monthlyLimit * 0.85
        }

        val tips = buildList {
            if (overBudget != null) {
                add("Watch your ${overBudget.category} budget — you're above 85% of your monthly limit.")
            } else {
                add("Enable automatic Round-Ups to the nearest 10 to grow your top goal effortlessly.")
            }
            add("Try a 48-hour Impulse Buy Delay before non-essential purchases over 30 $currency.")
            add("Automate a weekly transfer right after payday to keep your streak alive.")
        }

        return CoachAdvice(
            spendingInsight = insight,
            goalPredictions = predictions,
            actionableTips = tips,
            isOfflineFallback = true
        )
    }
}
