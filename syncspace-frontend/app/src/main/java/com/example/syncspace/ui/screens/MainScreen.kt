package com.example.syncspace.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.syncspace.ui.components.MainBottomBar
import com.example.syncspace.ui.components.MainTab
import com.example.syncspace.ui.components.TeamMember
import com.example.syncspace.ui.components.WorkspaceDialogHost
import com.example.syncspace.ui.components.WorkspaceItem
import com.example.syncspace.ui.components.WorkspaceModalState
import com.example.syncspace.ui.theme.SyncSpaceTheme

private enum class SettingsSubScreen {
    None,
    EditProfile,
    PersonalInfo,
    PasswordSecurity,
    EditGroup
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    userName: String = "",
    userEmail: String = "",
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    var currentUserName by remember(userName) { mutableStateOf(userName) }
    var currentUserEmail by remember(userEmail) { mutableStateOf(userEmail) }
    var currentUserPhotoUri by remember { mutableStateOf<String?>(null) }

    var selectedTab by remember { mutableStateOf(MainTab.Home) }
    var modalState by remember { mutableStateOf(WorkspaceModalState.None) }
    var showSetBudgetScreen by remember { mutableStateOf(false) }
    var showProfileSettings by remember { mutableStateOf(false) }
    var showTeamSettings by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var settingsSubScreen by remember { mutableStateOf(SettingsSubScreen.None) }
    var showAddTaskScreen by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var defaultTaskCategory by remember { mutableStateOf(TaskCategory.Work) }
    val notifications = remember { mutableStateListOf<AppNotification>() }

    val openNotifications: () -> Unit = {
        showNotifications = true
    }

    val addNotification: (workspace: String, title: String, message: String, actionLabel: String, target: NotificationTarget) -> Unit =
        { workspace, title, message, actionLabel, target ->
            notifications.add(
                0,
                AppNotification(
                    id = "notif_${System.currentTimeMillis()}_${notifications.size}",
                    workspaceName = workspace,
                    timeLabel = "Just now",
                    title = title,
                    message = message,
                    actionLabel = actionLabel,
                    target = target,
                    section = NotificationSection.Today,
                    isUnread = true
                )
            )
        }

    val currentMonthKey = remember { getCurrentBudgetMonthKey() }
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
    val activeWorkspaceIndex = workspaces.indexOfFirst { it.id == selectedWorkspaceId }.coerceAtLeast(0)
    val activeWorkspace = workspaces[activeWorkspaceIndex]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when {
            showNotifications -> {
                NotificationsScreen(
                    workspaceName = activeWorkspace.name,
                    notifications = notifications,
                    onBackClick = { showNotifications = false },
                    onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                    onMarkAllRead = {
                        for (i in notifications.indices) {
                            if (notifications[i].isUnread) {
                                notifications[i] = notifications[i].copy(isUnread = false)
                            }
                        }
                    },
                    onNotificationItemClick = { clicked ->
                        val idx = notifications.indexOfFirst { it.id == clicked.id }
                        if (idx >= 0 && notifications[idx].isUnread) {
                            notifications[idx] = notifications[idx].copy(isUnread = false)
                        }
                        showNotifications = false
                        settingsSubScreen = SettingsSubScreen.None
                        showProfileSettings = false
                        showAddTaskScreen = false
                        when (clicked.target) {
                            NotificationTarget.Tasks -> {
                                showSetBudgetScreen = false
                                showTeamSettings = false
                                selectedTab = MainTab.Tasks
                            }
                            NotificationTarget.Budget -> {
                                showTeamSettings = false
                                showSetBudgetScreen = true
                            }
                            NotificationTarget.TeamSettings -> {
                                showSetBudgetScreen = false
                                if (activeWorkspace.isTeam) {
                                    showTeamSettings = true
                                } else {
                                    selectedTab = MainTab.Home
                                }
                            }
                            NotificationTarget.Home -> {
                                showSetBudgetScreen = false
                                showTeamSettings = false
                                selectedTab = MainTab.Home
                            }
                        }
                    }
                )
            }

            settingsSubScreen == SettingsSubScreen.EditProfile ||
                settingsSubScreen == SettingsSubScreen.PersonalInfo -> {
                EditProfileScreen(
                    title = if (settingsSubScreen == SettingsSubScreen.PersonalInfo) {
                        "Personal information"
                    } else {
                        "Edit profile"
                    },
                    workspaceName = activeWorkspace.name,
                    initialName = currentUserName,
                    initialEmail = currentUserEmail,
                    initialPhotoUri = currentUserPhotoUri,
                    onBackClick = { settingsSubScreen = SettingsSubScreen.None },
                    onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                    onNotificationClick = openNotifications,
                    onSaveProfile = { newName, newEmail, newPhotoUri ->
                        currentUserName = newName
                        currentUserEmail = newEmail
                        currentUserPhotoUri = newPhotoUri
                        for (i in workspaces.indices) {
                            val ws = workspaces[i]
                            if (ws.members.any { it.isCurrentUser }) {
                                workspaces[i] = ws.copy(
                                    members = ws.members.map { member ->
                                        if (member.isCurrentUser) {
                                            member.copy(name = newName, email = newEmail)
                                        } else {
                                            member
                                        }
                                    }
                                )
                            }
                        }
                        settingsSubScreen = SettingsSubScreen.None
                        Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            settingsSubScreen == SettingsSubScreen.PasswordSecurity -> {
                PasswordSecurityScreen(
                    workspaceName = activeWorkspace.name,
                    onBackClick = { settingsSubScreen = SettingsSubScreen.None },
                    onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                    onNotificationClick = openNotifications,
                    onPasswordUpdated = {
                        settingsSubScreen = SettingsSubScreen.None
                        Toast.makeText(context, "Password updated successfully", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            settingsSubScreen == SettingsSubScreen.EditGroup -> {
                EditGroupScreen(
                    initialGroupName = activeWorkspace.name,
                    initialPhotoUri = activeWorkspace.photoUri,
                    onBackClick = { settingsSubScreen = SettingsSubScreen.None },
                    onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                    onNotificationClick = openNotifications,
                    onSaveGroup = { newGroupName, newPhotoUri ->
                        workspaces[activeWorkspaceIndex] = activeWorkspace.copy(
                            name = newGroupName,
                            photoUri = newPhotoUri
                        )
                        settingsSubScreen = SettingsSubScreen.None
                        Toast.makeText(context, "Group updated", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            showProfileSettings -> {
                ProfileSettingsScreen(
                    userName = currentUserName,
                    userEmail = currentUserEmail,
                    userPhotoUri = currentUserPhotoUri,
                    workspaceName = activeWorkspace.name,
                    onBackClick = { showProfileSettings = false },
                    onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                    onNotificationClick = openNotifications,
                    onEditProfileClick = { settingsSubScreen = SettingsSubScreen.EditProfile },
                    onPersonalInfoClick = { settingsSubScreen = SettingsSubScreen.PersonalInfo },
                    onPasswordSecurityClick = { settingsSubScreen = SettingsSubScreen.PasswordSecurity },
                    onLogoutClick = {
                        showProfileSettings = false
                        onLogout()
                    }
                )
            }

            showSetBudgetScreen -> {
                SetMonthlyBudgetScreen(
                    workspaceName = activeWorkspace.name,
                    existingBudgets = activeWorkspace.monthlyBudgets,
                    onBackClick = { showSetBudgetScreen = false },
                    onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                    onNotificationClick = openNotifications,
                    onSaveBudget = { monthKey, amount ->
                        val updatedBudgets = activeWorkspace.monthlyBudgets.toMutableMap().apply {
                            if (monthKey == RECURRING_BUDGET_KEY) {
                                remove(currentMonthKey)
                                put(RECURRING_BUDGET_KEY, amount)
                            } else {
                                put(monthKey, amount)
                            }
                        }
                        workspaces[activeWorkspaceIndex] = activeWorkspace.copy(monthlyBudgets = updatedBudgets)
                        showSetBudgetScreen = false
                        val message = if (monthKey == RECURRING_BUDGET_KEY) {
                            "Recurring monthly budget saved"
                        } else {
                            "Budget saved for $monthKey"
                        }
                        val notifBody = if (monthKey == RECURRING_BUDGET_KEY) {
                            "Your recurring monthly budget is set to ${formatRupiah(amount)}."
                        } else {
                            "Your budget for $monthKey is set to ${formatRupiah(amount)}."
                        }
                        addNotification(
                            activeWorkspace.name,
                            "Monthly budget updated",
                            notifBody,
                            "View budget",
                            NotificationTarget.Budget
                        )
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                )
            }

            showAddTaskScreen -> {
                AddTaskScreen(
                    workspaceName = activeWorkspace.name,
                    initialTask = editingTask,
                    defaultCategory = defaultTaskCategory,
                    onBackClick = {
                        showAddTaskScreen = false
                        editingTask = null
                    },
                    onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                    onNotificationClick = openNotifications,
                    onSaveTask = { savedTask ->
                        val updatedTasks = if (editingTask != null) {
                            activeWorkspace.tasks.map { existing ->
                                if (existing.id == savedTask.id) savedTask else existing
                            }
                        } else {
                            activeWorkspace.tasks + savedTask
                        }
                        workspaces[activeWorkspaceIndex] = activeWorkspace.copy(tasks = updatedTasks)
                        val wasEditing = editingTask != null
                        showAddTaskScreen = false
                        editingTask = null
                        if (!wasEditing) {
                            addNotification(
                                activeWorkspace.name,
                                "New task added",
                                "\"${savedTask.title}\" was added (${savedTask.dueLabel}).",
                                "View task",
                                NotificationTarget.Tasks
                            )
                        }
                        Toast.makeText(
                            context,
                            if (wasEditing) "Task updated" else "Task created",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onDeleteTask = { taskId ->
                        val updatedTasks = activeWorkspace.tasks.filterNot { it.id == taskId }
                        workspaces[activeWorkspaceIndex] = activeWorkspace.copy(tasks = updatedTasks)
                        showAddTaskScreen = false
                        editingTask = null
                        Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            else -> {
                val activeMonthBudget = activeWorkspace.monthlyBudgets[currentMonthKey]
                    ?: activeWorkspace.monthlyBudgets[RECURRING_BUDGET_KEY]

                val toggleWorkspaceTask: (String) -> Unit = { taskId ->
                    val updatedTasks = activeWorkspace.tasks.map { task ->
                        if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
                    }
                    workspaces[activeWorkspaceIndex] = activeWorkspace.copy(tasks = updatedTasks)
                }

                val openSettingsForWorkspace: () -> Unit = {
                    if (activeWorkspace.isTeam) {
                        showTeamSettings = true
                    } else {
                        showProfileSettings = true
                    }
                }

                val headerAvatarUri = if (activeWorkspace.isTeam) {
                    activeWorkspace.photoUri
                } else {
                    currentUserPhotoUri
                }

                when {
                    showTeamSettings && activeWorkspace.isTeam -> TeamSettingsScreen(
                        workspaceName = activeWorkspace.name,
                        groupPhotoUri = activeWorkspace.photoUri,
                        userPhotoUri = currentUserPhotoUri,
                        yourRole = activeWorkspace.role,
                        inviteCode = activeWorkspace.inviteCode,
                        members = activeWorkspace.members,
                        calendarEnabled = activeWorkspace.calendarEnabled,
                        tasksEnabled = activeWorkspace.tasksEnabled,
                        financeEnabled = activeWorkspace.financeEnabled,
                        pushNotificationsEnabled = activeWorkspace.pushNotificationsEnabled,
                        onBackClick = { showTeamSettings = false },
                        onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                        onNotificationClick = openNotifications,
                        onEditGroupClick = { settingsSubScreen = SettingsSubScreen.EditGroup },
                        onRegenerateInviteCode = {
                            val newCode = "SYNC${(1000..9999).random()}"
                            workspaces[activeWorkspaceIndex] = activeWorkspace.copy(inviteCode = newCode)
                            Toast.makeText(context, "New invite code: $newCode", Toast.LENGTH_SHORT).show()
                        },
                        onChangeMemberRole = { memberId, newRole ->
                            val updatedMembers = activeWorkspace.members.map { member ->
                                if (member.id == memberId) member.copy(role = newRole) else member
                            }
                            workspaces[activeWorkspaceIndex] = activeWorkspace.copy(members = updatedMembers)
                            Toast.makeText(context, "Role updated to $newRole", Toast.LENGTH_SHORT).show()
                        },
                        onRemoveMember = { memberId ->
                            val updatedMembers = activeWorkspace.members.filterNot { it.id == memberId }
                            workspaces[activeWorkspaceIndex] = activeWorkspace.copy(
                                members = updatedMembers,
                                memberCount = updatedMembers.size.coerceAtLeast(1)
                            )
                            Toast.makeText(context, "Member removed", Toast.LENGTH_SHORT).show()
                        },
                        onToggleCalendar = { enabled ->
                            workspaces[activeWorkspaceIndex] = activeWorkspace.copy(calendarEnabled = enabled)
                        },
                        onToggleTasks = { enabled ->
                            workspaces[activeWorkspaceIndex] = activeWorkspace.copy(tasksEnabled = enabled)
                        },
                        onToggleFinance = { enabled ->
                            workspaces[activeWorkspaceIndex] = activeWorkspace.copy(financeEnabled = enabled)
                        },
                        onTogglePushNotifications = { enabled ->
                            workspaces[activeWorkspaceIndex] = activeWorkspace.copy(pushNotificationsEnabled = enabled)
                        }
                    )

                    selectedTab == MainTab.Home -> HomeScreen(
                        userName = currentUserName,
                        avatarPhotoUri = headerAvatarUri,
                        workspaceName = activeWorkspace.name,
                        isTeam = activeWorkspace.isTeam,
                        memberCount = activeWorkspace.memberCount,
                        monthlyBudget = activeMonthBudget,
                        monthlyExpense = activeWorkspace.monthlyExpense,
                        tasks = activeWorkspace.tasks,
                        showFinance = activeWorkspace.financeEnabled,
                        showTasks = activeWorkspace.tasksEnabled,
                        showCalendar = activeWorkspace.calendarEnabled,
                        onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                        onNotificationClick = openNotifications,
                        onProfileClick = openSettingsForWorkspace,
                        onSetBudgetClick = { showSetBudgetScreen = true },
                        onToggleTask = toggleWorkspaceTask,
                        onViewAllTasksClick = { selectedTab = MainTab.Tasks },
                        onViewFullCalendarClick = { selectedTab = MainTab.Calendar }
                    )

                    selectedTab == MainTab.Tasks -> ToDoListScreen(
                        userName = currentUserName,
                        avatarPhotoUri = headerAvatarUri,
                        workspaceName = activeWorkspace.name,
                        isTeam = activeWorkspace.isTeam,
                        memberCount = activeWorkspace.memberCount,
                        tasks = activeWorkspace.tasks,
                        onWorkspaceClick = { modalState = WorkspaceModalState.Select },
                        onNotificationClick = openNotifications,
                        onProfileClick = openSettingsForWorkspace,
                        onToggleTask = toggleWorkspaceTask,
                        onAddTaskClick = { category ->
                            editingTask = null
                            defaultTaskCategory = category
                            showAddTaskScreen = true
                        },
                        onEditTaskClick = { task ->
                            editingTask = task
                            defaultTaskCategory = task.category
                            showAddTaskScreen = true
                        }
                    )

                    else -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    )
                }

                MainBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        showTeamSettings = false
                        selectedTab = tab
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        WorkspaceDialogHost(
            modalState = modalState,
            workspaces = workspaces,
            selectedWorkspaceId = selectedWorkspaceId,
            onDismiss = { modalState = WorkspaceModalState.None },
            onSelectWorkspace = { workspace ->
                selectedWorkspaceId = workspace.id
                settingsSubScreen = SettingsSubScreen.None
                modalState = WorkspaceModalState.None
                if (workspace.isTeam) {
                    showProfileSettings = false
                } else {
                    showTeamSettings = false
                }
            },
            onOpenCreate = { modalState = WorkspaceModalState.Create },
            onOpenJoin = { modalState = WorkspaceModalState.Join },
            onCreateWorkspace = { name, calendarEnabled, tasksEnabled, financeEnabled ->
                val newId = "ws_${System.currentTimeMillis()}"
                val currentUserMember = TeamMember(
                    id = "member_owner_$newId",
                    name = currentUserName.ifBlank { "Username" },
                    email = currentUserEmail.ifBlank { "user@syncspace.app" },
                    role = "Admin",
                    isCurrentUser = true
                )
                val generatedCode = "SYNC${(1000..9999).random()}"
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
                        members = listOf(currentUserMember),
                        inviteCode = generatedCode
                    )
                )
                selectedWorkspaceId = newId
                showProfileSettings = false
                showTeamSettings = false
                showNotifications = false
                modalState = WorkspaceModalState.None
                addNotification(
                    name,
                    "Group workspace created",
                    "Share invite code $generatedCode so teammates can join \"$name\".",
                    "Open group settings",
                    NotificationTarget.TeamSettings
                )
                Toast.makeText(context, "Workspace \"$name\" created!", Toast.LENGTH_SHORT).show()
            },
            onJoinWorkspace = { code ->
                val normalizedCode = code.trim().uppercase()
                val existingIndex = workspaces.indexOfFirst {
                    it.isTeam && it.inviteCode.equals(normalizedCode, ignoreCase = true)
                }
                if (existingIndex >= 0) {
                    val matched = workspaces[existingIndex]
                    selectedWorkspaceId = matched.id
                    showProfileSettings = false
                    showTeamSettings = false
                    modalState = WorkspaceModalState.None
                    Toast.makeText(context, "Switched to \"${matched.name}\"!", Toast.LENGTH_SHORT).show()
                } else {
                    val newId = "ws_join_${System.currentTimeMillis()}"
                    val joinedName = "Workspace $normalizedCode"
                    val initialMembers = listOf(
                        TeamMember(
                            id = "member_admin_$newId",
                            name = "Workspace Admin",
                            email = "admin@syncspace.app",
                            role = "Admin"
                        ),
                        TeamMember(
                            id = "member_me_$newId",
                            name = currentUserName.ifBlank { "Username" },
                            email = currentUserEmail.ifBlank { "user@syncspace.app" },
                            role = "Member",
                            isCurrentUser = true
                        )
                    )
                    workspaces.add(
                        WorkspaceItem(
                            id = newId,
                            name = joinedName,
                            role = "Member",
                            memberCount = initialMembers.size,
                            isTeam = true,
                            members = initialMembers,
                            inviteCode = normalizedCode
                        )
                    )
                    selectedWorkspaceId = newId
                    showProfileSettings = false
                    showTeamSettings = false
                    modalState = WorkspaceModalState.None
                    Toast.makeText(context, "Joined workspace ($normalizedCode)!", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
    SyncSpaceTheme {
        MainScreen()
    }
}
