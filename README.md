# Cake Shop

An online cake shop written in **Java + MySQL** with the classic **SSM** stack (Spring, Spring MVC, MyBatis) and JSP pages.
It is a learning project: customers browse and order cakes, administrators run the shop, and every version is documented.

> 中文说明在本文件后半部分 / Chinese version below: [中文](#中文说明)

**Current version:** 2.0.0 · **Status:** release 2.0.0. 235 unit tests pass and a scripted click-through of 270 checks passes on the built-in Tomcat 9 test server (see [Status](#status)).

---

## What it does

**Customers**
- A colourful storefront: photo-led home page, shop **by occasion**, bestsellers and new arrivals, filter chips, sorting, quick-add buttons, related cakes. 18 demo cakes with original artwork.
- Browse cakes (filter by type, search by name or code, paged) and read cake details: ingredients, allergens, time to make, how long it keeps, storage tips, reviews.
- Register, sign in, edit the profile, change the password, keep an address book.
- Cart, confirm order (pick-up or delivery, date and time that respects the cake's making time), demo payment, order history, cancel while the order is still pending.
- Review a cake once it has been received (completed order).
- Read cake knowledge articles and meet the team (team blog).
- Use the site in **English or 中文**; get e-mail updates about their order (optional, off by default).

**Administrators**
- A **dashboard**: sales today, orders waiting, revenue, customers, low stock, 7-day sales chart, best sellers, latest orders.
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

## Overview (v2.0.0)

**Home Page(EN)**

<img width="1912" height="1000" alt="image" src="https://github.com/user-attachments/assets/713ff278-3248-4d62-9734-215580f312e9" />

<img width="893" height="992" alt="image" src="https://github.com/user-attachments/assets/acc86490-2e2c-4659-b206-5a6e51b138c1" />


**Home Page(CN)**

<img width="1917" height="993" alt="image" src="https://github.com/user-attachments/assets/718f1f3c-ad7a-4fb9-9f9b-52e005342edb" />


**Cake Page(EN)**

<img width="857" height="997" alt="image" src="https://github.com/user-attachments/assets/001814c0-91b9-44be-81fb-b48e534472ef" />



**Sign in (EN)**

<img width="1038" height="788" alt="image" src="https://github.com/user-attachments/assets/06bd5e38-2a7d-415a-8592-2e5b3cf11c14" />




## Quick start (Windows)

**Fastest way - one command, nothing of yours needed:**

```powershell
.\run-site.ps1
```

It starts a private demo MySQL (port 3399, data in `.demo-db\`, git-ignored), loads the tables and sample cakes, compiles the project and starts the site at `http://localhost:8080/cakeshop/`. The admin login (user `superadmin`, generated password) is printed in the window. Ctrl+C stops everything; `.\run-site.ps1 -Stop` stops a demo MySQL left behind. Needs a JDK, Maven and the MySQL 8 program files (your own MySQL service is not used or touched). To use your own MySQL instead: `.\run-site.ps1 -UseMyMySQL` after filling in `jdbc.properties`.

**Step by step:**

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
| 1.0 | Verified on real MySQL and Tomcat 9; the bugs those checks found are fixed |
| 1.1 | New storefront design, 18 demo cakes with SVG artwork |
| 1.2 | Admin dashboard |
| 1.3 | Product table: search, filters, sort, quick stock edit, bulk actions |
| 1.4 | Custom cake orders: request form, shop quote, accept, order |
| 1.5 | Staff roles: Super admin / Manager / Staff permission table, own profile |
| 1.6 | Messages: customer and shop conversations with unread badges |
| 1.7 | Customer overview, profile picture, favourites (heart) |
| 1.8 | Reviews: rating breakdown, shop replies, moderation list with filters |
| 1.9 | Coupon codes and loyalty points at checkout |
| 2.0 | Release polish: dark mode, accessibility, caching, security headers, full regression run |

The plan up to 2.0.0 (custom cake orders, staff roles, messages, favourites, coupons...) is in [docs/ROADMAP_2.0.md](docs/ROADMAP_2.0.md).

## Status

- **Verified:** the code compiles; 235 unit tests pass without a database; 5 database tests passed on a real MySQL 8 at 1.0.0 (`mvn test -Pdb`, not re-run since); `tools/clickthrough.ps1` drives the running site (Tomcat 9, real MySQL 8) through 270 checks (public pages, registration, shopping, coupons and points, payment, admin order handling, reviews, messages, custom orders, staff roles, uploads, security headers, accessibility) and all pass.
- **Not verified:** a real SMTP server (e-mail is off by default), a browser with JavaScript (the script sends HTTP requests, it is not a browser), load and many users at once.
- **Known limits:** payment is a demo; e-mail is off until an SMTP server is configured; the admin screens are English only; there is no "forgot password".

## Contributing / rules of this repository

Every change updates `docs/web_log.md` in English and Chinese (problem + solution) and bumps the version. The owner commits and pushes under their own name.

## License

MIT, see [LICENSE](LICENSE).

---

# 中文说明

**蛋糕店**是一个用 **Java + MySQL** 和经典 **SSM**（Spring、Spring MVC、MyBatis）加 JSP 页面编写的在线蛋糕店。这是一个学习项目：顾客浏览并订购蛋糕，管理员经营店铺，每个版本都有文档记录。

**当前版本：** 2.0.0 · **状态：** 2.0.0 发布版。235 个单元测试通过，并且在内置的 Tomcat 9 测试服务器上用脚本点击检查了 270 项，全部通过。

## 功能

**顾客**
- 色彩丰富的店面：以图片为主的首页、**按场合**选购、热卖与新品、筛选标签、排序、快速加入按钮、相关蛋糕。18 款带原创插画的演示蛋糕。
- 浏览蛋糕（按类型筛选、按名称或编号搜索、分页），查看详情：配料、过敏原、制作时间、保存时间、保存方法、评价。
- 注册、登录、编辑资料、修改密码、管理地址簿。
- 购物车、确认订单（自取或配送，所选时间要满足蛋糕的制作时间）、演示支付、订单历史、待处理时可取消。
- 收到蛋糕（订单完成）后可评价一次。
- 阅读蛋糕知识文章、认识团队（团队博客）。
- 网站支持**中文和英文**；可收到订单进度邮件（可选，默认关闭）。

**管理员**
- **仪表盘**：今日销售额、待处理订单、营收、顾客数、低库存、7 天销售图、热卖排行、最新订单。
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

**最快的方式——一条命令，不需要你提供任何密码：**

```powershell
.\run-site.ps1
```

它会启动一个私有的演示 MySQL（3399 端口，数据放在被 git 忽略的 `.demo-db\`），导入表和示例蛋糕，编译项目并在 `http://localhost:8080/cakeshop/` 启动网站。管理员登录信息（用户 `superadmin`，随机密码）会显示在窗口中。按 Ctrl+C 即可全部停止；`.\run-site.ps1 -Stop` 可停止遗留的演示 MySQL。需要 JDK、Maven 和 MySQL 8 的程序文件（不会使用或改动你自己的 MySQL 服务）。想改用自己的 MySQL：填好 `jdbc.properties` 后运行 `.\run-site.ps1 -UseMyMySQL`。

**分步方式：**

1. 安装 JDK 11+、Maven 3.9、MySQL 8、Tomcat 9。
2. 建库：依次执行 `sql/schema.sql`、`sql/seed.sql`（会**删除并重建** `cakeshop` 的表）。
3. 把 `src/main/resources/jdbc.properties.example` 复制为 `jdbc.properties`（已被 git 忽略），填入你的 MySQL 密码；首次启动前设置 `admin.init.password`（8 位以上）以创建第一个管理员，之后删除该行。
4. 测试：`mvn test`（不需要数据库）；数据库测试：`mvn test -Pdb`。
5. 打包：`mvn package -DskipTests`，把 `target/cakeshop.war` 复制到 Tomcat 的 `webapps`，访问 `http://localhost:8080/cakeshop/`。

本机的具体命令见 [docs/BUILD_AND_RUN.md](docs/BUILD_AND_RUN.md)。每个版本的改动、遇到的问题和解决方法见 [docs/web_log.md](docs/web_log.md)。

## 状态

- **已验证：** 代码可编译；235 个单元测试（无需数据库）通过；5 个数据库测试在 1.0.0 时于真实 MySQL 8 上通过（`mvn test -Pdb`，此后未重跑）；`tools/clickthrough.ps1` 对运行中的网站（Tomcat 9、真实 MySQL 8）做了 270 项检查（公开页面、注册、购物、优惠券和积分、支付、后台订单处理、评价、消息、定制订单、员工角色、上传、安全头、无障碍），全部通过。
- **未验证：** 真实的 SMTP 服务器（邮件默认关闭）、带 JavaScript 的浏览器（脚本发送的是 HTTP 请求，不是浏览器）、高负载和大量用户同时使用。
- **已知限制：** 支付仅为演示；配置 SMTP 之前邮件不会发送；后台页面只有英文；没有“忘记密码”。

## 许可证

MIT，见 [LICENSE](LICENSE)。
