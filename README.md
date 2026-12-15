# Cake Shop

An online cake shop written in **Java + MySQL** with the classic **SSM** stack (Spring, Spring MVC, MyBatis) and JSP pages.
It is a learning project: customers browse and order cakes, administrators run the shop, and every version is documented.

> 中文说明在本文件后半部分 / Chinese version below: [中文](#中文说明)

**Current version:** 0.9.0 · **Status:** feature-complete for a first release, 135 unit tests pass; the database tests and a full click-through on Tomcat are the remaining checks (see [Status](#status)).

---

## What it does

**Customers**
- Browse cakes (filter by type, search by name or code, paged) and read cake details: ingredients, allergens, time to make, how long it keeps, storage tips, reviews.
- Register, sign in, edit the profile, change the password, keep an address book.
- Cart, confirm order (pick-up or delivery, date and time that respects the cake's making time), demo payment, order history, cancel while the order is still pending.
- Review a cake once it has been received (completed order).
- Read cake knowledge articles and meet the team (team blog).
- Use the site in **English or 中文**; get e-mail updates about their order (optional, off by default).

**Administrators**
- Orders: accept / reject / prepare / ready / complete, mark cash payments.
- Cakes, cake types (with picture upload), comments (hide), blog and knowledge posts, team members.
- Customers: search, disable / enable (a disabled customer is signed out at once).
- **Super Admin** only: add, edit, disable administrators and reset their passwords; read the **audit log**.

## Technology

| Layer | Used |
| --- | --- |
| Language / build | Java 11+ (tested on JDK 21), Maven |
| Framework | Spring 5.3, Spring MVC, MyBatis 3.5 |
| Database | MySQL 8, HikariCP connection pool |
| Pages | JSP + JSTL, Bootstrap 5, a little JavaScript |
| Server | Tomcat 9 (`javax.servlet`, **not** Tomcat 10+) |
| Passwords | BCrypt (`spring-security-crypto`) |
| Tests | JUnit 4, Mockito, Spring Test / MockMvc |

## How the code is organised

```text
src/main/java/com/cakeshop/
  controller/   receive requests, choose the page          (UserController, CartController, AdminOrderController ...)
  service/      business rules and transactions             (OrderService, CartService, AdminService ...)
  mapper/       MyBatis interfaces; SQL is in resources/mapper/*.xml
  entity/       plain data classes (Cake, Orders, User ...)
  interceptor/  CSRF, sign-in checks, language, audit log
  exception/    BusinessException (messages in the visitor's language)
src/main/resources/   spring/*.xml, mapper/*.xml, i18n/messages*.properties
src/main/webapp/      WEB-INF/jsp (pages), css/
sql/                  schema.sql, seed.sql, migrations/
docs/                 plan, build guide, web_log (change history)
```

Flow of a request: **browser → interceptors (CSRF, language, sign-in) → controller → service (transaction) → mapper → MySQL**, then the controller picks a JSP.

## Security in short

- Passwords are hashed with BCrypt; sessions never hold the hash; sessions are renewed at sign-in.
- Every form carries a CSRF token; sign-out is POST.
- 5 wrong passwords lock that sign-in for 15 minutes.
- Customer and admin accounts are re-checked in the database on every request (disabling takes effect at once); only Super Admins manage administrators.
- Prices and totals are always recalculated on the server; stock is taken with one atomic update inside a transaction.
- Uploads are checked by content (not by file name), stored outside the web folder and served under random names.
- All output is HTML-escaped; blog text is plain text.
- No card details are ever collected: payment is a **demo** only.

## Quick start (Windows)

1. Install JDK 11+ (21 works), Maven 3.9, MySQL 8, Tomcat 9.
2. Create the database: run `sql/schema.sql`, then `sql/seed.sql` (this **drops and recreates** the `cakeshop` tables).
3. Copy `src/main/resources/jdbc.properties.example` to `jdbc.properties` (git-ignored) and enter your MySQL password. To create the first admin, also set `admin.init.password` (8+ characters) for the first start, then delete it.
4. Test: `mvn test` (no database needed). Database tests: `mvn test -Pdb`.
5. Build: `mvn package -DskipTests`, copy `target/cakeshop.war` into Tomcat's `webapps`, open `http://localhost:8080/cakeshop/`.

Exact commands for this machine (paths, PowerShell syntax): [docs/BUILD_AND_RUN.md](docs/BUILD_AND_RUN.md).

## Documentation

| File | Content |
| --- | --- |
| [docs/PLAN_v0.1.0_EN.md](docs/PLAN_v0.1.0_EN.md) / [ZH](docs/PLAN_v0.1.0_ZH.md) | Original plan: roles, pages, flowcharts, database design, style guide |
| [docs/web_log.md](docs/web_log.md) | Every version, in English and 中文: what changed, the problems met, and the solutions |
| [docs/BUILD_AND_RUN.md](docs/BUILD_AND_RUN.md) | Build, test, database and deployment commands |

## Version history (short)

| Version | Main content |
| --- | --- |
| 0.1 | Plan, database design, Maven + SSM skeleton |
| 0.2 | Registration, sign-in, admin sign-in, access control |
| 0.3 | Cakes, types, pictures |
| 0.4 | Cart, orders, admin order handling |
| 0.5 | Demo payment, reviews, knowledge pages, team blog |
| 0.6 | CSRF, sign-in limit, English/中文, pagination |
| 0.7 | Super-admin and customer management, live account checks |
| 0.8 | Profile, password, address book |
| 0.9 | Audit log, order e-mails, wiring test |

## Status

- **Verified:** the code compiles; 135 unit tests pass (including a test that starts the real Spring configuration and checks CSRF, redirects and the language switch).
- **Not yet verified:** the SQL in `resources/mapper/*.xml` against a real MySQL (`mvn test -Pdb`), and every page rendered in a browser on Tomcat. Expect small fixes at that stage.
- **Known limits:** payment is a demo; e-mail is off until an SMTP server is configured; the admin screens are English only; there is no "forgot password".

## Contributing / rules of this repository

Every change updates `docs/web_log.md` in English and Chinese (problem + solution) and bumps the version. The owner commits and pushes under their own name.

## License

MIT, see [LICENSE](LICENSE).

---

# 中文说明

**蛋糕店**是一个用 **Java + MySQL** 和经典 **SSM**（Spring、Spring MVC、MyBatis）加 JSP 页面编写的在线蛋糕店。这是一个学习项目：顾客浏览并订购蛋糕，管理员经营店铺，每个版本都有文档记录。

**当前版本：** 0.9.0 · **状态：** 第一版功能已齐全，135 个单元测试通过；剩下的检查是数据库测试和在 Tomcat 上完整点击一遍。

## 功能

**顾客**
- 浏览蛋糕（按类型筛选、按名称或编号搜索、分页），查看详情：配料、过敏原、制作时间、保存时间、保存方法、评价。
- 注册、登录、编辑资料、修改密码、管理地址簿。
- 购物车、确认订单（自取或配送，所选时间要满足蛋糕的制作时间）、演示支付、订单历史、待处理时可取消。
- 收到蛋糕（订单完成）后可评价一次。
- 阅读蛋糕知识文章、认识团队（团队博客）。
- 网站支持**中文和英文**；可收到订单进度邮件（可选，默认关闭）。

**管理员**
- 订单：接单、拒绝、制作中、已备好、完成，记录现金付款。
- 蛋糕、蛋糕类型（含图片上传）、评论（可隐藏）、博客和知识文章、团队成员。
- 顾客：搜索、停用/启用（被停用的顾客会立即退出登录）。
- 仅**超级管理员**：添加、修改、停用管理员并重置密码；查看**审计日志**。

## 技术

Java 11+（在 JDK 21 上测试）、Maven、Spring 5.3、Spring MVC、MyBatis 3.5、MySQL 8、HikariCP、JSP + JSTL、Bootstrap 5、Tomcat 9（**不能用 Tomcat 10 以上**）、BCrypt、JUnit 4 / Mockito / MockMvc。

## 请求流程

**浏览器 → 拦截器（CSRF、语言、登录检查）→ 控制器 → 服务层（事务）→ Mapper → MySQL**，最后控制器选择要显示的 JSP 页面。目录结构见上面的英文部分。

## 安全要点

密码用 BCrypt 加密；每个表单带 CSRF 令牌，退出登录用 POST；连续输错 5 次密码锁定 15 分钟；每次请求都在数据库中重新检查账号；价格和总价始终在服务器端重新计算，库存扣减在事务中原子完成；上传文件按内容检查并以随机名保存在网站目录之外；所有输出都做 HTML 转义；**不会收集任何银行卡信息**，支付仅为演示。

## 快速开始（Windows）

1. 安装 JDK 11+、Maven 3.9、MySQL 8、Tomcat 9。
2. 建库：依次执行 `sql/schema.sql`、`sql/seed.sql`（会**删除并重建** `cakeshop` 的表）。
3. 把 `src/main/resources/jdbc.properties.example` 复制为 `jdbc.properties`（已被 git 忽略），填入你的 MySQL 密码；首次启动前设置 `admin.init.password`（8 位以上）以创建第一个管理员，之后删除该行。
4. 测试：`mvn test`（不需要数据库）；数据库测试：`mvn test -Pdb`。
5. 打包：`mvn package -DskipTests`，把 `target/cakeshop.war` 复制到 Tomcat 的 `webapps`，访问 `http://localhost:8080/cakeshop/`。

本机的具体命令见 [docs/BUILD_AND_RUN.md](docs/BUILD_AND_RUN.md)。每个版本的改动、遇到的问题和解决方法见 [docs/web_log.md](docs/web_log.md)。

## 状态

- **已验证：** 代码可编译；135 个单元测试通过（包括一个启动真实 Spring 配置并检查 CSRF、跳转、语言切换的测试）。
- **尚未验证：** `resources/mapper/*.xml` 中的 SQL 在真实 MySQL 上的表现（`mvn test -Pdb`），以及在 Tomcat 上用浏览器逐页查看。到那一步预计会有小的修复。
- **已知限制：** 支付仅为演示；配置 SMTP 之前邮件不会发送；后台页面只有英文；没有“忘记密码”。

## 许可证

MIT，见 [LICENSE](LICENSE)。
