# Track & Graph UI / 交互改造方案（已确认执行版）

> 基线：上游 `SamAmco/track-and-graph` `master`（`493a17e1`，`versionName = 11.0.0-SNAPSHOT3`，Kotlin 2.4.10 / AGP 9.3.1 / Gradle 9.5，全 Compose + Material3 + Navigation3）。
> 许可与隔离：GPL-3.0；自用或公开发布修改版均须继续开源。调试包使用 `applicationId = com.samco.trackandgraph.debug`（`:app:assembleFossDebug`），可与官方版并排安装、互不覆盖数据。
> 用户已于 2026-12-23 对下列全部关键决策回复“全部同意”。

## 已确认的 4 项决策

1. **默认视觉风格**：暖纸感底色（`#FAF7F3`）+ 纯白卡片（`#FFFFFF`）+ 陶土主色（`#C2410C`）+ 低饱和青灰次色（`#5E7A7A`）；同时支持配色切换（**暖陶土默认 / 经典蓝橙 / 跟随壁纸 Material You（Android 12+）**）与浅色 / 深色 / 跟随系统模式。
2. **首页与录入交互**：
   - 手机端默认**单列紧凑追踪卡**（靠内边距与内容行自然形成约 88–96dp 高度，不写死高度），可切回**双列经典视图**。
   - **点卡片正文** → 现有详情/历史；**点 `+` / 主操作按钮** → 有默认值一键记默认值（`hasDefaultValue`），无默认值打开录入框；**长按 `+`** → 始终打开完整录入框；计时类保留播放/停止，三点菜单保留原回调契约。
   - 录入弹窗**保留 `Dialog` 容器不换 `ModalBottomSheet`**，重排内部视觉：大数值输入区、建议值胶囊、标签/备注折叠区（已有内容或锁定开启时默认展开）、底部“左取消 + 右实心添加”。
3. **底部导航**：本轮**不做底部导航**（不动 Navigation3 返回栈、DeepLink 和抽屉结构）；外观设置入口（配色 / 深浅色 / 单列双列）先做在抽屉内，若余量充足再做独立外观页。
4. **中文翻译授权**：仅手写新增界面文案的英文（`values/strings.xml`）与简体中文（`values-b+zh+Hans/strings.xml`），其余 40+ 语言不动；**不运行付费翻译脚本**；不触碰 `runbooks/` 与 `docs/docs/lua/developer-guide/`。

## 执行结果汇总（2026-12-23）

- `main` 保持在 `6f45bd87` 未动；三个里程碑分别在独立分支完成并推送 `origin`。
- M1 分支 `ui/redesign-m1-theme`（提交 `b5257f2c`）：暖陶土配色、经典蓝橙与 Material You 可切换、圆角 `12/20/28` 与细描边、字阶与顶栏/分隔线调整、抽屉“外观与布局”弹窗（配色 + 单列/双列偏好持久化）。
- M2 分支 `ui/redesign-m2-cards-input`（提交 `cf874343`）：默认单列紧凑追踪卡（可切回双列经典视图，实测卡片高度约 91dp 不写死高度）、右侧圆形陶土 `+` 与圆形计时钮、录入弹窗大数值输入与标签/备注折叠展开逻辑、左“取消”右实心“添加”页脚。
- M3 分支 `ui/redesign-m3-graphs`：网格透明度 `0.25 → 0.09` 且仅保留横向淡网格，底部细基线 + X 短刻度，`onSurfaceVariant` 轴标签；折线 `2.5dp` 圆角连接并在线下绘制纵向渐变面积；全屏折线图顶部新增 7天/1个月/3个月/1年/全部 五枚区间胶囊（手动拖拽/捏合取消选中态，不重置 Y 视口）；长按折线唤起振动反馈、虚线游标、最近数据点高亮与数值/时间气泡。76 张图表截图基线已核对并有意更新，商店基线保持原样未改。
- Hotfix 1（真机反馈修复）：恢复经典双列卡片流式菜单行（修复标题顶格/与菜单重叠/文字与时间标签未居中，标题与时间恢复原版字号居中），经典卡有默认值 `+` 恢复蓝色；新增 `ColorContrast.kt` 对比度兜底（经典配色 `error == errorContainer`、`onError` 撞色时自动选黑/白前景），修复单列紧凑下运行中计时按钮图标隐形、深色经典下运行胶囊与实心添加按钮文字对比度不足，紧凑胶囊补细描边。新增 `ColorContrastTest` 单测，图表基线未改动。

## 视觉方向参考

仓库内现状截图：

- `current-group-screen.png`：原版两列卡片
- `current-line-chart.png`：原版折线图

概念方向稿（仅用于把握气质，实际以 Compose 截图测试和真机渲染为准）：

- `concept-home.png`：暖色单列卡片
- `concept-detail.png`：深色折线与仪表盘感

## 阶段与分支规划

`main` 始终保持不动，留给用户验收后再合并。各阶段在独立短分支推进，后一阶段在前一阶段分支基础上叠加，每个阶段都生成可安装 APK 并推送 `origin`。

| 阶段 | 分支 | 核心内容 | 验收产物 |
|---|---|---|---|
| M0 | 本地环境 | 安装项目指定 JBR 21（`gradle-daemon-jvm.properties` 指纹）+ Android SDK 37，配好 Gradle 代理与 `local.properties` | 原版 `fossDebug` 编译通过、原版截图基线备份 |
| M1 | `ui/redesign-m1-theme` | 配色体系（暖陶土 / 经典 / Material You）、大圆角（`12/20/28`）、轻描边去厚阴影、字阶重排、顶栏并入页面背景、抽屉分隔弱化；抽屉加入“外观与布局”设置 | M1 APK、主题 Preview / 截图对比、单测 |
| M2 | `ui/redesign-m2-cards-input` | 首页默认单列（可切双列，`GridItemSpan(maxLineSpan)` 修正子分组/图表占满整行）、紧凑横向追踪卡、点 `+`/长按 `+` 交互、录入弹窗视觉重排与折叠标签备注、建议值胶囊化 | M2 APK、卡片与弹窗 Preview 截图、录入相关单测 |
| M3 | `ui/redesign-m3-graphs` | 网格降噪（透明度 0.25 → 0.08、弱化纵向网格）、折线加粗圆角 + 线下渐变面积填充；保留初始 Y 边界、缩放平移不重分配 Y 刻度、450ms 淡入；全屏时间序列区间快捷切换（7天/1月/3月/1年/全部）与长按游标/查看数值交互增强 | M3 APK、图表截图基线核对与有意更新、图表单测 |
| 收尾 | 汇总验收 | 单元测试、图表 screenshot 验证、最终 `fossDebug` APK、改前/改后对比图与中文验收说明 | 交付目录 + GitHub 分支列表 |

## 仓库规则与代码契约红线

- 先查 `docs/knowledge-base/index.yaml`；改字符串前读 `localization.md`；改卡片/图表/弹窗前分别遵守 `card-composables.md`、`graph-rendering.md`、`dialogs.md`、`compose-ui-patterns.md`。
- `Tracker` 卡片 API 保持兼容：`onClick`、`contextMenuCallbacks`（`null` 不渲染菜单；非 `null` 传全量回调，不拿空 lambda 占位）、`onAdd` / `onPlayTimer` / `onStopTimer` 顶层参数。若搜索页依赖空位占位保证高度对齐，同步检查 `SearchScreen.kt`。
- `AddDataPointsDialog` 继续挂在 `GroupScreen` 外层（搜索切换分支之外），`AddDataPointsViewModel` 继续由 `hiltViewModel` 获取，防止开关搜索销毁弹窗状态。
- 弹窗页脚底部间距沿用 `halfDialogInputSpacing`；输入框焦点仅在建议值异步加载完成（final）后请求；持久化完成前不提前 dismiss。
- 列表态图表保持**静态不可交互**（避免抢走垂直滚动）；交互只放在全屏图表页。图表不使用 `detectTransformGestures`（避免吞掉垂直滚动），沿用手势分离方案。
- 原生与 Lua 共用视觉契约（`commonui.lua` 对应 `SelectorButton` / `TextChip` / `AddBarButton` / `ColorSpinner`）：如改这些镜像控件的形状/尺寸/颜色常量，同步更新 `lua/src/tng/commonui.lua` 和 `lua/src/tng/test/test_commonui.lua`。
- 不硬编码孤立尺寸或仅为对齐添加固定高度；使用 `app/ui` 的命名间距/尺寸 token。新增纯 UI 组件遵循 ViewModel-binding / Pure-UI / Preview 三层结构，Preview 使用固定 `ZoneOffset.UTC`。
