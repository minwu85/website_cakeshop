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

## 0.2.0 — 2026-11-29

### EN
- **Main changes:** User register / sign in / sign out; admin sign in / sign out; BCrypt password hashing (`spring-security-crypto`); `UserAuthInterceptor` (protects `/account`, `/cart`, `/order`) and `AdminAuthInterceptor` (protects `/admin/**` except `/admin/login`); first super admin created from `jdbc.properties`; basic pages (home, register, login, account, admin login, admin dashboard) using the 0.1.0 style tokens in `css/style.css`; `UserServiceTest` (Mockito, no DB needed).
- **Challenges / improvements:**
  - No seed admin possible without a BCrypt hash.
  - Session fixation after login.
  - Open redirect through the "return to page" feature.
  - A customer session must never open admin pages.
  - Error messages could reveal which usernames exist.
- **Solutions:**
  - `AdminInitializer` creates the first SUPER admin at startup only if the admin table is empty and `admin.init.password` is set (8+ chars); remove it afterwards.
  - `request.changeSessionId()` on every login.
  - Return target is saved server-side and only same-site paths (`/x`, not `//x`) are followed.
  - Separate session keys (`loginUser`, `loginAdmin`) and separate interceptors.
  - One generic "Invalid username or password" message; password hash removed from the session object; output escaped with `<c:out>`; session cookie is HttpOnly.
- **Known gaps (planned):** no CSRF tokens yet and sign-out is a GET link (0.6.0 hardening); pages are English only (i18n in 0.6.0); no login attempt limit; no profile editing.
- **Not verified:** not compiled or run (Maven/MySQL not installed here), including `UserServiceTest`.

### 中文
- **主要改动：** 用户注册/登录/退出；管理员登录/退出；BCrypt 密码加密（`spring-security-crypto`）；`UserAuthInterceptor`（保护 `/account`、`/cart`、`/order`）和 `AdminAuthInterceptor`（保护除 `/admin/login` 外的 `/admin/**`）；通过 `jdbc.properties` 创建第一个超级管理员；基础页面（首页、注册、登录、账户、管理员登录、后台首页），使用 0.1.0 风格变量的 `css/style.css`；`UserServiceTest`（Mockito，无需数据库）。
- **难点 / 改进点：**
  - 没有 BCrypt 哈希就无法在 SQL 中预置管理员。
  - 登录后的 Session 固定攻击。
  - “登录后返回原页面”可能造成开放重定向。
  - 普通用户的会话绝不能打开后台页面。
  - 错误提示可能暴露哪些用户名存在。
- **解决方案：**
  - `AdminInitializer` 仅在 admin 表为空且设置了 `admin.init.password`（8 位以上）时，启动时创建第一个 SUPER 管理员；创建后请删除该配置。
  - 每次登录都调用 `request.changeSessionId()`。
  - 返回地址保存在服务端，且只跟随站内路径（`/x`，不接受 `//x`）。
  - 使用独立的会话键（`loginUser`、`loginAdmin`）和独立拦截器。
  - 统一提示“用户名或密码错误”；会话对象中清除密码哈希；输出使用 `<c:out>` 转义；会话 Cookie 设为 HttpOnly。
- **已知不足（计划处理）：** 暂无 CSRF 令牌，退出登录是 GET 链接（0.6.0 加固）；页面仅英文（0.6.0 做中英切换）；无登录次数限制；无个人资料编辑。
- **未验证：** 尚未编译或运行（本机未安装 Maven/MySQL），包括 `UserServiceTest`。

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

## 0.3.0 — planned / 计划
### EN
- Cake list and detail pages, cake types, admin cake CRUD, image upload.
### 中文
- 蛋糕列表与详情页、蛋糕分类、后台蛋糕管理、图片上传。
