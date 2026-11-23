package io.github.wlunc.wisdom.demo.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.demo.previews.actions.*
import io.github.wlunc.wisdom.demo.previews.input.*
import io.github.wlunc.wisdom.demo.previews.display.*
import io.github.wlunc.wisdom.demo.previews.structure.*

/** 37 个 preview 的静态分发：按 id 穷尽调用固定签名函数。 */
@Composable
public fun DemoComponentPreview(
    id: DemoComponentId,
    settings: DemoSettings = DemoSettings(),
    modifier: Modifier = Modifier,
) {
    when (id) {
        DemoComponentId.Button -> DemoButtonPreview(modifier = modifier, settings = settings)
        DemoComponentId.IconButton -> DemoIconButtonPreview(modifier = modifier, settings = settings)
        DemoComponentId.Alert -> DemoAlertPreview(modifier = modifier, settings = settings)
        DemoComponentId.ActionSheet -> DemoActionSheetPreview(modifier = modifier, settings = settings)
        DemoComponentId.BottomSheet -> DemoBottomSheetPreview(modifier = modifier, settings = settings)
        DemoComponentId.Toast -> DemoToastPreview(modifier = modifier, settings = settings)
        DemoComponentId.PullRefresh -> DemoPullRefreshPreview(modifier = modifier, settings = settings)
        DemoComponentId.NavigationBar -> DemoNavigationBarPreview(modifier = modifier, settings = settings)
        DemoComponentId.TabBar -> DemoTabBarPreview(modifier = modifier, settings = settings)
        DemoComponentId.Toolbar -> DemoToolbarPreview(modifier = modifier, settings = settings)
        DemoComponentId.Fab -> DemoFabPreview(modifier = modifier, settings = settings)
        DemoComponentId.TextField -> DemoTextFieldPreview(modifier = modifier, settings = settings)
        DemoComponentId.SwitchControl -> DemoSwitchControlPreview(modifier = modifier, settings = settings)
        DemoComponentId.Checkbox -> DemoCheckboxPreview(modifier = modifier, settings = settings)
        DemoComponentId.SearchField -> DemoSearchFieldPreview(modifier = modifier, settings = settings)
        DemoComponentId.Radio -> DemoRadioPreview(modifier = modifier, settings = settings)
        DemoComponentId.Slider -> DemoSliderPreview(modifier = modifier, settings = settings)
        DemoComponentId.Stepper -> DemoStepperPreview(modifier = modifier, settings = settings)
        DemoComponentId.SegmentedControl -> DemoSegmentedControlPreview(modifier = modifier, settings = settings)
        DemoComponentId.Picker -> DemoPickerPreview(modifier = modifier, settings = settings)
        DemoComponentId.DatePicker -> DemoDatePickerPreview(modifier = modifier, settings = settings)
        DemoComponentId.AssigneePicker -> DemoAssigneePickerPreview(modifier = modifier, settings = settings)
        DemoComponentId.ListRow -> DemoListRowPreview(modifier = modifier, settings = settings)
        DemoComponentId.Card -> DemoCardPreview(modifier = modifier, settings = settings)
        DemoComponentId.Badge -> DemoBadgePreview(modifier = modifier, settings = settings)
        DemoComponentId.Avatar -> DemoAvatarPreview(modifier = modifier, settings = settings)
        DemoComponentId.Icon -> DemoIconPreview(modifier = modifier, settings = settings)
        DemoComponentId.ProgressBar -> DemoProgressBarPreview(modifier = modifier, settings = settings)
        DemoComponentId.ProgressRing -> DemoProgressRingPreview(modifier = modifier, settings = settings)
        DemoComponentId.Banner -> DemoBannerPreview(modifier = modifier, settings = settings)
        DemoComponentId.EmptyState -> DemoEmptyStatePreview(modifier = modifier, settings = settings)
        DemoComponentId.Skeleton -> DemoSkeletonPreview(modifier = modifier, settings = settings)
        DemoComponentId.Chip -> DemoChipPreview(modifier = modifier, settings = settings)
        DemoComponentId.AvatarStack -> DemoAvatarStackPreview(modifier = modifier, settings = settings)
        DemoComponentId.Divider -> DemoDividerPreview(modifier = modifier, settings = settings)
        DemoComponentId.ListSection -> DemoListSectionPreview(modifier = modifier, settings = settings)
        DemoComponentId.FormRow -> DemoFormRowPreview(modifier = modifier, settings = settings)
    }
}