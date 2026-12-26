# 校园卡信息管理系统

## 使用 Docker 本地运行

安装并启动 Docker Desktop（Windows 或 macOS），或准备 Docker Engine 和 Compose。进入项目目录后执行：

```sh
docker compose up --build -d
```

首次启动会下载镜像、构建应用并初始化演示数据。打开 http://localhost:8091/campus-card/ 。管理员账号为 `admin`，密码为 `admin123`。商家账号为 `merchant01`，密码为 `123456`。

如果 8091 端口已被占用，可修改 `compose.yaml` 中映射左侧的端口，并使用新端口访问。查看运行日志使用 `docker compose logs -f`。结束演示使用 `docker compose down`，数据库数据会保留。需要重新初始化时，确认无需保留演示修改后执行 `docker compose down -v`，这会删除该项目的数据库卷。

容器配置和账号仅用于本地课程演示。

沈阳航空航天大学《软件综合课程设计》题目：**校园卡信息管理系统的设计与实现**（计科2302 小组）。

技术栈严格按设计文档方案一：**JSP + Servlet + JDBC + MySQL + Tomcat**，B/S 架构，Maven WAR 项目。未使用 Spring / Vue 等框架。

系统按角色拆分视角，四类用户登录后看到的完全不同：

| 角色 | 视角 | 登录后看什么 |
|---|---|---|
| 系统管理员（学校） | 学校整体 | 学校大盘、学生消费画像、数据统计、用户/学生/商家/刷卡机管理 |
| 卡务中心 | 业务办理 | 查学生、开卡、挂失/解挂/注销、充值、查任意学生记录 |
| 学生 | 本人 | 本人卡面与余额、模拟消费、充值/消费记录、修改密码 |
| 商家 | 自身销售 | 本店销售看板：今日/本月/自选日期段销售额、笔数、客单价、刷卡机排行、近30天趋势、时段分布、本店记录 |

## 环境要求

| 软件 | 版本 | 说明 |
|---|---|---|
| JDK | 11 或 17 | `pom.xml` 以 Java 11 编译 |
| MySQL | 8.0 | 数据库 `campus_card`，utf8mb4 |
| Tomcat | **9.x** | ⚠️ 必须 9：Tomcat 10+ 已把 `javax.servlet` 改为 `jakarta.servlet`，与本项目不兼容，部署会报错 |
| Maven | 3.6+ | IDEA 自带 Maven 即可 |
| IDEA | 任意较新版本 | 需支持 Maven 与 Tomcat 部署（Ultimate 版可直接配 Tomcat） |

## 快速开始

### 1. 导入数据库

在 MySQL 中执行 `sql/campus_card.sql`（一键建库、建 8 张表、导入演示数据）：

```sql
SOURCE /path/to/campus-card-system/sql/campus_card.sql;
```

或用 Navicat / DataGrip 打开该文件全选运行。注意：脚本会 `DROP DATABASE IF EXISTS campus_card` 后重建，重复执行等于重置演示数据。

### 2. 修改数据库连接

编辑 `src/main/resources/db.properties`，把账号密码改成本机 MySQL 的：

```properties
jdbc.url=jdbc:mysql://localhost:3306/campus_card?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=root   # 改成你的 MySQL 密码
```

### 3. IDEA 导入与部署 Tomcat 9

1. IDEA 打开本项目根目录（`pom.xml` 所在目录），等待 Maven 依赖下载完成。
2. `Run → Edit Configurations → + → Tomcat Server → Local`，Application server 选择本机 **Tomcat 9** 安装目录。
3. 在 Deployment 页签点 `+ → Artifact → campus-card:war exploded`，Application context 填 `/campus-card`。
4. 运行该配置，浏览器访问：**http://localhost:8080/campus-card/**

命令行方式（可选）：`mvn package` 生成 `target/campus-card.war`，拷到 Tomcat 9 的 `webapps/` 下启动 Tomcat，访问同一地址。

## 演示账号

登录页也列出了演示账号，点击一行即可自动填充。

| 角色 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理员（学校） | `admin` | `admin123` | 学校大盘/画像/统计/基础信息管理 |
| 卡务中心 | `card01` | `card123` | 开卡/挂失/解挂/注销/充值 |
| 学生 | 学号，如 `233401010211`（赵一帆） | `123456` | 每名学生账号均为本人学号 |
| 商家-梧桐食堂 | `merchant01` | `123456` | 只看梧桐食堂销售 |
| 商家-蓝天超市 | `merchant02` | `123456` | 只看蓝天超市销售 |
| 商家-湖畔咖啡吧 | `merchant03` | `123456` | 只看咖啡吧销售 |

演示数据：12 名示例学生、3 个商家、8 台刷卡机（POS-001 起，POS-008 停用）、正常/挂失/注销/未开卡等状态的卡、近 30 天多学生多商家多时段的充值与消费记录（相对日期生成，任何时候打开大盘/画像/看板都有数据）。其中周晓彤（233401010218）未开卡，适合演示开卡；孙嘉树的卡为挂失状态，适合演示挂失卡不能消费；李若溪、吴清妍的卡已注销，适合演示注销后重新开卡复用原卡号。

## 功能清单

### 管理员（学校视角）
- **学校大盘**：全校发卡量、正常/挂失/注销卡数、卡内总余额；选定日期段充值总额、消费总额/笔数、活跃学生数；商家销售排行；消费时段分布；按日充值/消费趋势。
- **学生消费画像**：人均消费、平均客单价、消费频次分布、余额区间分布、充值习惯（单笔平均/人均次数）、偏好商家、消费时段偏好；可搜索并查看单个学生画像（累计消费/充值、笔数、客单价、最近消费、常去商家/刷卡机、时段偏好、余额与卡状态、最近记录）。
- **数据统计**：指定时间段开卡/挂失/注销数量、充值与消费总金额、按日趋势与明细表。
- **基础信息管理**：用户、学生、商家、刷卡机增删改查+搜索；用户可启用/停用、重置密码，不能停用/删除自己；添加学生可同时建登录账号，添加商家可同时建商家账号；删除被引用数据时给出友好提示。

### 卡务中心（业务办理视角）
- 按学号/姓名/班级查询学生及开卡信息、余额、充值/消费/卡务操作记录。
- 开卡：学生信息必须存在、一学生一卡、自动生成唯一卡号（如 XYK-010211）；注销后重新开卡复用原卡号、状态重置正常、余额清零，并新增开卡记录。
- 挂失/解挂/注销（含状态流转校验）；充值（注销卡不可充值、金额必须大于 0）。

### 学生（本人视角）
- 本人校园卡卡面与余额、充值记录、消费记录。
- 模拟消费：选择启用状态的刷卡机并输入金额；卡须正常、金额大于 0 且不超过余额，成功后扣款并保存记录。
- 修改密码（校验原密码）。

### 商家（自身销售视角）
- 销售看板只统计本商家所属刷卡机数据，绝不串到其他商家（SQL 层以登录账号关联的 `merchant_id` 限定）。
- 今日/本月/自选日期段销售额、交易笔数、客单价、消费学生数；按刷卡机销售排行；近 30 天按日销售趋势；消费时段分布；本店消费记录列表。

### 通用规则
- Session 登录 + Filter 按角色拦截 `/admin/*`、`/card/*`、`/student/*`、`/merchant/*`，未登录跳登录页，越权返回 403；学生/商家只能看自己范围。
- 密码以 SHA-256 哈希存储；JDBC 全部使用 PreparedStatement 防 SQL 注入。
- 充值、消费、开卡/重开等“改余额/状态 + 写记录”在同一 JDBC 事务内，失败回滚；充值/消费对卡行 `SELECT ... FOR UPDATE` 防并发超扣；金额使用 BigDecimal、显示两位小数。
- 图表为纯 CSS 实现，不依赖外网 CDN；中文界面，成功/错误均有中文提示，响应式基本可用。

## 答辩演示路线（约 5 分钟）

1. **卡务中心** `card01` 登录 → 查周晓彤（未开卡）→ 开卡 → 充值 50 元。
2. **学生** 用周晓彤学号 `233401010218 / 123456` 登录 → 看余额 → 在 POS-001 模拟消费一笔。
3. **商家** `merchant01` 登录 → 销售看板里今日销售额/记录出现刚那笔，且只能看到梧桐食堂数据。
4. **管理员** `admin` 登录 → 学校大盘指出刚才的充值/消费已反映在汇总与趋势中 → 打开学生消费画像看全校画像与周晓彤个人画像。
5. **异常校验**：用挂失的孙嘉树账号尝试消费被拒；或卡务中心对不存在学号开卡被拒。

## 项目结构

```
campus-card-system/
├── pom.xml                        Maven 配置（WAR，Java 11，Tomcat 9/javax）
├── README.md
├── sql/
│   └── campus_card.sql            一键建库建表 + 演示数据
└── src/main/
    ├── java/com/sau/campuscard/
    │   ├── model/                 实体类（User/Student/Merchant/Terminal/Card/记录/ChartRow）
    │   ├── dao/                   JDBC 数据访问（PreparedStatement；AnalyticsDao 为统计/画像聚合）
    │   ├── service/               业务层（AuthService 登录改密、CardService 卡务事务、AnalyticsService 图表加工）
    │   ├── servlet/               控制器（Login/Home/Admin/CardCenter/Student/Merchant）
    │   ├── filter/                AuthFilter 登录与角色权限拦截
    │   └── util/                  DBUtil 连接、PasswordUtil 哈希、WebUtil 参数/金额/提示
    ├── resources/db.properties    数据库连接配置
    └── webapp/
        ├── index.jsp              跳转登录页
        ├── css/style.css          本地样式（含纯 CSS 图表）
        ├── js/app.js              删除确认、演示账号填充
        └── WEB-INF/
            ├── web.xml            Servlet/Filter 映射
            └── views/             JSP 页面（经 Servlet 转发，含 common 公共片段）
                ├── login.jsp / error.jsp
                ├── admin/         dashboard 大盘、profile 画像、stats 统计、users/students/merchants/terminals
                ├── card/          students 列表、detail 办理详情
                ├── student/       home 我的校园卡
                └── merchant/      home 销售看板
```

## 数据库设计（8 张表）

`users` 用户（账号/密码哈希/角色/状态/关联学生或商家）、`students` 学生（学号唯一）、`merchants` 商家、`terminals` 刷卡机（机号唯一、所属商家外键）、`cards` 校园卡（卡号唯一、学生一对一唯一、余额、正常/挂失/注销）、`recharges` 充值记录、`consumptions` 消费记录、`card_ops` 卡务操作记录（开卡/挂失/解挂/注销，用于统计）。外键与唯一约束齐全，详见 `sql/campus_card.sql` 注释。

## 常见问题

- **部署后 404 / ClassNotFound / jakarta 相关报错**：多半是用了 Tomcat 10+。换 Tomcat 9 重新部署。
- **登录提示数据库连接失败**：确认 MySQL 已启动、已执行 `sql/campus_card.sql`、`db.properties` 账号密码正确；连接串已带 `serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true`，一般无需再改时区/SSL 参数。
- **8080 端口被占用**：改 Tomcat `conf/server.xml` 的 Connector 端口，或在 IDEA 的 Tomcat 配置里改 HTTP port，访问地址随之修改。
- **改了代码页面没变**：IDEA 里重新部署（Redeploy）或重启 Tomcat；浏览器强制刷新。
- **想重置演示数据**：重新执行一遍 `sql/campus_card.sql` 即可。
