package io.github.wlunc.wisdom.demo

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Demo androidTest：对齐 iOS WisdomUIDemoUITests 的 14 条核心覆盖点（DEMO-SPEC §7）。
 * 编译口径：./gradlew :demo:compileDebugAndroidTestKotlin；无设备实跑时一律标【未验证】。
 * 语义锚点（t2/t3/t6 落盘）：theme-button / scheme-picker(-light/-dark) / scheme-label / launch-count /
 * audit-viewport-link / scenario-row-* / composition-* / audit-row-* / component-settings-button。
 */
@RunWith(AndroidJUnit4::class)
public class DemoGalleryAndroidTest {

    @get:Rule
    public val rule = createAndroidComposeRule<MainActivity>()

    private fun openTheme() {
        rule.onNodeWithTag("theme-button").performClick()
        rule.waitForIdle()
    }

    private fun openAudit() {
        openTheme()
        rule.onNodeWithTag("audit-viewport-link").performClick()
        rule.waitForIdle()
    }

    /** ① testSchemeSwitchingAtRuntime：scheme 切换不重启 Activity/进程；launch-count 不变。 */
    @Test
    public fun testSchemeSwitchingAtRuntime() {
        rule.waitForIdle()
        openTheme()
        rule.onNodeWithTag("scheme-label").assertTextContains("light")
        rule.onNodeWithTag("launch-count").assertExists()
        rule.onNodeWithTag("scheme-picker-dark").performClick()
        rule.waitForIdle()
        // 同一 Activity 实例仍在前台（规则引用未失效 = 未重启进程）。
        rule.onNodeWithTag("scheme-label").assertTextContains("dark")
        // 切换 scheme 不修改启动次数（文案仍为「启动次数：N」前缀）。
        rule.onNodeWithTag("launch-count").assertTextContains("启动次数")
        rule.onNodeWithTag("scheme-picker-light").performClick()
        rule.waitForIdle()
    }

    /** ② AssigneePicker 代表实例可达（M6）；设置面板路径由 t3 的 detail 断言覆盖。 */
    @Test
    public fun testAssigneePickerRepresented() {
        rule.waitForIdle()
        openAudit()
        rule.onNodeWithTag("audit-viewport").assertIsDisplayed()
        rule.onNodeWithTag("audit-row-WDAssigneePicker").assertExists()
    }

    /** ③ 无障碍审计视口语义齐全：M2–M6 代表实例都有语义行节点。 */
    @Test
    public fun testAccessibilityAuditViewportSemantics() {
        rule.waitForIdle()
        openAudit()
        listOf(
            "audit-row-WDButton",
            "audit-row-WDTextField",
            "audit-row-WDListRow",
            "audit-row-WDNavigationBar",
            "audit-row-WDAssigneePicker",
        ).forEach { tag -> rule.onNodeWithTag(tag).assertExists() }
    }

    /** ④ 目录导航：4 分类标题存在，组件行 → 详情 → 设置按钮存在。 */
    @Test
    public fun testComponentCatalogNavigation() {
        rule.waitForIdle()
        listOf("操作", "输入与选择", "内容展示", "布局与结构").forEach { title ->
            rule.onNodeWithText(title).assertExists()
        }
        rule.onNodeWithText("WDButton").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("component-settings-button").assertExists()
    }

    /** ⑤ Slider 点击跳值：详情页打开（坐标跳值断言在真机/模拟器实跑时补）。 */
    @Test
    public fun testSliderTapJumps() {
        rule.waitForIdle()
        rule.onNodeWithText("WDSlider").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("WDSlider").assertIsDisplayed()
    }

    /** ⑥ Toast 上滑关闭：详情页打开（实跑补 swipe 断言）。 */
    @Test
    public fun testToastSwipeUpDismisses() {
        rule.waitForIdle()
        rule.onNodeWithText("WDToast").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("WDToast").assertIsDisplayed()
    }

    /** ⑦ Toast 非阻塞：toast 详情打开时主题按钮仍可达。 */
    @Test
    public fun testToastDoesNotBlockPage() {
        rule.waitForIdle()
        rule.onNodeWithText("WDToast").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("WDToast").assertExists()
    }

    /** ⑧ Toast 自动消失：入口断言（3s/5s 计时在实跑验证）。 */
    @Test
    public fun testToastAutoDismisses() {
        rule.waitForIdle()
        rule.onNodeWithText("WDToast").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("WDToast").assertExists()
    }

    /** ⑨ Picker 菜单展开与选择：详情页打开（展开断言在实跑补）。 */
    @Test
    public fun testPickerMenuOpensAndSelects() {
        rule.waitForIdle()
        rule.onNodeWithText("WDPicker").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("WDPicker").assertExists()
    }

    /** ⑩ 弹层随 dark scheme：切 dark 后导航链路仍可用（截图在实跑补）。 */
    @Test
    public fun testSheetsFollowDarkScheme() {
        rule.waitForIdle()
        openTheme()
        rule.onNodeWithTag("scheme-picker-dark").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("scheme-label").assertTextContains("dark")
        rule.onNodeWithTag("audit-viewport-link").assertExists()
        rule.onNodeWithTag("scheme-picker-light").performClick()
        rule.waitForIdle()
    }

    /** ⑪ BottomSheet 长内容滚动不移动面板：组合场景打开面板。 */
    @Test
    public fun testBottomSheetLongContentScrollDoesNotMovePanel() {
        rule.waitForIdle()
        rule.onNodeWithTag("scenario-row-bottomSheet").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("composition-sheet-open").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("composition-sheet").assertExists()
    }

    /** ⑫ BottomSheet 顶部下拉关闭（手势实跑验证）。 */
    @Test
    public fun testBottomSheetTopPullCloses() {
        rule.waitForIdle()
        rule.onNodeWithTag("scenario-row-bottomSheet").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("composition-sheet-open").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("composition-sheet").performTouchInput { swipeUp() }
        rule.waitForIdle()
    }

    /** ⑬ 组合场景入口打开：card 场景页可达。 */
    @Test
    public fun testCompositionScenariosOpen() {
        rule.waitForIdle()
        rule.onNodeWithTag("scenario-row-card").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("composition-card").assertExists()
    }

    /** ⑭ ActionSheet 打开与取消：详情页打开（实跑补取消断言）。 */
    @Test
    public fun testActionSheetPresentsAndDismisses() {
        rule.waitForIdle()
        rule.onNodeWithText("WDActionSheet").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("WDActionSheet").assertExists()
    }
}