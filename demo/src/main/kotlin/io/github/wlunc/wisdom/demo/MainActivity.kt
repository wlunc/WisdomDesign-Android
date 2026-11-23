package io.github.wlunc.wisdom.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.wlunc.wisdom.ai.skill.generated.AISkillTaskListSeed
import io.github.wlunc.wisdom.ai.skill.generated.AISkillTaskUiState
import io.github.wlunc.wisdom.ai.skill.generated.TaskListScreen
import io.github.wlunc.wisdom.demo.theme.DemoLaunchCounter

/** Launcher Activity. Default launches the gallery; optional AI skill consumer kept for compatibility. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DemoLaunchCounter.initialize(this)

        val launchScreen = intent.getStringExtra(EXTRA_LAUNCH_SCREEN)
        if (launchScreen != LAUNCH_SCREEN_AI_SKILL) {
            setContent { DemoApp() }
            return
        }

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

    private companion object {
        const val EXTRA_LAUNCH_SCREEN = "io.github.wlunc.wisdom.demo.extra.LAUNCH_SCREEN"
        const val LAUNCH_SCREEN_AI_SKILL = "ai-skill"
    }
}
