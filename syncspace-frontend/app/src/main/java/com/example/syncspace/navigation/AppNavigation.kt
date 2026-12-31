package com.example.syncspace.navigation

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.syncspace.network.LoginRequest
import com.example.syncspace.network.RegisterRequest
import com.example.syncspace.network.RetrofitClient
import com.example.syncspace.ui.screens.ForgotPasswordScreen
import com.example.syncspace.ui.screens.LoginScreen
import com.example.syncspace.ui.screens.MainScreen
import com.example.syncspace.ui.screens.OnboardingScreen
import com.example.syncspace.ui.screens.RegisterScreen
import com.example.syncspace.ui.screens.SplashScreen
import com.example.syncspace.ui.screens.ChatScreen
import com.example.syncspace.ui.screens.VerificationCodeScreen
import kotlinx.coroutines.launch
import com.example.syncspace.ui.screens.IncomeTrackerScreen
import com.example.syncspace.ui.screens.IncomeTransaction
import com.example.syncspace.ui.screens.AddIncomeScreen
import com.example.syncspace.ui.screens.AddSavingGoalScreen
import com.example.syncspace.ui.screens.IncomeWorkspace
import com.example.syncspace.ui.screens.SavingGoalDetailScreen
import com.example.syncspace.ui.screens.SavingsGoalItem
import com.example.syncspace.ui.components.TeamMember
import com.example.syncspace.ui.components.WorkspaceDialogHost
import com.example.syncspace.ui.components.WorkspaceItem
import com.example.syncspace.ui.components.WorkspaceModalState
import com.example.syncspace.ui.screens.TransactionHistoryScreen
import com.example.syncspace.ui.screens.TransactionSort
import com.example.syncspace.ui.screens.formatRupiah

enum class Screen {
    Splash,
    Onboarding,
    Login,
    Register,
    Verification,
    ForgotPassword,
    Chat,
    Main,
    IncomeTracker,
    AddIncome,
    AddGoal,
    SavingGoalDetail,
    TransactionHistory
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf(Screen.Splash) }
    var activeWorkspace by remember {
        mutableStateOf(IncomeWorkspace.PERSONAL)
    }
    var workspaceModalState by remember { mutableStateOf(WorkspaceModalState.None) }
    val workspaces = remember {
        mutableStateListOf(
            WorkspaceItem(
                id = "personal",
                name = "Personal",
                role = "Owner",
                memberCount = 1
            )
        )
    }
    var selectedWorkspaceId by remember { mutableStateOf("personal") }
    val selectedWorkspaceItem = workspaces.firstOrNull { it.id == selectedWorkspaceId } ?: workspaces.first()
    val incomeTransactionsByWorkspace = remember { mutableStateMapOf<String, List<IncomeTransaction>>() }
    val savingsGoalsByWorkspace = remember { mutableStateMapOf<String, List<SavingsGoalItem>>() }
    val incomeTransactions = incomeTransactionsByWorkspace[selectedWorkspaceId].orEmpty()
    val savingsGoals = savingsGoalsByWorkspace[selectedWorkspaceId].orEmpty()
    var selectedGoalId by remember { mutableStateOf<String?>(null) }
    var editingIncomeTransaction by remember { mutableStateOf<IncomeTransaction?>(null) }
    var editingFromScreen by remember { mutableStateOf(Screen.TransactionHistory) }
    var historyInitialSort by remember { mutableStateOf(TransactionSort.INCOME) }
    var userEmail by remember { mutableStateOf("") }
    var loggedInUserName by remember { mutableStateOf("") }
    var verificationSource by remember { mutableStateOf(Screen.Register) }
    var authToken by remember { mutableStateOf("") }
    var loggedInUserId by remember { mutableLongStateOf(-1L) }
    var isLoading by remember { mutableStateOf(false) }

    val registeredUsers = remember {
        mutableStateListOf(
            "mertkahveci@gmail.com",
            "test@gmail.com",
            "user@syncspace.com",
            "admin@syncspace.com"
        )
    }
    val registeredUserNames = remember { mutableStateMapOf<String, String>() }

    var loginErrorMessage by remember { mutableStateOf<String?>(null) }
    var otpErrorMessage by remember { mutableStateOf<String?>(null) }
    var forgotPasswordErrorMessage by remember { mutableStateOf<String?>(null) }

    Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            Screen.Splash -> SplashScreen(
                onTimeout = { currentScreen = Screen.Onboarding }
            )

            Screen.Onboarding -> OnboardingScreen(
                onLoginClick = {
                    loginErrorMessage = null
                    currentScreen = Screen.Login
                },
                onRegisterClick = { currentScreen = Screen.Register }
            )

            Screen.Login -> LoginScreen(
                onBackClick = { currentScreen = Screen.Onboarding },
                onLoginClick = { email, password ->
                    if (isLoading) return@LoginScreen
                    val cleanEmail = email.trim()
                    if (cleanEmail.isBlank() || password.isBlank() || (!cleanEmail.contains("@") && cleanEmail.length < 3) || password.length < 6) {
                        loginErrorMessage = "Your password or gmail/username is wrong"
                        return@LoginScreen
                    }
                    isLoading = true
                    coroutineScope.launch {
                        try {
                            val response = RetrofitClient.apiService.login(
                                LoginRequest(email = cleanEmail, password = password)
                            )
                            if (response.isSuccessful && response.body() != null) {
                                val data = response.body()!!
                                val resolvedName = registeredUserNames[cleanEmail.lowercase()]
                                    ?: data.name.takeIf { it.isNotBlank() && !it.equals("User", ignoreCase = true) }
                                    ?: cleanEmail.substringBefore("@")
                                loginErrorMessage = null
                                authToken = data.token
                                loggedInUserId = data.userId
                                loggedInUserName = resolvedName
                                userEmail = data.email.ifBlank { cleanEmail }
                                otpErrorMessage = null
                                verificationSource = Screen.Login
                                Toast.makeText(context, "Login sukses! Halo $resolvedName", Toast.LENGTH_SHORT).show()
                                currentScreen = Screen.Verification
                            } else {
                                loginErrorMessage = "Your password or gmail/username is wrong"
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Koneksi error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onForgotPasswordClick = {
                    forgotPasswordErrorMessage = null
                    currentScreen = Screen.ForgotPassword
                },
                onGoogleSignInClick = {
                    Toast.makeText(context, "Continue with Google clicked", Toast.LENGTH_SHORT).show()
                },
                onRegisterClick = {
                    loginErrorMessage = null
                    currentScreen = Screen.Register
                },
                errorMessage = loginErrorMessage
            )

            Screen.Register -> RegisterScreen(
                onBackClick = { currentScreen = Screen.Onboarding },
                onRegisterClick = { username, email, password ->
                    if (isLoading) return@RegisterScreen
                    isLoading = true
                    coroutineScope.launch {
                        try {
                            val cleanEmail = email.trim()
                            val cleanUsername = username.trim()
                            val response = RetrofitClient.apiService.register(
                                RegisterRequest(
                                    name = cleanUsername,
                                    email = cleanEmail,
                                    password = password
                                )
                            )
                            if (response.isSuccessful && response.body() != null) {
                                val data = response.body()!!
                                authToken = data.token
                                loggedInUserId = data.userId
                                loggedInUserName = cleanUsername.ifBlank { data.name }
                                userEmail = data.email.ifBlank { cleanEmail }
                                if (cleanEmail.isNotEmpty() && !registeredUsers.contains(cleanEmail)) {
                                    registeredUsers.add(cleanEmail)
                                }
                                if (cleanEmail.isNotEmpty() && cleanUsername.isNotEmpty()) {
                                    registeredUserNames[cleanEmail.lowercase()] = cleanUsername
                                }
                                otpErrorMessage = null
                                verificationSource = Screen.Register
                                Toast.makeText(context, "Akun ${loggedInUserName} berhasil dibuat!", Toast.LENGTH_SHORT).show()
                                currentScreen = Screen.Verification
                            } else {
                                Toast.makeText(context, "Register gagal (${response.code()})", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Koneksi error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onGoogleSignInClick = {
                    Toast.makeText(context, "Continue with Google clicked", Toast.LENGTH_SHORT).show()
                },
                onLoginClick = {
                    loginErrorMessage = null
                    currentScreen = Screen.Login
                }
            )

            Screen.Verification -> VerificationCodeScreen(
                email = userEmail,
                onBackClick = { currentScreen = verificationSource },
                onVerifyClick = { code ->
                    if (code.length < 4 || code != "1234") {
                        otpErrorMessage = "Verification code is wrong. Please check and try again."
                    } else {
                        otpErrorMessage = null
                        if (verificationSource == Screen.Register) {
                            Toast.makeText(context, "Registration verified! Please log in.", Toast.LENGTH_SHORT).show()
                            currentScreen = Screen.Login
                        } else {
                            currentScreen = Screen.IncomeTracker
                        }
                    }
                },
                onResendCodeClick = {
                    otpErrorMessage = null
                    Toast.makeText(context, "Verification code resent! (Code: 1234)", Toast.LENGTH_SHORT).show()
                },
                errorMessage = otpErrorMessage
            )

            Screen.ForgotPassword -> ForgotPasswordScreen(
                onBackClick = { currentScreen = Screen.Login },
                onSendResetLinkClick = { email ->
                    val cleanEmail = email.trim().lowercase()
                    if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                        forgotPasswordErrorMessage = "Please enter a valid email address."
                    } else {
                        val isRegistered = registeredUsers.any { it.equals(cleanEmail, ignoreCase = true) }
                        if (!isRegistered) {
                            forgotPasswordErrorMessage = "This email is not registered"
                        } else {
                            forgotPasswordErrorMessage = null
                            Toast.makeText(context, "Reset link sent! Please check your email.", Toast.LENGTH_SHORT).show()
                            currentScreen = Screen.Login
                        }
                    }
                },
                onLoginClick = { currentScreen = Screen.Login },
                errorMessage = forgotPasswordErrorMessage
            )

            Screen.Main -> MainScreen(
                userName = loggedInUserName,
                userEmail = userEmail,
                onLogout = {
                    authToken = ""
                    loggedInUserId = -1L
                    loginErrorMessage = null
                    currentScreen = Screen.Login
                }
            )
            Screen.Chat -> ChatScreen(
                onBackClick = { currentScreen = Screen.Onboarding }
            )
            Screen.IncomeTracker -> IncomeTrackerScreen(
                workspaceType = activeWorkspace,
                workspaceName = selectedWorkspaceItem.name,
                onWorkspaceClick = { workspaceModalState = WorkspaceModalState.Select },
                transactions = incomeTransactions,
                savingsGoals = savingsGoals,
                onWorkspaceChange = { selectedWorkspace ->
                    activeWorkspace = selectedWorkspace
                },
                onAddIncomeClick = {
                    editingIncomeTransaction = null
                    currentScreen = Screen.AddIncome
                },
                onAddGoalClick = {
                    currentScreen = Screen.AddGoal
                },
                onGoalClick = { goal ->
                    selectedGoalId = goal.id
                    currentScreen = Screen.SavingGoalDetail
                },
                onViewHistoryClick = {
                    historyInitialSort = TransactionSort.INCOME
                    currentScreen = Screen.TransactionHistory
                },
                onEditTransaction = { tx ->
                    editingIncomeTransaction = tx
                    editingFromScreen = Screen.IncomeTracker
                    currentScreen = Screen.AddIncome
                },
                onDeleteTransaction = { txId ->
                    incomeTransactionsByWorkspace[selectedWorkspaceId] =
                        incomeTransactions.filterNot { it.id == txId }
                    Toast.makeText(
                        context,
                        "Transaction deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

            Screen.AddIncome -> AddIncomeScreen(
                workspaceType = activeWorkspace,
                workspaceName = selectedWorkspaceItem.name,
                initialTransaction = editingIncomeTransaction,
                onBackClick = {
                    val wasEditing = editingIncomeTransaction != null
                    editingIncomeTransaction = null
                    currentScreen = if (wasEditing) editingFromScreen else Screen.IncomeTracker
                },
                onSave = { amount, category, date, note ->
                    val editing = editingIncomeTransaction
                    if (editing != null) {
                        incomeTransactionsByWorkspace[selectedWorkspaceId] =
                            incomeTransactions.map { existing ->
                                if (existing.id == editing.id) {
                                    editing.copy(
                                        title = category,
                                        category = category,
                                        amount = amount,
                                        date = date,
                                        note = note.trim()
                                    )
                                } else {
                                    existing
                                }
                            }
                        editingIncomeTransaction = null
                        Toast.makeText(
                            context,
                            "Income updated: ${formatRupiah(amount)}",
                            Toast.LENGTH_SHORT
                        ).show()
                        currentScreen = editingFromScreen
                    } else {
                        val isTeamWs = selectedWorkspaceItem.isTeam
                        val newTx = IncomeTransaction(
                            id = "tx_${System.currentTimeMillis()}",
                            title = category,
                            category = category,
                            amount = amount,
                            date = date,
                            note = note.trim(),
                            addedByName = if (isTeamWs) loggedInUserName.ifBlank { "you" } else "",
                            addedByRole = if (isTeamWs) selectedWorkspaceItem.role else ""
                        )
                        incomeTransactionsByWorkspace[selectedWorkspaceId] =
                            listOf(newTx) + incomeTransactions
                        Toast.makeText(
                            context,
                            "Income added: ${formatRupiah(amount)}",
                            Toast.LENGTH_SHORT
                        ).show()
                        currentScreen = Screen.IncomeTracker
                    }
                }
            )

            Screen.AddGoal -> AddSavingGoalScreen(
                workspaceType = activeWorkspace,
                workspaceName = selectedWorkspaceItem.name,
                onWorkspaceClick = { workspaceModalState = WorkspaceModalState.Select },
                onWorkspaceChange = { selectedWorkspace ->
                    activeWorkspace = selectedWorkspace
                },
                onBackClick = {
                    currentScreen = Screen.IncomeTracker
                },
                onCreateGoal = { newGoal ->
                    savingsGoalsByWorkspace[selectedWorkspaceId] =
                        listOf(newGoal) + savingsGoals
                    Toast.makeText(
                        context,
                        "Saving goal created: ${newGoal.title}",
                        Toast.LENGTH_SHORT
                    ).show()
                    currentScreen = Screen.IncomeTracker
                }
            )

            Screen.SavingGoalDetail -> {
                val activeGoal = savingsGoals.firstOrNull { it.id == selectedGoalId }
                if (activeGoal != null) {
                    SavingGoalDetailScreen(
                        goal = activeGoal,
                        workspaceType = activeWorkspace,
                        workspaceName = selectedWorkspaceItem.name,
                        onWorkspaceClick = { workspaceModalState = WorkspaceModalState.Select },
                        onWorkspaceChange = { selectedWorkspace ->
                            activeWorkspace = selectedWorkspace
                        },
                        onBackClick = {
                            currentScreen = Screen.IncomeTracker
                        },
                        onSaveContribution = { amount, _, _ ->
                            savingsGoalsByWorkspace[selectedWorkspaceId] =
                                savingsGoals.map { goal ->
                                    if (goal.id == activeGoal.id) {
                                        goal.copy(currentAmount = goal.currentAmount + amount)
                                    } else {
                                        goal
                                    }
                                }
                            Toast.makeText(
                                context,
                                "Saved ${formatRupiah(amount)} to ${activeGoal.title}",
                                Toast.LENGTH_SHORT
                            ).show()
                            currentScreen = Screen.IncomeTracker
                        }
                    )
                } else {
                    currentScreen = Screen.IncomeTracker
                }
            }
            Screen.TransactionHistory -> TransactionHistoryScreen(
                workspaceType = activeWorkspace,
                workspaceName = selectedWorkspaceItem.name,
                onWorkspaceClick = { workspaceModalState = WorkspaceModalState.Select },
                transactions = incomeTransactions,
                initialSort = historyInitialSort,
                onWorkspaceChange = { selectedWorkspace ->
                    activeWorkspace = selectedWorkspace
                },
                onBackClick = {
                    currentScreen = Screen.IncomeTracker
                },
                onEditTransaction = { tx ->
                    editingIncomeTransaction = tx
                    editingFromScreen = Screen.TransactionHistory
                    currentScreen = Screen.AddIncome
                },
                onDeleteTransaction = { txId ->
                    incomeTransactionsByWorkspace[selectedWorkspaceId] =
                        incomeTransactions.filterNot { it.id == txId }
                    Toast.makeText(
                        context,
                        "Transaction deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }

    WorkspaceDialogHost(
        modalState = workspaceModalState,
        workspaces = workspaces,
        selectedWorkspaceId = selectedWorkspaceId,
        onDismiss = { workspaceModalState = WorkspaceModalState.None },
        onSelectWorkspace = { workspace ->
            selectedWorkspaceId = workspace.id
            activeWorkspace = if (workspace.isTeam) IncomeWorkspace.TEAM else IncomeWorkspace.PERSONAL
            workspaceModalState = WorkspaceModalState.None
        },
        onOpenCreate = { workspaceModalState = WorkspaceModalState.Create },
        onOpenJoin = { workspaceModalState = WorkspaceModalState.Join },
        onCreateWorkspace = { _, _, _, _ -> },
        onCreateWorkspaceWithDetails = { name, calendarEnabled, tasksEnabled, financeEnabled, photoUri, requireAdminApproval ->
            val newId = "ws_${System.currentTimeMillis()}"
            val owner = TeamMember(
                id = "member_owner_$newId",
                name = loggedInUserName.ifBlank { "Username" },
                email = userEmail.ifBlank { "user@syncspace.app" },
                role = "Admin",
                isCurrentUser = true
            )
            workspaces.add(
                WorkspaceItem(
                    id = newId,
                    name = name,
                    role = "Admin",
                    memberCount = 1,
                    isTeam = true,
                    calendarEnabled = calendarEnabled,
                    tasksEnabled = tasksEnabled,
                    financeEnabled = financeEnabled,
                    members = listOf(owner),
                    photoUri = photoUri,
                    requireAdminApproval = requireAdminApproval
                )
            )
            selectedWorkspaceId = newId
            activeWorkspace = IncomeWorkspace.TEAM
            workspaceModalState = WorkspaceModalState.None
            Toast.makeText(context, "Workspace \"$name\" created!", Toast.LENGTH_SHORT).show()
        },
        onJoinWorkspace = { code ->
            val normalizedCode = code.trim().uppercase()
            val existing = workspaces.firstOrNull {
                it.isTeam && it.inviteCode.equals(normalizedCode, ignoreCase = true)
            }
            if (existing != null) {
                selectedWorkspaceId = existing.id
                activeWorkspace = IncomeWorkspace.TEAM
                workspaceModalState = WorkspaceModalState.None
                Toast.makeText(context, "Switched to \"${existing.name}\"!", Toast.LENGTH_SHORT).show()
            } else {
                val newId = "ws_join_${System.currentTimeMillis()}"
                val joinedName = "Workspace $normalizedCode"
                workspaces.add(
                    WorkspaceItem(
                        id = newId,
                        name = joinedName,
                        role = "Member",
                        memberCount = 2,
                        isTeam = true,
                        inviteCode = normalizedCode
                    )
                )
                selectedWorkspaceId = newId
                activeWorkspace = IncomeWorkspace.TEAM
                workspaceModalState = WorkspaceModalState.None
                Toast.makeText(context, "Joined workspace ($normalizedCode)!", Toast.LENGTH_SHORT).show()
            }
        }
    )
}


