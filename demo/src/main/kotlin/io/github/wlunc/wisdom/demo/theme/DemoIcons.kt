package io.github.wlunc.wisdom.demo.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.icons.WDIconSet

/**
 * Demo 层自绘图标集：覆盖全部 44 条 [WDIconName] 语义名，不引入 material-icons-extended
 * （DEMO-SPEC §2.3 / AGENTS §10#17）。库内 WDIcon 用 ColorFilter.tint 上色，
 * 所以这里的颜色占位值会被统一染色；描边/填充形状保持原样。
 * 未覆盖语义名返回 null（当前为全量覆盖），由 WDIcon 保留占位尺寸。
 */
public object DemoIcons {
    private const val STROKE_WIDTH = 1.8f
    private val INK: Color = Color.Black // 占位色：渲染时被 WDIcon 的 tint 覆盖

    /** 供 WDTheme(icons = DemoIcons.iconSet) 注入。 */
    public val iconSet: WDIconSet = WDIconSet.of(
        WDIconName.Home to home(),
        WDIconName.Calendar to calendar(),
        WDIconName.Members to members(),
        WDIconName.Profile to profile(),
        WDIconName.Back to back(),
        WDIconName.Close to close(),
        WDIconName.More to more(),
        WDIconName.Add to add(),
        WDIconName.Edit to edit(),
        WDIconName.Delete to delete(),
        WDIconName.Share to share(),
        WDIconName.Search to search(),
        WDIconName.Filter to filter(),
        WDIconName.Sort to sort(),
        WDIconName.Duplicate to duplicate(),
        WDIconName.Undo to undo(),
        WDIconName.Redo to redo(),
        WDIconName.Disclose to disclose(),
        WDIconName.Expand to expand(),
        WDIconName.Done to done(),
        WDIconName.Todo to todo(),
        WDIconName.Overdue to overdue(),
        WDIconName.Reminder to reminder(),
        WDIconName.DoNotDisturb to doNotDisturb(),
        WDIconName.InProgress to inProgress(),
        WDIconName.Synced to synced(),
        WDIconName.Offline to offline(),
        WDIconName.Clear to clear(),
        WDIconName.ShowPassword to showPassword(),
        WDIconName.HidePassword to hidePassword(),
        WDIconName.Date to calendar(),
        WDIconName.Time to time(),
        WDIconName.Unassigned to unassigned(),
        WDIconName.Task to task(),
        WDIconName.Chore to chore(),
        WDIconName.Shopping to shopping(),
        WDIconName.Meal to meal(),
        WDIconName.Travel to travel(),
        WDIconName.Health to health(),
        WDIconName.Study to study(),
        WDIconName.Pet to pet(),
        WDIconName.Plant to plant(),
        WDIconName.Bill to bill(),
        WDIconName.Photo to photo(),
    )

    private fun vector(name: String, autoMirror: Boolean = false, draw: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = autoMirror,
        ).apply(draw).build()

    private fun ImageVector.Builder.stroke(draw: PathBuilder.() -> Unit) {
        path(
            stroke = SolidColor(INK),
            strokeLineWidth = STROKE_WIDTH,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = draw,
        )
    }

    private fun ImageVector.Builder.fill(draw: PathBuilder.() -> Unit) {
        path(fill = SolidColor(INK), pathBuilder = draw)
    }

    /** 圆（闭合路径）：描边用得到圆环轮廓，填充用得到圆点。 */
    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        val k = r * 0.5523f
        moveTo(cx + r, cy)
        curveTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
        curveTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
        curveTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
        curveTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
        close()
    }

    private fun home(): ImageVector = vector("wd.home") {
        stroke {
            moveTo(3f, 11f); lineTo(12f, 4f); lineTo(21f, 11f)
            moveTo(5.5f, 9.5f); lineTo(5.5f, 20f); lineTo(18.5f, 20f); lineTo(18.5f, 9.5f)
            moveTo(10f, 20f); lineTo(10f, 14f); lineTo(14f, 14f); lineTo(14f, 20f)
        }
    }

    private fun calendar(): ImageVector = vector("wd.calendar") {
        stroke {
            moveTo(4f, 6f); lineTo(20f, 6f); lineTo(20f, 20f); lineTo(4f, 20f); close()
            moveTo(4f, 10f); lineTo(20f, 10f)
            moveTo(8f, 3.5f); lineTo(8f, 7.5f)
            moveTo(16f, 3.5f); lineTo(16f, 7.5f)
        }
    }

    private fun members(): ImageVector = vector("wd.members") {
        stroke {
            circle(8f, 8f, 2.5f)
            moveTo(3f, 19f); lineTo(3f, 17.5f); lineTo(5f, 15.5f); lineTo(11f, 15.5f); lineTo(13f, 17.5f); lineTo(13f, 19f)
            circle(16.5f, 9f, 2f)
            moveTo(15f, 19f); lineTo(15f, 18f); lineTo(16.5f, 16.5f); lineTo(20f, 16.5f); lineTo(21.5f, 18f); lineTo(21.5f, 19f)
        }
    }

    private fun profile(): ImageVector = vector("wd.profile") {
        stroke {
            circle(12f, 8f, 3.5f)
            moveTo(5f, 20f); lineTo(5f, 18f); curveTo(5f, 16.5f, 6.5f, 15.5f, 8f, 15.5f)
            lineTo(16f, 15.5f); curveTo(17.5f, 15.5f, 19f, 16.5f, 19f, 18f); lineTo(19f, 20f)
        }
    }

    private fun back(): ImageVector = vector("wd.back", autoMirror = true) {
        stroke {
            moveTo(20f, 12f); lineTo(4f, 12f)
            moveTo(11f, 5f); lineTo(4f, 12f); lineTo(11f, 19f)
        }
    }

    private fun close(): ImageVector = vector("wd.close") {
        stroke {
            moveTo(6f, 6f); lineTo(18f, 18f)
            moveTo(18f, 6f); lineTo(6f, 18f)
        }
    }

    private fun more(): ImageVector = vector("wd.more") {
        fill {
            circle(5f, 12f, 1.6f)
            circle(12f, 12f, 1.6f)
            circle(19f, 12f, 1.6f)
        }
    }

    private fun add(): ImageVector = vector("wd.add") {
        stroke {
            moveTo(12f, 5f); lineTo(12f, 19f)
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    private fun edit(): ImageVector = vector("wd.edit") {
        stroke {
            moveTo(4f, 20f); lineTo(8f, 19f); lineTo(19f, 8f); lineTo(16f, 5f); lineTo(5f, 16f); close()
            moveTo(14f, 7f); lineTo(17f, 10f)
        }
    }

    private fun delete(): ImageVector = vector("wd.delete") {
        stroke {
            moveTo(5f, 7f); lineTo(19f, 7f)
            moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
            moveTo(7f, 7f); lineTo(8f, 20f); lineTo(16f, 20f); lineTo(17f, 7f)
            moveTo(10f, 11f); lineTo(10f, 16f)
            moveTo(14f, 11f); lineTo(14f, 16f)
        }
    }

    private fun share(): ImageVector = vector("wd.share") {
        stroke {
            moveTo(6f, 12f); lineTo(6f, 20f); lineTo(18f, 20f); lineTo(18f, 12f)
            moveTo(12f, 15f); lineTo(12f, 4f)
            moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
        }
    }

    private fun search(): ImageVector = vector("wd.search") {
        stroke {
            circle(10.5f, 10.5f, 5.5f)
            moveTo(14.5f, 14.5f); lineTo(20f, 20f)
        }
    }

    private fun filter(): ImageVector = vector("wd.filter") {
        stroke {
            moveTo(4f, 6f); lineTo(20f, 6f)
            moveTo(7f, 12f); lineTo(17f, 12f)
            moveTo(10f, 18f); lineTo(14f, 18f)
        }
    }

    private fun sort(): ImageVector = vector("wd.sort", autoMirror = true) {
        stroke {
            moveTo(8f, 5f); lineTo(8f, 19f)
            moveTo(5f, 16f); lineTo(8f, 19f); lineTo(11f, 16f)
            moveTo(16f, 19f); lineTo(16f, 5f)
            moveTo(13f, 8f); lineTo(16f, 5f); lineTo(19f, 8f)
        }
    }

    private fun duplicate(): ImageVector = vector("wd.duplicate") {
        stroke {
            moveTo(8f, 8f); lineTo(20f, 8f); lineTo(20f, 20f); lineTo(8f, 20f); close()
            moveTo(4f, 16f); lineTo(4f, 4f); lineTo(16f, 4f); lineTo(16f, 8f)
        }
    }

    private fun undo(): ImageVector = vector("wd.undo", autoMirror = true) {
        stroke {
            moveTo(9f, 8f); lineTo(5f, 12f); lineTo(9f, 16f)
            moveTo(5f, 12f); lineTo(18f, 12f)
        }
    }

    private fun redo(): ImageVector = vector("wd.redo", autoMirror = true) {
        stroke {
            moveTo(15f, 8f); lineTo(19f, 12f); lineTo(15f, 16f)
            moveTo(19f, 12f); lineTo(6f, 12f)
        }
    }

    private fun disclose(): ImageVector = vector("wd.disclose", autoMirror = true) {
        stroke {
            moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f)
        }
    }

    private fun expand(): ImageVector = vector("wd.expand") {
        stroke {
            moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f)
        }
    }

    private fun done(): ImageVector = vector("wd.done") {
        stroke {
            moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f)
        }
    }

    private fun todo(): ImageVector = vector("wd.todo") {
        stroke {
            circle(12f, 12f, 7f)
        }
    }

    private fun overdue(): ImageVector = vector("wd.overdue") {
        stroke {
            moveTo(12f, 4f); lineTo(20f, 19f); lineTo(4f, 19f); close()
            moveTo(12f, 9f); lineTo(12f, 14f)
            moveTo(12f, 16.5f); lineTo(12f, 17.5f)
        }
    }

    private fun PathBuilder.bell() {
        moveTo(6f, 17f); lineTo(6f, 11f)
        curveTo(6f, 7.5f, 8.8f, 6f, 12f, 6f)
        curveTo(15.2f, 6f, 18f, 7.5f, 18f, 11f)
        lineTo(18f, 17f); close()
        moveTo(4.5f, 17f); lineTo(19.5f, 17f)
        moveTo(12f, 6f); lineTo(12f, 4f)
    }

    private fun reminder(): ImageVector = vector("wd.reminder") {
        stroke { bell() }
    }

    private fun doNotDisturb(): ImageVector = vector("wd.doNotDisturb") {
        stroke {
            bell()
            moveTo(4f, 20f); lineTo(20f, 4f)
        }
    }

    private fun PathBuilder.clockDial() {
        circle(12f, 12f, 8f)
        moveTo(12f, 7f); lineTo(12f, 12f); lineTo(15.5f, 14f)
    }

    private fun time(): ImageVector = vector("wd.time") {
        stroke { clockDial() }
    }

    private fun inProgress(): ImageVector = vector("wd.inProgress") {
        stroke { clockDial() }
    }

    private fun synced(): ImageVector = vector("wd.synced") {
        stroke {
            moveTo(19f, 9f); lineTo(16f, 6f); lineTo(13f, 9f)
            moveTo(16f, 6f); lineTo(16f, 14f)
            moveTo(5f, 15f); lineTo(8f, 18f); lineTo(11f, 15f)
            moveTo(8f, 18f); lineTo(8f, 10f)
        }
    }

    private fun offline(): ImageVector = vector("wd.offline") {
        stroke {
            moveTo(4f, 4f); lineTo(20f, 20f)
            moveTo(7f, 13.5f); quadTo(12f, 9.5f, 17f, 13.5f)
            moveTo(10f, 16.5f); quadTo(12f, 15f, 14f, 16.5f)
        }
        fill { circle(12f, 19f, 1.1f) }
    }

    private fun clear(): ImageVector = vector("wd.clear") {
        stroke {
            moveTo(7f, 7f); lineTo(17f, 17f)
            moveTo(17f, 7f); lineTo(7f, 17f)
        }
        fill { circle(12f, 12f, 8.5f) }
    }

    private fun PathBuilder.eye() {
        moveTo(3f, 12f)
        curveTo(6f, 7f, 18f, 7f, 21f, 12f)
        curveTo(18f, 17f, 6f, 17f, 3f, 12f)
        close()
        circle(12f, 12f, 2.5f)
    }

    private fun showPassword(): ImageVector = vector("wd.showPassword") {
        stroke { eye() }
    }

    private fun hidePassword(): ImageVector = vector("wd.hidePassword") {
        stroke {
            eye()
            moveTo(4f, 4f); lineTo(20f, 20f)
        }
    }

    private fun unassigned(): ImageVector = vector("wd.unassigned") {
        stroke {
            circle(9f, 8f, 2.5f)
            moveTo(3f, 19f); lineTo(3f, 17.5f); lineTo(5f, 15.5f); lineTo(11f, 15.5f); lineTo(13f, 17.5f); lineTo(13f, 19f)
            moveTo(17f, 8f); lineTo(21f, 12f)
            moveTo(21f, 8f); lineTo(17f, 12f)
        }
    }

    private fun task(): ImageVector = vector("wd.task") {
        stroke {
            moveTo(7f, 5f); lineTo(19f, 5f); lineTo(19f, 19f); lineTo(7f, 19f); close()
            moveTo(4f, 8f); lineTo(6f, 10f); lineTo(9f, 7f)
            moveTo(11f, 10f); lineTo(16f, 10f)
            moveTo(11f, 14f); lineTo(16f, 14f)
        }
    }

    private fun chore(): ImageVector = vector("wd.chore") {
        stroke {
            moveTo(12f, 4f); lineTo(13.5f, 9.5f); lineTo(19f, 11f); lineTo(13.5f, 12.5f); lineTo(12f, 18f)
            lineTo(10.5f, 12.5f); lineTo(5f, 11f); lineTo(10.5f, 9.5f); close()
            moveTo(18.5f, 16f); lineTo(19.2f, 17.8f); lineTo(21f, 18.5f); lineTo(19.2f, 19.2f); lineTo(18.5f, 21f)
            lineTo(17.8f, 19.2f); lineTo(16f, 18.5f); lineTo(17.8f, 17.8f); close()
        }
    }

    private fun shopping(): ImageVector = vector("wd.shopping") {
        stroke {
            moveTo(4f, 9f); lineTo(20f, 9f)
            moveTo(4f, 9f); lineTo(5.5f, 19f); lineTo(18.5f, 19f); lineTo(20f, 9f)
            moveTo(9f, 9f); curveTo(9f, 5.5f, 10f, 4f, 12f, 4f); curveTo(14f, 4f, 15f, 5.5f, 15f, 9f)
        }
    }

    private fun meal(): ImageVector = vector("wd.meal") {
        stroke {
            moveTo(7.5f, 3f); lineTo(7.5f, 7.5f); curveTo(7.5f, 9f, 8.5f, 9f, 8.5f, 7.5f); lineTo(8.5f, 3f)
            moveTo(8.5f, 9f); lineTo(8.5f, 21f)
            moveTo(15.5f, 21f); lineTo(15.5f, 3f); quadTo(18.5f, 6.5f, 15.5f, 12f)
        }
    }

    private fun travel(): ImageVector = vector("wd.travel") {
        stroke {
            moveTo(4f, 16f); lineTo(4f, 13f); lineTo(6f, 8.5f); lineTo(18f, 8.5f); lineTo(20f, 13f); lineTo(20f, 16f)
            moveTo(4f, 13f); lineTo(20f, 13f)
        }
        fill {
            circle(7.5f, 17.5f, 1.7f)
            circle(16.5f, 17.5f, 1.7f)
        }
    }

    private fun health(): ImageVector = vector("wd.health") {
        stroke {
            moveTo(12f, 20f)
            curveTo(7f, 15f, 4f, 12.5f, 4f, 9.5f)
            curveTo(4f, 7f, 6f, 5f, 8.5f, 5f)
            curveTo(10f, 5f, 11.3f, 5.8f, 12f, 7f)
            curveTo(12.7f, 5.8f, 14f, 5f, 15.5f, 5f)
            curveTo(18f, 5f, 20f, 7f, 20f, 9.5f)
            curveTo(20f, 12.5f, 17f, 15f, 12f, 20f)
            close()
        }
    }

    private fun study(): ImageVector = vector("wd.study") {
        stroke {
            moveTo(12f, 6f)
            quadTo(9f, 4f, 4.5f, 4f)
            lineTo(4.5f, 18f)
            quadTo(9f, 18f, 12f, 20f)
            quadTo(15f, 18f, 19.5f, 18f)
            lineTo(19.5f, 4f)
            quadTo(15f, 4f, 12f, 6f)
            close()
            moveTo(12f, 6f); lineTo(12f, 20f)
        }
    }

    private fun pet(): ImageVector = vector("wd.pet") {
        fill {
            circle(8f, 7f, 1.5f)
            circle(12f, 5.5f, 1.5f)
            circle(16f, 7f, 1.5f)
            circle(5.5f, 10.5f, 1.4f)
            circle(18.5f, 10.5f, 1.4f)
        }
        stroke {
            moveTo(12f, 10.5f)
            curveTo(15.5f, 10.5f, 17f, 13f, 17f, 13f)
            curveTo(18.5f, 16f, 15.5f, 17.8f, 15.5f, 17.8f)
            curveTo(12f, 19.5f, 8.5f, 17.8f, 8.5f, 17.8f)
            curveTo(5.5f, 16f, 7f, 13f, 7f, 13f)
            curveTo(8.5f, 10.5f, 12f, 10.5f, 12f, 10.5f)
            close()
        }
    }

    private fun plant(): ImageVector = vector("wd.plant") {
        stroke {
            moveTo(9f, 15f); lineTo(15f, 15f); lineTo(14f, 20f); lineTo(10f, 20f); close()
            moveTo(12f, 15f); lineTo(12f, 9f)
            moveTo(12f, 9f); quadTo(12f, 5f, 8f, 5f); quadTo(8f, 9f, 12f, 9f); close()
            moveTo(12f, 9f); quadTo(12f, 5f, 16f, 5f); quadTo(16f, 9f, 12f, 9f); close()
        }
    }

    private fun bill(): ImageVector = vector("wd.bill") {
        stroke {
            moveTo(3f, 6f); lineTo(21f, 6f); lineTo(21f, 18f); lineTo(3f, 18f); close()
            moveTo(3f, 10f); lineTo(21f, 10f)
            moveTo(6f, 14.5f); lineTo(10f, 14.5f)
        }
    }

    private fun photo(): ImageVector = vector("wd.photo") {
        stroke {
            moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 19f); lineTo(4f, 19f); close()
            moveTo(4f, 15f); lineTo(9f, 10f); lineTo(13f, 14f); lineTo(16f, 11f); lineTo(20f, 15f)
        }
        fill { circle(15.5f, 8f, 1.1f) }
    }
}
