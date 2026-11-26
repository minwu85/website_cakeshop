# Web Log / 网站更新日志

Update this file on **every** improvement, in **both** English and 中文. Newest version on top.
每次改进都必须更新本文件，**中英文都要写**。最新版本放在最上面。

Entry template / 条目模板:

```text
## x.y.z — YYYY-MM-DD
### EN
- Main changes:
- Challenges / improvements:
- Solutions:
### 中文
- 主要改动：
- 难点 / 改进点：
- 解决方案：
```

---

## 0.1.1 — 2026-11-27

### EN
- **Main changes:** Maven SSM skeleton (`pom.xml`, Spring 5.3 + MyBatis 3.5 + MySQL 8 + HikariCP, WAR for Tomcat 9), `web.xml`, `spring/applicationContext.xml`, `spring/spring-mvc.xml`, first entity/mapper (`CakeType`), `sql/schema.sql` (13 tables), `sql/seed.sql` (types, 3 cakes, team sample), `DbConnectionTest`, `.gitignore`.
- **Challenges / improvements:**
  - DB password must not be committed.
  - Spring MVC and root contexts would both create service beans.
  - Admin/user seed rows need BCrypt hashes that do not exist yet.
  - Maven and MySQL are not installed on this machine, so nothing was compiled or run.
- **Solutions:**
  - `jdbc.properties` is git-ignored; `jdbc.properties.example` is committed.
  - Root context excludes `@Controller`; MVC context scans only `@Controller`.
  - Accounts are deferred to 0.2.0 (auth module).
  - **Next step for you:** install JDK 11+, Maven, MySQL 8; run `sql/schema.sql` then `sql/seed.sql`; copy `jdbc.properties.example` to `jdbc.properties`; run `mvn test`.
- **Not verified:** build and `DbConnectionTest` have not been run.

### 中文
- **主要改动：** Maven SSM 骨架（`pom.xml`，Spring 5.3 + MyBatis 3.5 + MySQL 8 + HikariCP，Tomcat 9 的 WAR）、`web.xml`、`spring/applicationContext.xml`、`spring/spring-mvc.xml`、首个实体/Mapper（`CakeType`）、`sql/schema.sql`（13 张表）、`sql/seed.sql`（分类、3 款蛋糕、团队示例）、`DbConnectionTest`、`.gitignore`。
- **难点 / 改进点：**
  - 数据库密码不能提交到仓库。
  - Spring MVC 容器与根容器会重复创建 service Bean。
  - 管理员/用户的初始数据需要 BCrypt 哈希，目前还没有。
  - 本机未安装 Maven 和 MySQL，因此没有编译也没有运行。
- **解决方案：**
  - `jdbc.properties` 加入 `.gitignore`，只提交 `jdbc.properties.example`。
  - 根容器排除 `@Controller`；MVC 容器只扫描 `@Controller`。
  - 账号数据推迟到 0.2.0（认证模块）。
  - **你的下一步：** 安装 JDK 11+、Maven、MySQL 8；依次执行 `sql/schema.sql`、`sql/seed.sql`；把 `jdbc.properties.example` 复制为 `jdbc.properties`；运行 `mvn test`。
- **未验证：** 构建与 `DbConnectionTest` 尚未运行。

---

## 0.1.0 — 2026-11-27

### EN
- **Main changes:** Created the master plan ([EN](PLAN_v0.1.0_EN.md) / [中文](PLAN_v0.1.0_ZH.md)): roles and permissions, site map, order flow, order state diagram, ER diagram, architecture, web style guide (colours, fonts, wireframes), roadmap 0.1.0 → 0.6.0.
- **Challenges / improvements:**
  - Original `user` fields `state(order_cake)` / `state(order_num_cake)` would go stale if stored.
  - Original `apply` table mixed order header and order lines.
  - Only one admin type meant every admin could create admins.
  - Old prices must not change history.
- **Solutions:**
  - Compute order counts from `orders` / `order_item` instead of storing them.
  - Split into `orders` + `order_item`, with price snapshot in `order_item`.
  - Add `role` (SUPER / NORMAL) to `admin`; only SUPER manages admins.
  - Added `cart`, `cart_item`, `payment`, `address`, `team_member`; dropped `test`.
  - Comments allowed only after a COMPLETED purchase.
- **Not done yet:** no code, no SQL file, no online research performed; payment is mock-only in the plan.

### 中文
- **主要改动：** 完成总体规划（[英文](PLAN_v0.1.0_EN.md) / [中文](PLAN_v0.1.0_ZH.md)）：角色与权限、网站地图、下单流程、订单状态图、ER 图、架构、网站风格指南（配色、字体、线框图）、0.1.0 → 0.6.0 路线图。
- **难点 / 改进点：**
  - 原 `user` 表的 `state(order_cake)` / `state(order_num_cake)` 如果存储会过期。
  - 原 `apply` 表把订单头和订单明细混在一起。
  - 只有一种管理员，意味着任何管理员都能创建管理员。
  - 商品调价不能影响历史订单。
- **解决方案：**
  - 订单数量由 `orders` / `order_item` 统计，不单独存储。
  - 拆分为 `orders` + `order_item`，`order_item` 保存价格快照。
  - `admin` 增加 `role`（SUPER / NORMAL），仅超级管理员可管理管理员。
  - 新增 `cart`、`cart_item`、`payment`、`address`、`team_member`；删除 `test`。
  - 只有完成购买后才能评论。
- **尚未完成：** 还没有代码和 SQL 文件，也未做联网调研；支付在规划中仅为模拟。

---

## 0.2.0 — planned / 计划
### EN
- Register / login / logout, BCrypt, interceptors, admin login, seed super admin.
### 中文
- 注册/登录/退出、BCrypt、拦截器、管理员登录、初始超级管理员。
