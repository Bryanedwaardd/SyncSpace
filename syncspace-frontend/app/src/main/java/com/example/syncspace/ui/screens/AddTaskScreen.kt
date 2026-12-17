package com.example.syncspace.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceTheme
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val reminderOptions = listOf(
    "No reminder",
    "At time of event",
    "10 minutes before",
    "30 minutes before",
    "1 hour before",
    "1 day before"
)

internal fun formatTaskDueLabel(dueMillis: Long): String {
    val target = Calendar.getInstance().apply { timeInMillis = dueMillis }
    val today = Calendar.getInstance()
    val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

    val timeStr = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(target.time)
    val sameToday = target.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    val sameTomorrow = target.get(Calendar.YEAR) == tomorrow.get(Calendar.YEAR) &&
        target.get(Calendar.DAY_OF_YEAR) == tomorrow.get(Calendar.DAY_OF_YEAR)

    return when {
        sameToday -> "Today, $timeStr"
        sameTomorrow -> "Tomorrow, $timeStr"
        else -> {
            val dateStr = SimpleDateFormat("MMM dd", Locale.ENGLISH).format(target.time)
            "$dateStr, $timeStr"
        }
    }
}

@Composable
fun AddTaskScreen(
    modifier: Modifier = Modifier,
    workspaceName: String = "Personal",
    initialTask: TaskItem? = null,
    defaultCategory: TaskCategory = TaskCategory.Work,
    onBackClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onSaveTask: (TaskItem) -> Unit = {},
    onDeleteTask: ((String) -> Unit)? = null
) {
    val colors = SyncSpaceThemeTokens.colors
    val context = LocalContext.current

    val initialCalendar = remember(initialTask) {
        Calendar.getInstance().apply {
            if (initialTask?.dueDateMillis != null) {
                timeInMillis = initialTask.dueDateMillis
            } else {
                set(Calendar.HOUR_OF_DAY, 15)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }

    var title by remember(initialTask) { mutableStateOf(initialTask?.title ?: "") }
    var selectedCategory by remember(initialTask) { mutableStateOf(initialTask?.category ?: defaultCategory) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var notes by remember(initialTask) { mutableStateOf(initialTask?.notes ?: "") }
    var selectedPriority by remember(initialTask) { mutableStateOf(initialTask?.priority ?: TaskPriority.Medium) }
    var hasDueDate by remember(initialTask) { mutableStateOf(initialTask?.hasDueDate ?: true) }
    var selectedYear by remember(initialTask) { mutableIntStateOf(initialCalendar.get(Calendar.YEAR)) }
    var selectedMonth by remember(initialTask) { mutableIntStateOf(initialCalendar.get(Calendar.MONTH)) }
    var selectedDay by remember(initialTask) { mutableIntStateOf(initialCalendar.get(Calendar.DAY_OF_MONTH)) }
    var selectedHour by remember(initialTask) { mutableIntStateOf(initialCalendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(initialTask) { mutableIntStateOf(initialCalendar.get(Calendar.MINUTE)) }
    var selectedReminder by remember(initialTask) { mutableStateOf(initialTask?.reminder ?: "30 minutes before") }
    var reminderExpanded by remember { mutableStateOf(false) }

    val selectedDueCalendar = remember(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth)
            set(Calendar.DAY_OF_MONTH, selectedDay)
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH) }
    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.ENGLISH) }
    val formattedDate = dateFormatter.format(selectedDueCalendar.time)
    val formattedTime = timeFormatter.format(selectedDueCalendar.time)

    val isEditing = initialTask != null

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
                        Spacer(modifier = Modifier.height(18.dp))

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
                                text = if (isEditing) "Edit task" else "Add task",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 32.sp,
                                color = colors.headingNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Turn your plans into a clear next step.",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.textSlateGray
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "Task title",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.headingNavy
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (title.isEmpty()) {
                                Text(
                                    text = "Prepare Q3 report slides",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = colors.textMutedGray
                                )
                            }
                            BasicTextField(
                                value = title,
                                onValueChange = { title = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = colors.headingNavy
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(colors.primaryNavy)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Category",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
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
                                    .clickable { categoryExpanded = true }
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedCategory.label,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = colors.headingNavy
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.ic_chevron_down),
                                    contentDescription = "Select category",
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                TaskCategory.entries.forEach { category ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = category.label,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = if (category == selectedCategory) FontWeight.SemiBold else FontWeight.Normal,
                                                fontSize = 14.sp,
                                                color = if (category == selectedCategory) colors.primaryNavy else colors.headingNavy
                                            )
                                        },
                                        onClick = {
                                            selectedCategory = category
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Notes",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.headingNavy
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 96.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(14.dp),
                            contentAlignment = Alignment.TopStart
                        ) {
                            if (notes.isEmpty()) {
                                Text(
                                    text = "Summarize key results and prepare slides for the team presentation.",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = colors.textMutedGray
                                )
                            }
                            BasicTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 68.dp),
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = colors.headingNavy
                                ),
                                cursorBrush = SolidColor(colors.primaryNavy)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Priority",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.headingNavy
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TaskPriority.entries.forEach { priority ->
                                val isSelected = selectedPriority == priority
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) colors.primaryNavy else Color.White)
                                        .clickable { selectedPriority = priority },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = priority.label,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = if (isSelected) Color.White else colors.textBodyGray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Due date",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = colors.headingNavy
                                )
                                Switch(
                                    checked = hasDueDate,
                                    onCheckedChange = { hasDueDate = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = colors.primaryBlue,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = colors.black20,
                                        uncheckedBorderColor = Color.Transparent
                                    )
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = colors.black10)

                            if (hasDueDate) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.chipUnselectedBg)
                                            .clickable {
                                                DatePickerDialog(
                                                    context,
                                                    { _, year, month, dayOfMonth ->
                                                        selectedYear = year
                                                        selectedMonth = month
                                                        selectedDay = dayOfMonth
                                                    },
                                                    selectedYear,
                                                    selectedMonth,
                                                    selectedDay
                                                ).show()
                                            }
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_calendar_purple),
                                            contentDescription = "Select date",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = formattedDate,
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = colors.headingNavy
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.chipUnselectedBg)
                                            .clickable {
                                                TimePickerDialog(
                                                    context,
                                                    { _, hourOfDay, minute ->
                                                        selectedHour = hourOfDay
                                                        selectedMinute = minute
                                                    },
                                                    selectedHour,
                                                    selectedMinute,
                                                    false
                                                ).show()
                                            }
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_clock_gray),
                                            contentDescription = "Select time",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = formattedTime,
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = colors.headingNavy
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Remove the due date to keep this task in your to-do list only. Date changes update the calendar.",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = colors.textSlateGray
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Reminder",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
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
                                    .clickable { reminderExpanded = true }
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_notification_bell),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = selectedReminder,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = colors.headingNavy
                                    )
                                }
                                Image(
                                    painter = painterResource(id = R.drawable.ic_chevron_down),
                                    contentDescription = "Select reminder",
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = reminderExpanded,
                                onDismissRequest = { reminderExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                reminderOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = if (option == selectedReminder) FontWeight.SemiBold else FontWeight.Normal,
                                                fontSize = 14.sp,
                                                color = if (option == selectedReminder) colors.primaryNavy else colors.headingNavy
                                            )
                                        },
                                        onClick = {
                                            selectedReminder = option
                                            reminderExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isEditing && onDeleteTask != null && initialTask != null) {
                            Box(
                                modifier = Modifier
                                    .weight(0.38f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .clickable { onDeleteTask(initialTask.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Delete",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = colors.red100
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(0.38f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .clickable(onClick = onBackClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Cancel",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = colors.primaryNavy
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.62f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (title.isNotBlank()) colors.primaryNavy else colors.primaryNavy.copy(alpha = 0.5f)
                                )
                                .clickable(enabled = title.isNotBlank()) {
                                    val dueMillis = if (hasDueDate) selectedDueCalendar.timeInMillis else null
                                    val dueText = if (dueMillis != null) formatTaskDueLabel(dueMillis) else "No due date"
                                    val savedTask = if (initialTask != null) {
                                        initialTask.copy(
                                            title = title.trim(),
                                            category = selectedCategory,
                                            notes = notes.trim(),
                                            priority = selectedPriority,
                                            hasDueDate = hasDueDate,
                                            dueDateMillis = dueMillis,
                                            dueLabel = dueText,
                                            reminder = selectedReminder
                                        )
                                    } else {
                                        TaskItem(
                                            id = "task_${System.currentTimeMillis()}",
                                            title = title.trim(),
                                            category = selectedCategory,
                                            notes = notes.trim(),
                                            priority = selectedPriority,
                                            hasDueDate = hasDueDate,
                                            dueDateMillis = dueMillis,
                                            dueLabel = dueText,
                                            reminder = selectedReminder,
                                            createdAtMillis = System.currentTimeMillis()
                                        )
                                    }
                                    onSaveTask(savedTask)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isEditing) "Save task" else "Create task",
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
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddTaskScreenPreview() {
    SyncSpaceTheme {
        AddTaskScreen()
    }
}
