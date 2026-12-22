# Fork 项目说明（本地工作约定）

> 上游项目：`https://github.com/SamAmco/track-and-graph`
> 许可证：GPL-3.0（或更新版本）。自用修改不受限制；对外分发修改版必须公开源码、保留许可证与版权声明，并更换应用名称与图标。
> 本文件是本项目自己的协作文档，与上游 `README.md` 分开，减少后续合并上游代码时的冲突。

## 1. 分支与远端约定

| 名称 | 用途 |
|---|---|
| `main` | 本项目的长期主开发分支（后续推送到你自己的 GitHub） |
| `master` | 导入时的上游快照，保持不动，便于对比 |
| `upstream` | 指向 SamAmco/track-and-graph 的只读远端（推送地址已禁用，防止误推上游） |
| `origin` | 预留给你的 GitHub 仓库（拿到仓库地址后再添加） |

当前导入基线：

- 上游提交：`493a17e17024f77c070a506b30977e397501f96a`
- 提交日期：`2026-12-12`
- 完整历史：2,613 个提交、159 个 tag（已本地完整保存）

## 2. 将来上传到 GitHub 的步骤

推荐方式：先在 GitHub 网页点原仓库右上角的 **Fork**，这样仓库页会保留“forked from SamAmco/track-and-graph”的关系，方便日后同步上游或向原作者提 PR。

假设你 Fork 后的仓库地址是 `https://github.com/<你的GitHub用户名>/track-and-graph.git`，在本目录执行：

```bash
cd /Users/malanxia/project/track-and-graph
git remote add origin https://github.com/<你的GitHub用户名>/track-and-graph.git
git push -u origin main
```

然后在 GitHub 仓库 `Settings → General → Default branch` 把默认分支改为 `main`。

如果你更喜欢在 GitHub 新建一个**完全空白**的仓库（不要勾选生成 README / .gitignore / LICENSE），上面的 `git push -u origin main` 同样适用。

> 注意：Mac 本机直连 GitHub 的 git 传输曾出现过连接重置。如果推送失败，先检查代理/VPN 的网络规则，或改在云主机上克隆后再推。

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
