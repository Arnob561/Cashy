package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalPreferencesManager
import com.example.data.local.LocalSecurityPrefs
import com.example.data.model.CashyTransaction
import com.example.data.model.CategoryBudget
import com.example.data.model.ChallengeKind
import com.example.data.model.GoalContribution
import com.example.data.model.ImpulseWishItem
import com.example.data.model.RecurringInterval
import com.example.data.model.ReminderType
import com.example.data.model.SavingChallenge
import com.example.data.model.SavingReminder
import com.example.data.model.SavingsCircle
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.repository.CashyRepository
import com.example.util.CsvJsonExporter
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

private const val VM_TAG = "CashyViewModel"
private const val STOP_TIMEOUT_MS = 5000L

class CashyViewModel(
    private val repository: CashyRepository,
    private val localPrefs: LocalPreferencesManager,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toSafeStateFlow(label: String): StateFlow<DataState<T>> =
        this.map<T, DataState<T>> { DataState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(VM_TAG, "Error observing $label", root)
                emit(DataState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = DataState.Loading
            )

    val profileState: StateFlow<DataState<UserProfile?>> =
        repository.observeProfile(currentUserId).toSafeStateFlow("profile")

    val goalsState: StateFlow<DataState<List<SavingsGoal>>> =
        repository.observeGoals(currentUserId).toSafeStateFlow("goals")

    val contributionsState: StateFlow<DataState<List<GoalContribution>>> =
        repository.observeContributions(currentUserId).toSafeStateFlow("contributions")

    val transactionsState: StateFlow<DataState<List<CashyTransaction>>> =
        repository.observeTransactions(currentUserId).toSafeStateFlow("transactions")

    val budgetsState: StateFlow<DataState<List<CategoryBudget>>> =
        repository.observeBudgets(currentUserId).toSafeStateFlow("budgets")

    val remindersState: StateFlow<DataState<List<SavingReminder>>> =
        repository.observeReminders(currentUserId).toSafeStateFlow("reminders")

    val challengesState: StateFlow<DataState<List<SavingChallenge>>> =
        repository.observeChallenges(currentUserId).toSafeStateFlow("challenges")

    val wishlistState: StateFlow<DataState<List<ImpulseWishItem>>> =
        repository.observeWishlist(currentUserId).toSafeStateFlow("wishlist")

    val circlesState: StateFlow<DataState<List<SavingsCircle>>> =
        repository.observeCircles(currentUserId).toSafeStateFlow("circles")

    val securityPrefs: StateFlow<LocalSecurityPrefs> =
        localPrefs.prefsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = LocalSecurityPrefs()
        )

    private val _pinUnlocked = MutableStateFlow(false)
    val pinUnlocked: StateFlow<Boolean> = _pinUnlocked.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun verifyAndUnlockPin(enteredPin: String): Boolean {
        val prefs = securityPrefs.value
        val ok = localPrefs.verifyPin(enteredPin, prefs.pinHash)
        if (ok) {
            _pinUnlocked.value = true
        } else {
            _toastMessage.value = "Incorrect PIN. Please try again."
        }
        return ok
    }

    fun setPin(pin: String?) {
        viewModelScope.launch {
            localPrefs.setPin(pin)
            if (!pin.isNullOrBlank()) {
                _pinUnlocked.value = true
                _toastMessage.value = "PIN lock enabled"
            } else {
                _toastMessage.value = "PIN lock disabled"
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.setNotificationsEnabled(enabled)
        }
    }

    fun completeOnboarding(
        name: String,
        currency: String,
        firstGoalName: String,
        firstGoalTarget: Double,
        firstGoalPreset: String?,
        optionalPin: String?,
        seedDemo: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                if (!optionalPin.isNullOrBlank()) {
                    localPrefs.setPin(optionalPin)
                    _pinUnlocked.value = true
                }
                val profileResult = repository.saveOrUpdateProfile(
                    name = name,
                    currency = currency,
                    monthlySavingTarget = 600.0,
                    roundUpMultiple = 10,
                    roundUpGoalId = null,
                    avatarPreset = "default",
                    avatarUri = null,
                    onboardingCompleted = true,
                    demoSeeded = seedDemo,
                    darkTheme = true
                )
                if (profileResult.isFailure) {
                    _toastMessage.value = profileResult.exceptionOrNull()?.localizedMessage ?: "Failed to save profile"
                    return@launch
                }
                if (seedDemo) {
                    repository.seedDemoDataIfNeeded(currentUserId)
                }
                if (firstGoalName.isNotBlank() && firstGoalTarget > 0) {
                    repository.createGoal(
                        name = firstGoalName,
                        targetAmount = firstGoalTarget,
                        savedAmount = 0.0,
                        deadlineMillis = System.currentTimeMillis() + 180L * 86400_000L,
                        category = "Travel",
                        iconName = "star",
                        photoPreset = firstGoalPreset
                    )
                }
                _toastMessage.value = "Welcome to Cashy, ${name.ifBlank { "Saver" }}!"
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateProfile(
        name: String,
        currency: String,
        roundUpMultiple: Int,
        roundUpGoalId: String?,
        avatarPreset: String?,
        avatarUri: String?,
        darkTheme: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.saveOrUpdateProfile(
                name = name,
                currency = currency,
                monthlySavingTarget = 600.0,
                roundUpMultiple = roundUpMultiple,
                roundUpGoalId = roundUpGoalId,
                avatarPreset = avatarPreset,
                avatarUri = avatarUri,
                onboardingCompleted = true,
                demoSeeded = true,
                darkTheme = darkTheme
            )
            _toastMessage.value = if (res.isSuccess) "Profile updated" else res.exceptionOrNull()?.localizedMessage ?: "Update failed"
        }
    }

    fun toggleDarkTheme(dark: Boolean) {
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("darkTheme" to dark))
        }
    }

    fun createGoal(
        name: String,
        targetAmount: Double,
        savedAmount: Double,
        deadlineMillis: Long,
        category: String,
        iconName: String,
        photoPreset: String?,
        photoUri: String?
    ) {
        viewModelScope.launch {
            val res = repository.createGoal(name, targetAmount, savedAmount, deadlineMillis, category, iconName, photoPreset, photoUri)
            _toastMessage.value = if (res.isSuccess) "Goal created!" else res.exceptionOrNull()?.localizedMessage ?: "Could not create goal"
        }
    }

    fun updateGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            val res = repository.updateGoal(goal)
            _toastMessage.value = if (res.isSuccess) "Goal updated" else res.exceptionOrNull()?.localizedMessage ?: "Could not update goal"
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            val res = repository.deleteGoal(goalId)
            _toastMessage.value = if (res.isSuccess) "Goal deleted" else res.exceptionOrNull()?.localizedMessage ?: "Could not delete goal"
        }
    }

    fun contributeToGoal(goal: SavingsGoal, amountDelta: Double, note: String, source: String = "manual") {
        viewModelScope.launch {
            val res = repository.addGoalContribution(goal, amountDelta, note, source)
            _toastMessage.value = if (res.isSuccess) {
                if (amountDelta > 0) "Added to ${goal.name}" else "Withdrew from ${goal.name}"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Action failed"
            }
        }
    }

    fun markGoalCompleted(goal: SavingsGoal) {
        viewModelScope.launch {
            val res = repository.updateGoal(
                goal.copy(
                    savedAmount = maxOf(goal.savedAmount, goal.targetAmount),
                    completed = true
                )
            )
            _toastMessage.value = if (res.isSuccess) "Goal completed!" else "Could not update goal"
        }
    }

    fun addTransaction(
        type: TransactionType,
        amount: Double,
        category: String,
        note: String,
        dateMillis: Long,
        recurring: RecurringInterval,
        roundUpAdded: Double,
        roundUpGoal: SavingsGoal?
    ) {
        viewModelScope.launch {
            val res = repository.addTransaction(type, amount, category, note, dateMillis, recurring, roundUpAdded, roundUpGoal)
            _toastMessage.value = if (res.isSuccess) {
                if (roundUpAdded > 0 && roundUpGoal != null) {
                    "Saved + round-up added to ${roundUpGoal.name}!"
                } else {
                    "${if (type == TransactionType.INCOME) "Income" else "Expense"} added"
                }
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save transaction"
            }
        }
    }

    fun updateTransaction(tx: CashyTransaction) {
        viewModelScope.launch {
            val res = repository.updateTransaction(tx)
            _toastMessage.value = if (res.isSuccess) "Transaction updated" else "Failed to update"
        }
    }

    fun deleteTransaction(txId: String) {
        viewModelScope.launch {
            val res = repository.deleteTransaction(txId)
            _toastMessage.value = if (res.isSuccess) "Transaction deleted" else "Failed to delete"
        }
    }

    fun upsertBudget(category: String, monthlyLimit: Double, existingId: String? = null) {
        viewModelScope.launch {
            val res = repository.upsertBudget(category, monthlyLimit, existingId)
            _toastMessage.value = if (res.isSuccess) "Budget saved" else "Failed to save budget"
        }
    }

    fun deleteBudget(budgetId: String) {
        viewModelScope.launch {
            repository.deleteBudget(budgetId)
        }
    }

    fun saveReminder(title: String, type: ReminderType, amount: Double, dayOfMonth: Int, enabled: Boolean, existingId: String? = null) {
        viewModelScope.launch {
            val res = repository.saveReminder(title, type, amount, dayOfMonth, enabled, existingId)
            _toastMessage.value = if (res.isSuccess) "Reminder saved" else "Failed to save reminder"
        }
    }

    fun toggleReminder(reminder: SavingReminder) {
        viewModelScope.launch {
            repository.saveReminder(
                title = reminder.title,
                type = reminder.parsedType,
                amount = reminder.amount,
                dayOfMonth = reminder.dayOfMonth,
                enabled = !reminder.enabled,
                existingId = reminder.id
            )
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            repository.deleteReminder(reminderId)
        }
    }

    fun createChallenge(title: String, kind: ChallengeKind, targetDays: Int, dailyAmount: Double) {
        viewModelScope.launch {
            val res = repository.createChallenge(title, kind, targetDays, dailyAmount)
            _toastMessage.value = if (res.isSuccess) "Challenge started!" else "Could not create challenge"
        }
    }

    fun checkInChallengeToday(challenge: SavingChallenge) {
        viewModelScope.launch {
            val res = repository.checkInChallengeToday(challenge)
            _toastMessage.value = if (res.isSuccess) "Check-in complete! Streak +1" else "Check-in failed"
        }
    }

    fun deleteChallenge(challengeId: String) {
        viewModelScope.launch {
            repository.deleteChallenge(challengeId)
        }
    }

    fun addWishItem(title: String, price: Double, coolingHours: Int, targetGoalId: String) {
        viewModelScope.launch {
            val res = repository.addWishItem(title, price, coolingHours, targetGoalId)
            _toastMessage.value = if (res.isSuccess) "Added to ${coolingHours}h cooling-off list" else "Failed to add item"
        }
    }

    fun resolveWishItem(item: ImpulseWishItem, skipAndSave: Boolean, targetGoal: SavingsGoal?) {
        viewModelScope.launch {
            val res = repository.resolveWishItem(item, skipAndSave, targetGoal)
            _toastMessage.value = if (res.isSuccess) {
                if (skipAndSave) "Awesome willpower! Saved to goal." else "Marked as bought."
            } else {
                "Failed to update item"
            }
        }
    }

    fun deleteWishItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteWishItem(itemId)
        }
    }

    fun createCircle(name: String, targetAmount: Double, initialContribution: Double) {
        viewModelScope.launch {
            val res = repository.createCircle(name, targetAmount, initialContribution)
            _toastMessage.value = if (res.isSuccess) "Demo circle created" else "Failed to create circle"
        }
    }

    fun contributeToCircle(circle: SavingsCircle, amount: Double) {
        viewModelScope.launch {
            val res = repository.contributeToCircle(circle, amount)
            _toastMessage.value = if (res.isSuccess) "Contribution added!" else "Failed to contribute"
        }
    }

    fun sendCircleNudge(circle: SavingsCircle, targetMember: String) {
        viewModelScope.launch {
            val res = repository.sendCircleNudge(circle, targetMember)
            _toastMessage.value = if (res.isSuccess) "Friendly nudge sent to $targetMember!" else "Failed to nudge"
        }
    }

    fun deleteCircle(circleId: String) {
        viewModelScope.launch {
            repository.deleteCircle(circleId)
        }
    }

    fun importJsonData(jsonString: String) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val parsed = CsvJsonExporter.parseImportedJson(jsonString)
                val res = repository.importData(parsed.goals, parsed.transactions, parsed.budgets)
                _toastMessage.value = if (res.isSuccess) {
                    "Imported ${parsed.goals.size} goals & ${parsed.transactions.size} transactions"
                } else {
                    "Import failed"
                }
            } catch (e: Exception) {
                _toastMessage.value = "Invalid JSON file: ${e.localizedMessage}"
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun resetAndReseedDemoData() {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val cleared = repository.clearAllUserCollections()
                if (cleared.isSuccess) {
                    repository.seedDemoDataIfNeeded(currentUserId)
                    _toastMessage.value = "Demo data reset cleanly"
                } else {
                    _toastMessage.value = "Failed to reset data"
                }
            } finally {
                _isBusy.value = false
            }
        }
    }
}
