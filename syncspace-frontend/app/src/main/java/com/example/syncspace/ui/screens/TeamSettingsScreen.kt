package com.example.syncspace.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.components.TeamMember
import com.example.syncspace.ui.theme.SyncSpaceTheme
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens

@Composable
fun TeamSettingsScreen(
    modifier: Modifier = Modifier,
    workspaceName: String = "Team Workspace",
    groupPhotoUri: String? = null,
    userPhotoUri: String? = null,
    yourRole: String = "Admin",
    inviteCode: String = "SYNC123",
    members: List<TeamMember> = emptyList(),
    calendarEnabled: Boolean = true,
    tasksEnabled: Boolean = true,
    financeEnabled: Boolean = true,
    pushNotificationsEnabled: Boolean = true,
    onBackClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onEditGroupClick: () -> Unit = {},
    onRegenerateInviteCode: () -> Unit = {},
    onChangeMemberRole: (memberId: String, newRole: String) -> Unit = { _, _ -> },
    onRemoveMember: (memberId: String) -> Unit = {},
    onToggleCalendar: (Boolean) -> Unit = {},
    onToggleTasks: (Boolean) -> Unit = {},
    onToggleFinance: (Boolean) -> Unit = {},
    onTogglePushNotifications: (Boolean) -> Unit = {}
) {
    val colors = SyncSpaceThemeTokens.colors
    val context = LocalContext.current

    val totalMembers = members.size.coerceAtLeast(1)
    val memberLabel = if (totalMembers == 1) "1 member" else "$totalMembers members"
    val isAdmin = yourRole.equals("Admin", ignoreCase = true) ||
        yourRole.equals("Owner", ignoreCase = true)

    val copyInviteCode: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Invite Code", inviteCode))
        Toast.makeText(context, "Invite code $inviteCode copied", Toast.LENGTH_SHORT).show()
    }

    val copyInviteLink: () -> Unit = {
        val inviteLink = "https://syncspace.app/join/$inviteCode"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Invite Link", inviteLink))
        Toast.makeText(context, "Invite link copied!", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceLightGray)
            .statusBarsPadding()
    ) {
        HomeTopBar(
            workspaceName = workspaceName,
            onWorkspaceClick = onWorkspaceClick,
            onNotificationClick = onNotificationClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "\u2190 Team Home",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = colors.primaryNavy,
                modifier = Modifier
                    .clickable(onClick = onBackClick)
                    .padding(vertical = 2.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color(0x0D000000),
                        spotColor = Color(0x0D000000)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarCircle(
                        photoUri = groupPhotoUri,
                        size = 52.dp,
                        onClick = if (isAdmin) onEditGroupClick else null
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = workspaceName,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colors.headingNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "$memberLabel \u00B7 1 online now",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = colors.textBodyGray
                        )
                    }

                    if (isAdmin) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.Top)
                                .height(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.infoCardBg)
                                .clickable(onClick = onEditGroupClick)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Edit group",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = colors.primaryNavy
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.primaryNavy)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Your role: $yourRole",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color(0x0D000000),
                        spotColor = Color(0x0D000000)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Group Invite Code",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.headingNavy
                        )
                        Text(
                            text = "Share this code so people can join the group",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            color = colors.textSlateGray
                        )
                    }

                    if (isAdmin) {
                        Text(
                            text = "Reset",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = colors.primaryBlue,
                            modifier = Modifier
                                .clickable(onClick = onRegenerateInviteCode)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceLightGray)
                        .border(1.dp, colors.borderPeriwinkle, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = inviteCode,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp,
                        color = colors.primaryNavy
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.badgeBgSoft)
                            .clickable(onClick = copyInviteCode)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Copy",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = colors.primaryNavy
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.5.dp, colors.primaryBlue, RoundedCornerShape(12.dp))
                    .clickable(onClick = copyInviteLink),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+ Copy Invite Link",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colors.primaryBlue
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Team Members",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.headingNavy
                )

                members.forEach { member ->
                    TeamMemberCard(
                        member = member,
                        photoUri = if (member.isCurrentUser) userPhotoUri else null,
                        canManageRoles = isAdmin,
                        onChangeRole = { newRole -> onChangeMemberRole(member.id, newRole) },
                        onRemove = { onRemoveMember(member.id) }
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Workspace Features",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.headingNavy
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(horizontal = 17.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    TeamFeatureToggleRow(
                        iconRes = R.drawable.ic_nav_calendar,
                        label = "Calendar & Events",
                        checked = calendarEnabled,
                        enabled = isAdmin,
                        onToggle = { onToggleCalendar(!calendarEnabled) }
                    )
                    TeamFeatureToggleRow(
                        iconRes = R.drawable.ic_nav_tasks,
                        label = "To-Do List & Tasks",
                        checked = tasksEnabled,
                        enabled = isAdmin,
                        onToggle = { onToggleTasks(!tasksEnabled) }
                    )
                    TeamFeatureToggleRow(
                        iconRes = R.drawable.ic_nav_finance,
                        label = "Finance Tracker & Budget",
                        checked = financeEnabled,
                        enabled = isAdmin,
                        onToggle = { onToggleFinance(!financeEnabled) }
                    )
                    if (!isAdmin) {
                        Text(
                            text = "Only admins can edit workspace features.",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            color = colors.textMutedGray
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Preferences",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.headingNavy
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTogglePushNotifications(!pushNotificationsEnabled) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.infoCardBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_notification_bell),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Push notifications",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = colors.headingNavy
                            )
                            Text(
                                text = "Mentions, tasks, and budget alerts",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = colors.textBodyGray
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        TeamToggleSwitch(
                            checked = pushNotificationsEnabled,
                            onCheckedChange = onTogglePushNotifications
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamMemberCard(
    member: TeamMember,
    photoUri: String?,
    canManageRoles: Boolean,
    onChangeRole: (String) -> Unit,
    onRemove: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors
    var roleMenuExpanded by remember { mutableStateOf(false) }
    val displayName = if (member.isCurrentUser) "${member.name} (you)" else member.name
    val isEditable = canManageRoles && !member.isCurrentUser

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x0D000000),
                spotColor = Color(0x0D000000)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarCircle(
            photoUri = photoUri,
            size = 40.dp
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = displayName,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.headingNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = member.email,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                color = colors.textBodyGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (member.isCurrentUser) colors.primaryNavy else colors.badgeBgSoft)
                    .then(
                        if (isEditable) {
                            Modifier.clickable { roleMenuExpanded = true }
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isEditable) "${member.role} \u25BE" else member.role,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = if (member.isCurrentUser) Color.White else colors.primaryNavy
                )
            }

            if (isEditable) {
                DropdownMenu(
                    expanded = roleMenuExpanded,
                    onDismissRequest = { roleMenuExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    listOf("Admin", "Member").forEach { roleOption ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = roleOption,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = if (member.role == roleOption) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = if (member.role == roleOption) colors.primaryNavy else colors.headingNavy
                                )
                            },
                            onClick = {
                                onChangeRole(roleOption)
                                roleMenuExpanded = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Remove member",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = colors.red100
                            )
                        },
                        onClick = {
                            onRemove()
                            roleMenuExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamFeatureToggleRow(
    iconRes: Int,
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onToggle: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors
    val contentAlpha = if (enabled) 1f else 0.55f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (enabled) Modifier.clickable(onClick = onToggle) else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = colors.primaryBlue.copy(alpha = contentAlpha),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = Color.Black.copy(alpha = contentAlpha)
            )
        }

        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (checked) colors.primaryBlue.copy(alpha = contentAlpha) else Color.White)
                .border(
                    width = 1.5.dp,
                    color = if (checked) colors.primaryBlue.copy(alpha = contentAlpha) else colors.black20,
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Image(
                    painter = painterResource(id = R.drawable.ic_check_white),
                    contentDescription = "Enabled",
                    modifier = Modifier.size(width = 10.dp, height = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun TeamToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors

    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (checked) colors.primaryBlue else colors.black20)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TeamSettingsScreenPreview() {
    SyncSpaceTheme {
        TeamSettingsScreen(
            workspaceName = "CompostMind",
            members = listOf(
                TeamMember(
                    id = "1",
                    name = "Melvin",
                    email = "melvin@syncspace.app",
                    role = "Admin",
                    isCurrentUser = true
                )
            )
        )
    }
}
