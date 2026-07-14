package com.example.composemultidevice

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowWidthSizeClass
import com.example.composemultidevice.ui.theme.ComposeMultiDeviceTheme

private const val ADAPTIVE_TASK_APP_TAG = "AdaptiveTaskApp"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposeMultiDeviceTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AdaptiveTaskApp(
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
fun AdaptiveTaskApp(modifier: Modifier = Modifier) {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass

    val layoutType =
        when (windowSizeClass.windowWidthSizeClass) {
            WindowWidthSizeClass.EXPANDED -> AppLayoutType.Expanded
            WindowWidthSizeClass.MEDIUM -> AppLayoutType.Medium
            else -> AppLayoutType.Compact
        }

    LaunchedEffect(layoutType) {
        Log.d(ADAPTIVE_TASK_APP_TAG, "layoutType=$layoutType")
    }

    TaskScreen(
        layoutType = layoutType,
        modifier = modifier,
    )
}

enum class AppLayoutType {
    Compact,
    Medium,
    Expanded,
}

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String,
)

private val sampleTasks =
    listOf(
        TaskItem(
            id = 1,
            title = "Học WindowSizeClass",
            description = "Hiểu Compact, Medium và Expanded.",
        ),
        TaskItem(
            id = 2,
            title = "Xây dựng Compact layout",
            description = "Danh sách và chi tiết được hiển thị riêng.",
        ),
        TaskItem(
            id = 3,
            title = "Xây dựng Two Pane layout",
            description = "Danh sách và chi tiết hiển thị cạnh nhau.",
        ),
        TaskItem(
            id = 4,
            title = "Kiểm tra trên tablet",
            description = "Resize emulator và quan sát layout thay đổi.",
        ),
    )

@Composable
fun TaskScreen(
    layoutType: AppLayoutType,
    modifier: Modifier = Modifier,
) {
    var selectedTaskId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    val selectedTask =
        sampleTasks.find { task ->
            task.id == selectedTaskId
        }

    BackHandler(
        enabled =
            layoutType == AppLayoutType.Compact &&
                selectedTask != null,
    ) {
        selectedTaskId = null
    }

    when (layoutType) {
        AppLayoutType.Compact -> {
            CompactTaskScreen(
                tasks = sampleTasks,
                selectedTask = selectedTask,
                onTaskClick = { task ->
                    selectedTaskId = task.id
                },
                onBackClick = {
                    selectedTaskId = null
                },
                modifier = modifier,
            )
        }

        AppLayoutType.Medium -> {
            TwoPaneTaskScreen(
                tasks = sampleTasks,
                selectedTask = selectedTask ?: sampleTasks.first(),
                selectedTaskId = selectedTaskId,
                onTaskClick = { task ->
                    selectedTaskId = task.id
                },
                listWeight = 0.42f,
                horizontalPadding = 8.dp,
                modifier = modifier,
            )
        }

        AppLayoutType.Expanded -> {
            TwoPaneTaskScreen(
                tasks = sampleTasks,
                selectedTask = selectedTask ?: sampleTasks.first(),
                selectedTaskId = selectedTaskId,
                onTaskClick = { task ->
                    selectedTaskId = task.id
                },
                listWeight = 0.35f,
                horizontalPadding = 32.dp,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun CompactTaskScreen(
    tasks: List<TaskItem>,
    selectedTask: TaskItem?,
    onTaskClick: (TaskItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (selectedTask == null) {
        TaskListPane(
            tasks = tasks,
            selectedTaskId = null,
            onTaskClick = onTaskClick,
            modifier = modifier.fillMaxSize(),
        )
    } else {
        TaskDetailPane(
            task = selectedTask,
            showBackButton = true,
            onBackClick = onBackClick,
            modifier = modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun TaskListPane(
    tasks: List<TaskItem>,
    selectedTaskId: Int?,
    onTaskClick: (TaskItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(16.dp),
    ) {
        Text(
            text = "Danh sách công việc",
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(
            modifier = Modifier.height(16.dp),
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                items = tasks,
                key = { task -> task.id },
            ) { task ->
                TaskCard(
                    task = task,
                    selected = task.id == selectedTaskId,
                    onClick = {
                        onTaskClick(task)
                    },
                )
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }

    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
        colors =
            CardDefaults.cardColors(
                containerColor = containerColor,
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(
                modifier = Modifier.height(4.dp),
            )

            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TaskDetailPane(
    task: TaskItem,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
    ) {
        if (showBackButton) {
            TextButton(
                onClick = onBackClick,
            ) {
                Text(text = "← Quay lại")
            }

            Spacer(
                modifier = Modifier.height(8.dp),
            )
        }

        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineMedium,
        )

        Spacer(
            modifier = Modifier.height(16.dp),
        )

        Text(
            text = task.description,
            style = MaterialTheme.typography.bodyLarge,
        )

        Spacer(
            modifier = Modifier.height(32.dp),
        )

        Text(
            text = "ID: ${task.id}",
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun TwoPaneTaskScreen(
    tasks: List<TaskItem>,
    selectedTask: TaskItem,
    selectedTaskId: Int?,
    onTaskClick: (TaskItem) -> Unit,
    listWeight: Float,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding),
    ) {
        TaskListPane(
            tasks = tasks,
            selectedTaskId = selectedTaskId ?: selectedTask.id,
            onTaskClick = onTaskClick,
            modifier =
                Modifier
                    .weight(listWeight)
                    .fillMaxHeight(),
        )

        VerticalDivider(
            modifier = Modifier.fillMaxHeight(),
        )

        TaskDetailPane(
            task = selectedTask,
            showBackButton = false,
            onBackClick = {},
            modifier =
                Modifier
                    .weight(1f - listWeight)
                    .fillMaxHeight(),
        )
    }
}
