# Web 运行与构建

## 构建后的本地预览

启动后端，再在 `frontend/` 执行以下命令。浏览器仍使用 [本地 Web 地址](http://127.0.0.1:3000)。开发服务和预览服务共用端口，切换前先停止原前端进程。

```text
npm ci
npm run build
npm run preview
```

前端构建产物位于 `frontend/dist/`。发布到 Web 服务器时，静态文件与 `/api` 使用同一来源。将 `/api/*` 转发给后端，其余页面路由回退到 `index.html`。后端可在 `backend/` 执行 `sh ./mvnw clean verify`（Windows 为 `.\mvnw.cmd clean verify`）生成可执行 JAR，再用 `java -jar target/sentinel-backend-0.0.1-SNAPSHOT.jar` 运行。

## 设置

| 变量 | 默认值与用途 |
| --- | --- |
| `SERVER_PORT` | 后端端口默认 `8080`。 |
| `SERVER_ADDRESS` | 后端监听地址默认 `127.0.0.1`。 |
| `SENTINEL_DATA_PATH` | H2 数据库文件名，不含扩展名，默认 `./.local/sentinel`，相对于后端启动目录。 |
| `SENTINEL_TOKEN_SECRET` | 至少 32 字节的随机签名密钥。H2 模式留空时进程会生成临时密钥，后端重启后需重新登录。 |
| `SENTINEL_API_TARGET` | Vite 的后端代理地址，默认 `http://127.0.0.1:8080`。 |
| `VITE_ENABLE_ADMIN_DEMO` | 设为 `true` 后，在 Vite 开发模式登录可打开“后台演示”。用户、课程、反馈和消息都是独立的表单样例。 |

前四项设为后端进程的环境变量。前端变量可写入 `frontend/.env.local`，格式见 [前端配置样例](../frontend/.env.example)。更改后重启对应服务。

## 可选 MySQL

先用 MySQL 8 创建一个 UTF-8 数据库和专用账户，再向后端进程设置如下变量。表由 Hibernate 创建或更新。连接原有数据库前请先备份。旧版明文密码会在 MySQL 模式首次启动时转换为哈希，旧版演示分析记录在历史页面会标注来源。

```text
SPRING_PROFILES_ACTIVE=mysql
SENTINEL_DB_URL=jdbc:mysql://127.0.0.1:3306/sentinel_security?serverTimezone=Asia/Shanghai
SENTINEL_DB_USER=<数据库专用账号>
SENTINEL_DB_PASSWORD=<本地数据库密码>
SENTINEL_TOKEN_SECRET=<至少 32 字节的随机密钥>
```

## 本地排查

- 登录或注册提示连接失败时，先检查 `/api/health` 能否访问，再核对后端端口与 `SENTINEL_API_TARGET` 是否一致。
- npm 报 Node 版本不兼容时，先检查终端中的 `node -v`。旧版 Node 即使装在同一台电脑，也可能在 PATH 中排在前面。
- Windows 找不到 `powershell` 时，可在当前终端把 `$env:SystemRoot\System32\WindowsPowerShell\v1.0` 加回 PATH。
- 本地 H2 默认每个数据库只由一个进程打开。运行第二个实例时，应指定不同的数据文件和服务端口。
