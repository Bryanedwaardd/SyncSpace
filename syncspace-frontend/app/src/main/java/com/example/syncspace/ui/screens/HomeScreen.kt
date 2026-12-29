package com.example.syncspace.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRupiah(amount: Long): String {
    val symbols = DecimalFormatSymbols(Locale.ENGLISH).apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    val prefix = if (amount < 0L) "-Rp " else "Rp "
    return prefix + formatter.format(kotlin.math.abs(amount))
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "",
    avatarPhotoUri: String? = null,
    workspaceName: String = "Personal",
    isTeam: Boolean = false,
    memberCount: Int = 1,
    monthlyBudget: Long? = null,
    monthlyExpense: Long = 0L,
    tasks: List<TaskItem> = emptyList(),
    showFinance: Boolean = true,
    showTasks: Boolean = true,
    showCalendar: Boolean = true,
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSetBudgetClick: () -> Unit = {},
    onToggleTask: (String) -> Unit = {},
    onViewAllTasksClick: () -> Unit = {},
    onViewFullCalendarClick: () -> Unit = {}
) {
    val colors = SyncSpaceThemeTokens.colors
    val todayDate = remember {
        SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH).format(Date())
    }
    val headerTitle = if (isTeam) {
        workspaceName
    } else if (userName.isNotBlank()) {
        "Hi, $userName \uD83D\uDC4B"
    } else {
        "Hi \uD83D\uDC4B"
    }
    val memberLabel = if (memberCount == 1) "1 member" else "$memberCount members"
    val headerSubtitle = if (isTeam) {
        "$memberLabel \u00B7 1 online"
    } else {
        "Let\u2019s get things done today!"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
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
                .padding(top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = headerTitle,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = colors.headingNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = headerSubtitle,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = colors.textMutedGray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                AvatarCircle(
                    photoUri = avatarPhotoUri,
                    size = 47.dp,
                    onClick = onProfileClick
                )
            }

            if (showFinance) {
                BalanceSummaryCard(
                    title = if (isTeam) "SHARED TEAM BALANCE" else "TOTAL BALANCE",
                    monthlyBudget = monthlyBudget,
                    monthlyExpense = monthlyExpense,
                    onSetBudgetClick = onSetBudgetClick
                )
            }

            if (showTasks) {
                val doneTasks = tasks.count { it.isCompleted }
                DashboardSectionCard(
                    title = "Today's Tasks",
                    badgeText = "$doneTasks of ${tasks.size} done",
                    emptyText = "No tasks for today",
                    actionText = "View all tasks \u2192",
                    onActionClick = onViewAllTasksClick,
                    content = if (tasks.isNotEmpty()) {
                        {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                tasks.take(3).forEach { task ->
                                    TaskRowItem(
                                        task = task,
                                        onToggle = { onToggleTask(task.id) }
                                    )
                                }
                            }
                        }
                    } else {
                        null
                    }
                )
            }

            if (showCalendar) {
                DashboardSectionCard(
                    title = "Today's Schedule",
                    badgeText = todayDate,
                    emptyText = "No schedule for today",
                    actionText = "View full calendar \u2192",
                    onActionClick = onViewFullCalendarClick
                )
            }

            if (isTeam) {
                LiveActivityCard()
            }
        }
    }
}

@Composable
internal fun HomeTopBar(
    workspaceName: String,
    onWorkspaceClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_syncspace_logo),
                contentDescription = "SyncSpace",
                modifier = Modifier.size(25.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "SyncSpace",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    brush = colors.splashGradient
                )
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .shadow(
                        elevation = 3.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color(0x14000000),
                        spotColor = Color(0x14000000)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(0.75.dp, colors.black10, RoundedCornerShape(20.dp))
                    .clickable(onClick = onWorkspaceClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(colors.personalDotBg)
                )
                Text(
                    text = workspaceName,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_dropdown_arrow),
                    contentDescription = "Switch workspace",
                    modifier = Modifier.size(width = 7.dp, height = 4.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, colors.black10, CircleShape)
                    .clickable(onClick = onNotificationClick),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_notification_bell),
                    contentDescription = "Notifications",
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun BalanceSummaryCard(
    title: String = "TOTAL BALANCE",
    monthlyBudget: Long? = null,
    monthlyExpense: Long = 0L,
    onSetBudgetClick: () -> Unit = {}
) {
    val colors = SyncSpaceThemeTokens.colors
    val hasBudget = monthlyBudget != null && monthlyBudget > 0L
    val budgetValue = monthlyBudget ?: 0L
    val balanceValue = if (hasBudget) budgetValue - monthlyExpense else 0L
    val usedFraction = if (hasBudget) {
        (monthlyExpense.toFloat() / budgetValue.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val usedPercent = (usedFraction * 100f).toInt()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(204.dp)
            .clip(RoundedCornerShape(20.dp))
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.109f to colors.balanceCardBlueDark,
                            0.778f to colors.balanceCardBlueLight
                        ),
                        start = Offset(size.width * 0.3f, size.height),
                        end = Offset(size.width * 0.7f, 0f)
                    )
                )
            }
            .clickable(onClick = onSetBudgetClick)
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatRupiah(balanceValue),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasBudget) {
                        Text(
                            text = "Monthly budget ${formatRupiah(budgetValue)}",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Text(
                            text = "$usedPercent%",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = "Monthly budget not set",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.22f))
                                .clickable(onClick = onSetBudgetClick)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Set budget \u2192",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.progressTrackWhite)
                ) {
                    if (usedFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(usedFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_arrow_up_green),
                            contentDescription = null,
                            modifier = Modifier.size(width = 7.dp, height = 8.dp)
                        )
                        Text(
                            text = "BUDGET",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.budgetGreen
                        )
                    }
                    Text(
                        text = formatRupiah(budgetValue),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_arrow_down_red),
                            contentDescription = null,
                            modifier = Modifier.size(width = 7.dp, height = 8.dp)
                        )
                        Text(
                            text = "EXPENSE",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.expenseRed
                        )
                    }
                    Text(
                        text = formatRupiah(monthlyExpense),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardSectionCard(
    title: String,
    badgeText: String,
    emptyText: String,
    actionText: String,
    onActionClick: () -> Unit,
    content: (@Composable () -> Unit)? = null
) {
    val colors = SyncSpaceThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x14000000),
                spotColor = Color(0x14000000)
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
            Text(
                text = title,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.headingNavy
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.badgeBgSoft)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = badgeText,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.primaryNavy
                )
            }
        }

        if (content != null) {
            content()
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = colors.textMutedGray
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onActionClick)
                .padding(top = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = actionText,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = colors.primaryNavy
            )
        }
    }
}

@Composable
private fun LiveActivityCard() {
    val colors = SyncSpaceThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x14000000),
                spotColor = Color(0x14000000)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.green100)
            )
            Text(
                text = "Live Activity",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.headingNavy
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No activity yet",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = colors.textMutedGray
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    SyncSpaceTheme {
        HomeScreen()
    }
}
