package com.example.syncspace.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

const val RECURRING_BUDGET_KEY = "EVERY_MONTH"

data class BudgetMonthOption(
    val key: String,
    val label: String
)

fun buildBudgetMonthOptions(): List<BudgetMonthOption> {
    val formatter = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
    val thisMonthKey = formatter.format(Calendar.getInstance().time)

    return listOf(
        BudgetMonthOption(key = thisMonthKey, label = "$thisMonthKey (This month only)"),
        BudgetMonthOption(key = RECURRING_BUDGET_KEY, label = "Every month (Recurring)")
    )
}

fun getCurrentBudgetMonthKey(): String {
    val formatter = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
    return formatter.format(Calendar.getInstance().time)
}

private class ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) return TransformedText(AnnotatedString(""), OffsetMapping.Identity)

        val formatted = buildString {
            raw.forEachIndexed { index, c ->
                append(c)
                val remaining = raw.length - 1 - index
                if (remaining > 0 && remaining % 3 == 0) {
                    append('.')
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, raw.length)
                if (clamped == 0) return 0
                var digitsSeen = 0
                for (i in formatted.indices) {
                    if (formatted[i] != '.') {
                        digitsSeen++
                        if (digitsSeen == clamped) return i + 1
                    }
                }
                return formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                return formatted.substring(0, clamped).count { it != '.' }
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Composable
fun SetMonthlyBudgetScreen(
    modifier: Modifier = Modifier,
    workspaceName: String = "Personal",
    existingBudgets: Map<String, Long> = emptyMap(),
    onBackClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onSaveBudget: (monthKey: String, amount: Long) -> Unit = { _, _ -> }
) {
    val colors = SyncSpaceThemeTokens.colors
    val monthOptions = remember { buildBudgetMonthOptions() }
    val defaultOption = remember(existingBudgets) {
        val currentKey = monthOptions.first().key
        if (existingBudgets[currentKey] == null && existingBudgets[RECURRING_BUDGET_KEY] != null) {
            monthOptions.last()
        } else {
            monthOptions.first()
        }
    }
    var selectedMonth by remember { mutableStateOf(defaultOption) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val initialAmount = existingBudgets[selectedMonth.key]?.takeIf { it > 0L }?.toString() ?: ""
    var amountDigits by remember(selectedMonth.key) { mutableStateOf(initialAmount) }
    val parsedAmount = amountDigits.toLongOrNull() ?: 0L
    val thousandSeparator = remember { ThousandSeparatorTransformation() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceLightGray)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        HomeTopBar(
            workspaceName = workspaceName,
            onWorkspaceClick = onWorkspaceClick,
            onNotificationClick = onNotificationClick
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minContentHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = minContentHeight)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(19.dp))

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
                                text = "Set monthly budget",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 32.sp,
                                color = colors.headingNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Set a spending limit before you begin. You can change it later in Finance settings.",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.textBodyGray
                        )

                        Spacer(modifier = Modifier.height(26.dp))

                        Text(
                            text = "Budget month",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = colors.headingNavy
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .clickable { dropdownExpanded = true }
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedMonth.label,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = colors.headingNavy
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.ic_chevron_down),
                                    contentDescription = "Select month",
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                monthOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.label,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = if (option.key == selectedMonth.key) FontWeight.SemiBold else FontWeight.Normal,
                                                fontSize = 14.sp,
                                                color = if (option.key == selectedMonth.key) colors.primaryNavy else colors.headingNavy
                                            )
                                        },
                                        onClick = {
                                            selectedMonth = option
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Monthly spending budget *",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = colors.headingNavy
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(70.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Rp ",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 25.sp,
                                color = colors.primaryNavy
                            )

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (amountDigits.isEmpty()) {
                                    Text(
                                        text = "0",
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 25.sp,
                                        color = colors.black20
                                    )
                                }

                                BasicTextField(
                                    value = amountDigits,
                                    onValueChange = { input ->
                                        val digits = input.filter { it.isDigit() }.trimStart('0').take(12)
                                        amountDigits = digits
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 25.sp,
                                        color = colors.primaryNavy
                                    ),
                                    visualTransformation = thousandSeparator,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    cursorBrush = SolidColor(colors.primaryNavy)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.infoCardBg)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Stay one step ahead",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = colors.primaryNavy
                            )
                            Text(
                                text = "Get an alert at 80% and 100% of your budget. Forecasts appear as you add expenses.",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = colors.textBodyGray
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp, bottom = 24.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (parsedAmount > 0L) colors.primaryNavy else colors.primaryNavy.copy(alpha = 0.5f))
                            .clickable(enabled = parsedAmount > 0L) {
                                onSaveBudget(selectedMonth.key, parsedAmount)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Save budget",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SetMonthlyBudgetScreenPreview() {
    SyncSpaceTheme {
        SetMonthlyBudgetScreen()
    }
}
