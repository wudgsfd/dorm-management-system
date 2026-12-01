# 学生宿舍管理系统

前后端分层开发、单体打包部署：后端 Spring Boot 2.7.18（JDK 8）提供 REST 接口，前端 Vue 3 + Vite 打包后放入后端 `static` 目录，最终一个 jar、一个端口运行。

## 一、技术栈

| 层 | 技术 | 版本 |
| --- | --- | --- |
| 后端框架 | Spring Boot | 2.7.18 |
| JDK | Temurin OpenJDK | 1.8 (1.8.0_514) |
| ORM | MyBatis-Plus | 3.5.3.2 |
| 数据库 | MySQL | 8.0.28 |
| 鉴权 | Spring Security + JWT (jjwt 0.9.1) | — |
| 前端框架 | Vue 3 + Vue Router 4 + Pinia | 3.4 / 4.4 / 2.1 |
| UI | Element Plus | 2.7 |
| HTTP | Axios | 1.7 |
| 图表 | ECharts | 5.5 |
| 构建 | Vite | 5.3 |

## 二、目录结构

```
dorm-management/
├── db/
│   ├── dorm.sql                     # 建库建表 + 初始化数据
│   ├── seed-data.sql                # 演示补充业务数据
│   ├── seed-users.sql               # 四类角色演示账号
│   └── seed-bulk.sql                # 百人批量演示数据（脚本生成）
├── dorm-server/                    # 后端工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dorm/
│       │   ├── DormApplication.java
│       │   ├── common/             # R、异常、分页、安全工具、当前用户服务
│       │   ├── config/             # Security、Web、SPA 转发
│       │   ├── security/          # JWT、用户认证
│       │   ├── controller/  mapper/  entity/  dto/
│       └── resources/application.yml
├── dorm-web/                       # 前端工程
│   ├── package.json  vite.config.js  index.html
│   ├── scripts/copy-dist.mjs       # 打包产物复制到后端 static
│   └── src/
│       ├── api/  router/  store/  utils/  components/  layout/  views/
└── scripts/                         # 本地 MySQL 启停脚本
```

## 三、从零开始：新电脑第一次怎么跑起来

> 假设电脑是干净的、什么开发工具都没装。按下面顺序一步步来，装一项验证一项，不要跳步。整套系统需要 4 个基础环境：**JDK 8、Maven、Node.js、MySQL 8**，再加上本项目代码。

### 第 0 步：下载并安装基础环境

| 软件 | 版本要求 | 下载/安装说明 |
| --- | --- | --- |
| JDK | Temurin OpenJDK **1.8**（必须 8，不能用 17/21） | 从 Adoptium 官网下载 Windows x64 MSI 安装包，一路下一步；安装时勾选 "Set JAVA_HOME" |
| Maven | 3.9.x | 官网下载 `bin.zip` 解压到某个固定目录（如 `D:\tools\apache-maven-3.9.9`），不要有中文和空格路径 |
| Node.js | 22 LTS（自带 npm 10） | 官网下载 Windows LTS 安装包，一路下一步即可 |
| MySQL | 8.0.x 社区版 | 官网下载 Installer，安装时选 "Developer Default" 或只装 MySQL Server；设 root 密码为 `root`，端口保持 `3306`，服务设为开机自启 |
| VSCode（可选） | 最新版 | 用于写代码；装 Java Extension Pack、Spring Boot Tools、Lombok、Vue - Official、MySQL Client 扩展 |

**配置 Maven 与环境变量（Windows）**：

1. 右键「此电脑 → 属性 → 高级系统设置 → 环境变量」。
2. 新建系统变量 `MAVEN_HOME`，值为 Maven 解压目录（如 `D:\tools\apache-maven-3.9.9`）。
3. 在系统变量 `Path` 中新增两条：`%JAVA_HOME%\bin`、`%MAVEN_HOME%\bin`。
4. 确认 `JAVA_HOME` 已指向 JDK 8 安装目录（如 `C:\Program Files\Eclipse Adoptium\jdk-8.0.xxx-hotspot`）。

### 第 1 步：打开终端验证安装是否成功

按 `Win + R` 输入 `powershell` 回车，逐条执行下面命令，每条都要能打印出版本号而不是"不是内部或外部命令"：

```powershell
java -version          # 显示 1.8.0_xxx
mvn -v                 # 显示 Apache Maven 3.9.x，Java version: 1.8.0_xxx
node -v                # 显示 v22.x.x
npm -v                 # 显示 10.x.x
mysql -V               # 显示 mysql 8.0.x（若提示找不到命令，把 MySQL 的 bin 目录加入 Path）
```

> 如果某条提示"找不到命令"，说明环境变量没配好或终端没重开：配完后**关闭当前终端重新打开**再试。

### 第 2 步：建数据库并导入初始数据

启动 MySQL 服务后，在终端登录并建库：

```powershell
mysql -u root -proot -e "CREATE DATABASE IF NOT EXISTS dorm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
```

依次导入项目自带的三个 SQL 脚本（在 `db/` 目录下，按顺序执行；下面路径按你本机实际项目目录替换）：

```powershell
mysql -u root -proot --default-character-set=utf8mb4 -e "source D:/demo/dorm-management/db/dorm.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source D:/demo/dorm-management/db/seed-data.sql"
mysql -u root -proot --default-character-set=utf8mb4 -e "source D:/demo/dorm-management/db/seed-users.sql"
```

- `dorm.sql`：建库建表 + 基础字典数据；
- `seed-data.sql`：学生、住宿、报修、费用等演示业务数据；
- `seed-users.sql`：四类角色演示账号（密码均 `123456`）。

### 第 3 步：启动后端

```powershell
cd dorm-server
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-8.0.xxx-hotspot'   # 改成你的 JDK8 实际目录
mvn spring-boot:run
```

看到 `Started DormApplication`、Tomcat 监听 `8080` 即成功。后端接口地址：http://localhost:8080

### 第 4 步：启动前端（另开一个终端）

```powershell
cd dorm-web
npm.cmd install        # 第一次跑要先装依赖
npm.cmd run dev
```

前端地址：http://localhost:5173 ，接口已通过 Vite 代理转发到 8080。开发时改前端代码会热更新。

### 第 5 步：打成一个 jar 直接跑（可选，部署用）

不想分前后端两个终端时，先打包前端，再打后端：

```powershell
cd dorm-web
npm.cmd run build:app
cd ..\dorm-server
mvn clean package -DskipTests
java -jar target\dorm-server.jar
```

之后浏览器直接访问 http://localhost:8080 即可，不用再起前端。

### 首次运行常见问题

1. **`java -version` 显示 17/21 而不是 8**：电脑里装了多个 JDK，检查 `JAVA_HOME` 和 Path 顺序，确保 JDK8 的 bin 排在前面。
2. **`mvn` 报 "无效的目标发行版: 1.8"**：Maven 用的 JDK 不是 8，按上一条修正 `JAVA_HOME`。
3. **MySQL 连不上 / 报密码错误**：确认服务已启动、`application.yml`（或环境变量）里的账号密码与本机一致；root 密码若不是 `root`，用 `DORM_DB_PASSWORD` 环境变量覆盖。
4. **前端接口 401/403**：先在登录页重新登录；页面有旧缓存时清除浏览器 localStorage 再进。
5. **npm 脚本被 PowerShell 拦截（禁止运行 `.ps1`）**：一律用 `npm.cmd` 代替 `npm`，例如 `npm.cmd run dev`。
6. **端口被占用**：8080 被占用就先关掉占用程序；MySQL 3306 被占用同理。

## 四、快速参考（环境已装好时）

运行环境要求见「一、技术栈」与「三、从零开始」：JDK 8、Maven 3.9.x、Node 22 LTS、MySQL 8.0.x。

## 五、启动步骤（本机已有环境时的快速参考）

### 1. 初始化数据库（重建库时在项目根目录按顺序导入）

```powershell
mysql -u root -p --default-character-set=utf8mb4 -e "source db/dorm.sql"
mysql -u root -p --default-character-set=utf8mb4 -e "source db/seed-data.sql"
mysql -u root -p --default-character-set=utf8mb4 -e "source db/seed-users.sql"
mysql -u root -p --default-character-set=utf8mb4 -e "source db/seed-bulk.sql"
```

> `seed-bulk.sql` 由 `scripts/generate-seed-bulk.mjs` 确定性生成，含 86 名新增学生（连同基础数据共 100 名）及配套房间、床位、住宿、查寝、违纪、报修、费用、访客、卫生数据；重复导入会因唯一键冲突，重建库时一次性执行即可。

### 2. 启动后端

```powershell
cd dorm-server
mvn spring-boot:run
```

后端地址：http://localhost:8080 （确保 `JAVA_HOME` 指向 JDK 8）。

### 3. 启动前端（另开一个终端）

```powershell
cd dorm-web
npm.cmd install
npm.cmd run dev
```

前端地址：http://localhost:5173 ，已配置 `/api` 代理到 8080。

### 4. 打包为单体 jar（可选）

```powershell
cd dorm-web
npm.cmd run build:app        # 打包并自动复制产物到后端 static 目录
cd ..\dorm-server
mvn clean package -DskipTests
java -jar target\dorm-server.jar
```

浏览器访问 http://localhost:8080 即可，无需单独起前端。

### 5. 环境变量配置（可选）

数据库连接与 JWT 密钥均已改为环境变量占位，带本地默认值；生产环境通过环境变量覆盖，无需改 `application.yml`：

| 环境变量 | 作用 | 默认值 |
| --- | --- | --- |
| `DORM_DB_HOST` | 数据库主机 | `localhost` |
| `DORM_DB_PORT` | 数据库端口 | `3306` |
| `DORM_DB_USERNAME` | 数据库账号 | `root` |
| `DORM_DB_PASSWORD` | 数据库密码 | `root` |
| `DORM_JWT_SECRET` | JWT 签名密钥 | 内置演示密钥（生产必须更换） |

示例（PowerShell）：

```powershell
$env:DORM_DB_PASSWORD='your-password'
$env:DORM_JWT_SECRET='a-long-random-secret-at-least-32-chars'
java -jar target\dorm-server.jar
```

## 六、默认账号与角色权限

| 账号 | 密码 | 角色 | 可访问内容 |
| --- | --- | --- | --- |
| admin | 123456 | 管理员 ADMIN | 全部模块与数据，含删除等最高权限 |
| manager1 | 123456 | 宿管员 MANAGER | 楼栋/房间/床位/住宿/报修/查寝/卫生/访客/费用/公告，可办理入住、退宿、派单、完工 |
| counselor | 123456 | 辅导员 COUNSELOR | 学生档案、住宿记录、查寝记录、违纪记录、公告 |
| 20230101 | 123456 | 学生 STUDENT | 个人工作台、我的宿舍、我的报修、我的费用、公告；只能看到本人数据 |

### 菜单与数据权限矩阵

| 模块 | 管理员 | 宿管员 | 辅导员 | 学生 |
| --- | --- | --- | --- | --- |
| 工作台（全局统计/图表） | ✅ | ✅ | ✅ | 个人版（本人宿舍/报修/费用/违纪查寝） |
| 学生档案 | ✅ | ✅ | ✅ | — |
| 楼栋 / 房间 / 床位 | ✅ | ✅ | — | — |
| 住宿记录 | ✅ | ✅ | ✅ | — |
| 报修工单 | ✅ | ✅ | — | 我的报修 |
| 查寝记录 | ✅ | ✅ | ✅ | — |
| 违纪记录 | ✅ | — | ✅ | — |
| 卫生检查 / 访客登记 | ✅ | ✅ | — | — |
| 费用管理 | ✅ | ✅ | — | 我的费用 |
| 公告管理 | ✅ | ✅ | ✅ | 只读 |

后端通过 `@PreAuthorize` 做方法级纵深防御：入住/退宿/派单/完工仅管理员与宿管员，删除类操作仅管理员；主数据新增/编辑接口对学生角色关闭（`!hasRole('STUDENT')`），学生调用受限接口返回 403。前端按角色过滤左侧菜单并隐藏新增/编辑/删除按钮。

CORS 已收口为本地白名单（`localhost/127.0.0.1` 的 5173、8080），不再使用通配来源；前端 ECharts 按图表类型按需引入（饼图/柱图/折线图 + 必要组件），显著减小工作台打包体积。

角色演示账号位于 `db/seed-users.sql`（密码均为 123456）。

在「学生档案」页面新增学生时，后端会自动联动创建同名登录账号：账号名 = 学号，角色 `STUDENT`，初始密码 `123456`；编辑学生时同步更新账号姓名与手机号；删除学生时停用对应账号（不可再登录），不会自动重置已有密码。

## 七、功能模块

工作台统计、学生档案、楼栋管理、房间管理、床位管理、住宿记录（入住/退宿）、报修工单（派单/完成/评价）、查寝记录、违纪记录、卫生检查、访客登记、费用管理、公告管理。

## 八、常见问题

1. **后端编译报 Lombok 找不到符号**：确认 VSCode 已装 Lombok Annotated 扩展，且 `java.configuration.runtimes` 指向 JDK 8。
2. **数据库连接失败**：先确认 3306 端口已监听（`Test-NetConnection localhost -Port 3306`），再检查 `application.yml` 中账号密码。
3. **前端接口 401**：清除浏览器本地存储后重新登录；token 有效期 12 小时。
4. **MySQL 中文乱码**：连接串已带 `characterEncoding=utf8`，导入脚本使用 `--default-character-set=utf8mb4`。
5. **npm 脚本被 PowerShell 执行策略拦截**（提示禁止运行 `.ps1`）：改用 `npm.cmd run dev` / `npm.cmd run build:app` 调用；如需放开，可执行 `Set-ExecutionPolicy RemoteSigned -Scope CurrentUser -Force`。
6. **页面残留旧登录态**：更换账号前若页面显示异常，清除浏览器 localStorage（或用无痕窗口）后重新登录即可。
7. **直接刷新 `/login`、`/dashboard` 等页面出现 403 / 404**：单体打包后由 `SpaForwardController` 把无扩展名的页面路径统一回退到 `index.html`，前端路由接管；若出现静态资源 403，确认后端已重新打包（`mvn clean package`），`assets/**` 已在安全配置中放行。
8. **控制台个别 404 为 favicon.ico 缺失**：不影响功能，需要时在 `dorm-web/public` 放一个站点图标即可。
