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

### 启动后端

cd D:\demo\dorm-management\dorm-server
mvn spring-boot:run

看到 `Started DormApplication`、Tomcat 监听 `8080` 即成功。后端接口地址：http://localhost:8080

### 启动前端（另开一个终端）

cd D:\demo\dorm-management\dorm-web
npm.cmd run dev

前端地址：http://localhost:5173 ，接口已通过 Vite 代理转发到 8080。开发时改前端代码会热更新。

### 打成一个 jar 直接跑（可选，部署用）

不想分前后端两个终端时，先打包前端，再打后端：

```powershell
cd dorm-web
npm.cmd run build:app
cd ..\dorm-server
mvn clean package -DskipTests
java -jar target\dorm-server.jar
```

之后浏览器直接访问 http://localhost:8080 即可，不用再起前端。

