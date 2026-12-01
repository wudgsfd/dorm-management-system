# READMEuse —— 给执行 AI 的新机器部署手册

> 本文件用途：在一台**全新的、没有任何开发环境的 Windows 电脑**上，把本项目（学生宿舍管理系统）从零配置到可以登录运行。把本文件连同项目代码一起交给大模型（或人工照做）即可。
>
> **给执行 AI 的指令**：你是这台机器的环境配置与部署工程师。请严格按本手册顺序执行，每完成一步先验证通过再进入下一步；不要修改业务代码，除非本手册明确允许。若缺少工具就先安装，若命令失败先查「常见问题」再重试；全部完成后，按「验收清单」逐项验证并向我汇报结果（后端/前端地址、登录账号、是否有报错）。

---

## 1. 项目基本信息

### 1.1 这是什么

前后端分层开发、单体可打包部署的学生宿舍管理系统：

- 后端：Spring Boot 提供 REST 接口；
- 前端：Vue 3 + Vite，开发时独立跑在 5173 端口并代理后端；打包后可并入后端 static 打成一个 jar。

### 1.2 技术栈与版本（必须严格对齐）

| 类别 | 技术 | 版本/要求 |
| --- | --- | --- |
| 后端 JDK | Temurin OpenJDK | **1.8（JDK 8）**，禁止用 JDK 17/21 编译本项目 |
| 后端框架 | Spring Boot | 2.7.18 |
| 构建工具 | Maven | 3.9.x |
| ORM | MyBatis-Plus | 3.5.3.2 |
| 数据库 | MySQL | 8.0.x（本机用过 8.0.28） |
| 数据库驱动 | mysql-connector-java | 8.0.33（pom 已锁定） |
| 鉴权 | Spring Security + jjwt | jjwt 0.9.1 |
| 前端运行时 | Node.js | 22 LTS（自带 npm 10） |
| 前端框架 | Vue 3 + Vue Router 4 + Pinia | 3.4 / 4.4 / 2.1 |
| UI | Element Plus | 2.7.x |
| HTTP | Axios | 1.7.x |
| 图表 | ECharts | 5.5.x（按需引入） |
| 前端构建 | Vite | 5.3.x |

### 1.3 目录结构（先确认项目根目录）

在磁盘上找到同时满足下面三点的目录，那就是项目根目录（下文记为 `$ROOT`）：

- 含 `dorm-server/pom.xml`
- 含 `dorm-web/package.json`
- 含 `db/dorm.sql`、`db/seed-data.sql`、`db/seed-users.sql`、`db/seed-bulk.sql`

典型布局：

```
$ROOT/
├── db/
│   ├── dorm.sql            # 建库建表 + 基础字典 + admin/manager1 账号
│   ├── seed-data.sql       # 演示业务数据（学生/住宿/报修/费用等）
│   ├── seed-users.sql      # 辅导员 + 学生演示账号
│   └── seed-bulk.sql       # 百人批量演示数据（脚本生成）
├── dorm-server/            # 后端工程
├── dorm-web/               # 前端工程
└── scripts/                # 本机 MySQL 启停脚本（绿色版专用，新机器可不使用）
```

> 若项目被放在其他路径，后续命令中的路径一律按实际 `$ROOT` 替换，不要死套 `D:\demo\dorm-management`。

### 1.4 端口与数据库约定

| 项 | 值 |
| --- | --- |
| 后端端口 | `8080` |
| 前端开发端口 | `5173`（`/api` 代理到 `http://localhost:8080`） |
| 数据库名 | `dorm` |
| 数据库端口 | `3306` |
| 数据库默认账号 | `root` / `root`（可通过环境变量覆盖，见 2.4） |
| 连接串要点 | `useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true`，字符集 `utf8mb4` |

### 1.5 演示账号（密码均为 `123456`）

| 账号 | 角色 | 说明 |
| --- | --- | --- |
| `admin` | ADMIN 管理员 | 全部模块与最高权限（含删除） |
| `manager1` | MANAGER 宿管员 | 楼栋/房间/床位/住宿/报修/查寝/卫生/访客/费用/公告，可办理入住退宿、派单完工 |
| `counselor` | COUNSELOR 辅导员 | 学生档案、住宿记录、查寝记录、违纪记录、公告 |
| `20230101` | STUDENT 学生 | 个人工作台、我的宿舍、我的报修、我的费用、公告（仅本人数据） |
| `20230102` / `20230201` / `20230202` | STUDENT 学生 | 其余演示学生 |

---

## 2. 环境准备（新电脑从零开始）

### 2.1 安装基础软件

在 Windows 10/11 上安装以下软件，路径不要含中文和空格：

1. **JDK 8**：Adoptium Temurin 1.8 Windows x64 MSI，安装时勾选自动设置 `JAVA_HOME`。
2. **Maven 3.9.x**：下载 `bin.zip` 解压到固定目录（如 `D:\tools\apache-maven-3.9.9`）。
3. **Node.js 22 LTS**：官网 Windows 安装包，一路下一步（自带 npm）。
4. **MySQL 8.0.x**：安装 MySQL Server，端口保持 `3306`，root 密码设为 `root`，服务设为开机自启。
5. （可选）VSCode 及 Java Extension Pack、Spring Boot Tools、Lombok、Vue - Official、MySQL Client 扩展。

### 2.2 配置 Windows 环境变量

1. 右键「此电脑 → 属性 → 高级系统设置 → 环境变量」。
2. 新建系统变量 `JAVA_HOME`，值为 JDK 8 安装目录（不含 `bin`），例如：
   `C:\Program Files\Eclipse Adoptium\jdk-8.0.xxx-hotspot`
3. 新建系统变量 `MAVEN_HOME`，值为 Maven 解压目录，例如：
   `D:\tools\apache-maven-3.9.9`
4. 在系统变量 `Path` 中确保包含：
   - `%JAVA_HOME%\bin`
   - `%MAVEN_HOME%\bin`
   - Node.js 安装目录与其 `npm` 目录
   - MySQL 的 `bin` 目录（以便直接使用 `mysql` 命令）
5. **所有环境变量改完后，关闭并重新打开 PowerShell** 再验证。

### 2.3 打开 PowerShell 逐项验证安装

逐条执行，每条都要打印出版本号；出现"不是内部或外部命令/找不到命令"先回到 2.2 检查环境变量并重开终端：

```powershell
java -version          # 必须显示 1.8.0_xxx
mvn -v                 # 显示 Apache Maven 3.9.x，且 Java version 为 1.8.0_xxx
node -v                # v22.x.x
npm -v                 # 10.x.x
mysql -V               # mysql 8.0.x
```

### 2.4 数据库连接配置（默认即可，不一致时用环境变量覆盖）

后端 `application.yml` 已使用环境变量占位并带默认值，一般无需改文件：

| 环境变量 | 作用 | 默认值 |
| --- | --- | --- |
| `DORM_DB_HOST` | 数据库主机 | `localhost` |
| `DORM_DB_PORT` | 数据库端口 | `3306` |
| `DORM_DB_USERNAME` | 数据库账号 | `root` |
| `DORM_DB_PASSWORD` | 数据库密码 | `root` |
| `DORM_JWT_SECRET` | JWT 签名密钥 | 内置演示密钥（生产环境必须更换） |

如果本机 MySQL root 密码不是 `root`，在启动后端前设置：

```powershell
$env:DORM_DB_PASSWORD='你的MySQL密码'
```

---

## 3. 初始化数据库

### 3.1 确认 MySQL 服务已运行

PowerShell 检查 3306 端口是否监听：

```powershell
Test-NetConnection localhost -Port 3306
```

若不通，先在「服务」中启动 MySQL 服务，或用本机提供的 `scripts/start-mysql.ps1`（仅当 MySQL 是绿色版且脚本路径匹配时使用）。

### 3.2 按顺序导入四个 SQL 脚本

> `dorm.sql` 内部已 `CREATE DATABASE dorm` 并 `USE dorm`；四个脚本**必须按下面顺序**执行，后面的脚本依赖前面的表和数据。

把下面命令中的 `$ROOT` 换成实际项目根目录：

```powershell
mysql -u root -proot --default-character-set=utf8mb4 -e "source $ROOT/db/dorm.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source $ROOT/db/seed-data.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source $ROOT/db/seed-users.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source $ROOT/db/seed-bulk.sql"
```

Windows PowerShell 中若 `$ROOT` 未展开，可直接写绝对路径，例如：

```powershell
mysql -u root -proot --default-character-set=utf8mb4 -e "source D:/demo/dorm-management/db/dorm.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source D:/demo/dorm-management/db/seed-data.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source D:/demo/dorm-management/db/seed-users.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source D:/demo/dorm-management/db/seed-bulk.sql"
```

> `seed-bulk.sql` 为百人批量演示数据（新增 86 名学生，连同基础数据共 100 名）及配套房间、床位、住宿、查寝、违纪、报修、费用、访客、卫生记录；由 `scripts/generate-seed-bulk.mjs` 确定性生成，**只应在重建库时一次性导入**，重复执行会触发唯一键冲突。

### 3.3 验证数据已导入

登录 MySQL 抽查账号与关键表：

```powershell
mysql -u root -proot -e "USE dorm; SELECT username, real_name, role_code FROM sys_user;"
mysql -u root -proot -e "USE dorm; SELECT COUNT(*) AS student_total FROM student;"
```

应能看到 `admin`、`manager1`、`counselor` 和学生账号，密码哈希已由脚本写入（明文密码均为 `123456`）；`student_total` 应为 **100**。

---

## 4. 启动后端

### 4.1 设置 JDK8 并编译（每个新开的后端终端都要先设）

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-8.0.xxx-hotspot'   # 改成本机 JDK8 实际目录
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cd $ROOT\dorm-server
mvn -B clean compile -DskipTests
```

编译 `BUILD SUCCESS` 后再启动：

```powershell
mvn spring-boot:run
```

启动成功标志：日志出现 `Started DormApplication`，Tomcat 监听 `8080`。后端接口根地址：http://localhost:8080

> 首次运行 Maven 会下载依赖，耗时较长属正常现象；若仓库下载失败，检查网络或配置国内 Maven 镜像后重试。

### 4.2 验证后端可登录（不打开浏览器也可先测接口）

```powershell
$body = @{ username='admin'; password='123456' } | ConvertTo-Json
$resp = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/auth/login' -ContentType 'application/json' -Body $body
$resp.code          # 应为 200
$resp.data.token    # 应返回非空 JWT
```

---

## 5. 启动前端（开发模式）

**另开一个 PowerShell 窗口**（不要占用后端窗口）：

```powershell
cd $ROOT\dorm-web
npm.cmd install          # 首次运行先安装依赖
npm.cmd run dev
```

前端开发地址：http://localhost:5173 ，`/api` 已通过 Vite 代理转发到 `http://localhost:8080`。

> Windows PowerShell 下一律使用 `npm.cmd`，不要直接敲 `npm`，否则可能被执行策略拦截（提示禁止运行 `.ps1`）。如需放开策略，可执行：
> `Set-ExecutionPolicy RemoteSigned -Scope CurrentUser -Force`

---

## 6. 可选：打成单体 jar（部署/演示用，不分前后端窗口）

```powershell
# 1) 打包前端，产物自动复制到后端 static 目录
cd $ROOT\dorm-web
npm.cmd run build:app

# 2) 打包后端单体 jar
cd $ROOT\dorm-server
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-8.0.xxx-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn clean package -DskipTests

# 3) 运行 jar
java -jar target\dorm-server.jar
```

运行后浏览器直接访问 http://localhost:8080 即可，无需再启动前端开发服务。

---

## 7. 验收清单（全部通过才算部署完成）

执行 AI 完成后，逐项核对并汇报：

1. **环境版本正确**：`java -version` 为 1.8；`mvn -v` 使用的 Java 为 1.8；`node -v` 为 22.x；`mysql -V` 为 8.0.x。
2. **数据库可连**：`sys_user` 表含 admin/manager1/counselor 及学生账号。
3. **后端启动**：8080 端口监听，`/api/auth/login` 用 `admin/123456` 返回 `code=200` 且有 token。
4. **前端可打开**：浏览器访问 http://localhost:5173（开发模式）或 http://localhost:8080（单体模式）出现登录页，登录页**不预置、不展示演示账号提示**。
5. **四角色登录正常**：
   - `admin/123456`：进入全局工作台，能看到统计卡片与图表（床位状态、楼栋入住、报修类型、近 7 天趋势），左侧为全部管理菜单。
   - `manager1/123456`：可访问宿管相关模块。
   - `counselor/123456`：可访问辅导员相关模块。
   - `20230101/123456`：进入学生个人版工作台，只显示本人宿舍/报修/费用/违纪/查寝，左侧仅「工作台、我的宿舍、我的报修、我的费用」。
6. **权限拦截有效**：学生账号直接调用主数据新增/编辑接口应返回 HTTP 403；学生浏览器直接访问主数据路由会被守卫重定向回个人工作台。
7. **无前端报错**：浏览器控制台无红色报错（favicon 404 可忽略）；图表 canvas 正常渲染。
8. **汇报内容**：后端地址、前端地址、数据库状态、四个角色登录是否通过、遗留问题。

---

## 8. 常见问题与处理

| 现象 | 原因与处理 |
| --- | --- |
| `java -version` 是 17/21，不是 1.8 | 机器装了多个 JDK；检查 `JAVA_HOME` 与 `Path` 顺序，把 JDK8 的 `bin` 排到前面，重开终端。 |
| `mvn` 报"无效的目标发行版: 1.8" | Maven 使用的 JDK 不是 8，按上一条修正 `JAVA_HOME`。 |
| `mysql` 命令找不到 | 把 MySQL 安装目录下的 `bin` 加入 `Path`，重开终端；或使用 MySQL 完整路径调用。 |
| 后端数据库连接失败/密码错误 | 确认 MySQL 已启动、端口 3306 通；root 密码不是 `root` 时设置 `$env:DORM_DB_PASSWORD`。 |
| 前端接口 401/403 | 先重新登录；页面残留旧登录态时清除浏览器 localStorage（或用无痕窗口）再进。 |
| 前端代理 502/接口连不上 | 后端 8080 未启动；先把后端跑起来，再启前端。 |
| `npm` 脚本报 `.ps1` 被执行策略禁止 | 改用 `npm.cmd`；或执行 `Set-ExecutionPolicy RemoteSigned -Scope CurrentUser -Force`。 |
| 8080 / 5173 / 3306 端口被占用 | 先定位并关闭占用程序，或在对应配置中调整端口（前端改 `vite.config.js`，后端改 `application.yml` 的 `server.port`）。 |
| 刷新 `/login`、`/dashboard` 等页面出现 403/404 | 单体打包场景由后端 SPA 转发控制器兜底到 `index.html`；若仍异常，确认后端已用最新代码重新 `mvn clean package`。 |
| 打包后前端样式/图表 403 | 确认 `npm.cmd run build:app` 已把产物复制到后端 static，且重新执行了 `mvn clean package`。 |

---

## 9. 不要做的事

- 不要用 JDK 17/21 编译或运行后端。
- 不要改动 `application.yml` 里的业务配置来绕过权限；需要覆盖连接信息时优先用 2.4 的环境变量。
- 不要在未导入数据库脚本时先启动后端（会报表/字段不存在）。
- 不要把生产 JWT 密钥沿用内置演示值；生产部署前通过 `DORM_JWT_SECRET` 更换为足够长的随机串。
