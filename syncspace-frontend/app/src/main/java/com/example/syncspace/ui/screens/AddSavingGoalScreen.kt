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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil

private val GoalPageBg = Color(0xFFF7F8FA)
private val GoalHeading = Color(0xFF1F2B3A)
private val GoalBody = Color(0xFF4B5563)
private val GoalMuted = Color(0xFF9CA3AF)
private val GoalPrimary = Color(0xFF211C84)
private val GoalPrimarySoft = Color(0xFF4D55CC)
private val GoalBorder = Color(0xFFEAECF0)
private val GoalInfoBg = Color(0xFFEFEEFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSavingGoalScreen(
    workspaceType: IncomeWorkspace,
    workspaceName: String? = null,
    onWorkspaceClick: (() -> Unit)? = null,
    onWorkspaceChange: (IncomeWorkspace) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onBackClick: () -> Unit,
    onCreateGoal: (SavingsGoalItem) -> Unit
) {
    val isTeam = workspaceType == IncomeWorkspace.TEAM
    val resolvedWorkspaceName = workspaceName ?: if (isTeam) "Team" else "Personal"

    var goalName by remember { mutableStateOf("") }
    var targetAmountText by remember { mutableStateOf("") }
    var alreadySavedText by remember { mutableStateOf("") }
    var targetDateLabel by remember { mutableStateOf("") }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var reminder by remember { mutableStateOf("Monthly \u00B7 1st") }
    var notes by remember { mutableStateOf("") }

    var reminderExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val reminders = remember {
        listOf(
            "Monthly \u00B7 1st",
            "Monthly \u00B7 15th",
            "Weekly \u00B7 Monday",
            "Weekly \u00B7 Friday",
            "Bi-weekly",
            "No reminder"
        )
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val dateFormatter = remember {
        SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    val targetAmount = targetAmountText.toLongOrNull() ?: 0L
    val alreadySaved = alreadySavedText.toLongOrNull() ?: 0L
    val remaining = (targetAmount - alreadySaved).coerceAtLeast(0L)

    val monthsRemaining = remember(selectedDateMillis) {
        val targetMillis = selectedDateMillis ?: return@remember 0
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val target = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = targetMillis
        }
        val yearDiff = target.get(Calendar.YEAR) - now.get(Calendar.YEAR)
        val monthDiff = target.get(Calendar.MONTH) - now.get(Calendar.MONTH)
        (yearDiff * 12 + monthDiff).coerceAtLeast(1)
    }

    val monthlyPlanText = remember(targetAmount, alreadySaved, monthsRemaining, selectedDateMillis) {
        when {
            targetAmount <= 0L || selectedDateMillis == null -> {
                "Enter a target amount and target date to calculate your monthly saving plan. Reminders do not move money automatically."
            }
            remaining <= 0L -> {
                "You have already reached this saving goal! Reminders do not move money automatically."
            }
            else -> {
                val monthly = ceil(remaining.toDouble() / monthsRemaining.toDouble()).toLong()
                val monthUnit = if (monthsRemaining == 1) "month" else "months"
                "Save ${formatRupiah(monthly)} per month for $monthsRemaining $monthUnit. Reminders do not move money automatically."
            }
        }
    }

    val isFormValid = goalName.isNotBlank() && targetAmount > 0L && selectedDateMillis != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GoalPageBg)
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
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 18.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // PAGE TITLE & SUBTITLE
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_arrow_left),
                        contentDescription = "Back",
                        modifier = Modifier
                            .size(22.dp)
                            .clickable(onClick = onBackClick)
                    )

                    Text(
                        text = "Add saving goal",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoalHeading
                    )
                }

                Text(
                    text = "Make room for something that matters.",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    color = GoalBody
                )
            }

            // GOAL NAME *
            GoalFieldSection(label = "Goal name *") {
                OutlinedTextField(
                    value = goalName,
                    onValueChange = { goalName = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Emergency fund",
                            fontSize = 14.sp,
                            color = GoalMuted
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        color = GoalHeading
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoalPrimarySoft,
                        unfocusedBorderColor = GoalBorder,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            // TARGET AMOUNT *
            GoalFieldSection(label = "Target amount *") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, GoalBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rp",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoalPrimary
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedTextField(
                        value = targetAmountText,
                        onValueChange = { input ->
                            targetAmountText = input.filter { it.isDigit() }.trimStart('0')
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "12.000.000",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoalMuted.copy(alpha = 0.6f)
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoalPrimary
                        ),
                        visualTransformation = remember { RupiahThousandSeparatorTransformation() },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }
            }

            // ALREADY SAVED
            GoalFieldSection(label = "Already saved") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, GoalBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rp",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = GoalHeading
                    )

                    OutlinedTextField(
                        value = alreadySavedText,
                        onValueChange = { input ->
                            alreadySavedText = input.filter { it.isDigit() }.trimStart('0')
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "0",
                                fontSize = 14.sp,
                                color = GoalMuted
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 14.sp,
                            color = GoalHeading
                        ),
                        visualTransformation = remember { RupiahThousandSeparatorTransformation() },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }
            }

            // TARGET DATE * (opens DatePickerDialog)
            GoalFieldSection(label = "Target date *") {
                GoalSelectorRow(
                    text = targetDateLabel.ifBlank { "Select target date" },
                    isPlaceholder = targetDateLabel.isBlank(),
                    isActive = showDatePicker,
                    iconRes = R.drawable.ic_calendar_purple,
                    iconDescription = "Pick target date",
                    iconSize = 18,
                    onClick = { showDatePicker = true }
                )
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let { millis ->
                                    selectedDateMillis = millis
                                    targetDateLabel = dateFormatter.format(Date(millis))
                                }
                                showDatePicker = false
                            }
                        ) {
                            Text("OK", color = GoalPrimary)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancel", color = GoalBody)
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            // REMINDER (clickable dropdown)
            GoalFieldSection(label = "Reminder") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    GoalSelectorRow(
                        text = reminder,
                        isPlaceholder = false,
                        isActive = reminderExpanded,
                        iconRes = R.drawable.ic_chevron_down,
                        iconDescription = "Select reminder",
                        iconSize = 14,
                        onClick = { reminderExpanded = true }
                    )

                    DropdownMenu(
                        expanded = reminderExpanded,
                        onDismissRequest = { reminderExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .background(Color.White)
                    ) {
                        reminders.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = item,
                                        fontWeight = if (item == reminder) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (item == reminder) GoalPrimary else GoalHeading
                                    )
                                },
                                onClick = {
                                    reminder = item
                                    reminderExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // NOTES
            GoalFieldSection(label = "Notes") {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Build a safety net for unexpected expenses.",
                            fontSize = 14.sp,
                            color = GoalMuted
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        color = GoalHeading
                    ),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 1,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoalPrimarySoft,
                        unfocusedBorderColor = GoalBorder,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            // YOUR MONTHLY PLAN CARD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GoalInfoBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Your monthly plan",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GoalPrimary
                )

                Text(
                    text = monthlyPlanText,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = GoalBody
                )
            }

            // ACTION BUTTONS
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        onCreateGoal(
                            SavingsGoalItem(
                                id = "goal_${System.currentTimeMillis()}",
                                title = goalName.trim(),
                                subtitle = targetDateLabel,
                                currentAmount = alreadySaved,
                                targetAmount = targetAmount,
                                iconRes = R.drawable.ic_goal_home,
                                iconBgColor = Color(0xFFEEF0FF),
                                progressColor = GoalPrimary,
                                amountColor = GoalPrimary,
                                badgeBgColor = Color(0xFFDCFCE7),
                                badgeTextColor = Color(0xFF15803D)
                            )
                        )
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoalPrimary,
                        disabledContainerColor = Color(0xFFB9B9C9),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Create saving goal",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onBackClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = GoalPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun GoalFieldSection(
    label: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = GoalHeading
        )
        content()
    }
}

@Composable
private fun GoalSelectorRow(
    text: String,
    isPlaceholder: Boolean,
    isActive: Boolean,
    iconRes: Int,
    iconDescription: String,
    iconSize: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(
                width = 1.dp,
                color = if (isActive) GoalPrimarySoft else GoalBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontFamily = FontFamily.SansSerif,
            fontSize = 14.sp,
            color = if (isPlaceholder) GoalMuted else GoalHeading
        )

        Image(
            painter = painterResource(id = iconRes),
            contentDescription = iconDescription,
            modifier = Modifier.size(iconSize.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AddSavingGoalScreenPreview() {
    SyncSpaceTheme {
        AddSavingGoalScreen(
            workspaceType = IncomeWorkspace.PERSONAL,
            onBackClick = {},
            onCreateGoal = {}
        )
    }
}
