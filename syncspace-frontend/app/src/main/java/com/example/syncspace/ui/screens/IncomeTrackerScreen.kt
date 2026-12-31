package com.example.syncspace.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class IncomeWorkspace {
    PERSONAL,
    TEAM
}

data class IncomeTransaction(
    val id: String,
    val title: String,
    val category: String,
    val amount: Long,
    val date: String,
    val note: String = "",
    val addedByName: String = "",
    val addedByRole: String = "",
    val addedByPhotoUri: String? = null
)

data class SavingsGoalItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val currentAmount: Long,
    val targetAmount: Long,
    val iconRes: Int,
    val iconBgColor: Color,
    val progressColor: Color,
    val amountColor: Color,
    val badgeBgColor: Color,
    val badgeTextColor: Color
) {
    val progress: Float
        get() = if (targetAmount > 0L) {
            (currentAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

private val PageBackground = Color(0xFFF7F8FA)
private val HeadingColor = Color(0xFF1F2B3A)
private val SlateGray = Color(0xFF6B7280)
private val MutedGray = Color(0xFF9CA3AF)
private val PrimaryColor = Color(0xFF211C84)
private val PrimarySoft = Color(0xFF4D55CC)
private val PrimarySoftBg = Color(0xFFEEF0FF)
private val TabTrackBg = Color(0xFFEAECF0)
private val DividerLight = Color(0xFFF3F4F6)
private val GrowthMint = Color(0xFFE0FDDA)
private val IncomeGreen = Color(0xFF16A34A)
private val CardBlueDark = Color(0xFF111BB4)
private val CardBlueLight = Color(0xFF666EE9)

private val OverviewPalette = listOf(
    Color(0xFF15803D),
    Color(0xFF1BE164),
    Color(0xFFB8E6C9),
    Color(0xFF4D55CC),
    Color(0xFFF97316),
    Color(0xFF22C55E)
)

private data class OverviewSlice(
    val label: String,
    val amount: Long,
    val fraction: Float,
    val percentage: Int,
    val color: Color
)

@Composable
fun IncomeTrackerScreen(
    workspaceType: IncomeWorkspace,
    onWorkspaceChange: (IncomeWorkspace) -> Unit,
    onAddIncomeClick: () -> Unit,
    workspaceName: String? = null,
    onWorkspaceClick: (() -> Unit)? = null,
    transactions: List<IncomeTransaction> = emptyList(),
    savingsGoals: List<SavingsGoalItem> = emptyList(),
    onExpenseTabClick: () -> Unit = {},
    onAddGoalClick: () -> Unit = {},
    onGoalClick: (SavingsGoalItem) -> Unit = {},
    onViewHistoryClick: () -> Unit = {},
    onEditTransaction: (IncomeTransaction) -> Unit = {},
    onDeleteTransaction: (String) -> Unit = {},
    onNotificationClick: () -> Unit = {}
) {
    val isTeam = workspaceType == IncomeWorkspace.TEAM
    val resolvedWorkspaceName = workspaceName ?: if (isTeam) "Team" else "Personal"
    var summaryTransaction by remember { mutableStateOf<IncomeTransaction?>(null) }
    var deleteConfirmTransaction by remember { mutableStateOf<IncomeTransaction?>(null) }
    val currentMonthLabel = remember {
        SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(Date())
    }
    val currentMonthShort = remember {
        SimpleDateFormat("MMM yyyy", Locale.ENGLISH).format(Date())
    }

    val totalIncome = remember(transactions) {
        transactions.sumOf { it.amount }
    }

    val overviewSlices = remember(transactions, totalIncome) {
        if (transactions.isEmpty() || totalIncome <= 0L) {
            emptyList()
        } else {
            val grouped = transactions
                .groupBy { it.category }
                .entries
                .sortedByDescending { entry -> entry.value.sumOf { it.amount } }

            grouped.mapIndexed { index, entry ->
                val sum = entry.value.sumOf { it.amount }
                val fraction = sum.toFloat() / totalIncome.toFloat()
                OverviewSlice(
                    label = entry.key,
                    amount = sum,
                    fraction = fraction,
                    percentage = (fraction * 100f).roundToInt(),
                    color = OverviewPalette[index % OverviewPalette.size]
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .statusBarsPadding()
    ) {
        HomeTopBar(
            workspaceName = resolvedWorkspaceName,
            onWorkspaceClick = {
                if (onWorkspaceClick != null) {
                    onWorkspaceClick()
                } else {
                    onWorkspaceChange(
                        if (isTeam) IncomeWorkspace.PERSONAL
                        else IncomeWorkspace.TEAM
                    )
                }
            },
            onNotificationClick = onNotificationClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PAGE TITLE
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isTeam) "Team Finance" else "Finance Tracker",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = HeadingColor
                )

                Text(
                    text = if (isTeam) {
                        "Every transaction, together \u00B7 $currentMonthLabel"
                    } else {
                        currentMonthLabel
                    },
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    color = SlateGray
                )
            }

            // INCOME / EXPENSE TABS (Expense screen will be separate later)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TabTrackBg)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FinanceTabItem(
                    label = "Income",
                    selected = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )

                FinanceTabItem(
                    label = "Expense",
                    selected = false,
                    onClick = onExpenseTabClick,
                    modifier = Modifier.weight(1f)
                )
            }

            // TOTAL INCOME HERO CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color(0x334D55CC),
                        spotColor = Color(0x334D55CC)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0f to CardBlueDark,
                                0.86f to CardBlueLight
                            ),
                            start = Offset(0f, 300f),
                            end = Offset(900f, 0f)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isTeam) {
                            "Total Team Income \u00B7 $currentMonthShort"
                        } else {
                            "Total Income \u00B7 $currentMonthShort"
                        },
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = formatRupiah(totalIncome),
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = Color.White.copy(alpha = 0.2f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_growth),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )

                        Text(
                            text = if (totalIncome > 0L) "+15% vs last month" else "0% vs last month",
                            fontFamily = FontFamily.SansSerif,
                            color = GrowthMint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = if (totalIncome > 0L) {
                            "Compared to previous month"
                        } else {
                            "No comparison data yet"
                        },
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }

            // ADD INCOME BUTTON
            OutlinedButton(
                onClick = onAddIncomeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, PrimarySoft),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = PrimarySoft
                )
            ) {
                Text(
                    text = "+ Add Income",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // SAVINGS GOALS SECTION
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_piggy_bank),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = "Savings Goals",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HeadingColor
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(PrimarySoftBg)
                        .clickable(onClick = onAddGoalClick)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "+ Add Goal",
                        fontFamily = FontFamily.SansSerif,
                        color = PrimarySoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (savingsGoals.isEmpty()) {
                PlaceholderCard(
                    title = "No savings goals yet",
                    subtitle = "Tap + Add Goal to create your first target"
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    savingsGoals.forEach { goal ->
                        SavingsGoalCard(
                            goal = goal,
                            onClick = { onGoalClick(goal) }
                        )
                    }
                }
            }

            // INCOME OVERVIEW SECTION
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Income Overview",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = HeadingColor
                )

                SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            IncomeDonutChart(slices = overviewSlices)

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Total This Month",
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 12.sp,
                                    color = SlateGray
                                )

                                Text(
                                    text = formatRupiah(totalIncome),
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HeadingColor,
                                    letterSpacing = (-0.5).sp
                                )

                                Text(
                                    text = if (overviewSlices.isEmpty()) {
                                        "No income recorded yet\n0 income categories"
                                    } else {
                                        "$currentMonthLabel\n${overviewSlices.size} income categories"
                                    },
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = MutedGray
                                )
                            }
                        }

                        if (overviewSlices.isEmpty()) {
                            HorizontalDivider(thickness = 1.dp, color = DividerLight)
                            Text(
                                text = "No income categories yet",
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                color = MutedGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                overviewSlices.forEach { slice ->
                                    OverviewCategoryRow(slice = slice)
                                }
                            }
                        }
                    }
                }
            }

            // TRANSACTION HISTORY SECTION
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Transaction History",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = HeadingColor
                )

                SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (transactions.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "No transactions yet",
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SlateGray
                                )

                                Text(
                                    text = "Your income records will appear here",
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 11.sp,
                                    color = MutedGray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            transactions.forEachIndexed { index, tx ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 1.dp,
                                        color = DividerLight
                                    )
                                }
                                HistoryTransactionRow(
                                    transaction = tx,
                                    isTeam = isTeam,
                                    onRowClick = { summaryTransaction = tx },
                                    onEditClick = { onEditTransaction(tx) },
                                    onDeleteClick = { deleteConfirmTransaction = tx }
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "View history \u2192",
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimarySoft,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onViewHistoryClick)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    summaryTransaction?.let { tx ->
        TransactionSummaryDialog(
            transaction = tx,
            workspaceLabel = resolvedWorkspaceName,
            isTeam = isTeam,
            onDismiss = { summaryTransaction = null },
            onEditClick = {
                summaryTransaction = null
                onEditTransaction(tx)
            },
            onDeleteClick = {
                summaryTransaction = null
                deleteConfirmTransaction = tx
            }
        )
    }

    deleteConfirmTransaction?.let { tx ->
        TransactionDeleteConfirmDialog(
            transaction = tx,
            onDismiss = { deleteConfirmTransaction = null },
            onConfirmDelete = {
                deleteConfirmTransaction = null
                onDeleteTransaction(tx.id)
            }
        )
    }
}

@Composable
private fun FinanceTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 2.dp,
                        shape = RoundedCornerShape(10.dp),
                        ambientColor = Color(0x1A000000),
                        spotColor = Color(0x1A000000)
                    )
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PrimaryColor else MutedGray
        )
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoalItem,
    onClick: () -> Unit = {}
) {
    val percent = (goal.progress * 100f).roundToInt()

    SurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(goal.iconBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = goal.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = goal.title,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeadingColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = goal.subtitle,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 11.sp,
                            color = MutedGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(goal.badgeBgColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$percent%",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = goal.badgeTextColor
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(DividerLight)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(goal.progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(goal.progressColor)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatRupiah(goal.currentAmount),
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = goal.amountColor
                    )
                    Text(
                        text = "Target: ${formatRupiah(goal.targetAmount)}",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        color = MutedGray
                    )
                }
            }
        }
    }
}

@Composable
private fun IncomeDonutChart(slices: List<OverviewSlice>) {
    Box(
        modifier = Modifier.size(138.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 20.dp.toPx()
            if (slices.isEmpty()) {
                drawArc(
                    color = TabTrackBg,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            } else {
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = slice.fraction * 360f
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = if (slices.isEmpty()) "0%" else "100%",
                fontFamily = FontFamily.SansSerif,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )
            Text(
                text = "income",
                fontFamily = FontFamily.SansSerif,
                fontSize = 10.sp,
                color = MutedGray
            )
        }
    }
}

@Composable
private fun OverviewCategoryRow(slice: OverviewSlice) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(slice.color)
            )

            Text(
                text = slice.label,
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = HeadingColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = formatRupiah(slice.amount),
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = HeadingColor
            )

            Text(
                text = "${slice.percentage}%",
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.sp,
                color = SlateGray,
                textAlign = TextAlign.End,
                modifier = Modifier.width(32.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(DividerLight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(slice.fraction.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(slice.color)
            )
        }
    }
}

@Composable
private fun TransactionRow(transaction: IncomeTransaction) {
    val (iconRes, iconBgColor) = when (transaction.category.lowercase(Locale.ENGLISH)) {
        "salary", "business", "investment" -> R.drawable.ic_tx_briefcase to Color(0xFFEEF0FF)
        "gift" -> R.drawable.ic_tx_heart to Color(0xFFFFF7ED)
        else -> R.drawable.ic_tx_star to Color(0xFFF0FDF4)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = transaction.category,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HeadingColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = transaction.date,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.sp,
                    color = MutedGray
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "+${formatRupiah(transaction.amount)}",
            fontFamily = FontFamily.SansSerif,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = IncomeGreen
        )
    }
}

@Composable
private fun SurfaceCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.shadow(
            elevation = 4.dp,
            shape = RoundedCornerShape(16.dp),
            ambientColor = Color(0x0D000000),
            spotColor = Color(0x0D000000)
        ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
private fun PlaceholderCard(
    title: String,
    subtitle: String
) {
    SurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = SlateGray
            )

            Text(
                text = subtitle,
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.sp,
                color = MutedGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IncomeTrackerScreenPreview() {
    SyncSpaceTheme {
        IncomeTrackerScreen(
            workspaceType = IncomeWorkspace.PERSONAL,
            onWorkspaceChange = {},
            onAddIncomeClick = {}
        )
    }
}
