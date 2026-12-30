package com.example.syncspace.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.syncspace.R
import com.example.syncspace.ui.screens.AvatarCircle
import com.example.syncspace.ui.screens.TaskItem
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens

data class TeamMember(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "Member",
    val isCurrentUser: Boolean = false
)

data class WorkspaceItem(
    val id: String,
    val name: String,
    val role: String,
    val memberCount: Int,
    val isTeam: Boolean = false,
    val calendarEnabled: Boolean = true,
    val tasksEnabled: Boolean = true,
    val financeEnabled: Boolean = true,
    val monthlyBudgets: Map<String, Long> = emptyMap(),
    val monthlyExpense: Long = 0L,
    val tasks: List<TaskItem> = emptyList(),
    val members: List<TeamMember> = emptyList(),
    val inviteCode: String = "SYNC123",
    val pushNotificationsEnabled: Boolean = true,
    val photoUri: String? = null,
    val requireAdminApproval: Boolean = false
)

enum class WorkspaceModalState {
    None,
    Select,
    Create,
    Join
}

@Composable
fun WorkspaceDialogHost(
    modalState: WorkspaceModalState,
    workspaces: List<WorkspaceItem>,
    selectedWorkspaceId: String,
    onDismiss: () -> Unit,
    onSelectWorkspace: (WorkspaceItem) -> Unit,
    onOpenCreate: () -> Unit,
    onOpenJoin: () -> Unit,
    onCreateWorkspace: (name: String, calendarEnabled: Boolean, tasksEnabled: Boolean, financeEnabled: Boolean) -> Unit,
    onJoinWorkspace: (inviteCode: String) -> Unit,
    onCreateWorkspaceWithDetails: ((name: String, calendarEnabled: Boolean, tasksEnabled: Boolean, financeEnabled: Boolean, photoUri: String?, requireAdminApproval: Boolean) -> Unit)? = null
) {
    if (modalState == WorkspaceModalState.None) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            when (modalState) {
                WorkspaceModalState.Select -> SelectWorkspaceCard(
                    workspaces = workspaces,
                    selectedWorkspaceId = selectedWorkspaceId,
                    onDismiss = onDismiss,
                    onSelectWorkspace = onSelectWorkspace,
                    onCreateClick = onOpenCreate,
                    onJoinClick = onOpenJoin
                )

                WorkspaceModalState.Create -> CreateWorkspaceCard(
                    onDismiss = onDismiss,
                    onCreateSubmit = { name, cal, tasks, finance, photoUri, requireApproval ->
                        if (onCreateWorkspaceWithDetails != null) {
                            onCreateWorkspaceWithDetails(name, cal, tasks, finance, photoUri, requireApproval)
                        } else {
                            onCreateWorkspace(name, cal, tasks, finance)
                        }
                    }
                )

                WorkspaceModalState.Join -> JoinWorkspaceCard(
                    onDismiss = onDismiss,
                    onJoinSubmit = onJoinWorkspace
                )

                WorkspaceModalState.None -> Unit
            }
        }
    }
}

@Composable
private fun ModalCardContainer(
    content: @Composable () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = colors.primaryNavy.copy(alpha = 0.17f),
                spotColor = colors.primaryNavy.copy(alpha = 0.17f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, colors.borderPeriwinkle, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun SelectWorkspaceCard(
    workspaces: List<WorkspaceItem>,
    selectedWorkspaceId: String,
    onDismiss: () -> Unit,
    onSelectWorkspace: (WorkspaceItem) -> Unit,
    onCreateClick: () -> Unit,
    onJoinClick: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors

    ModalCardContainer {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Workspace",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.headingNavy
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_modal_close),
                    contentDescription = "Close",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onDismiss)
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Select your workspace",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = colors.textSlateGray
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                workspaces.forEach { workspace ->
                    val isSelected = workspace.id == selectedWorkspaceId
                    val memberLabel = if (workspace.memberCount == 1) "1 member" else "${workspace.memberCount} members"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) colors.badgeBgSoft else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) colors.borderPeriwinkle else colors.black10,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectWorkspace(workspace) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!workspace.photoUri.isNullOrBlank()) {
                            AvatarCircle(
                                photoUri = workspace.photoUri,
                                size = 33.dp,
                                onClick = { onSelectWorkspace(workspace) }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(33.dp)
                                    .clip(CircleShape)
                                    .background(colors.dividerLineGray)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = workspace.name,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = if (isSelected) colors.primaryNavy else colors.headingNavy
                            )
                            Text(
                                text = "${workspace.role} \u00B7 $memberLabel",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = colors.textSlateGray
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = if (isSelected) colors.primaryBlue else colors.black20,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(colors.primaryNavy)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, colors.black10, RoundedCornerShape(12.dp))
                        .clickable(onClick = onCreateClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+ Create",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = colors.textBodyGray
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primaryNavy)
                        .clickable(onClick = onJoinClick),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_link_chain),
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Join",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateWorkspaceCard(
    onDismiss: () -> Unit,
    onCreateSubmit: (String, Boolean, Boolean, Boolean, String?, Boolean) -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors
    var workspaceName by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var calendarEnabled by remember { mutableStateOf(true) }
    var tasksEnabled by remember { mutableStateOf(true) }
    var financeEnabled by remember { mutableStateOf(true) }
    var requireAdminApproval by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    ModalCardContainer {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Create Workspace",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.headingNavy
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_modal_close),
                    contentDescription = "Close",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onDismiss)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // WORKSPACE ICON PICKER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!photoUri.isNullOrBlank()) {
                    AvatarCircle(
                        photoUri = photoUri,
                        size = 52.dp,
                        onClick = { imagePickerLauncher.launch("image/*") }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(colors.badgeBgSoft)
                            .border(1.dp, colors.borderPeriwinkle, CircleShape)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = "Upload workspace icon",
                            modifier = Modifier.size(22.dp),
                            colorFilter = ColorFilter.tint(colors.primaryBlue)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Workspace Icon",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.headingNavy
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (photoUri != null) "Change photo" else "Upload image",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = colors.primaryBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { imagePickerLauncher.launch("image/*") }
                        )
                        if (photoUri != null) {
                            Text(
                                text = "Remove",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = colors.red100,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { photoUri = null }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Workspace Name",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.headingNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, colors.black10, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (workspaceName.isEmpty()) {
                    Text(
                        text = "e.g Design Team",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = colors.textMutedGray
                    )
                }
                BasicTextField(
                    value = workspaceName,
                    onValueChange = { workspaceName = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = colors.headingNavy
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.primaryNavy)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Workspace Features",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.headingNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, colors.black10, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WorkspaceFeatureRow(
                    iconRes = R.drawable.ic_nav_calendar,
                    label = "Calendar & Events",
                    checked = calendarEnabled,
                    onToggle = { calendarEnabled = !calendarEnabled }
                )
                WorkspaceFeatureRow(
                    iconRes = R.drawable.ic_nav_tasks,
                    label = "To-Do List & Tasks",
                    checked = tasksEnabled,
                    onToggle = { tasksEnabled = !tasksEnabled }
                )
                WorkspaceFeatureRow(
                    iconRes = R.drawable.ic_nav_finance,
                    label = "Finance Tracker & Budget",
                    checked = financeEnabled,
                    onToggle = { financeEnabled = !financeEnabled }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // JOIN APPROVAL SETTING
            Text(
                text = "Join Settings",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.headingNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (requireAdminApproval) colors.badgeBgSoft else Color.White)
                    .border(
                        width = 1.dp,
                        color = if (requireAdminApproval) colors.borderPeriwinkle else colors.black10,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { requireAdminApproval = !requireAdminApproval }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Require admin approval",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (requireAdminApproval) colors.primaryNavy else colors.headingNavy
                    )
                    Text(
                        text = "New members wait for approval before joining",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        color = colors.textSlateGray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Custom compact SyncSpace toggle
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(24.dp)
                        .clip(CircleShape)
                        .background(if (requireAdminApproval) colors.primaryNavy else Color(0xFFD1D5DB))
                        .padding(3.dp),
                    contentAlignment = if (requireAdminApproval) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .shadow(1.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (workspaceName.isNotBlank()) colors.primaryNavy else colors.primaryNavy.copy(alpha = 0.5f))
                    .clickable(enabled = workspaceName.isNotBlank()) {
                        onCreateSubmit(
                            workspaceName.trim(),
                            calendarEnabled,
                            tasksEnabled,
                            financeEnabled,
                            photoUri,
                            requireAdminApproval
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create Workspace",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun WorkspaceFeatureRow(
    iconRes: Int,
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = colors.primaryNavy,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = colors.headingNavy
            )
        }

        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (checked) colors.primaryNavy else Color.White)
                .border(
                    width = 1.5.dp,
                    color = if (checked) colors.primaryNavy else colors.black20,
                    shape = RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Image(
                    painter = painterResource(id = R.drawable.ic_check_white),
                    contentDescription = "Selected",
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun JoinWorkspaceCard(
    onDismiss: () -> Unit,
    onJoinSubmit: (String) -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors
    var inviteCode by remember { mutableStateOf("") }

    ModalCardContainer {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Join Workspace",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.headingNavy
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_modal_close),
                    contentDescription = "Close",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onDismiss)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Invite Code",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.headingNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, colors.black10, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (inviteCode.isEmpty()) {
                    Text(
                        text = "e.g CMPS123",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = colors.textMutedGray,
                        textAlign = TextAlign.Center
                    )
                }
                BasicTextField(
                    value = inviteCode,
                    onValueChange = { inviteCode = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = colors.headingNavy,
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.primaryNavy)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (inviteCode.isNotBlank()) colors.primaryNavy else colors.primaryNavy.copy(alpha = 0.5f))
                    .clickable(enabled = inviteCode.isNotBlank()) {
                        onJoinSubmit(inviteCode.trim())
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Join Workspace",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color.White
                )
            }
        }
    }
}
