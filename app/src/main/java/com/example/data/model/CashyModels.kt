package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Sara",
    val currency: String = "USD",
    val monthlySavingTarget: Double = 600.0,
    val roundUpMultiple: Int = 10,
    val roundUpGoalId: String? = null,
    val avatarPreset: String? = "default",
    val avatarUri: String? = null,
    val onboardingCompleted: Boolean = false,
    val demoSeeded: Boolean = false,
    val darkTheme: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavingsGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val targetAmount: Double = 100.0,
    val savedAmount: Double = 0.0,
    val deadlineMillis: Long = System.currentTimeMillis() + 90L * 86400_000L,
    val category: String = "Travel",
    val iconName: String = "flight",
    val photoPreset: String? = null,
    val photoUri: String? = null,
    val completed: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val progressFraction: Float
        get() = if (targetAmount <= 0.0) 0f else (savedAmount / targetAmount).toFloat().coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)
}

@Keep
@IgnoreExtraProperties
data class GoalContribution(
    @DocumentId val id: String = "",
    val userId: String = "",
    val goalId: String = "",
    val amount: Double = 0.0,
    val note: String = "",
    val source: String = "manual",
    val dateMillis: Long = System.currentTimeMillis(),
    val createdAt: Timestamp? = null
)

enum class TransactionType {
    EXPENSE,
    INCOME
}

enum class RecurringInterval {
    NONE,
    WEEKLY,
    MONTHLY
}

@Keep
@IgnoreExtraProperties
data class CashyTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = TransactionType.EXPENSE.name,
    val amount: Double = 0.0,
    val category: String = "Food",
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis(),
    val recurring: String = RecurringInterval.NONE.name,
    val roundUpAdded: Double = 0.0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val parsedType: TransactionType
        get() = TransactionType.entries.firstOrNull { it.name == type } ?: TransactionType.EXPENSE

    val parsedRecurring: RecurringInterval
        get() = RecurringInterval.entries.firstOrNull { it.name == recurring } ?: RecurringInterval.NONE
}

@Keep
@IgnoreExtraProperties
data class CategoryBudget(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "Food",
    val monthlyLimit: Double = 500.0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

enum class ReminderType {
    SAVING_DAY,
    GOAL_DEADLINE,
    BILL
}

@Keep
@IgnoreExtraProperties
data class SavingReminder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val type: String = ReminderType.SAVING_DAY.name,
    val amount: Double = 0.0,
    val dayOfMonth: Int = 1,
    val enabled: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val parsedType: ReminderType
        get() = ReminderType.entries.firstOrNull { it.name == type } ?: ReminderType.SAVING_DAY
}

enum class ChallengeKind {
    FIFTY_TWO_WEEK,
    NO_SPEND_DAY,
    FIXED_DAILY
}

@Keep
@IgnoreExtraProperties
data class SavingChallenge(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val kind: String = ChallengeKind.FIXED_DAILY.name,
    val targetDays: Int = 30,
    val dailyAmount: Double = 10.0,
    val completedDates: List<String> = emptyList(),
    val streakCount: Int = 0,
    val totalSaved: Double = 0.0,
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val parsedKind: ChallengeKind
        get() = ChallengeKind.entries.firstOrNull { it.name == kind } ?: ChallengeKind.FIXED_DAILY
}

enum class WishStatus {
    COOLING,
    SKIPPED,
    BOUGHT
}

@Keep
@IgnoreExtraProperties
data class ImpulseWishItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val price: Double = 0.0,
    val coolingHours: Int = 48,
    val targetGoalId: String = "",
    val unlockAtMillis: Long = System.currentTimeMillis() + 48L * 3600_000L,
    val status: String = WishStatus.COOLING.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val parsedStatus: WishStatus
        get() = WishStatus.entries.firstOrNull { it.name == status } ?: WishStatus.COOLING
}

@Keep
@IgnoreExtraProperties
data class CircleMember(
    val name: String = "",
    val contributed: Double = 0.0,
    val avatarColor: String = "#E6EEA6"
)

@Keep
@IgnoreExtraProperties
data class SavingsCircle(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val targetAmount: Double = 1000.0,
    val savedAmount: Double = 0.0,
    val members: List<Map<String, Any>> = emptyList(),
    val nudges: List<String> = emptyList(),
    val demoMode: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun parsedMembers(): List<CircleMember> = members.map { map ->
        CircleMember(
            name = (map["name"] as? String).orEmpty(),
            contributed = (map["contributed"] as? Number)?.toDouble() ?: 0.0,
            avatarColor = (map["avatarColor"] as? String) ?: "#E6EEA6"
        )
    }
}

// AI Coach Structured Output Model
data class CoachGoalPrediction(
    val goalName: String,
    val suggestedWeeklySaving: Double,
    val willMeetOnTime: Boolean,
    val reason: String
)

data class CoachAdvice(
    val spendingInsight: String,
    val goalPredictions: List<CoachGoalPrediction>,
    val actionableTips: List<String>,
    val isOfflineFallback: Boolean = false
)

// Category Metadata
object CashyCategories {
    val expenseCategories = listOf("Food", "Housing", "Transport", "Entertainment", "Other")
    val incomeCategories = listOf("Salary", "Freelance", "Gift", "Investment", "Other")
    val goalCategories = listOf("Travel", "Emergency", "Gear", "Home", "Education", "Other")
    val currencies = listOf(
        "USD" to "$",
        "BDT" to "৳",
        "EUR" to "€",
        "GBP" to "£",
        "JPY" to "¥",
        "INR" to "₹",
        "CAD" to "C$",
        "AUD" to "A$"
    )
}
