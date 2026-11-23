package io.github.wlunc.wisdom.demo.catalog

import io.github.wlunc.wisdom.foundation.generated.WDIconName

/** 组件目录分组：demo 用「用途」而不用库内部的 Primitives/Composites 分层。 */
public enum class DemoCategory(
    public val rawValue: String,
    public val title: String,
    public val subtitle: String,
    public val icon: WDIconName,
) {
    Actions("actions", "操作", "触发动作与导航", WDIconName.Add),
    Input("input", "输入与选择", "文本输入与真假选择", WDIconName.Edit),
    Display("display", "内容展示", "信息呈现与内容组织", WDIconName.Photo),
    Structure("structure", "布局与结构", "分隔与视觉节奏", WDIconName.Sort),
}

/**
 * 组件标识：rawValue 直接对应 WD 类型名。
 * 声明顺序与目录书写顺序一致（actions → input → display → structure）。
 */
public enum class DemoComponentId(public val rawValue: String) {
    Button("WDButton"), IconButton("WDIconButton"), TextField("WDTextField"),
    SwitchControl("WDSwitch"), Checkbox("WDCheckbox"), ListRow("WDListRow"),
    Card("WDCard"), Badge("WDBadge"), Avatar("WDAvatar"), Icon("WDIcon"),
    Divider("WDDivider"), ListSection("WDListSection"), ProgressBar("WDProgressBar"),
    ProgressRing("WDProgressRing"), Banner("WDBanner"), EmptyState("WDEmptyState"),
    Skeleton("WDSkeleton"), Alert("WDAlert"), ActionSheet("WDActionSheet"),
    BottomSheet("WDBottomSheet"), Toast("WDToast"), SearchField("WDSearchField"),
    Radio("WDRadio"), Slider("WDSlider"), Stepper("WDStepper"), Chip("WDChip"),
    AvatarStack("WDAvatarStack"), SegmentedControl("WDSegmentedControl"),
    Picker("WDPicker"), DatePicker("WDDatePicker"), FormRow("WDFormRow"),
    PullRefresh("WDPullRefresh"), NavigationBar("WDNavigationBar"), TabBar("WDTabBar"),
    Toolbar("WDToolbar"), Fab("WDFAB"), AssigneePicker("WDAssigneePicker"),
}

/** 目录条目：只保存列表和详情页需要的展示信息。 */
public data class DemoComponentEntry(
    public val id: DemoComponentId,
    public val category: DemoCategory,
    public val icon: WDIconName,
    public val summary: String,
    public val blurb: String,
    public val highlights: List<String>,
    public val hasEnumSettings: Boolean,
)

/** 37 个组件的冻结目录。顺序与 DEMO-SPEC §1.2 一致。 */
public object DemoComponentCatalog {
    @JvmField
    public val all: List<DemoComponentEntry> = listOf(
        entry(
            DemoComponentId.Button, DemoCategory.Actions, WDIconName.Add,
            "主要操作入口。六种外观档位、三档高度，支持加载、禁用与按下反馈。",
            listOf(
                "6 个变体：filled / tonal / glass / outline / plain / destructive",
                "3 档高度 32 / 44 / 52，热区统一补到 44",
                "加载态忽略 action 但保留宽度；禁用态 40% 不透明度",
            ),
            true,
        ),
        entry(
            DemoComponentId.IconButton, DemoCategory.Actions, WDIconName.Search,
            "紧凑的图标动作。视觉尺寸 32 / 44 / 52，热区固定 44×44，语义由调用方标签提供。",
            listOf(
                "视觉尺寸 32 / 44 / 52，热区恒为 44×44",
                "图标是装饰件；无障碍标签必填",
                "变体复用 WDButtonVariant 子集，无破坏性档",
            ),
            true,
        ),
        entry(
            DemoComponentId.Alert, DemoCategory.Actions, WDIconName.Overdue,
            "阻断式弹窗。固定 270 卡片、遮罩点击不关闭、支持带输入变体。",
            listOf(
                "固定宽 270、圆角 24、elevation.3",
                "取消在左、确认/危险在右；点击后禁用防重复",
                "出现时焦点移入弹层（screenChanged）",
            ),
            false,
        ),
        entry(
            DemoComponentId.ActionSheet, DemoCategory.Actions, WDIconName.More,
            "底部操作表。行高 44，取消键与操作列表视觉分离，空 items 在 debug 下断言。",
            listOf(
                "行高 44；破坏性项用 status.danger",
                "取消键独立成组",
                "弹层负责焦点陷阱与键盘避让",
            ),
            false,
        ),
        entry(
            DemoComponentId.BottomSheet, DemoCategory.Actions, WDIconName.Expand,
            "底部面板。half / large 两档，标题、内容、页脚三段，关闭键标签必填。",
            listOf(
                "档位 0.5 / 0.92，默认 .all",
                "关闭键无障碍标签必填",
                "下滑关闭由系统接管；interactiveDismissDisabled 可关",
            ),
            false,
        ),
        entry(
            DemoComponentId.Toast, DemoCategory.Actions, WDIconName.Done,
            "非阻塞轻提示。玻璃胶囊、3 秒/带操作 5 秒自动消失，不抢焦点。",
            listOf(
                "单行高 46、圆角 full",
                "组件内计时，随视图消失取消",
                "四个变体：neutral / success / warning / danger",
            ),
            false,
        ),
        entry(
            DemoComponentId.PullRefresh, DemoCategory.Actions, WDIconName.Redo,
            "下拉刷新。阈值 64、下拉画进度、刷新旋转、到阈值一次触觉；进行中不重复触发。",
            listOf(
                "自绘环；阈值 64、最大下拉 120",
                "进行中不重复触发",
                "组件只画环；文案由调用方提供",
                "label 提供时挂「刷新」无障碍操作",
            ),
            false,
        ),
        entry(
            DemoComponentId.NavigationBar, DemoCategory.Actions, WDIconName.Back,
            "导航栏。内联 44 / 标准 56 / 大标题 96，透明与玻璃两档，返回与右侧动作。",
            listOf(
                "玻璃走 WDGlass.resolve 并计入效果配额",
                "返回按钮标签由调用方给来源页名",
                "滚动联动本轮不做（已登记）",
            ),
            true,
        ),
        entry(
            DemoComponentId.TabBar, DemoCategory.Actions, WDIconName.Home,
            "标签栏。悬浮玻璃胶囊，2–5 项等分，角标复用 WDBadge 计数/圆点形态。",
            listOf(
                "高度用令牌 56（设计 58 差 2pt 已登记）",
                "浅色 glass-strong；深色不透明（O-13）",
                "选中 = 品牌色 + 加粗 + 4pt 圆点",
            ),
            true,
        ),
        entry(
            DemoComponentId.Toolbar, DemoCategory.Actions, WDIconName.More,
            "工具栏。容器 48，按钮视觉 36 / 热区 44，最多 7 项，超出收进更多。",
            listOf(
                "选中 = 品牌渐变底 + 白图标",
                "超过 7 项收进「更多」菜单",
                "按钮禁用不隐藏整条工具栏",
            ),
            true,
        ),
        entry(
            DemoComponentId.Fab, DemoCategory.Actions, WDIconName.Add,
            "悬浮主操作。56/64/40 三档、圆角方/圆两形态，可展开 2–4 个子操作。",
            listOf(
                "渐变 + brand 阴影；按下 0.95",
                "小号 40 热区补到 44",
                "滚动缩小 / 遮罩收起本轮未做（已登记）",
            ),
            true,
        ),
        entry(
            DemoComponentId.TextField, DemoCategory.Input, WDIconName.Edit,
            "带常驻标签、前缀、尾部附件与辅助文案的输入字段，覆盖密文、只读和错误态。",
            listOf(
                "字段盒 46pt；所有变体和状态高度一致",
                "前缀 / 尾部附件 / 辅助文案三个槽位",
                "错误文案走 accessibilityHint；只读态在 U6 六态之外",
            ),
            true,
        ),
        entry(
            DemoComponentId.SwitchControl, DemoCategory.Input, WDIconName.Done,
            "开关。轨道 51×31、滑块 27，整行可点，开关状态由系统的 switch 角色朗读。",
            listOf(
                "轨道 51×31，滑块 27，行程 20",
                "整行可点，切换轻触觉一次",
                "真 Toggle：开关状态由系统朗读",
            ),
            false,
        ),
        entry(
            DemoComponentId.Checkbox, DemoCategory.Input, WDIconName.Todo,
            "复选框。方框 26pt、圆角 9pt，勾是描边路径；整行可点，状态由系统朗读。",
            listOf(
                "方框 26pt、圆角 9pt、描边 1.5pt",
                "勾是画出来的描边路径，不依赖图标资源",
                "真 Toggle：选中状态由系统朗读",
            ),
            false,
        ),
        entry(
            DemoComponentId.SearchField, DemoCategory.Input, WDIconName.Search,
            "搜索框。46 高与 WDTextField 同高，前导搜索图标固定，有值时出现清除键，可选聚焦展开取消。",
            listOf(
                "高度 46、圆角 full，与 WDTextField 同高",
                "清除键 / 取消键标签必填（L-B）",
                "结果数播报与 300ms 防抖由调用方负责",
            ),
            true,
        ),
        entry(
            DemoComponentId.Radio, DemoCategory.Input, WDIconName.Done,
            "单选组。外圆 26 / 内点 12，组内互斥且点击已选项不重复回调。",
            listOf(
                "标准档 26 / 12；紧凑档本轮不可表达",
                "组标签由 label 提供，选项支持带描述",
                "点击已选项不触发变更",
            ),
            false,
        ),
        entry(
            DemoComponentId.Slider, DemoCategory.Input, WDIconName.InProgress,
            "滑杆。系统 Slider 载体（手势/读屏合规），支持范围、步长与松手回调。",
            listOf(
                "轨道 6 / 手柄 26 的自绘视觉差异已登记",
                "step 有值时系统吸附离散档",
                "松手只触发一次轻触觉 + onEditingChanged(false)",
            ),
            true,
        ),
        entry(
            DemoComponentId.Stepper, DemoCategory.Input, WDIconName.Todo,
            "步进器。标准 36 / 紧凑 30，到边界禁用对应键，长按连续步进先慢后快。",
            listOf(
                "整体是一个可调整控件（不是两个按钮）",
                "按下一次触觉；连发不重复震动",
                "长按连续步进，先慢后快",
            ),
            true,
        ),
        entry(
            DemoComponentId.SegmentedControl, DemoCategory.Input, WDIconName.Sort,
            "分段控件。容器 38、段最小 56，指示块弹簧滑动，玻璃/实底两档。",
            listOf(
                "容器 38、段最小 56、2–5 段等分",
                "指示块 280ms 弹簧滑动",
                "点击已选项不重复回调",
            ),
            true,
        ),
        entry(
            DemoComponentId.Picker, DemoCategory.Input, WDIconName.Disclose,
            "选择器。菜单 = 自绘浮层（44 行 / 翻转 / 滚动到当前项），滚轮 = 底部系统 Picker(.wheel)，内联 = 直接平铺。",
            listOf(
                "触发入口 44；未选 text.tertiary",
                "支持分组标题与当前项标记",
                "内联变体本轮不做（已登记）",
            ),
            true,
        ),
        entry(
            DemoComponentId.DatePicker, DemoCategory.Input, WDIconName.Calendar,
            "日期选择。.date 用自建月历（44 单元），.time 用系统滚轮，支持快捷 Chip 与 min/max。",
            listOf(
                "触发入口 44；日期格式走系统本地化",
                "今天圆点 / 选中实心 / 越界禁用",
                "快捷 Chip 仅 .date 模式渲染",
            ),
            true,
        ),
        entry(
            DemoComponentId.AssigneePicker, DemoCategory.Input, WDIconName.Members,
            "指派选择。头像横排 40（紧凑 32），选中外环外径 52，最多直接显示 6 个 + 溢出 \"+n\"。",
            listOf(
                "单选 / 多选两个 init；点已选项在单选下不取消",
                "已离开成员 40% 去饱和、仍可见不可选",
                "初始渲染把选中项滚进可视区；溢出通过 onOverflowTap 交给调用方",
            ),
            true,
        ),
        entry(
            DemoComponentId.ListRow, DemoCategory.Display, WDIconName.Task,
            "列表行。组合前导、尾部槽位，行高随槽位派生，支持选中、分隔线和点击语义。",
            listOf(
                "行高随槽位派生：44 / 60 / 76",
                "leading 5 种、trailing 5 种",
                "只有传 action 才成为按钮；否则是纯内容",
            ),
            true,
        ),
        entry(
            DemoComponentId.Card, DemoCategory.Display, WDIconName.Duplicate,
            "内容卡片。elevated / outlined / glass 三种外观，固定 16 内边距与 24 圆角。",
            listOf(
                "内边距 16、圆角 24",
                "只有 glass 使用玻璃效果；iOS 17–25 纯色降级",
                "静态卡对读屏使用 children: .contain",
            ),
            true,
        ),
        entry(
            DemoComponentId.Badge, DemoCategory.Display, WDIconName.InProgress,
            "状态胶囊。固定 11pt / 600、胶囊高 24，不进入无障碍焦点序列。",
            listOf(
                "固定 11pt / 600，不随动态字体放大（设计例外）",
                "胶囊高 24、水平内距 10",
                "装饰件：由宿主决定怎样并入朗读",
            ),
            false,
        ),
        entry(
            DemoComponentId.Avatar, DemoCategory.Display, WDIconName.Profile,
            "圆形头像。默认 md 直径 32，支持图标占位与首字/姓名两种载荷。",
            listOf(
                "默认 md 直径 32",
                "两种载荷：icon 占位 / label 首字或姓名",
                "首字号固定 12pt，不随动态字体放大",
            ),
            false,
        ),
        entry(
            DemoComponentId.Icon, DemoCategory.Display, WDIconName.Chore,
            "契约语义图标。44 个语义名映射到注入的 ImageVector，四档尺寸，装饰件不进无障碍树。",
            listOf(
                "44 个语义名 → ImageVector（调用方注入）",
                "四档尺寸：16 / 20 / 24 / 28",
                "装饰件：不进无障碍树，颜色由容器给",
            ),
            true,
        ),
        entry(
            DemoComponentId.ProgressBar, DemoCategory.Display, WDIconName.InProgress,
            "线性进度。确定 / 分段 / 不确定 / 完成四变体；完成换成功色并触发一次成功触觉。",
            listOf(
                "轨道高 6、圆角 full、最小宽 100；分段间距 2",
                "不确定态超过 1 秒才出现；值变化 240ms 线性、完成 300ms",
                "禁用整体 45%；首次出现 3200ms 缓出",
            ),
            false,
        ),
        entry(
            DemoComponentId.ProgressRing, DemoCategory.Display, WDIconName.InProgress,
            "环形进度。标准 60 / 紧凑 44，线帽圆头，完成时环色转成功色。",
            listOf(
                "标准 60 / 紧凑 44；线宽 6 / 5",
                "12 点方向顺时针，线帽圆头",
                "环本身装饰，信息由 label / valueText 承担",
            ),
            false,
        ),
        entry(
            DemoComponentId.Banner, DemoCategory.Display, WDIconName.Offline,
            "常驻页面提示。软底渐变、最多 2 行，支持一个操作与可选关闭键。",
            listOf(
                "三变体：info / warning / danger（success 不在冻结面内）",
                "错误态文字加粗、图标与文字同时变化",
                "可见性由调用方的 isVisible 持有",
            ),
            false,
        ),
        entry(
            DemoComponentId.EmptyState, DemoCategory.Display, WDIconName.Task,
            "空状态。图标底座 56 + 标题 + 说明 + 最多一个主操作。",
            listOf(
                "图标底座 56×56，装饰件",
                "说明最多 2 行，文本最大宽 240",
                "无操作时整块不可交互",
            ),
            false,
        ),
        entry(
            DemoComponentId.Skeleton, DemoCategory.Display, WDIconName.Duplicate,
            "骨架占位。文本 / 列表 / 卡片三形态，微光 2200ms，减弱动效或预算不足时静态。",
            listOf(
                "文本行高 11、圆角 6、宽度 70% / 45%",
                "列表行与 WDListRow 等高",
                "整区只朗读一次（标签由调用方给）",
            ),
            false,
        ),
        entry(
            DemoComponentId.Chip, DemoCategory.Display, WDIconName.Filter,
            "芯片。展示 / 可选 / 可删除三种语义用三个 init 分离，删除键独立可达。",
            listOf(
                "标准 32 / 紧凑 28；圆角 full",
                "已选 = surface.tint + 品牌 42% 描边 + 加粗",
                "删除键热区 ≥44，不触发整行",
            ),
            true,
        ),
        entry(
            DemoComponentId.AvatarStack, DemoCategory.Display, WDIconName.Members,
            "头像堆叠。最多 4 个 + 溢出计数，重叠 30%，整叠只朗读一次。",
            listOf(
                "sm 28 / md 32；重叠 = 直径 30%",
                "max 4 + 「+n」；右压左",
                "必填 accessibilityLabel（调用方拼完整句）",
            ),
            true,
        ),
        entry(
            DemoComponentId.Divider, DemoCategory.Structure, WDIconName.Sort,
            "全宽 hairline 分割线。1pt 高、无圆角、无状态，不进入无障碍树。",
            listOf(
                "1pt 高、全宽、border.hairline 色",
                "无圆角、无状态",
                "装饰件：不进无障碍树",
            ),
            false,
        ),
        entry(
            DemoComponentId.ListSection, DemoCategory.Structure, WDIconName.Task,
            "数据驱动的列表分组：标题、标题动作、一个内容卡片与可选页脚；空集合整组隐藏。",
            listOf(
                "空 items 整组隐藏（连标题/动作/页脚）",
                "末行通过 WDListSectionRowContext.isLast 交给行关分隔线",
                "标题 overline + 内容卡片 + 可选页脚 footnote",
            ),
            false,
        ),
        entry(
            DemoComponentId.FormRow, DemoCategory.Structure, WDIconName.Edit,
            "表单行。标签 + 控件 + 说明/错误，行最小 44，AX 字号下横排自动变竖排。",
            listOf(
                "标签列宽 96；错误文字替换说明",
                "错误文案挂到控件的 accessibilityHint",
                "必填标记由调用方 requiredLabel 提供",
            ),
            true,
        ),
    )

    private fun entry(
        id: DemoComponentId,
        category: DemoCategory,
        icon: WDIconName,
        summary: String,
        highlights: List<String>,
        hasEnumSettings: Boolean,
    ): DemoComponentEntry = DemoComponentEntry(
        id = id,
        category = category,
        icon = icon,
        summary = summary,
        blurb = summary,
        highlights = highlights,
        hasEnumSettings = hasEnumSettings,
    )

    /** 保持目录书写顺序的分类过滤。 */
    public fun entries(category: DemoCategory): List<DemoComponentEntry> =
        all.filter { it.category == category }

    /** 组件总数。 */
    public val totalCount: Int get() = all.size
}

/** 组合场景：不是新的组件类型，而是「容器 + 已有组件」的演示入口。 */
public data class DemoScenario(
    public val id: String,
    public val title: String,
    public val subtitle: String,
    public val icon: WDIconName,
)

/** 5 个冻结组合场景，顺序与 iOS demo 一致。 */
public object DemoScenarioCatalog {
    public val entries: List<DemoScenario> = listOf(
        DemoScenario("card", "卡片容器", "WDCard 里组合头像、徽章、进度、开关、列表与按钮", WDIconName.Sort),
        DemoScenario("bottomSheet", "底部面板容器", "WDBottomSheet 里组合输入框、卡片、开关、进度与固定页脚", WDIconName.Expand),
        DemoScenario("scrollLink", "滚动联动", "大标题折叠、Tab 栏收起、FAB 缩小与遮罩", WDIconName.Sort),
        DemoScenario("rangeSlider", "范围滑杆", "两个手柄的区间取值：不交叉、最小间隔 1 步长", WDIconName.Sort),
        DemoScenario("expiredDate", "日期过期提示", "已过期用 danger 色，并挂调用方给的读屏提示", WDIconName.Calendar),
    )
}