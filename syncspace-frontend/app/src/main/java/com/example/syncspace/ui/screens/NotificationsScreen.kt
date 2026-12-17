package com.example.syncspace.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens

enum class NotificationSection {
    Today,
    Yesterday
}

enum class NotificationTarget {
    Home,
    Tasks,
    Budget,
    TeamSettings
}

data class AppNotification(
    val id: String,
    val workspaceName: String,
    val timeLabel: String,
    val title: String,
    val message: String,
    val actionLabel: String,
    val target: NotificationTarget = NotificationTarget.Home,
    val section: NotificationSection = NotificationSection.Today,
    val isUnread: Boolean = true
)

@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier,
    workspaceName: String = "Personal",
    notifications: List<AppNotification> = emptyList(),
    onBackClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    onMarkAllRead: () -> Unit = {},
    onNotificationItemClick: (AppNotification) -> Unit = {}
) {
    val colors = SyncSpaceThemeTokens.colors
    val todayNotifications = notifications.filter { it.section == NotificationSection.Today }
    val yesterdayNotifications = notifications.filter { it.section == NotificationSection.Yesterday }
    val hasUnread = notifications.any { it.isUnread }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceLightGray)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HomeTopBar(
            workspaceName = workspaceName,
            onWorkspaceClick = onWorkspaceClick,
            onNotificationClick = {}
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 18.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onBackClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_arrow_left),
                    contentDescription = "Back",
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Notifications",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 32.sp,
                    color = colors.headingNavy
                )
            }

            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(horizontal = 24.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No notifications yet",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.headingNavy
                    )
                    Text(
                        text = "You're all caught up. Updates for tasks, budgets, and workspace activity will appear here.",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = colors.textBodyGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (todayNotifications.isNotEmpty()) "Today" else "Earlier",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = colors.textBodyGray
                    )

                    if (hasUnread) {
                        Text(
                            text = "Mark all as read",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.primaryNavy,
                            modifier = Modifier.clickable(onClick = onMarkAllRead)
                        )
                    }
                }

                todayNotifications.forEach { item ->
                    NotificationCard(
                        item = item,
                        onClick = { onNotificationItemClick(item) }
                    )
                }

                if (yesterdayNotifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Yesterday",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.headingNavy
                    )
                    yesterdayNotifications.forEach { item ->
                        NotificationCard(
                            item = item,
                            onClick = { onNotificationItemClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    item: AppNotification,
    onClick: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors
    val metaText = if (item.isUnread) {
        "${item.workspaceName} \u00B7 ${item.timeLabel} \u00B7 Unread"
    } else {
        "${item.workspaceName} \u00B7 ${item.timeLabel}"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (item.isUnread) colors.infoCardBg else Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = metaText,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = colors.primaryNavy
        )

        Text(
            text = item.title,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = colors.headingNavy
        )

        Text(
            text = item.message,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = colors.textBodyGray
        )

        Text(
            text = "${item.actionLabel} \u203A",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = colors.primaryNavy
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotificationsScreenPreview() {
    SyncSpaceTheme {
        NotificationsScreen()
    }
}
