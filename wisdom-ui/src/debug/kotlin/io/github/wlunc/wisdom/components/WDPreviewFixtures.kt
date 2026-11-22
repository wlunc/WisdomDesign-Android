package io.github.wlunc.wisdom.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

// G8 正例专用：debug-only 预览符号。release sourceSet 不含本文件，release AAR 仍为 0。
@Preview(name = "G8-DebugPreviewFixture", showBackground = true)
@Composable
internal fun G8DebugPreviewFixture() = Unit
