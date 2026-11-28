# 灵智安防

灵智安防是一个反诈学习与风险筛查项目。Web 端提供账户、文本筛查、分析历史、PDF 报告及分类学习。Android 端保留原型源码和资源。

## 快速运行 Web

需要 **JDK 17 或 21**、**Node.js 22.13+ 或 24+**。首次启动需要联网下载依赖。本地默认使用 H2 文件数据库，数据保存在 `backend/.local/`。请在仓库根目录打开两个终端。

**终端一 · 后端**

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

macOS 和 Linux 使用 `sh ./mvnw spring-boot:run`。Windows 要求 `JAVA_HOME` 或 `java` 可用，并能从命令行调用 Windows PowerShell。后端就绪后，健康检查的响应状态为 `UP`。 [健康检查](http://127.0.0.1:8080/api/health)

**终端二 · 前端**

```powershell
cd frontend
npm ci
npm run dev
```

打开 [灵智安防本地 Web](http://127.0.0.1:3000)，自行注册账号后登录。密码至少 8 位并包含英文字母和数字。可在“风险识别”输入以下合成样例，完成后前往“建议反馈”预览或下载 PDF。

> 请将资金转入安全账户，并提供短信验证码。

保持服务运行时，在仓库根目录执行 `node scripts/verify-web.mjs http://127.0.0.1:3000` 可以复核主要接口。该脚本会创建独立的测试账号和记录。结束后在两个终端分别按 Ctrl+C。

## 功能范围

| 功能 | 当前实现 |
| --- | --- |
| 账户与资料 | 注册、登录、资料及头像编辑。登录令牌存在当前标签页的会话存储中。 |
| 风险筛查 | 对粘贴文本和 UTF-8 TXT 的前 20,000 个字符应用关键词规则。音频、图片、视频、PDF 和 Word 仅登记文件元数据。 |
| 历史与 PDF | 已完成任务保存在数据库，可查看历史、分析建议并生成中文 PDF。 |
| 课程 | 七类反诈课程卡片可查看、收藏和标为已读。收藏和已读记录按用户保存在当前浏览器。 |
| 监护人 | 保存本账户的脱敏联系人信息。确认关系、跨账户共享和发送通知留待接入。 |
| 管理后台 | 可选的界面演示，使用预设样例。开启方法见 [Web 配置](docs/web.md)。 |

## 仓库结构

```text
frontend/    Vue 3 页面、静态资源和 npm 锁文件
backend/     Spring Boot API、Maven Wrapper 和数据库配置
android/     Android 原型、Gradle Wrapper 和构建说明
docs/        Web 运行配置与使用说明
scripts/     Web 接口验收脚本
.github/     GitHub Actions Web 构建与接口检查
```

- [Web 构建、配置与常见问题](docs/web.md)
- [Android 项目说明](android/README.md)
- [安全与数据说明](SECURITY.md)
- [素材与第三方组件说明](NOTICE.md)
