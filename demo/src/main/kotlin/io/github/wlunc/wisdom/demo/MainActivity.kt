package io.github.wlunc.wisdom.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.wlunc.wisdom.ai.skill.generated.AISkillTaskListSeed
import io.github.wlunc.wisdom.ai.skill.generated.AISkillTaskUiState
import io.github.wlunc.wisdom.ai.skill.generated.TaskListScreen

/** Minimal consumer for M3 native compile / state matrix verification. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val stateName = intent.getStringExtra("state") ?: "content"
        val uiState = when (stateName) {
            "loading" -> AISkillTaskUiState.Loading
            "empty" -> AISkillTaskUiState.Empty
            "error" -> AISkillTaskUiState.Error
            else -> AISkillTaskUiState.Content
        }
        val errorMessage = if (uiState == AISkillTaskUiState.Error) "加载失败，请重试" else null
        setContent {
            TaskListScreen(
                state = uiState,
                tasks = AISkillTaskListSeed.tasks(),
                errorMessage = errorMessage,
                onPrimaryAction = {},
                onRetry = {},
                onExit = { finish() },
            )
        }
    }
}
