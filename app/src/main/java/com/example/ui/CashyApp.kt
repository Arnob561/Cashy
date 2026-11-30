package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.local.LocalPreferencesManager
import com.example.data.model.TransactionType
import com.example.data.repository.CashyRepository
import com.example.ui.components.EmptyStateCard
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BudgetsRemindersScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.CirclesScreen
import com.example.ui.screens.CoachScreen
import com.example.ui.screens.GoalDetailsScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.screens.signOutFromCashy
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyTheme
import com.example.ui.theme.LocalCashyColors
import com.example.ui.viewmodel.CashyViewModel
import com.example.ui.viewmodel.CoachUiState
import com.example.ui.viewmodel.CoachViewModel
import com.example.ui.viewmodel.DataState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

object CashyRoutes {
    const val HOME = "home"
    const val GOALS = "goals"
    const val INSIGHTS = "insights"
    const val PROFILE = "profile"
    const val TRANSACTIONS = "transactions"
    const val TRANSACTIONS_PATTERN = "transactions?addType={addType}"
    const val GOAL_DETAILS_PATTERN = "goal_details/{goalId}"
    const val BUDGETS = "budgets"
    const val COACH = "coach"
    const val CHALLENGES = "challenges"
    const val WISHLIST = "wishlist"
    const val CIRCLES = "circles"

    fun transactionsRoute(addType: TransactionType? = null): String {
        return if (addType != null) "$TRANSACTIONS?addType=${addType.name}" else TRANSACTIONS
    }

    fun goalDetailsRoute(goalId: String): String = "goal_details/$goalId"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryTabs = listOf(
    BottomTab(CashyRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BottomTab(CashyRoutes.GOALS, "Goals", Icons.Rounded.Flag, Icons.Outlined.Flag, "nav_goals"),
    BottomTab(CashyRoutes.INSIGHTS, "Insights", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_insights"),
    BottomTab(CashyRoutes.PROFILE, "Profile", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle, "nav_profile")
)

@Composable
fun CashyApp() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        CashyTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = auth.currentUser
                }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedCashyRoot(
                uid = user.uid,
                displayName = user.displayName.orEmpty(),
                onSignedOut = { currentUser = auth.currentUser }
            )
        }
    }
}

@Composable
private fun AuthenticatedCashyRoot(
    uid: String,
    displayName: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CashyViewModel = viewModel(
        key = "cashy_$uid",
        factory = viewModelFactory {
            initializer {
                CashyViewModel(
                    repository = CashyRepository(context.applicationContext),
                    localPrefs = LocalPreferencesManager(context.applicationContext),
                    currentUserId = uid
                )
            }
        }
    )
    val coachViewModel: CoachViewModel = viewModel(key = "coach_$uid")

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val goalsState by viewModel.goalsState.collectAsStateWithLifecycle()
    val contributionsState by viewModel.contributionsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val budgetsState by viewModel.budgetsState.collectAsStateWithLifecycle()
    val remindersState by viewModel.remindersState.collectAsStateWithLifecycle()
    val challengesState by viewModel.challengesState.collectAsStateWithLifecycle()
    val wishlistState by viewModel.wishlistState.collectAsStateWithLifecycle()
    val circlesState by viewModel.circlesState.collectAsStateWithLifecycle()
    val securityPrefs by viewModel.securityPrefs.collectAsStateWithLifecycle()
    val pinUnlocked by viewModel.pinUnlocked.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val coachUiState by coachViewModel.uiState.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data
    val darkTheme = profile?.darkTheme ?: true

    val performSignOut: () -> Unit = {
        signOutFromCashy(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = onSignedOut
        )
    }

    CashyTheme(darkTheme = darkTheme) {
        when (val pState = profileState) {
            is DataState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cashy_logo),
                            contentDescription = "Cashy logo",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(18.dp))
                        CircularProgressIndicator(color = CashyGradYellow)
                    }
                }
            }

            is DataState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Unable to load your Cashy account", style = MaterialTheme.typography.titleLarge)
                        Text(
                            pState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = performSignOut) {
                            Text("Sign Out")
                        }
                    }
                }
            }

            is DataState.Success -> {
                if (securityPrefs.pinEnabled && !pinUnlocked) {
                    PinLockScreen(
                        onVerifyPin = { entered -> viewModel.verifyAndUnlockPin(entered) }
                    )
                } else if (profile == null || !profile.onboardingCompleted) {
                    OnboardingScreen(
                        initialName = displayName,
                        isBusy = isBusy,
                        onFinish = { name, currency, goalName, goalTarget, goalPreset, pin, seedDemo ->
                            viewModel.completeOnboarding(
                                name = name,
                                currency = currency,
                                firstGoalName = goalName,
                                firstGoalTarget = goalTarget,
                                firstGoalPreset = goalPreset,
                                optionalPin = pin,
                                seedDemo = seedDemo
                            )
                        }
                    )
                } else {
                    CashyMainShell(
                        viewModel = viewModel,
                        coachViewModel = coachViewModel,
                        profile = profile,
                        goalsState = goalsState,
                        contributionsState = contributionsState,
                        transactionsState = transactionsState,
                        budgetsState = budgetsState,
                        remindersState = remindersState,
                        challengesState = challengesState,
                        wishlistState = wishlistState,
                        circlesState = circlesState,
                        securityPrefs = securityPrefs,
                        coachUiState = coachUiState,
                        toastMessage = toastMessage,
                        onSignOut = performSignOut
                    )
                }
            }
        }
    }
}

@Composable
private fun CashyMainShell(
    viewModel: CashyViewModel,
    coachViewModel: CoachViewModel,
    profile: com.example.data.model.UserProfile,
    goalsState: DataState<List<com.example.data.model.SavingsGoal>>,
    contributionsState: DataState<List<com.example.data.model.GoalContribution>>,
    transactionsState: DataState<List<com.example.data.model.CashyTransaction>>,
    budgetsState: DataState<List<com.example.data.model.CategoryBudget>>,
    remindersState: DataState<List<com.example.data.model.SavingReminder>>,
    challengesState: DataState<List<com.example.data.model.SavingChallenge>>,
    wishlistState: DataState<List<com.example.data.model.ImpulseWishItem>>,
    circlesState: DataState<List<com.example.data.model.SavingsCircle>>,
    securityPrefs: com.example.data.local.LocalSecurityPrefs,
    coachUiState: CoachUiState,
    toastMessage: String?,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val extended = LocalCashyColors.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val goals = (goalsState as? DataState.Success)?.data ?: emptyList()
    val contributions = (contributionsState as? DataState.Success)?.data ?: emptyList()
    val transactions = (transactionsState as? DataState.Success)?.data ?: emptyList()
    val budgets = (budgetsState as? DataState.Success)?.data ?: emptyList()
    val reminders = (remindersState as? DataState.Success)?.data ?: emptyList()
    val challenges = (challengesState as? DataState.Success)?.data ?: emptyList()
    val wishlist = (wishlistState as? DataState.Success)?.data ?: emptyList()
    val circles = (circlesState as? DataState.Success)?.data ?: emptyList()

    LaunchedEffect(toastMessage) {
        if (!toastMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMessage)
            viewModel.clearToast()
        }
    }

    fun navigateToTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateFromDrawer(route: String) {
        scope.launch { drawerState.close() }
        if (primaryTabs.any { it.route == route }) {
            navigateToTopTab(route)
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    val openDrawer: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    val isPrimaryTab = primaryTabs.any { it.route == currentRoute }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cashy_logo),
                            contentDescription = "Cashy logo",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Cashy", style = MaterialTheme.typography.titleLarge)
                            Text(
                                profile.name.ifBlank { "Saver" },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = extended.border.copy(alpha = 0.5f)
                    )

                    val drawerItems = listOf(
                        Triple(CashyRoutes.HOME, "Home Dashboard", Icons.Outlined.Home),
                        Triple(CashyRoutes.GOALS, "Savings Goals", Icons.Outlined.Flag),
                        Triple(CashyRoutes.TRANSACTIONS, "Transactions", Icons.Outlined.ReceiptLong),
                        Triple(CashyRoutes.INSIGHTS, "Insights & Charts", Icons.Outlined.BarChart),
                        Triple(CashyRoutes.BUDGETS, "Budgets & Reminders", Icons.Outlined.NotificationsActive),
                        Triple(CashyRoutes.COACH, "AI Smart Saver Coach", Icons.Rounded.AutoAwesome),
                        Triple(CashyRoutes.CHALLENGES, "Micro-Save Challenges", Icons.Outlined.LocalFireDepartment),
                        Triple(CashyRoutes.WISHLIST, "Impulse Buy Delay", Icons.Outlined.Timer),
                        Triple(CashyRoutes.CIRCLES, "Savings Circles (Demo)", Icons.Rounded.Groups),
                        Triple(CashyRoutes.PROFILE, "Profile & Settings", Icons.Outlined.AccountCircle)
                    )

                    drawerItems.forEach { (route, label, icon) ->
                        val selected = currentRoute?.substringBefore('?') == route
                        NavigationDrawerItem(
                            label = { Text(label) },
                            selected = selected,
                            onClick = { navigateFromDrawer(route) },
                            icon = { Icon(icon, contentDescription = null) },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = CashyGradYellow.copy(alpha = 0.2f),
                                selectedIconColor = CashyGradYellow,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && isPrimaryTab) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Spacer(Modifier.height(16.dp))
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color(0xFF121212),
                                    indicatorColor = CashyGradYellow,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useRail && isPrimaryTab) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                primaryTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTopTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color(0xFF121212),
                                            indicatorColor = CashyGradYellow,
                                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = CashyRoutes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(CashyRoutes.HOME) {
                            val previewAdvice = (coachUiState as? CoachUiState.Success)?.advice
                            HomeScreen(
                                profileState = DataState.Success(profile),
                                transactionsState = transactionsState,
                                coachPreview = previewAdvice,
                                onOpenMenu = openDrawer,
                                onOpenSearch = {
                                    navController.navigate(CashyRoutes.transactionsRoute(null))
                                },
                                onOpenProfile = { navigateToTopTab(CashyRoutes.PROFILE) },
                                onAddExpense = {
                                    navController.navigate(CashyRoutes.transactionsRoute(TransactionType.EXPENSE))
                                },
                                onAddIncome = {
                                    navController.navigate(CashyRoutes.transactionsRoute(TransactionType.INCOME))
                                },
                                onViewTransactions = {
                                    navController.navigate(CashyRoutes.transactionsRoute(null))
                                },
                                onOpenCoach = { navController.navigate(CashyRoutes.COACH) },
                                onOpenBudgets = { navController.navigate(CashyRoutes.BUDGETS) },
                                onOpenChallenges = { navController.navigate(CashyRoutes.CHALLENGES) },
                                onOpenWishlist = { navController.navigate(CashyRoutes.WISHLIST) },
                                onOpenCircles = { navController.navigate(CashyRoutes.CIRCLES) }
                            )
                        }

                        composable(CashyRoutes.GOALS) {
                            GoalsScreen(
                                goalsState = goalsState,
                                currency = profile.currency,
                                onOpenMenu = openDrawer,
                                onGoalClick = { goal ->
                                    navController.navigate(CashyRoutes.goalDetailsRoute(goal.id))
                                },
                                onCreateGoal = { name, target, saved, deadline, cat, icon, preset, uri ->
                                    viewModel.createGoal(name, target, saved, deadline, cat, icon, preset, uri)
                                }
                            )
                        }

                        composable(
                            route = CashyRoutes.GOAL_DETAILS_PATTERN,
                            arguments = listOf(navArgument("goalId") { type = NavType.StringType })
                        ) { entry ->
                            val goalId = entry.arguments?.getString("goalId").orEmpty()
                            val goal = goals.firstOrNull { it.id == goalId }
                            if (goal == null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EmptyStateCard(
                                        icon = Icons.Outlined.Flag,
                                        title = "Goal not found",
                                        subtitle = "This savings goal may have been deleted.",
                                        actionLabel = "Back to goals",
                                        onAction = { navController.popBackStack() }
                                    )
                                }
                            } else {
                                GoalDetailsScreen(
                                    goal = goal,
                                    contributions = contributions,
                                    currency = profile.currency,
                                    onBack = { navController.popBackStack() },
                                    onContribute = { delta, note ->
                                        viewModel.contributeToGoal(goal, delta, note)
                                    },
                                    onUpdateGoal = { updated -> viewModel.updateGoal(updated) },
                                    onMarkCompleted = { viewModel.markGoalCompleted(goal) },
                                    onDeleteGoal = { viewModel.deleteGoal(goal.id) }
                                )
                            }
                        }

                        composable(
                            route = CashyRoutes.TRANSACTIONS_PATTERN,
                            arguments = listOf(
                                navArgument("addType") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { entry ->
                            val typeArg = entry.arguments?.getString("addType")
                            var initialType by remember(typeArg) {
                                mutableStateOf(
                                    when (typeArg) {
                                        TransactionType.INCOME.name -> TransactionType.INCOME
                                        TransactionType.EXPENSE.name -> TransactionType.EXPENSE
                                        else -> null
                                    }
                                )
                            }
                            TransactionsScreen(
                                transactionsState = transactionsState,
                                goals = goals,
                                currency = profile.currency,
                                defaultRoundUpMultiple = profile.roundUpMultiple,
                                initialAddType = initialType,
                                onDismissInitialAdd = { initialType = null },
                                onBack = { navController.popBackStack() },
                                onAddTransaction = { type, amount, cat, note, dateMillis, rec, roundUpAmt, roundUpGoal ->
                                    viewModel.addTransaction(type, amount, cat, note, dateMillis, rec, roundUpAmt, roundUpGoal)
                                },
                                onUpdateTransaction = { tx -> viewModel.updateTransaction(tx) },
                                onDeleteTransaction = { id -> viewModel.deleteTransaction(id) }
                            )
                        }

                        composable(CashyRoutes.INSIGHTS) {
                            InsightsScreen(
                                transactions = transactions,
                                goals = goals,
                                contributions = contributions,
                                currency = profile.currency,
                                onOpenMenu = openDrawer,
                                onOpenCoach = { navController.navigate(CashyRoutes.COACH) }
                            )
                        }

                        composable(CashyRoutes.BUDGETS) {
                            BudgetsRemindersScreen(
                                budgets = budgets,
                                reminders = reminders,
                                transactions = transactions,
                                currency = profile.currency,
                                onBack = { navController.popBackStack() },
                                onUpsertBudget = { cat, limit, id -> viewModel.upsertBudget(cat, limit, id) },
                                onDeleteBudget = { id -> viewModel.deleteBudget(id) },
                                onSaveReminder = { title, type, amt, day, enabled, id ->
                                    viewModel.saveReminder(title, type, amt, day, enabled, id)
                                },
                                onToggleReminder = { rem -> viewModel.toggleReminder(rem) },
                                onDeleteReminder = { id -> viewModel.deleteReminder(id) },
                                onShowInAppAlert = { msg -> viewModel.showToast(msg) }
                            )
                        }

                        composable(CashyRoutes.COACH) {
                            CoachScreen(
                                uiState = coachUiState,
                                currency = profile.currency,
                                transactions = transactions,
                                budgets = budgets,
                                goals = goals,
                                onAnalyze = {
                                    coachViewModel.analyzeWithGemini(
                                        currency = profile.currency,
                                        transactions = transactions,
                                        budgets = budgets,
                                        goals = goals
                                    )
                                },
                                onLoadFallback = {
                                    coachViewModel.loadRuleBasedFallback(
                                        currency = profile.currency,
                                        transactions = transactions,
                                        budgets = budgets,
                                        goals = goals
                                    )
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CashyRoutes.CHALLENGES) {
                            ChallengesScreen(
                                challenges = challenges,
                                currency = profile.currency,
                                onBack = { navController.popBackStack() },
                                onCreateChallenge = { title, kind, days, dailyAmt ->
                                    viewModel.createChallenge(title, kind, days, dailyAmt)
                                },
                                onCheckInToday = { ch -> viewModel.checkInChallengeToday(ch) },
                                onDeleteChallenge = { id -> viewModel.deleteChallenge(id) }
                            )
                        }

                        composable(CashyRoutes.WISHLIST) {
                            WishlistScreen(
                                items = wishlist,
                                goals = goals,
                                currency = profile.currency,
                                onBack = { navController.popBackStack() },
                                onAddWishItem = { title, price, hours, goalId ->
                                    viewModel.addWishItem(title, price, hours, goalId)
                                },
                                onResolveWishItem = { item, skipAndSave, goal ->
                                    viewModel.resolveWishItem(item, skipAndSave, goal)
                                },
                                onDeleteWishItem = { id -> viewModel.deleteWishItem(id) }
                            )
                        }

                        composable(CashyRoutes.CIRCLES) {
                            CirclesScreen(
                                circles = circles,
                                currency = profile.currency,
                                onBack = { navController.popBackStack() },
                                onCreateCircle = { name, target, initAmt ->
                                    viewModel.createCircle(name, target, initAmt)
                                },
                                onContribute = { circle, amt -> viewModel.contributeToCircle(circle, amt) },
                                onSendNudge = { circle, member -> viewModel.sendCircleNudge(circle, member) },
                                onDeleteCircle = { id -> viewModel.deleteCircle(id) }
                            )
                        }

                        composable(CashyRoutes.PROFILE) {
                            ProfileScreen(
                                profile = profile,
                                securityPrefs = securityPrefs,
                                goals = goals,
                                transactions = transactions,
                                budgets = budgets,
                                onOpenMenu = openDrawer,
                                onSaveProfile = { name, currency, roundUpMult, avatarUri, dark ->
                                    viewModel.updateProfile(
                                        name = name,
                                        currency = currency,
                                        roundUpMultiple = roundUpMult,
                                        roundUpGoalId = profile.roundUpGoalId,
                                        avatarPreset = profile.avatarPreset,
                                        avatarUri = avatarUri,
                                        darkTheme = dark
                                    )
                                },
                                onToggleTheme = { dark -> viewModel.toggleDarkTheme(dark) },
                                onSetPin = { pin -> viewModel.setPin(pin) },
                                onImportJson = { json -> viewModel.importJsonData(json) },
                                onResetDemoData = { viewModel.resetAndReseedDemoData() },
                                onSignOut = onSignOut,
                                onShowMessage = { msg -> viewModel.showToast(msg) }
                            )
                        }
                    }
                }
            }
        }
    }
}
