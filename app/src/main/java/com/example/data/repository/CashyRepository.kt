package com.example.data.repository

import android.content.Context
import com.example.R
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
import com.example.data.model.WishStatus
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CashyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private inline fun <reified T> observeSubcollection(
        userId: String,
        collectionName: String
    ): Flow<List<T>> = flow {
        val path = "users/$userId/$collectionName"
        emitAll(
            userDoc(userId).collection(collectionName)
                .snapshots()
                .map { snap ->
                    snap.toObjects(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId).snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeGoals(userId: String): Flow<List<SavingsGoal>> =
        observeSubcollection(userId, "goals")

    fun observeContributions(userId: String): Flow<List<GoalContribution>> =
        observeSubcollection(userId, "contributions")

    fun observeTransactions(userId: String): Flow<List<CashyTransaction>> =
        observeSubcollection(userId, "transactions")

    fun observeBudgets(userId: String): Flow<List<CategoryBudget>> =
        observeSubcollection(userId, "budgets")

    fun observeReminders(userId: String): Flow<List<SavingReminder>> =
        observeSubcollection(userId, "reminders")

    fun observeChallenges(userId: String): Flow<List<SavingChallenge>> =
        observeSubcollection(userId, "challenges")

    fun observeWishlist(userId: String): Flow<List<ImpulseWishItem>> =
        observeSubcollection(userId, "wishlist")

    fun observeCircles(userId: String): Flow<List<SavingsCircle>> =
        observeSubcollection(userId, "circles")

    suspend fun saveOrUpdateProfile(
        name: String,
        currency: String,
        monthlySavingTarget: Double,
        roundUpMultiple: Int,
        roundUpGoalId: String?,
        avatarPreset: String?,
        avatarUri: String?,
        onboardingCompleted: Boolean,
        demoSeeded: Boolean,
        darkTheme: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid)
        return try {
            val exists = docRef.get().await().exists()
            val cleanName = name.trim().take(60).ifBlank { "Saver" }
            val cleanCurrency = currency.trim().take(8).ifBlank { "USD" }
            val safeMultiple = if (roundUpMultiple in listOf(0, 10, 50, 100)) roundUpMultiple else 10
            if (exists) {
                val updates = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "currency" to cleanCurrency,
                    "monthlySavingTarget" to monthlySavingTarget.coerceAtLeast(0.0),
                    "roundUpMultiple" to safeMultiple,
                    "onboardingCompleted" to onboardingCompleted,
                    "demoSeeded" to demoSeeded,
                    "darkTheme" to darkTheme,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!roundUpGoalId.isNullOrBlank()) updates["roundUpGoalId"] = roundUpGoalId.take(128)
                if (!avatarPreset.isNullOrBlank()) updates["avatarPreset"] = avatarPreset.take(64)
                if (!avatarUri.isNullOrBlank()) updates["avatarUri"] = avatarUri.take(500)
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "currency" to cleanCurrency,
                    "monthlySavingTarget" to monthlySavingTarget.coerceAtLeast(0.0),
                    "roundUpMultiple" to safeMultiple,
                    "roundUpGoalId" to roundUpGoalId?.take(128),
                    "avatarPreset" to avatarPreset?.take(64),
                    "avatarUri" to avatarUri?.take(500),
                    "onboardingCompleted" to onboardingCompleted,
                    "demoSeeded" to demoSeeded,
                    "darkTheme" to darkTheme,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid)
        return try {
            val payload = fields.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createGoal(
        name: String,
        targetAmount: Double,
        savedAmount: Double,
        deadlineMillis: Long,
        category: String,
        iconName: String,
        photoPreset: String? = null,
        photoUri: String? = null
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid).collection("goals").document()
        return try {
            val cleanTarget = targetAmount.coerceAtLeast(1.0)
            val cleanSaved = savedAmount.coerceAtLeast(0.0)
            val payload = mapOf(
                "userId" to uid,
                "name" to name.trim().take(80).ifBlank { "My Goal" },
                "targetAmount" to cleanTarget,
                "savedAmount" to cleanSaved,
                "deadlineMillis" to deadlineMillis.coerceAtLeast(1L),
                "category" to category.trim().take(40).ifBlank { "Other" },
                "iconName" to iconName.trim().take(40).ifBlank { "star" },
                "photoPreset" to photoPreset?.take(64)?.ifBlank { null },
                "photoUri" to photoUri?.take(500)?.ifBlank { null },
                "completed" to (cleanSaved >= cleanTarget),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateGoal(goal: SavingsGoal): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid).collection("goals").document(goal.id)
        return try {
            val payload = mutableMapOf<String, Any>(
                "name" to goal.name.trim().take(80).ifBlank { "Goal" },
                "targetAmount" to goal.targetAmount.coerceAtLeast(1.0),
                "savedAmount" to goal.savedAmount.coerceAtLeast(0.0),
                "deadlineMillis" to goal.deadlineMillis.coerceAtLeast(1L),
                "category" to goal.category.trim().take(40).ifBlank { "Other" },
                "iconName" to goal.iconName.trim().take(40).ifBlank { "star" },
                "completed" to goal.completed,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!goal.photoPreset.isNullOrBlank()) payload["photoPreset"] = goal.photoPreset.take(64)
            if (!goal.photoUri.isNullOrBlank()) payload["photoUri"] = goal.photoUri.take(500)
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> =
        deleteDocument("goals", goalId)

    suspend fun addGoalContribution(
        goal: SavingsGoal,
        amountDelta: Double,
        note: String,
        source: String = "manual"
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (amountDelta == 0.0) return Result.success(Unit)
        val goalRef = userDoc(uid).collection("goals").document(goal.id)
        val contribRef = userDoc(uid).collection("contributions").document()
        return try {
            val newSaved = (goal.savedAmount + amountDelta).coerceAtLeast(0.0)
            val isDone = newSaved >= goal.targetAmount
            val batch = db.batch()
            batch.update(
                goalRef,
                mapOf(
                    "savedAmount" to newSaved,
                    "completed" to isDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                contribRef,
                mapOf(
                    "userId" to uid,
                    "goalId" to goal.id,
                    "amount" to amountDelta,
                    "note" to note.trim().take(160),
                    "source" to source.trim().take(40).ifBlank { "manual" },
                    "dateMillis" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, goalRef.path)
            Result.failure(e)
        }
    }

    suspend fun addTransaction(
        type: TransactionType,
        amount: Double,
        category: String,
        note: String,
        dateMillis: Long,
        recurring: RecurringInterval,
        roundUpAdded: Double = 0.0,
        roundUpGoal: SavingsGoal? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val txRef = userDoc(uid).collection("transactions").document()
        return try {
            val batch = db.batch()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to type.name,
                    "amount" to amount.coerceAtLeast(0.01),
                    "category" to category.trim().take(40).ifBlank { "Other" },
                    "note" to note.trim().take(200),
                    "dateMillis" to dateMillis.coerceAtLeast(1L),
                    "recurring" to recurring.name,
                    "roundUpAdded" to roundUpAdded.coerceAtLeast(0.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (roundUpAdded > 0.0 && roundUpGoal != null) {
                val goalRef = userDoc(uid).collection("goals").document(roundUpGoal.id)
                val contribRef = userDoc(uid).collection("contributions").document()
                val newSaved = roundUpGoal.savedAmount + roundUpAdded
                batch.update(
                    goalRef,
                    mapOf(
                        "savedAmount" to newSaved,
                        "completed" to (newSaved >= roundUpGoal.targetAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    contribRef,
                    mapOf(
                        "userId" to uid,
                        "goalId" to roundUpGoal.id,
                        "amount" to roundUpAdded,
                        "note" to "Round-up from ${category.trim()}",
                        "source" to "roundup",
                        "dateMillis" to dateMillis.coerceAtLeast(1L),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, txRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateTransaction(tx: CashyTransaction): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid).collection("transactions").document(tx.id)
        return try {
            docRef.update(
                mapOf(
                    "type" to tx.type,
                    "amount" to tx.amount.coerceAtLeast(0.01),
                    "category" to tx.category.trim().take(40).ifBlank { "Other" },
                    "note" to tx.note.trim().take(200),
                    "dateMillis" to tx.dateMillis.coerceAtLeast(1L),
                    "recurring" to tx.recurring,
                    "roundUpAdded" to tx.roundUpAdded.coerceAtLeast(0.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(txId: String): Result<Unit> =
        deleteDocument("transactions", txId)

    suspend fun upsertBudget(category: String, monthlyLimit: Double, existingId: String? = null): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val col = userDoc(uid).collection("budgets")
        val docRef = if (existingId.isNullOrBlank()) col.document() else col.document(existingId)
        return try {
            if (existingId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "category" to category.trim().take(40),
                        "monthlyLimit" to monthlyLimit.coerceAtLeast(1.0),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "category" to category.trim().take(40),
                        "monthlyLimit" to monthlyLimit.coerceAtLeast(1.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteBudget(budgetId: String): Result<Unit> = deleteDocument("budgets", budgetId)

    suspend fun saveReminder(
        title: String,
        type: ReminderType,
        amount: Double,
        dayOfMonth: Int,
        enabled: Boolean,
        existingId: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val col = userDoc(uid).collection("reminders")
        val docRef = if (existingId.isNullOrBlank()) col.document() else col.document(existingId)
        return try {
            if (existingId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to title.trim().take(80).ifBlank { "Saving Reminder" },
                        "type" to type.name,
                        "amount" to amount.coerceAtLeast(0.0),
                        "dayOfMonth" to dayOfMonth.coerceIn(1, 31),
                        "enabled" to enabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title.trim().take(80).ifBlank { "Saving Reminder" },
                        "type" to type.name,
                        "amount" to amount.coerceAtLeast(0.0),
                        "dayOfMonth" to dayOfMonth.coerceIn(1, 31),
                        "enabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(reminderId: String): Result<Unit> = deleteDocument("reminders", reminderId)

    suspend fun createChallenge(
        title: String,
        kind: ChallengeKind,
        targetDays: Int,
        dailyAmount: Double
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid).collection("challenges").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(80).ifBlank { "Savings Challenge" },
                    "kind" to kind.name,
                    "targetDays" to targetDays.coerceIn(1, 366),
                    "dailyAmount" to dailyAmount.coerceAtLeast(0.0),
                    "completedDates" to emptyList<String>(),
                    "streakCount" to 0,
                    "totalSaved" to 0.0,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun checkInChallengeToday(challenge: SavingChallenge): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (challenge.completedDates.contains(todayStr)) return Result.success(Unit)
        val docRef = userDoc(uid).collection("challenges").document(challenge.id)
        return try {
            val updatedDates = (challenge.completedDates + todayStr).takeLast(366)
            val addAmount = when (challenge.parsedKind) {
                ChallengeKind.FIFTY_TWO_WEEK -> (updatedDates.size * 5.0).coerceAtLeast(challenge.dailyAmount)
                ChallengeKind.NO_SPEND_DAY -> challenge.dailyAmount
                ChallengeKind.FIXED_DAILY -> challenge.dailyAmount
            }
            docRef.update(
                mapOf(
                    "completedDates" to updatedDates,
                    "streakCount" to (challenge.streakCount + 1),
                    "totalSaved" to (challenge.totalSaved + addAmount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteChallenge(challengeId: String): Result<Unit> = deleteDocument("challenges", challengeId)

    suspend fun addWishItem(
        title: String,
        price: Double,
        coolingHours: Int,
        targetGoalId: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid).collection("wishlist").document()
        return try {
            val hours = coolingHours.coerceIn(24, 72)
            val unlockAt = System.currentTimeMillis() + hours * 3600_000L
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(80).ifBlank { "Impulse Item" },
                    "price" to price.coerceAtLeast(1.0),
                    "coolingHours" to hours,
                    "targetGoalId" to targetGoalId.take(128),
                    "unlockAtMillis" to unlockAt,
                    "status" to WishStatus.COOLING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resolveWishItem(
        item: ImpulseWishItem,
        skipAndSave: Boolean,
        targetGoal: SavingsGoal?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val wishRef = userDoc(uid).collection("wishlist").document(item.id)
        return try {
            val batch = db.batch()
            val newStatus = if (skipAndSave) WishStatus.SKIPPED.name else WishStatus.BOUGHT.name
            batch.update(
                wishRef,
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (skipAndSave && targetGoal != null) {
                val goalRef = userDoc(uid).collection("goals").document(targetGoal.id)
                val contribRef = userDoc(uid).collection("contributions").document()
                val newSaved = targetGoal.savedAmount + item.price
                batch.update(
                    goalRef,
                    mapOf(
                        "savedAmount" to newSaved,
                        "completed" to (newSaved >= targetGoal.targetAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    contribRef,
                    mapOf(
                        "userId" to uid,
                        "goalId" to targetGoal.id,
                        "amount" to item.price,
                        "note" to "Skipped impulse buy: ${item.title}",
                        "source" to "impulse_skip",
                        "dateMillis" to System.currentTimeMillis(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, wishRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteWishItem(itemId: String): Result<Unit> = deleteDocument("wishlist", itemId)

    suspend fun createCircle(name: String, targetAmount: Double, initialYouContribution: Double): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid).collection("circles").document()
        return try {
            val demoMembers = listOf(
                mapOf("name" to "You", "contributed" to initialYouContribution.coerceAtLeast(0.0), "avatarColor" to "#E6EEA6"),
                mapOf("name" to "Maya (Demo)", "contributed" to 320.0, "avatarColor" to "#F3CEDB"),
                mapOf("name" to "Leo (Demo)", "contributed" to 210.0, "avatarColor" to "#D7EAD8")
            )
            val totalSaved = initialYouContribution.coerceAtLeast(0.0) + 530.0
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to name.trim().take(80).ifBlank { "Savings Squad" },
                    "targetAmount" to targetAmount.coerceAtLeast(10.0),
                    "savedAmount" to totalSaved,
                    "members" to demoMembers,
                    "nudges" to listOf("Maya joined the circle and added 320!"),
                    "demoMode" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun contributeToCircle(circle: SavingsCircle, amount: Double): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (amount <= 0.0) return Result.success(Unit)
        val docRef = userDoc(uid).collection("circles").document(circle.id)
        return try {
            val updatedMembers = circle.parsedMembers().mapIndexed { idx, m ->
                val newAmount = if (idx == 0) m.contributed + amount else m.contributed
                mapOf("name" to m.name, "contributed" to newAmount, "avatarColor" to m.avatarColor)
            }
            val newNudges = (listOf("You contributed ${amount.toInt()} to ${circle.name}!") + circle.nudges).take(20)
            docRef.update(
                mapOf(
                    "savedAmount" to (circle.savedAmount + amount),
                    "members" to updatedMembers,
                    "nudges" to newNudges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendCircleNudge(circle: SavingsCircle, targetMember: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = userDoc(uid).collection("circles").document(circle.id)
        return try {
            val message = "You nudged $targetMember: Keep the streak going!"
            val newNudges = (listOf(message) + circle.nudges).take(20)
            docRef.update(
                mapOf(
                    "nudges" to newNudges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCircle(circleId: String): Result<Unit> = deleteDocument("circles", circleId)

    private suspend fun deleteDocument(collection: String, docId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (docId.isBlank()) return Result.failure(IllegalArgumentException("Blank doc ID"))
        val docRef = userDoc(uid).collection(collection).document(docId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedDemoDataIfNeeded(userId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val existingGoals = userDoc(uid).collection("goals").limit(1).get().await()
            if (!existingGoals.isEmpty) return Result.success(Unit)

            val now = System.currentTimeMillis()
            val day = 86400_000L
            val batch = db.batch()

            // Goals matching design image + presets
            val japanRef = userDoc(uid).collection("goals").document()
            batch.set(
                japanRef,
                mapOf(
                    "userId" to uid,
                    "name" to "Trip to Japan",
                    "targetAmount" to 5000.0,
                    "savedAmount" to 3200.0,
                    "deadlineMillis" to (now + 195L * day),
                    "category" to "Travel",
                    "iconName" to "flight",
                    "photoPreset" to "japan",
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val emergencyRef = userDoc(uid).collection("goals").document()
            batch.set(
                emergencyRef,
                mapOf(
                    "userId" to uid,
                    "name" to "Emergency Fund",
                    "targetAmount" to 10000.0,
                    "savedAmount" to 4500.0,
                    "deadlineMillis" to (now + 365L * day),
                    "category" to "Emergency",
                    "iconName" to "shield",
                    "photoPreset" to "emergency",
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val bikeRef = userDoc(uid).collection("goals").document()
            batch.set(
                bikeRef,
                mapOf(
                    "userId" to uid,
                    "name" to "Buy a new bike",
                    "targetAmount" to 1200.0,
                    "savedAmount" to 360.0,
                    "deadlineMillis" to (now + 120L * day),
                    "category" to "Gear",
                    "iconName" to "pedal_bike",
                    "photoPreset" to "bike",
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Contributions for Japan
            val c1 = userDoc(uid).collection("contributions").document()
            batch.set(
                c1,
                mapOf(
                    "userId" to uid,
                    "goalId" to japanRef.id,
                    "amount" to 2000.0,
                    "note" to "Initial travel fund",
                    "source" to "manual",
                    "dateMillis" to (now - 14L * day),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val c2 = userDoc(uid).collection("contributions").document()
            batch.set(
                c2,
                mapOf(
                    "userId" to uid,
                    "goalId" to japanRef.id,
                    "amount" to 1200.0,
                    "note" to "Monthly auto-save",
                    "source" to "manual",
                    "dateMillis" to (now - 3L * day),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            // Transactions matching the Financial Report percentages (40% Food, 30% Housing, 15% Transport, 10% Entertainment, 5% Other = $1,025.00; Income = $3,500 + $325 = $3,825; Available = $2,800)
            val seedTxs = listOf(
                Triple("INCOME", 3500.0, "Salary") to ("Monthly paycheck" to now - 5L * day),
                Triple("INCOME", 325.0, "Freelance") to ("UI design sprint" to now - 3L * day),
                Triple("EXPENSE", 410.0, "Food") to ("Groceries & dining" to now - 1L * day),
                Triple("EXPENSE", 307.5, "Housing") to ("Utilities & home care" to now - 4L * day),
                Triple("EXPENSE", 153.75, "Transport") to ("Metro pass & fuel" to now - 2L * day),
                Triple("EXPENSE", 102.5, "Entertainment") to ("Cinema & streaming" to now - 2L * day),
                Triple("EXPENSE", 51.25, "Other") to ("Pharmacy & essentials" to now - 1L * day)
            )
            seedTxs.forEach { (meta, details) ->
                val txRef = userDoc(uid).collection("transactions").document()
                batch.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to meta.first,
                        "amount" to meta.second,
                        "category" to meta.third,
                        "note" to details.first,
                        "dateMillis" to details.second,
                        "recurring" to if (meta.third == "Salary") "MONTHLY" else "NONE",
                        "roundUpAdded" to 0.0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Budgets
            listOf("Food" to 500.0, "Housing" to 450.0, "Transport" to 250.0, "Entertainment" to 150.0).forEach { (cat, limit) ->
                val bRef = userDoc(uid).collection("budgets").document()
                batch.set(
                    bRef,
                    mapOf(
                        "userId" to uid,
                        "category" to cat,
                        "monthlyLimit" to limit,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Reminders
            val remRef = userDoc(uid).collection("reminders").document()
            batch.set(
                remRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Payday Goal Transfer",
                    "type" to ReminderType.SAVING_DAY.name,
                    "amount" to 300.0,
                    "dayOfMonth" to 1,
                    "enabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Challenge
            val todayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d1 = todayFmt.format(Date(now - 2L * day))
            val d2 = todayFmt.format(Date(now - 1L * day))
            val chRef = userDoc(uid).collection("challenges").document()
            batch.set(
                chRef,
                mapOf(
                    "userId" to uid,
                    "title" to "52-Week Micro-Save",
                    "kind" to ChallengeKind.FIFTY_TWO_WEEK.name,
                    "targetDays" to 52,
                    "dailyAmount" to 15.0,
                    "completedDates" to listOf(d1, d2),
                    "streakCount" to 2,
                    "totalSaved" to 30.0,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Impulse Buy Delay item
            val wishRef = userDoc(uid).collection("wishlist").document()
            batch.set(
                wishRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Espresso Machine",
                    "price" to 220.0,
                    "coolingHours" to 48,
                    "targetGoalId" to japanRef.id,
                    "unlockAtMillis" to (now + 36L * 3600_000L),
                    "status" to WishStatus.COOLING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Demo Circle
            val circleRef = userDoc(uid).collection("circles").document()
            batch.set(
                circleRef,
                mapOf(
                    "userId" to uid,
                    "name" to "Kyoto Squad (Demo)",
                    "targetAmount" to 6000.0,
                    "savedAmount" to 2450.0,
                    "members" to listOf(
                        mapOf("name" to "You", "contributed" to 1100.0, "avatarColor" to "#E6EEA6"),
                        mapOf("name" to "Maya (Demo)", "contributed" to 800.0, "avatarColor" to "#F3CEDB"),
                        mapOf("name" to "Leo (Demo)", "contributed" to 550.0, "avatarColor" to "#D7EAD8")
                    ),
                    "nudges" to listOf("Maya (Demo) added 150 toward Kyoto!"),
                    "demoMode" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId")
            Result.failure(e)
        }
    }

    suspend fun importData(
        goals: List<SavingsGoal>,
        transactions: List<CashyTransaction>,
        budgets: List<CategoryBudget>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val batch = db.batch()
            goals.take(50).forEach { g ->
                val ref = userDoc(uid).collection("goals").document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "name" to g.name,
                        "targetAmount" to g.targetAmount,
                        "savedAmount" to g.savedAmount,
                        "deadlineMillis" to g.deadlineMillis,
                        "category" to g.category,
                        "iconName" to g.iconName,
                        "photoPreset" to g.photoPreset,
                        "completed" to g.completed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                )
            }
            transactions.take(150).forEach { t ->
                val ref = userDoc(uid).collection("transactions").document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "type" to t.type,
                        "amount" to t.amount,
                        "category" to t.category,
                        "note" to t.note,
                        "dateMillis" to t.dateMillis,
                        "recurring" to t.recurring,
                        "roundUpAdded" to t.roundUpAdded,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            budgets.take(30).forEach { b ->
                val ref = userDoc(uid).collection("budgets").document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "category" to b.category,
                        "monthlyLimit" to b.monthlyLimit,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/import")
            Result.failure(e)
        }
    }

    suspend fun clearAllUserCollections(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val collections = listOf(
                "goals", "contributions", "transactions", "budgets",
                "reminders", "challenges", "wishlist", "circles"
            )
            collections.forEach { col ->
                val snap = userDoc(uid).collection(col).get().await()
                if (!snap.isEmpty) {
                    val batch = db.batch()
                    snap.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }
}
