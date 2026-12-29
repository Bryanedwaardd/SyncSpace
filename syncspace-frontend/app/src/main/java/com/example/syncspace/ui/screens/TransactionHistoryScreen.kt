package com.example.syncspace.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class TransactionSort(val label: String, val description: String) {
    NEWEST("Newest first", "Latest transactions at the top"),
    INCOME("Income first", "Income, then expenses \u00B7 newest in each"),
    EXPENSE("Expenses first", "Expenses, then income \u00B7 newest in each")
}

private val HistoryPageBg = Color(0xFFF7F8FA)
private val HistoryHeading = Color(0xFF1F2B3A)
private val HistorySlate = Color(0xFF6B7280)
private val HistoryMuted = Color(0xFF9CA3AF)
private val HistoryPrimary = Color(0xFF211C84)
private val HistoryPrimarySoftBg = Color(0xFFEEF0FF)
private val HistoryBorderPeriwinkle = Color(0xFFDADCF4)
private val HistoryDivider = Color(0xFFEAECF0)
private val HistoryIncomeGreen = Color(0xFF00860C)
private val HistoryExpenseRed = Color(0xF5F63738)

@Composable
fun TransactionHistoryScreen(
    workspaceType: IncomeWorkspace,
    transactions: List<IncomeTransaction>,
    initialSort: TransactionSort = TransactionSort.INCOME,
    onWorkspaceChange: (IncomeWorkspace) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onBackClick: () -> Unit,
    onEditTransaction: (IncomeTransaction) -> Unit,
    onDeleteTransaction: (String) -> Unit
) {
    val isTeam = workspaceType == IncomeWorkspace.TEAM

    var selectedSort by remember(initialSort) { mutableStateOf(initialSort) }
    var pendingSort by remember { mutableStateOf(initialSort) }
    var sortDialogVisible by remember { mutableStateOf(false) }

    val initialCal = remember { Calendar.getInstance() }
    var selectedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }

    var deleteConfirmTransaction by remember { mutableStateOf<IncomeTransaction?>(null) }

    val monthLabelFormatter = remember {
        SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
    }
    val txDateParser = remember {
        SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
    val fullDateFormatter = remember {
        SimpleDateFormat("MMMM d, yyyy", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    val selectedMonthLabel = remember(selectedYear, selectedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }.let { monthLabelFormatter.format(it.time) }
    }

    val parseMillis: (String) -> Long? = remember(txDateParser) {
        { dateStr -> runCatching { txDateParser.parse(dateStr)?.time }.getOrNull() }
    }

    val filteredAndSorted = remember(transactions, selectedYear, selectedMonth, selectedSort) {
        val inMonth = transactions.filter { tx ->
            val millis = parseMillis(tx.date)
            if (millis == null) {
                true
            } else {
                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    timeInMillis = millis
                }
                cal.get(Calendar.YEAR) == selectedYear && cal.get(Calendar.MONTH) == selectedMonth
            }
        }

        when (selectedSort) {
            TransactionSort.NEWEST -> inMonth.sortedByDescending { parseMillis(it.date) ?: 0L }
            TransactionSort.INCOME -> inMonth.sortedByDescending { parseMillis(it.date) ?: 0L }
            TransactionSort.EXPENSE -> inMonth.sortedByDescending { parseMillis(it.date) ?: 0L }
        }
    }

    val groupedByDate = remember(filteredAndSorted, selectedSort) {
        filteredAndSorted.groupBy { tx ->
            val millis = parseMillis(tx.date)
            if (millis != null) fullDateFormatter.format(millis) else tx.date
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HistoryPageBg)
            .statusBarsPadding()
    ) {
        HomeTopBar(
            workspaceName = if (isTeam) "Team" else "Personal",
            onWorkspaceClick = {
                onWorkspaceChange(
                    if (isTeam) IncomeWorkspace.PERSONAL else IncomeWorkspace.TEAM
                )
            },
            onNotificationClick = onNotificationClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PAGE TITLE
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_arrow_left),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onBackClick)
                )

                Text(
                    text = "Transaction History",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = HistoryHeading
                )
            }

            // PERIOD SELECTOR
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
                        painter = painterResource(id = R.drawable.ic_calendar_purple),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = selectedMonthLabel,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HistoryHeading
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = "Previous month",
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(180f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (selectedMonth == Calendar.JANUARY) {
                                    selectedMonth = Calendar.DECEMBER
                                    selectedYear -= 1
                                } else {
                                    selectedMonth -= 1
                                }
                            }
                    )

                    Image(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = "Next month",
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (selectedMonth == Calendar.DECEMBER) {
                                    selectedMonth = Calendar.JANUARY
                                    selectedYear += 1
                                } else {
                                    selectedMonth += 1
                                }
                            }
                    )
                }
            }

            // SORT TRIGGER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(HistoryPrimarySoftBg)
                    .border(1.dp, HistoryBorderPeriwinkle, RoundedCornerShape(12.dp))
                    .clickable {
                        pendingSort = selectedSort
                        sortDialogVisible = true
                    }
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sort: ${selectedSort.label}",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HistoryHeading
                )

                Image(
                    painter = painterResource(id = R.drawable.ic_chevron_down),
                    contentDescription = "Sort transactions",
                    modifier = Modifier.size(16.dp)
                )
            }

            // TRANSACTION LIST GROUPED BY DATE
            if (groupedByDate.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = Color(0x0D000000),
                            spotColor = Color(0x0D000000)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "No transactions for $selectedMonthLabel",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = HistorySlate,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Records you add will appear here",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 11.sp,
                            color = HistoryMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                groupedByDate.forEach { (dateLabel, items) ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = dateLabel,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HistorySlate
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = 4.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = Color(0x0D000000),
                                    spotColor = Color(0x0D000000)
                                ),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items.forEachIndexed { index, tx ->
                                    if (index > 0) {
                                        HorizontalDivider(thickness = 1.dp, color = HistoryDivider)
                                    }
                                    HistoryTransactionRow(
                                        transaction = tx,
                                        onEditClick = { onEditTransaction(tx) },
                                        onDeleteClick = { deleteConfirmTransaction = tx }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // Sort choices dialog (matching Figma node 421:1444)
    if (sortDialogVisible) {
        Dialog(
            onDismissRequest = { sortDialogVisible = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color(0x2B211C84),
                        spotColor = Color(0x2B211C84)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, HistoryBorderPeriwinkle, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sort transactions",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = HistoryHeading
                        )

                        Image(
                            painter = painterResource(id = R.drawable.ic_close),
                            contentDescription = "Close sort dialog",
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .clickable { sortDialogVisible = false }
                        )
                    }

                    Text(
                        text = "Only the order changes. All transactions stay included.",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = HistorySlate
                    )
                }

                // Sort option cards
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TransactionSort.entries.forEach { option ->
                        val isSelected = option == pendingSort
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) HistoryPrimarySoftBg else Color.White)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) HistoryBorderPeriwinkle else HistoryDivider,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { pendingSort = option }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = option.label,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) HistoryPrimary else HistoryHeading
                                )

                                Text(
                                    text = option.description,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = HistorySlate
                                )
                            }

                            // Radio circle
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.5.dp,
                                        color = if (isSelected) Color(0xFF4D55CC) else Color(0xFFD1D5DB),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(HistoryPrimary)
                                    )
                                }
                            }
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, HistoryDivider, RoundedCornerShape(12.dp))
                            .clickable { sortDialogVisible = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cancel",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF4B5563)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HistoryPrimary)
                            .clickable {
                                selectedSort = pendingSort
                                sortDialogVisible = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Apply sort",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    deleteConfirmTransaction?.let { tx ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTransaction = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Delete transaction?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = HistoryHeading
                )
            },
            text = {
                Text(
                    text = "Remove ${tx.category} (${formatRupiah(tx.amount)}) from your transaction history?",
                    fontSize = 13.sp,
                    color = HistorySlate
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteConfirmTransaction = null
                        onDeleteTransaction(tx.id)
                    }
                ) {
                    Text("Delete", color = HistoryExpenseRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTransaction = null }) {
                    Text("Cancel", color = HistorySlate)
                }
            }
        )
    }
}

@Composable
private fun HistoryTransactionRow(
    transaction: IncomeTransaction,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val (iconRes, iconBgColor) = when (transaction.category.lowercase(Locale.ENGLISH)) {
        "salary", "business", "investment" -> R.drawable.ic_tx_briefcase to Color(0xFFF0FDF4)
        "gift" -> R.drawable.ic_tx_heart to Color(0xFFF0FDF4)
        else -> R.drawable.ic_tx_star to Color(0xFFF0FDF4)
    }

    val subtitle = if (transaction.note.isNotBlank()) {
        "Income \u00B7 ${transaction.note}"
    } else {
        "Income \u00B7 ${transaction.category}"
    }

    val actionPanelWidth = 64.dp
    val actionWidthDp = actionPanelWidth * 2
    val actionWidthPx = with(LocalDensity.current) { actionWidthDp.toPx() }
    val offsetX = remember(transaction.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
    ) {
        // Flush full-height Edit & Delete icon panels behind the row
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(actionWidthDp)
                .matchParentSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(actionPanelWidth)
                    .fillMaxHeight()
                    .background(HistoryPrimarySoftBg)
                    .clickable {
                        scope.launch {
                            offsetX.animateTo(0f, animationSpec = spring())
                        }
                        onEditClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_edit),
                    contentDescription = "Edit transaction",
                    modifier = Modifier.size(19.dp),
                    colorFilter = ColorFilter.tint(HistoryPrimary)
                )
            }

            Box(
                modifier = Modifier
                    .width(actionPanelWidth)
                    .fillMaxHeight()
                    .background(Color(0xFFE3524F))
                    .clickable {
                        scope.launch {
                            offsetX.animateTo(0f, animationSpec = spring())
                        }
                        onDeleteClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_delete),
                    contentDescription = "Delete transaction",
                    modifier = Modifier.size(19.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
        }

        // Foreground swipeable transaction row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .background(Color.White)
                .pointerInput(transaction.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                val target = if (offsetX.value < -actionWidthPx * 0.4f) {
                                    -actionWidthPx
                                } else {
                                    0f
                                }
                                offsetX.animateTo(target, animationSpec = spring())
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(0f, animationSpec = spring())
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val next = (offsetX.value + dragAmount).coerceIn(-actionWidthPx, 0f)
                                offsetX.snapTo(next)
                            }
                        }
                    )
                }
                .clickable {
                    if (offsetX.value < 0f) {
                        scope.launch {
                            offsetX.animateTo(0f, animationSpec = spring())
                        }
                    }
                }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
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

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = transaction.category,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HistoryHeading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.sp,
                    color = HistoryMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "+${formatRupiah(transaction.amount)}",
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = HistoryIncomeGreen
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun TransactionHistoryScreenPreview() {
    SyncSpaceTheme {
        TransactionHistoryScreen(
            workspaceType = IncomeWorkspace.PERSONAL,
            transactions = emptyList(),
            onBackClick = {},
            onEditTransaction = {},
            onDeleteTransaction = {}
        )
    }
}
