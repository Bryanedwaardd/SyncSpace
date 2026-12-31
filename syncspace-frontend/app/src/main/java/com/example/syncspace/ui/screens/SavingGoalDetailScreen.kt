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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

private val DetailPageBg = Color(0xFFF7F8FA)
private val DetailHeading = Color(0xFF1F2B3A)
private val DetailBody = Color(0xFF4B5563)
private val DetailMuted = Color(0xFF9CA3AF)
private val DetailPrimary = Color(0xFF211C84)
private val DetailPrimarySoft = Color(0xFF4D55CC)
private val DetailBorder = Color(0xFFEAECF0)
private val DetailInfoBg = Color(0xFFEFEEFF)
private val DetailProgressGreen = Color(0xFF00860C)
private val DetailCardBlueDark = Color(0xFF111BB4)
private val DetailCardBlueLight = Color(0xFF666EE9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingGoalDetailScreen(
    goal: SavingsGoalItem,
    workspaceType: IncomeWorkspace,
    workspaceName: String? = null,
    onWorkspaceClick: (() -> Unit)? = null,
    onWorkspaceChange: (IncomeWorkspace) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onBackClick: () -> Unit,
    onSaveContribution: (amount: Long, date: String, note: String) -> Unit
) {
    val isTeam = workspaceType == IncomeWorkspace.TEAM
    val resolvedWorkspaceName = workspaceName ?: if (isTeam) "Team" else "Personal"

    val dateFormatter = remember {
        SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    var contributionText by remember { mutableStateOf("") }
    var contributionDate by remember {
        mutableStateOf(dateFormatter.format(Date(System.currentTimeMillis())))
    }
    var notes by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    val contributionAmount = contributionText.toLongOrNull() ?: 0L
    val newTotal = goal.currentAmount + contributionAmount
    val remainingAfter = (goal.targetAmount - newTotal).coerceAtLeast(0L)

    val oldProgress = goal.progress
    val newProgress = if (goal.targetAmount > 0L) {
        (newTotal.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val oldPercent = (oldProgress * 100f).roundToInt()
    val newPercent = (newProgress * 100f).roundToInt()

    val isFormValid = contributionAmount > 0L && contributionDate.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailPageBg)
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
            // PAGE TITLE & GOAL NAME SUBTITLE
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
                        text = "Add savings",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DetailHeading
                    )
                }

                Text(
                    text = goal.title,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    color = DetailBody
                )
            }

            // CURRENTLY SAVED HERO CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0f to DetailCardBlueDark,
                                0.86f to DetailCardBlueLight
                            ),
                            start = Offset(0f, 300f),
                            end = Offset(900f, 0f)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CURRENTLY SAVED",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )

                    Text(
                        text = formatRupiah(goal.currentAmount),
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Target ${formatRupiah(goal.targetAmount)}",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }

            // CONTRIBUTION AMOUNT *
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Contribution amount *",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DetailHeading
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, DetailBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rp",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DetailPrimary
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedTextField(
                        value = contributionText,
                        onValueChange = { input ->
                            contributionText = input.filter { it.isDigit() }.trimStart('0')
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "0",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = DetailMuted.copy(alpha = 0.6f)
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = DetailPrimary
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

            // CONTRIBUTION DATE *
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Contribution date *",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DetailHeading
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(
                            width = 1.dp,
                            color = if (showDatePicker) DetailPrimarySoft else DetailBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = contributionDate.ifBlank { "Select date" },
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        color = if (contributionDate.isBlank()) DetailMuted else DetailHeading
                    )

                    Image(
                        painter = painterResource(id = R.drawable.ic_calendar_purple),
                        contentDescription = "Pick contribution date",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let { millis ->
                                    contributionDate = dateFormatter.format(Date(millis))
                                }
                                showDatePicker = false
                            }
                        ) {
                            Text("OK", color = DetailPrimary)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancel", color = DetailBody)
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            // NOTES
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Notes",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DetailHeading
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Add a note (optional)",
                            fontSize = 14.sp,
                            color = DetailMuted
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        color = DetailHeading
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DetailPrimarySoft,
                        unfocusedBorderColor = DetailBorder,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            // AFTER THIS CONTRIBUTION PREVIEW CARD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "After this contribution",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DetailHeading
                )

                PreviewMetricRow(
                    label = "Total savings",
                    value = formatRupiah(newTotal),
                    valueColor = DetailPrimary
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DetailBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(newProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(DetailPrimarySoft)
                    )
                }

                PreviewMetricRow(
                    label = "Goal progress",
                    value = "$oldPercent% \u2192 $newPercent%",
                    valueColor = DetailProgressGreen
                )

                PreviewMetricRow(
                    label = "Still to save",
                    value = formatRupiah(remainingAfter),
                    valueColor = DetailHeading
                )
            }

            // INFO CARD: A transfer, not an expense
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DetailInfoBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "A transfer, not an expense",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DetailPrimary
                )

                Text(
                    text = "This contribution is tracked as savings and does not use your monthly spending budget.",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = DetailBody
                )
            }

            // ACTION BUTTONS
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        onSaveContribution(contributionAmount, contributionDate, notes.trim())
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DetailPrimary,
                        disabledContainerColor = Color(0xFFB9B9C9),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Save",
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
                        contentColor = DetailPrimary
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
private fun PreviewMetricRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            color = DetailBody,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SavingGoalDetailScreenPreview() {
    SyncSpaceTheme {
        SavingGoalDetailScreen(
            goal = SavingsGoalItem(
                id = "preview",
                title = "Home",
                subtitle = "Home Purchase Fund",
                currentAmount = 30_000_000L,
                targetAmount = 100_000_000L,
                iconRes = R.drawable.ic_goal_home,
                iconBgColor = Color(0xFFEEF0FF),
                progressColor = Color(0xFF211C84),
                amountColor = Color(0xFF211C84),
                badgeBgColor = Color(0xFFDCFCE7),
                badgeTextColor = Color(0xFF15803D)
            ),
            workspaceType = IncomeWorkspace.PERSONAL,
            onBackClick = {},
            onSaveContribution = { _, _, _ -> }
        )
    }
}
