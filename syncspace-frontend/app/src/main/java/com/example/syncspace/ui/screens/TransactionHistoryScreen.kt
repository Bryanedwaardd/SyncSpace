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
    workspaceName: String? = null,
    onWorkspaceClick: (() -> Unit)? = null,
    onWorkspaceChange: (IncomeWorkspace) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onBackClick: () -> Unit,
    onEditTransaction: (IncomeTransaction) -> Unit,
    onDeleteTransaction: (String) -> Unit
) {
    val isTeam = workspaceType == IncomeWorkspace.TEAM
    val resolvedWorkspaceName = workspaceName ?: if (isTeam) "Team" else "Personal"

    var selectedSort by remember(initialSort) { mutableStateOf(initialSort) }
    var pendingSort by remember { mutableStateOf(initialSort) }
    var sortDialogVisible by remember { mutableStateOf(false) }

    val initialCal = remember { Calendar.getInstance() }
    var selectedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }

    var summaryTransaction by remember { mutableStateOf<IncomeTransaction?>(null) }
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
            workspaceName = resolvedWorkspaceName,
            onWorkspaceClick = {
                if (onWorkspaceClick != null) {
                    onWorkspaceClick()
                } else {
                    onWorkspaceChange(
                        if (isTeam) IncomeWorkspace.PERSONAL else IncomeWorkspace.TEAM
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                items.forEachIndexed { index, tx ->
                                    if (index > 0) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            thickness = 1.dp,
                                            color = HistoryDivider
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

    // Transaction summary popup (inspired by reference, styled with SyncSpace palette)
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

    // Delete confirmation dialog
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
internal fun TransactionSummaryDialog(
    transaction: IncomeTransaction,
    workspaceLabel: String,
    isTeam: Boolean = false,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val (iconRes, iconBgColor) = when (transaction.category.lowercase(Locale.ENGLISH)) {
        "salary", "business", "investment" -> R.drawable.ic_tx_briefcase to Color(0xFFEEF0FF)
        "gift" -> R.drawable.ic_tx_heart to Color(0xFFFFF7ED)
        else -> R.drawable.ic_tx_star to Color(0xFFF0FDF4)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = Color(0x2B211C84),
                    spotColor = Color(0x2B211C84)
                )
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(1.dp, HistoryBorderPeriwinkle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar: Close on left, Delete & Edit on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_x_close),
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFDECEC))
                            .clickable(onClick = onDeleteClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_delete),
                            contentDescription = "Delete transaction",
                            modifier = Modifier.size(18.dp),
                            colorFilter = ColorFilter.tint(Color(0xFFE3524F))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(HistoryPrimarySoftBg)
                            .clickable(onClick = onEditClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_edit),
                            contentDescription = "Edit transaction",
                            modifier = Modifier.size(18.dp),
                            colorFilter = ColorFilter.tint(HistoryPrimary)
                        )
                    }
                }
            }

            // Inner tinted summary card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(HistoryPageBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(iconBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = transaction.category,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HistoryHeading
                    )
                }

                Text(
                    text = "+${formatRupiah(transaction.amount)}",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = HistoryIncomeGreen
                )

                HorizontalDivider(thickness = 1.dp, color = HistoryDivider)

                SummaryDetailRow(label = "Date", value = transaction.date)
                SummaryDetailRow(label = "Type", value = "Income")
                SummaryDetailRow(label = "Workspace", value = workspaceLabel)
                if (isTeam && transaction.addedByName.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Added by:",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            color = HistorySlate,
                            modifier = Modifier.width(82.dp)
                        )
                        ContributorBadgeRow(
                            name = transaction.addedByName,
                            role = transaction.addedByRole,
                            photoUri = transaction.addedByPhotoUri
                        )
                    }
                }
                SummaryDetailRow(
                    label = "Note",
                    value = transaction.note.ifBlank { "No note" },
                    isMuted = transaction.note.isBlank()
                )
            }
        }
    }
}

@Composable
private fun SummaryDetailRow(
    label: String,
    value: String,
    isMuted: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$label:",
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            color = HistorySlate,
            modifier = Modifier.width(82.dp)
        )

        Text(
            text = value,
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            fontWeight = if (isMuted) FontWeight.Normal else FontWeight.Medium,
            color = if (isMuted) HistoryMuted else HistoryHeading,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
internal fun TransactionDeleteConfirmDialog(
    transaction: IncomeTransaction,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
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
                text = "Remove ${transaction.category} (${formatRupiah(transaction.amount)}) from your transaction history?",
                fontSize = 13.sp,
                color = HistorySlate
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirmDelete) {
                Text("Delete", color = HistoryExpenseRed, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = HistorySlate)
            }
        }
    )
}

@Composable
internal fun HistoryTransactionRow(
    transaction: IncomeTransaction,
    isTeam: Boolean = false,
    onRowClick: () -> Unit,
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

    val actionPanelWidth = 72.dp
    val actionWidthDp = actionPanelWidth * 2
    val actionWidthPx = with(LocalDensity.current) { actionWidthDp.toPx() }
    val offsetX = remember(transaction.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxWidth()) {
        // Full-height edge-to-edge Edit & Delete icon panels behind the row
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
                    modifier = Modifier.size(20.dp),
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
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
        }

        // Foreground swipeable transaction row (owns its own padding so back panels span full box)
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
                    } else {
                        onRowClick()
                    }
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                verticalArrangement = Arrangement.spacedBy(if (isTeam) 4.dp else 3.dp)
            ) {
                Text(
                    text = transaction.category,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = if (isTeam) 14.sp else 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HistoryHeading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isTeam) {
                    val shortDate = remember(transaction.date) {
                        val parser = SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        val shortFmt = SimpleDateFormat("MMM d", Locale.ENGLISH).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        runCatching { parser.parse(transaction.date)?.let { shortFmt.format(it) } }
                            .getOrNull() ?: transaction.date
                    }
                    val detailLine = if (transaction.note.isNotBlank()) {
                        "$shortDate \u00B7 ${transaction.note}"
                    } else {
                        shortDate
                    }

                    ContributorBadgeRow(
                        name = transaction.addedByName.ifBlank { "you" },
                        role = transaction.addedByRole,
                        photoUri = transaction.addedByPhotoUri
                    )

                    Text(
                        text = detailLine,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        color = HistorySlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = subtitle,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        color = HistoryMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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

@Composable
private fun ContributorBadgeRow(
    name: String,
    role: String,
    photoUri: String?
) {
    val labelText = buildString {
        append("Added by ")
        append(name)
        if (role.isNotBlank()) {
            append(" \u00B7 ")
            append(role)
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (!photoUri.isNullOrBlank()) {
            AvatarCircle(
                photoUri = photoUri,
                size = 20.dp,
                onClick = {}
            )
        } else {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(HistoryPrimarySoftBg)
                    .border(0.75.dp, HistoryBorderPeriwinkle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.trim().take(1).uppercase(Locale.ENGLISH),
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = HistoryPrimary
                )
            }
        }

        Text(
            text = labelText,
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = HistorySlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
