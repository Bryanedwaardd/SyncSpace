
package com.example.syncspace.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIncomeScreen(
    workspaceType: IncomeWorkspace,
    workspaceName: String? = null,
    initialTransaction: IncomeTransaction? = null,
    onBackClick: () -> Unit,
    onSave: (
        amount: Long,
        category: String,
        date: String,
        note: String
    ) -> Unit
) {
    val isEditing = initialTransaction != null
    val isTeam = workspaceType == IncomeWorkspace.TEAM
    val resolvedWorkspaceName = workspaceName ?: if (isTeam) "Team" else "Personal"
    val customOptionLabel = "Other (Custom)"
    val categories = remember(isTeam) {
        if (isTeam) {
            listOf(
                "Sponsorship",
                "Sales Revenue",
                "Client Payment",
                "Investment / Funding",
                "Grant / Donation",
                "Partnership",
                customOptionLabel
            )
        } else {
            listOf(
                "Salary",
                "Freelance",
                "Business",
                "Investment",
                "Gift",
                customOptionLabel
            )
        }
    }

    var amount by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.amount?.toString() ?: "")
    }
    var category by remember(initialTransaction?.id, isTeam) {
        val initialCat = initialTransaction?.category
        mutableStateOf(
            when {
                initialCat == null -> categories.first()
                initialCat in categories -> initialCat
                else -> customOptionLabel
            }
        )
    }
    var customCategory by remember(initialTransaction?.id, isTeam) {
        val initialCat = initialTransaction?.category
        mutableStateOf(
            if (initialCat != null && initialCat !in categories) initialCat else ""
        )
    }
    var date by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.date ?: "")
    }
    var note by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.note ?: "")
    }
    var categoryExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val dateFormatter = remember {
        SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    val isUsingCustomCategory = category == customOptionLabel
    val resolvedCategory = if (isUsingCustomCategory) customCategory.trim() else category

    val isValidAmount = amount.toLongOrNull()?.let {
        it > 0
    } ?: false
    val isValidCategory = resolvedCategory.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        // APP HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SyncSpace",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4D55CC)
            )

            Text(
                text = resolvedWorkspaceName,
                fontSize = 12.sp,
                color = Color.Black
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // PAGE TITLE
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "‹",
                    fontSize = 32.sp,
                    color = Color(0xFF1F2B3A),
                    modifier = Modifier
                        .clickable(onClick = onBackClick)
                        .padding(end = 12.dp)
                )

                Column {
                    Text(
                        text = if (isEditing) "Edit Income" else "Add Income",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2B3A)
                    )

                    Text(
                        text = if (isEditing) "Update your income record." else "Record money you've received.",
                        fontSize = 14.sp,
                        color = Color(0xFF4B5563)
                    )
                }
            }

            // AMOUNT CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Color(0xFFEAECF0)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Amount received",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1F2B3A)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rp",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF4D55CC)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        OutlinedTextField(
                            value = amount,
                            onValueChange = {
                                amount = it.filter { char ->
                                    char.isDigit()
                                }.trimStart('0')
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    "0",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF211C84)
                            ),
                            visualTransformation = remember { RupiahThousandSeparatorTransformation() },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF211C84),
                                unfocusedTextColor = Color(0xFF211C84),
                                cursorColor = Color(0xFF211C84),
                                focusedPlaceholderColor = Color(0xFF9CA3AF),
                                unfocusedPlaceholderColor = Color(0xFF9CA3AF),
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                    }

                    Text(
                        text = "Indonesian Rupiah · IDR",
                        fontSize = 12.sp,
                        color = Color(0xFF4B5563)
                    )
                }
            }

            // CATEGORY
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Category / source",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F2B3A)
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(
                                width = 1.dp,
                                color = if (categoryExpanded) Color(0xFF4D55CC) else Color(0xFFEAECF0),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { categoryExpanded = true }
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = category,
                            fontSize = 15.sp,
                            color = Color(0xFF1F2B3A)
                        )

                        Image(
                            painter = painterResource(id = R.drawable.ic_chevron_down),
                            contentDescription = "Select category",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Dropdown menu
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = {
                            categoryExpanded = false
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .background(Color.White)
                    ) {
                        categories.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = item,
                                        fontWeight = if (item == category) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (item == category) Color(0xFF211C84) else Color(0xFF1F2B3A)
                                    )
                                },
                                onClick = {
                                    category = item
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                if (isUsingCustomCategory) {
                    OutlinedTextField(
                        value = customCategory,
                        onValueChange = { customCategory = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Enter custom category (e.g. Merchandise)",
                                color = Color(0xFF9CA3AF)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 15.sp,
                            color = Color(0xFF1F2B3A)
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF1F2B3A),
                            unfocusedTextColor = Color(0xFF1F2B3A),
                            cursorColor = Color(0xFF211C84),
                            focusedPlaceholderColor = Color(0xFF9CA3AF),
                            unfocusedPlaceholderColor = Color(0xFF9CA3AF),
                            focusedBorderColor = Color(0xFF4D55CC),
                            unfocusedBorderColor = Color(0xFFEAECF0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }

                Text(
                    text = "Choose a category or select Other (Custom) to type your own.",
                    fontSize = 12.sp,
                    color = Color(0xFF4B5563)
                )
            }

            // DATE
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Date",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F2B3A)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(
                            width = 1.dp,
                            color = if (showDatePicker) Color(0xFF4D55CC) else Color(0xFFEAECF0),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = date.ifBlank { "Select date" },
                        fontSize = 15.sp,
                        color = if (date.isBlank()) Color(0xFF9CA3AF) else Color(0xFF1F2B3A)
                    )

                    Image(
                        painter = painterResource(id = R.drawable.ic_calendar_purple),
                        contentDescription = "Pick date",
                        modifier = Modifier.size(20.dp)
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
                                    date = dateFormatter.format(Date(millis))
                                }
                                showDatePicker = false
                            }
                        ) {
                            Text("OK", color = Color(0xFF211C84))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancel", color = Color(0xFF4B5563))
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            // NOTE
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Note (optional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F2B3A)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    placeholder = {
                        Text(
                            text = "Add a short description",
                            color = Color(0xFF9CA3AF)
                        )
                    },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 15.sp,
                        color = Color(0xFF1F2B3A)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1F2B3A),
                        unfocusedTextColor = Color(0xFF1F2B3A),
                        cursorColor = Color(0xFF211C84),
                        focusedPlaceholderColor = Color(0xFF9CA3AF),
                        unfocusedPlaceholderColor = Color(0xFF9CA3AF),
                        focusedBorderColor = Color(0xFF4D55CC),
                        unfocusedBorderColor = Color(0xFFEAECF0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            // SAVE BUTTON
            Button(
                onClick = {
                    onSave(
                        amount.toLong(),
                        resolvedCategory,
                        date,
                        note
                    )
                },
                enabled = isValidAmount && isValidCategory && date.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF211C84),
                    disabledContainerColor = Color(0xFFB9B9C9)
                )
            ) {
                Text(
                    text = if (isEditing) "Update Income" else "Save Income",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

internal class RupiahThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formatted = buildString {
            val length = original.length
            for (i in 0 until length) {
                append(original[i])
                val remaining = length - 1 - i
                if (remaining > 0 && remaining % 3 == 0) {
                    append('.')
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, original.length)
                if (clamped == 0) return 0
                var dotsBefore = 0
                for (i in 0 until clamped) {
                    val remaining = original.length - 1 - i
                    if (remaining > 0 && remaining % 3 == 0) {
                        dotsBefore++
                    }
                }
                return (clamped + dotsBefore).coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digitsBefore = 0
                for (i in 0 until clamped) {
                    if (formatted[i] != '.') {
                        digitsBefore++
                    }
                }
                return digitsBefore.coerceIn(0, original.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
