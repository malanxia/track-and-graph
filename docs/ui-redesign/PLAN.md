# Track & Graph UI 改造方案

> 目标版本：`master`（`versionName = 11.0.0-SNAPSHOT3`，Compose 1.12 / Material3 1.4 / Navigation3 / Kotlin 2.4.10 / Gradle 9.5）
> 许可证：GPL-3.0，自用随意；对外分发必须开源、改名换图。
> 原则：**先改"看得见的"，后改"摸得着的"；每个阶段都能单独交付、单独回退。**

---

## 0. 方案摘要

### 视觉参考

现状（原版两列卡片与折线图）：

![现状卡片列表](current-group-screen.png)

![现状折线图](current-line-chart.png)

目标概念稿（AI 生成的方向参考，非已实现效果）：

![首页改版概念](concept-home.png)

![详情页改版概念](concept-detail.png)

| 阶段 | 内容 | 主要文件 | 工作量 | 风险 | 效果 |
|---|---|---|---|---|---|
| P0 | 工程准备：分支、构建、验证回路 | — | 0.5 天 | 低 | 能快速迭代 |
| P1 | 视觉基础层：圆角 / 配色 / 字体 / 间距 / 顶栏 | `Shape.kt`、`TnGComposeTheme.kt`、`CustomTypography.kt`、`Spacing.kt` | 0.5–1 天 | 低 | 全局气质变化，改动集中 |
| P2 | 列表卡片：单列自适应 + 紧凑卡片 + 操作收纳 | `GroupScreen.kt`、`Tracker.kt`、`GraphStatCardView.kt` | 2–4 天 | 中 | 首页观感提升最大 |
| P3 | 图表重绘：网格、面积填充、游标、区间切换 | `GraphCanvasCommon.kt`、`LineGraphView.kt`、`GraphStatUICommon.kt` 等 | 5–10 天 | 中高 | 从"报表"变"仪表盘" |
| P4（可选） | 结构层：底部导航 / 大标题 / 外观设置 | `MainScreen.kt`、`NavigationHost.kt`、`settings/` | 4–6 天 | 中 | 信息架构现代化 |

**明确不做**

- 不迁移框架（已经是全 Compose，没有收益）。
- 不引入第三方图表库（MPAndroidChart 是 View 体系，和现有 Canvas 自绘 + Lua 视图双轨冲突）。
- 不动 `data/` 层的数据库 schema（一旦改，和原版备份不再互通）。
- 不重写 `app/ui/ui/*` 的基础控件（`TextButton`、`TextChip`、`HeroCardButton` 等 40 多个文件已有 preview，重写性价比低）。

---

## 1. 动手前：工程准备（P0）

### 1.1 环境

- Android Studio 需支持 AGP 9.x + Kotlin 2.4.10（老版本会直接 sync 失败）。
- 构建命令**都在 `app/` 目录下**：

```bash
cd app
./gradlew assembleDebug                 # 日常构建
./gradlew :data:testDebugUnitTest       # 数据层单测
./gradlew :app:installFossBenchmark     # 装一个接近 release 的性能包（看真实滑动手感）
```

- 截图测试（改 UI 必用，**不用模拟器**）：

```bash
make playstore-screenshots-english       # 重新生成商店截图
# 基线图位置： app/app/src/screenshotTestFossDebug/reference/**（共 87 张 PNG）
```

### 1.2 分支与回退

```bash
git checkout -b ui/redesign-p1
```

建议**每个阶段一个分支**、每个 PR 控制在 300 行以内，方便单独回退。

### 1.3 三个验证回路（按顺序用）

1. **@Preview**：改单组件时先看 Preview（项目规范要求新增组件必须带 `@Preview`）。
2. **截图测试**：改主题/卡片后跑一次，肉眼对比 `reference/` 里的基线。
3. **真机 `installFossBenchmark`**：确认列表滚动和图表拖动不掉帧（这是作者的底线，别踩）。

---

## 2. P1：视觉基础层（0.5–1 天，收益/风险比最高）

这一阶段只改 4 个文件，但会让整个 App 换一层皮，因为**所有界面都走同一套 `MaterialTheme` + 自定义 token**。

### 2.1 圆角：现在 4/8/16dp，太方

`app/ui/src/main/java/com/samco/trackandgraph/ui/ui/Shape.kt`

| 现状 | 改为 |
|---|---|
| `cardCornerRadius = 4.dp`（`shapes.small`） | `12.dp` |
| `shapeMedium = 8.dp`（卡片用它） | `20.dp` |
| `shapeLarge = 16.dp` | `28.dp` |

```kotlin
val cardCornerRadius: Dp = 12.dp
val shapeMedium = 20.dp
val shapeLarge = 28.dp
```

> 卡片 `Surface` 用的是 `MaterialTheme.shapes.medium`，改一个数值，列表卡片、图表卡片、对话框全部同步变圆。

### 2.2 间距：padding 太挤

`app/ui/src/main/java/com/samco/trackandgraph/ui/ui/Spacing.kt`

| 现状 | 改为 |
|---|---|
| `cardPadding = 10.dp` | `14.dp` |
| `cardMarginSmall = 4.dp` | `8.dp` |
| `cardElevation = 4.dp` | `1.dp`（改用描边 + 色调分层，不要厚阴影） |

新增两个 token（供 P2 使用）：

```kotlin
val listContentPadding: Dp = 16.dp
val rowSpacing: Dp = 10.dp
```

### 2.3 配色：这是"不好看"的主因

`app/ui/src/main/java/com/samco/trackandgraph/ui/theming/TnGComposeTheme.kt`

现状问题：

- 主色 `#F46D43` 橙 + 次色 `#74ADD1` 蓝，两个高饱和色直接对撞；
- 背景 `#F3F3F3`（`chalkyWhite`）和卡片 `#FCF8F8` 几乎同色 → 卡片"贴"在背景上，没有层次；
- 顶栏用 `toolbarBackgroundColor = #D3DADE` 这块灰蓝，和内容区是两种语言；
- 暗色用 `#121212 / #282828`，没有 surfaceContainer 的分层梯度；
- **没有 Material You 动态取色**（Android 12+ 可跟随壁纸）。

改法：换成"暖中性底 + 陶土红主色 + 深青次色"的克制组合，并把顶栏并入 surface 体系。

```kotlin
// 新增：一套更稳的中性色
val warmBg        = Color(0xFFFAF7F3)   // 背景
val warmSurface   = Color(0xFFFFFFFF)   // 卡片
val warmSurfaceLow = Color(0xFFF4F0EA)  // 次级容器
val warmOutline   = Color(0xFFE5DED4)
val warmInk       = Color(0xFF1B1917)   // 主文字
val clay         = Color(0xFFC2410C)   // 主色（原橙压深、降饱和）
val clayLight    = Color(0xFFFFB59B)   // 暗色模式主色
val slateTeal    = Color(0xFF3E6B7A)   // 次色
val slateTealLight = Color(0xFFA9C7D4)

val LightColorScheme = lightColorScheme(
    primary = clay, onPrimary = Color.White,
    secondary = slateTeal, onSecondary = Color.White,
    tertiary = slateTeal, onTertiary = Color.White,
    background = warmBg, onBackground = warmInk,
    surface = warmSurface, onSurface = warmInk,
    surfaceVariant = warmSurfaceLow, onSurfaceVariant = Color(0xFF5B5450),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = warmSurfaceLow,
    surfaceContainer = Color(0xFFF1ECE5),
    surfaceContainerHigh = Color(0xFFEDE7DF),
    surfaceContainerHighest = Color(0xFFE8E1D8),
    outline = warmOutline, outlineVariant = warmOutline,
    error = Color(0xFFB3261E),
)
```

暗色同步用 `#0F0F0F / #171717 / #1F1F1F / #2A2A29` 四层，主色 `clayLight`。

再加动态取色（默认**关**，保留品牌感；开关放 P4）：

```kotlin
@Composable
fun TnGComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    block: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val base = if (darkTheme) DarkTngColors else LightTngColors
    val colors =
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val scheme =
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            base.copy(
                colorScheme = scheme,
                selectorButtonColor = scheme.surfaceContainerHigh,
                textColorSecondary = scheme.onSurfaceVariant,
                toolbarBackgroundColor = scheme.surfaceContainer,
                hyperlinkColor = scheme.primary,
            )
        } else base
    // 下面的 CompositionLocalProvider / MaterialTheme 保持原样
}
```

> 注意 `TngColors` 自己有 5 个语义色（`selectorButtonColor`、`textColorSecondary`、`toolbarBackgroundColor`、`hyperlinkColor`、`goodColor`），必须和 `colorScheme` 一起改，否则会出现"卡片是新配色、按钮还是旧灰"的割裂。

### 2.4 字体：现在基本是默认 Roboto

`app/ui/src/main/java/com/samco/trackandgraph/ui/theming/CustomTypography.kt`

不引入新字体（包体 + 一致性成本），只重排字阶，让"大数字 / 小标签"的对比出来：

| 位置 | 现状 | 改为 |
|---|---|---|
| `displayMedium` | 45sp | 36sp，字重 300，`letterSpacing = (-0.5).sp` |
| `headlineLarge` | 30sp Bold | 28sp，字重 600 |
| `headlineSmall` | 20sp W500 | 18sp，W500 |
| `bodyLarge` | 15sp | 16sp，`lineHeight = 24sp` |
| `labelMedium` | 14sp | 12sp，`letterSpacing = 0.2.sp` |

### 2.5 顶栏：把灰蓝 Toolbar 并进 surface

`app/app/src/main/java/com/samco/trackandgraph/main/MainScreen.kt`

`TopAppBarDefaults.topAppBarColors(...)` 里把 `containerColor` 从 `tngColors.toolbarBackgroundColor` 改为 `MaterialTheme.colorScheme.surface`，`scrolledContainerColor` 用 `surfaceContainer`，标题用 `headlineLarge`。

### P1 验收

- [ ] 截图基线中，列表/详情/对话框三类界面颜色、圆角、间距全部更新；
- [ ] 暗色模式下所有文字对比度 ≥ 4.5:1（用 Android Studio 的 Color Contrast 检查器）；
- [ ] `./gradlew :app:assembleDebug` 通过，无未使用色值告警。

---

## 3. P2：列表卡片（2–4 天，首页观感提升最大）

### 3.1 从"两列格子"改成"单列卡片"

`app/app/src/main/java/com/samco/trackandgraph/group/GroupScreen.kt`

```kotlin
// 现状（第 634 行附近）
val columnCount = (maxWidth / minColumnWidth).toInt().coerceAtLeast(2)
internal val minColumnWidth = 180.dp     // 手机必然 2 列

// 改为：手机上 1 列，平板自适应
val columnCount = (maxWidth / minColumnWidth).toInt().coerceAtLeast(1)
internal val minColumnWidth = 400.dp
```

同时 `contentPadding` 换成新增的 `listContentPadding`，`verticalArrangement = Arrangement.spacedBy(rowSpacing)`。

> 副作用检查点：`ChildGraph` 用 `GridItemSpan(columnCount)` 占满整行，`ChildGroup` / `ChildReminder` 固定写死 `GridItemSpan(2)`——列数变成 1 后这个 2 会被裁到 1 列，**"占满整行"的语义失效**（分组/提醒项会和普通项长得一样）。统一改成 `GridItemSpan(maxLineSpan)` 显式表达"占满整行"。

### 3.2 卡片从"160dp 空盒子"改成"88dp 紧凑行"

`app/app/src/main/java/com/samco/trackandgraph/group/Tracker.kt`

现状结构（看代码就知道为什么显得空）：

- `minTrackerCardHeight = 160.dp`（第 81 行）强制拉高；
- 名称**居中**、相对时间居中在中间层（`TrackerDateTimeArea` 还强制 `height = headlineSmall.lineHeight`）；
- 底部一整个 `buttonSize` 高的按钮区，加号是右下角一个大图标 + 全卡片水波纹；
- 三个纵向区块用 `SpaceBetween` 撑开 → 中间全是空白。

改成"左信息 / 右操作"的一行：

```kotlin
internal val minTrackerCardHeight = 88.dp   // 或直接删掉 requiredHeightIn

Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = minTrackerCardHeight).padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Column(Modifier.weight(1f)) {
        Text(tracker.name, style = MaterialTheme.typography.titleMedium, maxLines = 1,
             overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 时间胶囊：浅底、12sp、圆角 999
            Surface(color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(percent = 50)) {
                Text(timeSinceLastText, Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                     style = MaterialTheme.typography.labelMedium,
                     color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (tracker.dataType == DataType.DURATION && tracker.timerStartInstant != null) {
                // 计时中：用主色胶囊替换时间
            }
        }
    }
    // 加号：48dp 圆形 tonal 按钮，点击=默认值，长按=自定义值（保留原有 hasDefaultValue 语义）
    FilledTonalIconButton(onClick = { onAdd?.invoke(tracker, tracker.hasDefaultValue) }, ...) {
        Icon(painterResource(R.drawable.ic_add_record), contentDescription = ...)
    }
}
```

保留不动的：`ic_play_timer / ic_stop_timer` 的计时按钮（放加号左边）、三个点的菜单（改成右上角 `IconButton`，或 P2 末尾改长按弹出 `ModalBottomSheet`）。

> 卡片的 `clickable` + 全卡片水波纹（`ripple(bounded = false, radius = rippleRadius)`）建议保留——这是作者在 issue #398 修过的交互，删了会被老用户骂。

### 3.3 图表卡片（`GraphStatCardView.kt`）

- `shadowElevation` 从 `cardElevation * 3` 降为 `0`，改用 `Surface(border = BorderStroke(1.dp, outlineVariant))`；
- 三点菜单按钮从卡片内左上/右上移到**标题行右侧**，和标题同一行，减少一块"按钮区"；
- 卡片内边距 `cardPadding` 用 P1 的新值（14dp）。

### 3.4 "数值 + 迷你趋势线"（可选，成本最高，建议二期）

`DisplayTracker` 目前只有 `name / timestamp / dataType / hasDefaultValue / timerStartInstant`，**没有历史点**。要画小趋势线，需要：

1. `data/` 层加一个"按 tracker 取最近 N 个点"的查询（`DataInteractor` 新方法）；
2. `GroupViewModel` 一次性批量拉取（注意列表 20+ 卡片，避免 N+1 查询）；
3. 用 `Canvas` 画 40×24dp 的迷你折线。

**判断**：这是"锦上添花"，会引进首次进入列表的额外查询与内存开销。建议 P2 先不做，等 P3 图表组件重构成可复用的小尺寸版本后，顺手接上。

### P2 验收

- [ ] 手机竖屏 1 列、横屏/平板 2 列，无 `GridItemSpan` 越界；
- [ ] 卡片高度 ≤ 96dp，同一屏能看 7 张以上卡片；
- [ ] 长按/点击/加号三个手势不冲突，计时中卡片高度不跳动；
- [ ] 截图基线更新，`groupGrid` 相关测试通过。

---

## 4. P3：图表重绘（5–10 天，观感差距最大）

先说清楚**现在已经有的能力**（别重复造）：

- 折线图已支持**双指缩放 + 拖动平移**（`lineGraphPinchAxis`、`maximumLineGraphZoom`、`pointerInput`）；
- 已有 X 轴刻度密度自适应（`selectLineGraphXTicks` / `lineGraphTimeTickCandidates`）；
- 已有统一的坐标轴绘制入口 `drawGraphAxes()`（`GraphCanvasCommon.kt:134`）。

**真正缺的三件事**：网格太重、没有面积填充、没有"点一下看数值"。

### 4.1 网格降噪（半天，全图表统一生效）

`graphGridLineAlpha = 0.25f`（`GraphStatUICommon.kt`）→ `0.08f`；`drawGraphAxes` 里只画基线和 3 条水平参考线，纵向网格全部去掉。

### 4.2 折线加面积填充（1–2 天）

`LineGraphView.kt` 目前只 `drawPath(... Stroke(width = lineWidth, cap = Round))`。改成"先填后描"：

```kotlin
val area = Path().apply {
    // 复制折线 path，再连到底部左右两点闭合
}
drawPath(
    path = area,
    brush = Brush.verticalGradient(
        colors = listOf(color.copy(alpha = 0.28f), Color.Transparent),
    ),
)
drawPath(path = line, color = color, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
```

### 4.3 点按游标（3–4 天，单点最大收益）

在 `LineGraphBodyView` 的 `pointerInput` 里加 `detectTapGestures` + `detectDragGestures`（注意与现有 pinch/pan 的手势竞争，用 `awaitEachGesture` 区分单指/双指）：

- 单指按下 → 找最近的 X 点 → 画一条 1dp 竖线 + 8dp 圆点；
- 上方浮一个 `Surface`（小圆角 + `surfaceContainerHighest`）显示数值与时间；
- 松手 1.5s 后自动淡出。

### 4.4 区间快捷切换（1–2 天）

图表卡片顶部加一排 `TextChip`（复用 `app/ui/ui/TextChip.kt`）：`1W / 1M / 3M / 1Y / All`，映射到视图已有的时间范围参数（`calculateLineGraphViewport`）。

### 4.5 柱状 / 饼图 / 直方图统一（2–3 天）

- `BarChartView.kt`：柱顶圆角 4dp，去描边（`drawStackedGraphBars` 里的 `Stroke(graphBarBorderThickness)` 只在堆叠时保留）；
- `PieChartView.kt`：扇区间隙 2dp，中心留白做 donut；
- `TimeHistogramView.kt`：柱子间距改为 `barWidth * 0.6`。

### 4.6 与 Lua 视图对齐

`LuaGraphView.kt` 和原生视图共用 `GraphCanvasCommon`，改公共层两边同时生效；但 **Lua 侧有独立的组件样式镜像**（`lua/src/tng/commonui.lua`），改了 chip / 按钮的圆角与配色，必须同步改 Lua 侧，并跑 `lua/src/tng/test/test_commonui.lua`。

### P3 验收

- [ ] 5 种图表（折线/柱状/饼图/直方图/末值）在浅色/暗色下观感一致；
- [ ] 拖动图表时主线程无掉帧（`Choreographer` 或用 `installFossBenchmark` 实测）；
- [ ] 缩放、平移、点按三种手势互不抢占；
- [ ] `GraphScreenshotTests` 全部通过（这类测试共有 87 张基线，改一个图表会连带更新）。

---

## 5. P4（可选）：结构层

1. **底部导航**：`NavigationHost.kt` 已经是 Navigation3，加 `NavigationBar` 承载 `小组 / 图表 / 设置` 三个一级页面；`DrawerMenu.kt` 保留但只作为设置入口的补充。
2. **大标题滚动**：`MainScreen.kt` 里 `TopAppBar` 改成 `LargeTopAppBar` + `exitUntilCollapsedScrollBehavior`（代码里已有 `AppBar` 封装）。
3. **外观设置**：`settings/` 下新增一节"外观"——`主题：跟随系统 / 浅色 / 深色`、`动态取色（Android 12+）`。需要 `TngSettings` + DataStore 加两个字段，并在 `MainActivity` 把值传进 `TnGComposeTheme(darkTheme, dynamicColor)`。

---

## 6. 建议的提交拆分（每个 PR < 300 行）

| # | PR 内容 | 依赖 |
|---|---|---|
| 1 | `Shape.kt` + `Spacing.kt` token 调整 | 无 |
| 2 | `TnGComposeTheme.kt` 新浅色色板 | 1 |
| 3 | `TnGComposeTheme.kt` 新暗色色板 + `dynamicColor` 参数 | 2 |
| 4 | `CustomTypography.kt` 字阶 | 无 |
| 5 | `MainScreen.kt` 顶栏并入 surface | 2 |
| 6 | `GroupScreen.kt` 单列 + `GridItemSpan(maxLineSpan)` 修复 | 1 |
| 7 | `Tracker.kt` 紧凑行 + 时间胶囊 | 6 |
| 8 | `GraphStatCardView.kt` 描边卡片 + 菜单右移 | 1 |
| 9 | `GraphStatUICommon.kt` 网格降噪 | 无 |
| 10 | `LineGraphView.kt` 面积填充 | 9 |
| 11 | `LineGraphView.kt` 点按游标 | 10 |
| 12 | 区间 chip + 图表卡片头部 | 11 |

前 5 个 PR 加起来就是"换皮"，1 天能出效果，也最容易被上游接受（作者在 issue #245 里一次性合掉了对方整批 UX 小 PR）。

---

## 7. 风险登记册

| 风险 | 说明 | 应对 |
|---|---|---|
| 截图基线雪崩 | 改主题后 87 张基线全红 | 单独一个 PR 只跑 `make playstore-screenshots-english` 更新基线，别和逻辑改动混在一起 |
| Lua 样式镜像 | `commonui.lua` 镜像了 chip/按钮样式，有断言测试 | 改控件尺寸/圆角时同步改 Lua 侧并跑 `test_commonui.lua` |
| 语义色割裂 | `TngColors` 有 5 个自定义色，82 个文件引用 `MaterialTheme` | 改配色必须同时改 `TngColors.copy(...)` 的 5 个字段 |
| 手势冲突 | 图表已有 pinch/pan，加游标可能与拖动打架 | 单指=游标，双指=缩放；用 `awaitEachGesture` 判定 |
| 列表性能 | 作者的核心底线（老机器也流畅） | 卡片内不放图片、不做每帧动画；用 `installFossBenchmark` 实测 |
| i18n | 全 App 多语言，新增文案要加 `strings.xml` | 只改 `values/strings.xml`，不要动 `values-xx`（Kotlin 侧用 `stringResource`） |
| GPL 合规 | 分发必须开源 + 改名换图标 | fork 后改 `app_name`、图标、`applicationId`（如 `com.xxx.tngcustom`），保留 LICENSE 与版权头 |

---

## 8. 时间线建议

| 周 | 交付 |
|---|---|
| 第 1 周前半 | P0 + P1（换皮完成，肉眼可见变化） |
| 第 1 周后半 | P2 单列 + 紧凑卡片 |
| 第 2–3 周 | P3 网格降噪 + 面积填充 + 游标 |
| 第 3 周末 | 区间切换 + 图表统一，出第一版自用 APK |
| 第 4 周（可选） | P4 底部导航 + 外观设置 |

**最省力的路线**：只做 P1 + P2 的 6.1（单列）和 6.2（紧凑行），3 天就能让 App 从"2019 年工具"变成"2024 年质感"，剩下的按兴趣推进。
