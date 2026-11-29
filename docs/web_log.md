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

## 0.3.0 — 2026-11-30

### EN
- **Main changes:** Public cake list (filter by type, search by name/code) and cake detail page (code, type, price, size, ingredients, allergens, time to make, keep time, storage tip, availability); home page shows the 4 newest cakes; admin cake CRUD (`/admin/cakes`), admin cake type management (`/admin/types`), picture upload with `/uploads/{name}` serving; new `Cake` entity, `CakeMapper` (dynamic SQL + join), `CakeService`, `CakeTypeService`, `ImageStorageService`; tests `CakeServiceTest`, `ImageStorageServiceTest`.
- **Challenges / improvements:**
  - Cakes and types are referenced by old orders, so rows cannot simply be deleted.
  - Uploaded files are a classic attack route (fake extension, script upload, `../` paths).
  - Form binding could let a request overwrite fields such as `cakeId` or `image`.
  - A bad save must not leave orphan pictures; replacing a picture must not leave the old one.
  - Page-scoped JSP variables are invisible inside `<jsp:include>`.
- **Solutions:**
  - "Delete" = **unlist** (`status` 0, hidden from customers, direct URL gives 404); types are **disabled**. "Available" for customers = listed AND stock > 0.
  - Pictures: stored outside the web app (`upload.dir`, default `~/cakeshop-uploads`), type detected from the first bytes (JPG/PNG/GIF/WEBP), client name and content-type ignored, random UUID file name, 2 MB limit, served only for names matching the UUID pattern with `nosniff`.
  - `@InitBinder` whitelist of form fields on the cake form.
  - Service removes the new picture if the DB save fails and removes the old one after a successful replace.
  - The cake card is passed to the include as a request attribute.
  - Server-side validation of code, name, type, price (>0, 2 decimals), hours, days, stock.
- **Known gaps (planned):** no CSRF tokens (0.6.0), "Add to cart" is a disabled placeholder (0.4.0), comments placeholder (0.5.0), English only (0.6.0), no pagination on the cake list, no image resizing.
- **Not verified:** not compiled or run (Maven/MySQL not installed here), including the new tests.

### 中文
- **主要改动：** 公开蛋糕列表（按类型筛选、按名称/编号搜索）和蛋糕详情页（编号、类型、价格、尺寸、配料、过敏原、制作时间、保存时间、保存方法、是否可售）；首页显示最新 4 款蛋糕；后台蛋糕增删改（`/admin/cakes`）、后台蛋糕类型管理（`/admin/types`）、图片上传及 `/uploads/{name}` 访问；新增 `Cake` 实体、`CakeMapper`（动态 SQL + 关联查询）、`CakeService`、`CakeTypeService`、`ImageStorageService`；测试 `CakeServiceTest`、`ImageStorageServiceTest`。
- **难点 / 改进点：**
  - 蛋糕和类型被历史订单引用，不能直接删除记录。
  - 文件上传是常见攻击入口（伪造扩展名、上传脚本、`../` 路径）。
  - 表单绑定可能让请求改写 `cakeId`、`image` 等字段。
  - 保存失败不能留下孤立图片；更换图片后不能残留旧图。
  - JSP 页面作用域变量在 `<jsp:include>` 中不可见。
- **解决方案：**
  - “删除” = **下架**（`status` 为 0，顾客看不到，直接访问网址返回 404）；类型则是**停用**。顾客眼中的“可售” = 已上架 且 库存 > 0。
  - 图片：存放在网站目录之外（`upload.dir`，默认 `~/cakeshop-uploads`），根据文件头识别类型（JPG/PNG/GIF/WEBP），忽略客户端文件名和 content-type，使用随机 UUID 文件名，限制 2 MB，只提供符合 UUID 格式的文件并加 `nosniff`。
  - 蛋糕表单使用 `@InitBinder` 字段白名单。
  - 数据库保存失败时删除新图片；成功替换后删除旧图片。
  - 蛋糕卡片通过 request 属性传给 include 页面。
  - 服务端校验编号、名称、类型、价格（>0，最多 2 位小数）、制作小时、保存天数、库存。
- **已知不足（计划处理）：** 暂无 CSRF 令牌（0.6.0）；“加入购物车”只是禁用的占位按钮（0.4.0）；评论为占位（0.5.0）；仅英文（0.6.0）；列表无分页；图片不做缩放。
- **未验证：** 尚未编译或运行（本机未安装 Maven/MySQL），包括新增测试。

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

## 0.4.0 — planned / 计划
### EN
- Shopping cart, confirm order, delivery/pickup, transactional order submit, admin order handling.
### 中文
- 购物车、确认订单、配送/自取、事务化提交订单、后台订单处理。
