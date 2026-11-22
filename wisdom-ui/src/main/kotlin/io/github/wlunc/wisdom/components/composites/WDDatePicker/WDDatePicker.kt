package io.github.wlunc.wisdom.components.composites.WDDatePicker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle
import java.util.Calendar
import java.util.TimeZone

public enum class WDDatePickerMode { Date, Time, DateAndTime }

public data class WDDatePickerQuickOption(
    public val id: String,
    public val label: String,
    public val date: Long,
)

internal object WDDatePickerContractLogic {
    internal const val B6_RANGE_PARAM: String = "range"
    internal const val B6_CLEAR_PARAM: String = "showsClearButton"
    internal const val B6_CLEAR_LABEL_PARAM: String = "clearAccessibilityLabel"

    internal fun isMutuallyExclusive(date: Long?, range: ClosedRange<Long>?): Boolean =
        !(date != null && range != null)

    internal fun isWithinBounds(value: Long, bounds: ClosedRange<Long>?): Boolean =
        bounds == null || value in bounds

    internal fun fields(epochMillis: Long): Triple<Int, Int, Int> {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.timeInMillis = epochMillis
        return Triple(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
    }

    internal fun quickOptionMatches(option: WDDatePickerQuickOption, date: Long?): Boolean = option.date == date

    internal fun displayText(date: Long?, range: ClosedRange<Long>?, placeholder: String?): String =
        when {
            date != null -> date.toString()
            range != null -> range.start.toString() + "-" + range.endInclusive.toString()
            else -> placeholder.orEmpty()
        }
}

@Composable
public fun WDDatePicker(
    date: Long?,
    onDateChange: (Long?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    mode: WDDatePickerMode = WDDatePickerMode.Date,
    placeholder: String? = null,
    bounds: ClosedRange<Long>? = null,
    quickOptions: List<WDDatePickerQuickOption> = emptyList(),
    range: ClosedRange<Long>? = null,
    showsClearButton: Boolean = false,
    clearAccessibilityLabel: String? = null,
) {
    check(WDDatePickerContractLogic.isMutuallyExclusive(date, range)) {
        "WDDatePicker: date and range are mutually exclusive"
    }
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val current = date ?: range?.start
    val displayed = WDDatePickerContractLogic.displayText(date, range, placeholder)
    val initialFields = if (current != null) {
        WDDatePickerContractLogic.fields(current)
    } else {
        val calendar = remember { Calendar.getInstance(TimeZone.getTimeZone("UTC")) }
        Triple(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
    }
    val dialog = android.app.DatePickerDialog(
        androidx.compose.ui.platform.LocalContext.current,
        { _, pickedYear, pickedMonth, pickedDay ->
            val pickedCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            pickedCalendar.clear()
            pickedCalendar.set(pickedYear, pickedMonth, pickedDay)
            val millis = pickedCalendar.timeInMillis
            if (WDDatePickerContractLogic.isWithinBounds(millis, bounds)) onDateChange(millis)
        },
        initialFields.first,
        initialFields.second,
        initialFields.third,
    )
    bounds?.let {
        dialog.datePicker.minDate = it.start
        dialog.datePicker.maxDate = it.endInclusive
    }

    Column(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = label
        },
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s2),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(WDSize.fieldHeight)
                .wdTouchTarget()
                .clip(RoundedCornerShape(WDRadius.md))
                .background(colors.fillField)
                .clickable(role = Role.Button) { dialog.show() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = displayed,
                style = WDType.body.toTextStyle().copy(
                    color = if (current == null) colors.textTertiary else colors.textPrimary,
                ),
                modifier = Modifier.weight(1f).padding(horizontal = WDSpacing.s4),
            )
            if (showsClearButton) {
                val clearLabel = requireNotNull(clearAccessibilityLabel) {
                    "WDDatePicker: clearAccessibilityLabel required when showsClearButton"
                }
                BasicText(
                    text = clearLabel,
                    style = WDType.footnote.toTextStyle().copy(color = colors.textBrand),
                    modifier = Modifier
                        .wdTouchTarget()
                        .clickable(role = Role.Button) { haptics.press(); onDateChange(null) }
                        .semantics { contentDescription = clearLabel }
                        .padding(horizontal = WDSpacing.s4),
                )
            }
        }
        if (mode == WDDatePickerMode.Date && quickOptions.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                quickOptions.forEach { option ->
                    BasicText(
                        text = option.label,
                        style = WDType.footnote.toTextStyle().copy(
                            color = if (WDDatePickerContractLogic.quickOptionMatches(option, date)) colors.textBrand else colors.textSecondary,
                        ),
                        modifier = Modifier
                            .wdTouchTarget()
                            .clickable(role = Role.Button) { haptics.press(); onDateChange(option.date) },
                    )
                }
            }
        }
    }
}
