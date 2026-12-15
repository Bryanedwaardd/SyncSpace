package com.example.syncspace.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.ui.theme.SyncSpaceColors
import com.example.syncspace.ui.theme.SyncSpaceTheme
import com.example.syncspace.ui.theme.SyncSpaceThemeTokens

enum class TaskCategory(val label: String) {
    Work("Work"),
    Personal("Personal"),
    Shopping("Shopping"),
    Health("Health")
}

enum class TaskPriority(val label: String, val sortRank: Int) {
    Low("Low", 2),
    Medium("Medium", 1),
    High("High", 0)
}

enum class TaskSortOption(val label: String) {
    DueDate("Due Date"),
    Priority("Priority"),
    LastAdded("Last Added")
}

data class TaskItem(
    val id: String,
    val title: String,
    val category: TaskCategory,
    val notes: String = "",
    val priority: TaskPriority = TaskPriority.Medium,
    val hasDueDate: Boolean = true,
    val dueDateMillis: Long? = null,
    val dueLabel: String = "No due date",
    val reminder: String = "30 minutes before",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)

internal fun taskTagColors(category: TaskCategory, colors: SyncSpaceColors): Pair<Color, Color> {
    return when (category) {
        TaskCategory.Work -> colors.tagOrangeBg to colors.tagOrangeText
        TaskCategory.Personal -> colors.tagBlueBg to colors.primaryBlue
        TaskCategory.Shopping -> colors.tagPinkBg to colors.tagPinkText
        TaskCategory.Health -> colors.tagGreenBg to colors.tagGreenText
    }
}

private fun priorityBadgeColors(priority: TaskPriority, colors: SyncSpaceColors): Pair<Color, Color> {
    return when (priority) {
        TaskPriority.High -> colors.red100.copy(alpha = 0.12f) to colors.red100
        TaskPriority.Medium -> colors.tagOrangeBg to colors.tagOrangeText
        TaskPriority.Low -> colors.chipUnselectedBg to colors.textSlateGray
    }
}

@Composable
fun ToDoListScreen(
    modifier: Modifier = Modifier,
    userName: String = "",
    avatarPhotoUri: String? = null,
    workspaceName: String = "Personal",
    isTeam: Boolean = false,
    memberCount: Int = 1,
    tasks: List<TaskItem> = emptyList(),
    onWorkspaceClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onToggleTask: (String) -> Unit = {},
    onAddTaskClick: (defaultCategory: TaskCategory) -> Unit = {},
    onEditTaskClick: (TaskItem) -> Unit = {}
) {
    val colors = SyncSpaceThemeTokens.colors
    var selectedFilter by remember { mutableStateOf<TaskCategory?>(null) }
    var selectedSort by remember { mutableStateOf(TaskSortOption.DueDate) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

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

    val filteredTasks = remember(tasks, selectedFilter, selectedSort) {
        val base = if (selectedFilter == null) {
            tasks
        } else {
            tasks.filter { it.category == selectedFilter }
        }
        when (selectedSort) {
            TaskSortOption.DueDate -> base.sortedWith(
                compareBy<TaskItem> { it.dueDateMillis ?: Long.MAX_VALUE }
                    .thenBy { it.priority.sortRank }
            )
            TaskSortOption.Priority -> base.sortedWith(
                compareBy<TaskItem> { it.priority.sortRank }
                    .thenBy { it.dueDateMillis ?: Long.MAX_VALUE }
            )
            TaskSortOption.LastAdded -> base.sortedByDescending { it.createdAtMillis }
        }
    }

    val totalCount = tasks.size
    val completedCount = tasks.count { it.isCompleted }
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val progressPercent = (progressFraction * 100f).toInt()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceLightGray)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeTopBar(
                workspaceName = workspaceName,
                onWorkspaceClick = onWorkspaceClick,
                onNotificationClick = onNotificationClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp, bottom = 224.dp)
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
                            fontSize = 24.sp,
                            color = colors.headingNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = headerSubtitle,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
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

                Spacer(modifier = Modifier.height(20.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryFilterChip(
                            label = "All",
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null }
                        )
                        TaskCategory.entries.forEach { category ->
                            CategoryFilterChip(
                                label = category.label,
                                selected = selectedFilter == category,
                                onClick = { selectedFilter = category }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Tasks",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.headingNavy
                        )

                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.chipUnselectedBg)
                                    .clickable { sortMenuExpanded = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_sort_asc),
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Sort: ${selectedSort.label}",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = colors.textBodyGray
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.ic_sort_chevron_down),
                                    contentDescription = null,
                                    modifier = Modifier.size(width = 6.dp, height = 4.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                TaskSortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.label,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = if (selectedSort == option) FontWeight.SemiBold else FontWeight.Normal,
                                                fontSize = 13.sp,
                                                color = if (selectedSort == option) colors.primaryNavy else colors.headingNavy
                                            )
                                        },
                                        onClick = {
                                            selectedSort = option
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (filteredTasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (selectedFilter == null) {
                                    "No tasks yet"
                                } else {
                                    "No ${selectedFilter?.label?.lowercase()} tasks yet"
                                },
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                color = colors.textMutedGray
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = colors.black10)
                    } else {
                        filteredTasks.forEach { task ->
                            TaskRowItem(
                                task = task,
                                onToggle = { onToggleTask(task.id) },
                                onEdit = { onEditTaskClick(task) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddTaskClick(selectedFilter ?: TaskCategory.Work) }
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(colors.tagBlueBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_plus_navy),
                                contentDescription = "Add new task",
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = "Add new task",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = colors.primaryNavy
                        )
                    }
                }
            }
        }

        TodayProgressCard(
            completedCount = completedCount,
            totalCount = totalCount,
            progressFraction = progressFraction,
            progressPercent = progressPercent,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 116.dp)
        )
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = SyncSpaceThemeTokens.colors

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) colors.primaryNavy else colors.chipUnselectedBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 12.sp,
            color = if (selected) Color.White else colors.textBodyGray
        )
    }
}

@Composable
internal fun TaskRowItem(
    task: TaskItem,
    onToggle: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
    val colors = SyncSpaceThemeTokens.colors
    val (tagBg, tagText) = taskTagColors(task.category, colors)
    val (priorityBg, priorityText) = priorityBadgeColors(task.priority, colors)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEdit ?: onToggle)
                .padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (task.isCompleted) colors.primaryNavy else Color.White)
                    .then(
                        if (task.isCompleted) {
                            Modifier
                        } else {
                            Modifier.border(1.5.dp, colors.checkboxBorderGray, CircleShape)
                        }
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_check_white),
                        contentDescription = "Completed",
                        modifier = Modifier.size(width = 10.dp, height = 8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = task.title,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = if (task.isCompleted) colors.textMutedGray else colors.headingNavy,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(tagBg)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.category.label,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            color = tagText
                        )
                    }

                    Text(
                        text = task.dueLabel,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        color = colors.textMutedGray
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(priorityBg)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = task.priority.label,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = priorityText
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.black10)
    }
}

@Composable
private fun TodayProgressCard(
    completedCount: Int,
    totalCount: Int,
    progressFraction: Float,
    progressPercent: Int,
    modifier: Modifier = Modifier
) {
    val colors = SyncSpaceThemeTokens.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = colors.primaryNavy.copy(alpha = 0.25f),
                spotColor = colors.primaryNavy.copy(alpha = 0.25f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(colors.primaryNavy)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Today's Progress",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = "$completedCount of $totalCount completed",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                if (progressFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$progressPercent%",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ToDoListScreenPreview() {
    SyncSpaceTheme {
        ToDoListScreen(userName = "Lia")
    }
}
