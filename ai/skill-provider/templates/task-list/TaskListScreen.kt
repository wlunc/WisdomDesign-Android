// WisdomDesign M3 Android golden-page template (public API only).
// Template ID: ai-skill-android-task-list-v1. DO NOT EDIT outside BUSINESS_EDIT markers.
// Evidence: discovered Kotlin source + ABI baseline; no example-compiled or template-verified claim.
package io.github.wlunc.wisdom.ai.skill.generated

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.components.primitives.WDButton
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.components.primitives.WDIconButton
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRow
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDAnnouncer
import io.github.wlunc.wisdom.foundation.accessibility.wdLiveRegion
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.theme.WDTheme

public data class AISkillTask(
    public val id: String,
    public val title: String,
    public val detail: String,
    public val isDone: Boolean,
)

public enum class AISkillTaskUiState { Loading, Content, Empty, Error }

// BUSINESS_EDIT_BEGIN: replace seed data, labels, and action callbacks only.
public object AISkillTaskListSeed {
    public fun tasks(): List<AISkillTask> = listOf(
        AISkillTask("t1", "准备家庭晚餐", "买菜并确认时间", false),
        AISkillTask("t2", "预约牙刷", "联系牙医", true),
    )
    public const val LOADING_LABEL: String = "任务列表加载中"
    public const val EMPTY_TITLE: String = "暂无任务"
    public const val ERROR_PREFIX: String = "加载失败"
    public const val CREATE_LABEL: String = "新建任务"
    public const val RETRY_LABEL: String = "重试"
    // Page Spec task-list accessibility.announcements (keep these exact strings).
    public const val LOADED_ANNOUNCEMENT: String = "任务列表已加载"
    public const val CREATED_ANNOUNCEMENT: String = "任务已创建"
}
// BUSINESS_EDIT_END

@Composable
public fun TaskListScreen(
    state: AISkillTaskUiState,
    tasks: List<AISkillTask>,
    errorMessage: String?,
    onPrimaryAction: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    val announcer = rememberWDAnnouncer()
    val createTask = {
        announcer.announce(AISkillTaskListSeed.CREATED_ANNOUNCEMENT)
        onPrimaryAction()
    }

    BackHandler(enabled = true) { onExit() }

    LaunchedEffect(state) {
        if (state == AISkillTaskUiState.Content) {
            announcer.announce(AISkillTaskListSeed.LOADED_ANNOUNCEMENT)
        }
    }

    val stateDescription = when (state) {
        AISkillTaskUiState.Loading -> AISkillTaskListSeed.LOADING_LABEL
        AISkillTaskUiState.Content -> AISkillTaskListSeed.LOADED_ANNOUNCEMENT
        AISkillTaskUiState.Empty -> AISkillTaskListSeed.EMPTY_TITLE
        AISkillTaskUiState.Error -> AISkillTaskListSeed.ERROR_PREFIX
    }

    WDTheme {
        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .consumeWindowInsets(WindowInsets.systemBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WDSpacing.s4)
                .wdLiveRegion(stateDescription = stateDescription),
            verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
        ) {
            when (state) {
                AISkillTaskUiState.Loading -> Text(AISkillTaskListSeed.LOADING_LABEL)
                AISkillTaskUiState.Content -> TaskContent(tasks, selectedIds, createTask) { id ->
                    selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
                }
                AISkillTaskUiState.Empty -> EmptyContent(createTask)
                AISkillTaskUiState.Error -> ErrorContent(errorMessage.orEmpty(), onRetry)
            }
            Spacer(Modifier.height(WDSpacing.s10))
        }
    }
}

@Composable
private fun TaskLeadingIcon(done: Boolean) {
    WDIcon(icon = if (done) WDIconName.Done else WDIconName.Todo)
}

@Composable
private fun TaskContent(
    tasks: List<AISkillTask>,
    selectedIds: Set<String>,
    onCreate: () -> Unit,
    onToggle: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
        Text(
            text = "家庭任务",
            modifier = Modifier.semantics { contentDescription = "家庭任务" },
        )
        tasks.forEach { task ->
            WDListRow(
                title = task.title,
                subtitle = task.detail,
                selected = task.id in selectedIds,
                accessibilityLabel = listOf(task.title, task.detail).joinToString("，"),
                leading = { TaskLeadingIcon(task.isDone) },
                onClick = { onToggle(task.id) },
            )
        }
        WDIconButton(
            icon = WDIconName.Add,
            accessibilityLabel = AISkillTaskListSeed.CREATE_LABEL,
            onClick = onCreate,
        )
    }
}

@Composable
private fun EmptyContent(onCreate: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        Text(AISkillTaskListSeed.EMPTY_TITLE)
        WDButton(text = AISkillTaskListSeed.CREATE_LABEL, onClick = onCreate)
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        Text(listOf(AISkillTaskListSeed.ERROR_PREFIX, message).joinToString("："))
        WDButton(text = AISkillTaskListSeed.RETRY_LABEL, onClick = onRetry)
    }
}
