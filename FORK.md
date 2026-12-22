# Fork 项目说明（本地工作约定）

> 上游项目：`https://github.com/SamAmco/track-and-graph`
> 许可证：GPL-3.0（或更新版本）。自用修改不受限制；对外分发修改版必须公开源码、保留许可证与版权声明，并更换应用名称与图标。
> 本文件是本项目自己的协作文档，与上游 `README.md` 分开，减少后续合并上游代码时的冲突。

## 1. 分支与远端约定

| 名称 | 用途 |
|---|---|
| `main` | 本项目的长期主开发分支（GitHub 默认分支） |
| `master` | 导入时的上游快照，保持不动，便于对比 |
| `upstream` | 指向 SamAmco/track-and-graph 的只读远端（推送地址已禁用，防止误推上游） |
| `origin` | `https://github.com/malanxia/track-and-graph.git`（已配置并跟踪） |

当前导入基线：

- 上游提交：`493a17e17024f77c070a506b30977e397501f96a`
- 提交日期：`2026-12-12`
- 完整历史：2,613 个提交、159 个 tag（已本地完整保存）

## 2. GitHub 远端状态（已完成）

已 Fork 至：`https://github.com/malanxia/track-and-graph`
已推送本地 `main` 分支，并将远端默认分支设为 `main`（原版 `master` 分支保留不动）。

> 注意：这台 Mac 的终端直连 GitHub 时连接会被重置，而 macOS 系统代理为 `127.0.0.1:6864`。仓库本地已配置 `http.proxy=http://127.0.0.1:6864` 和 `http.version=HTTP/1.1`，因此 `git fetch origin` / `git push` 可正常执行。若更换网络环境导致代理端口变化，需要同步调整本地 `http.proxy`。

## 3. 日常开发流程

```bash
# 1. 同步上游最新代码到 upstream/master
git fetch upstream

# 2. 把上游更新合并进我们的 main（先确保工作区干净）
git checkout main
git merge upstream/master

# 3. 每个功能/视觉阶段单独开短分支，完成后合回 main
git checkout -b ui/p1-theme-tokens
# ... 修改并验证 ...
git add <改动的文件>
git commit -m "ui: update theme tokens and color scheme"
git checkout main
git merge --no-ff ui/p1-theme-tokens
git push origin main
```

原则：

- 不改 `data/schemas` 数据库结构，保持与官方版备份互通；如果确实要改，必须同步升级备份兼容策略。
- 遵守根目录 `AGENTS.md`：不改 `runbooks/`、不改 `docs/docs/lua/developer-guide/`，不批量生成非英文翻译。
- 涉及 UI 控件圆角/尺寸/颜色时，同步检查 Lua 镜像组件 `lua/src/tng/commonui.lua` 及对应断言测试。
- 主题或布局变动后更新截图测试基线，并单独提交，方便 review。

## 4. 本机环境现状与构建准备

当前 Mac mini 状态：

- 已安装 Git（Apple Git 2.50.1）。
- **尚未安装可用的 Java 运行时**：`/usr/libexec/java_home -V` 提示找不到 Java Runtime。
- **尚未检测到 Android Studio 与 Android SDK**：`/Applications/Android Studio.app` 与 `~/Library/Android/sdk` 均不存在。
- 项目要求 Gradle Daemon 使用 **JDK 21（JETBRAINS）**，见 `app/gradle/gradle-daemon-jvm.properties`。

首次准备编译时：

1. 安装支持 AGP 9.3 / Kotlin 2.4.10 的新版 Android Studio。
2. 在 Android Studio 的 SDK Manager 中安装项目所需 Android SDK Platform 与 Build-Tools。
3. 确认 JDK 21 可用后执行：

```bash
cd /Users/malanxia/project/track-and-graph/app
./gradlew assembleDebug
```

## 5. 设计文档位置

- 改造总方案（含分阶段任务、代码位置、风险与验收清单）：`docs/ui-redesign/PLAN.md`
- 原版界面参考与 AI 概念图：`docs/ui-redesign/`
