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

## 2.0.0 — 2026-12-18 (release polish)

### EN
- **Main changes:** the last step of the roadmap: no new shop feature, but the whole site was checked and hardened. (1) **Dark mode** with a switch in the menu (remembers the choice, follows the computer's setting the first time, no white flash). (2) **Accessibility:** "Skip to main content" link, labelled menu and main area, the current page marked for screen readers, a clear focus ring for keyboard users, every form label tied to its field, radio groups named, messages announced (`role="alert"/"status"`), better colour contrast. (3) **Performance:** css/js/images cached for 30 days (the pages ask for `?v=<version>`, so a new version is fetched at once), text compressed on the dev server. (4) **Security review:** browser protection headers on every page and "do not store" on all private pages. (5) Version 2.0.0 everywhere, a full regression run.
- **Security review — what was already good (checked, not changed):** CSRF token on every POST; session cookie HttpOnly and a new session id after login; password-guessing lock; BCrypt passwords; the admin is re-read from the database on every request; role table for staff areas; "return to" addresses only accept local paths; uploads accept only real pictures with random names; all user text is printed with `<c:out>`; all SQL uses parameters.
- **Problem 1 (security) — no browser protection headers.** The site could be put inside another site's frame (click-jacking) and nothing stopped a browser from guessing content types. **Solution:** `SecurityHeadersFilter` adds `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, a Content-Security-Policy with `frame-ancestors 'none'; base-uri 'self'; form-action 'self'; object-src 'none'`, `Referrer-Policy` and `Permissions-Policy` to every answer.
- **Problem 2 (privacy) — private pages could be cached.** After signing out, the Back button could show the previous person's orders from the browser cache on a shared computer. **Solution:** `Cache-Control: no-store` for /account, /cart, /order, /comment, /admin, /login, /register (whole path segments only: tested that "/ordering" is not treated as private).
- **Problem 3 — 45 form labels were not connected to their fields.** A screen reader could not say which field it was in, and clicking a label did not focus the field. **Solution:** a script linked them (`for` + `id`); the click-through now checks, on 29 pages, that every label points at a real field, every image has `alt`, and no id is used twice.
- **Problem 4 (my own mistake, caught at once) — the first version of that script broke `login.jsp`.** It stopped at the first `>`, which sits inside `<c:out …/>` within an attribute, and pasted the new id into the wrong place. **Solution:** reverted the files with git and re-ran a parser that skips quoted text; the diff was read before going on.
- **Problem 5 — colour contrast.** White text on the pink button (about 3.7:1) and the pink links were below the 4.5:1 guideline. **Solution:** darker pink for buttons and links.
- **Problem 6 (found by the click-through) — the header was sent twice.** The picture controller already set `nosniff`, the filter now sets it too, so the browser got "nosniff, nosniff" and an old check failed. **Solution:** the filter is the only place.
- **Problem 7 (test detail) — the Chinese-page check changed the guest's language cookie,** and a later "account is disabled" check looked for English text. **Solution:** that check now uses its own session.
- **Verified:** 235 unit tests; click-through on fresh data 270 checks, 0 failures (16 new: headers, no-store on private pages, cache time of css/js/images, skip link and landmarks, dark switch, Chinese labels, label/alt/id checks on 29 pages); dark mode looked at in the browser (home, cake page, admin dashboard) and the switch works with saved choice.
- **Not covered / honest limits:** no real screen-reader test and no automated audit tool (axe, Lighthouse) was run; the dark colours were checked by eye only. Scripts in the pages are still inline, so the policy has no `script-src` (next step: move them into app.js and add a nonce). Bootstrap and fonts still come from a CDN without integrity hashes. For a real server over HTTPS also set the session cookie `Secure` (and SameSite) and turn on compression in Tomcat. The login lock is kept in memory (one server). No dependency vulnerability scan (OWASP) was run. The shop banner for offers (from 1.9.0) is still open.

### 中文
- **主要改动：** 路线图的最后一步：没有新的商店功能，而是把整个网站检查并加固。（1）**深色模式**：菜单里有开关（记住选择，第一次跟随电脑设置，不会闪白）。（2）**无障碍：**“跳到主要内容”链接、带名称的菜单和主体区域、为读屏软件标出当前页面、键盘用户看得见的焦点框、每个表单标签都和输入框关联、单选组有名称、提示信息会被朗读（`role="alert"/"status"`）、颜色对比更好。（3）**性能：** css/js/图片缓存 30 天（页面请求 `?v=<版本>`，所以新版本立即生效），开发服务器压缩文本。（4）**安全审查：** 每个页面都有浏览器保护头，所有私人页面“不存储”。（5）版本全部改为 2.0.0，并做了完整回归测试。
- **安全审查 — 原本就做得好的（已检查，未改动）：** 每个 POST 有 CSRF 令牌；会话 cookie 为 HttpOnly，登录后换新会话 id；猜密码锁定；BCrypt 密码；管理员每次请求都从数据库重新读取；员工区域有权限表；“返回”地址只接受本站路径；上传只接受真实图片并使用随机文件名；所有用户文字用 `<c:out>` 输出；所有 SQL 使用参数。
- **问题 1（安全）— 没有浏览器保护头。** 网站可以被放进别人网站的框架里（点击劫持），也没有阻止浏览器猜测内容类型。**解决：** `SecurityHeadersFilter` 给每个响应加上 `X-Content-Type-Options: nosniff`、`X-Frame-Options: DENY`、含 `frame-ancestors 'none'; base-uri 'self'; form-action 'self'; object-src 'none'` 的 Content-Security-Policy、`Referrer-Policy` 和 `Permissions-Policy`。
- **问题 2（隐私）— 私人页面可能被缓存。** 在共用电脑上退出登录后，“后退”按钮可能从浏览器缓存里显示上一个人的订单。**解决：** /account、/cart、/order、/comment、/admin、/login、/register 使用 `Cache-Control: no-store`（只按完整路径段匹配：已测试“/ordering”不会被当作私人页面）。
- **问题 3 — 45 个表单标签没有和输入框关联。** 读屏软件说不出当前是哪个字段，点击标签也不会聚焦输入框。**解决：** 用脚本关联（`for` + `id`）；点击检查现在会在 29 个页面上检查：每个标签都指向真实字段、每张图片都有 `alt`、没有重复 id。
- **问题 4（我自己的错误，立刻发现）— 第一版脚本弄坏了 `login.jsp`。** 它在第一个 `>` 处停止，而那个 `>` 在属性里的 `<c:out …/>` 中，于是把新 id 插到了错误位置。**解决：** 用 git 还原文件，改用会跳过引号内文字的解析器重新运行，并在继续之前检查了差异。
- **问题 5 — 颜色对比。** 粉色按钮上的白字（约 3.7:1）和粉色链接低于 4.5:1 的建议值。**解决：** 按钮和链接改用更深的粉色。
- **问题 6（点击检查发现）— 头信息被发送了两次。** 图片控制器本来就设置了 `nosniff`，过滤器现在也设置，浏览器收到“nosniff, nosniff”，导致旧检查失败。**解决：** 只保留过滤器这一处。
- **问题 7（测试细节）— 中文页面的检查改变了访客的语言 cookie，** 之后检查“账号已被禁用”时找的是英文。**解决：** 该检查改用单独的会话。
- **已验证：** 235 个单元测试；在全新数据上点击检查 270 项，0 失败（新增 16 项：保护头、私人页面 no-store、css/js/图片缓存时间、跳转链接和区域标记、深色开关、中文标签、29 个页面的标签/alt/id 检查）；在浏览器里查看了深色模式（首页、蛋糕页、管理后台），开关可用且会保存选择。
- **未覆盖 / 诚实的限制：** 没有用真实读屏软件测试，也没有运行自动审计工具（axe、Lighthouse）；深色配色只是目测。页面里的脚本仍是内联的，所以策略里没有 `script-src`（下一步：移到 app.js 并加 nonce）。Bootstrap 和字体仍来自 CDN，没有完整性哈希。真实服务器使用 HTTPS 时，还要把会话 cookie 设为 `Secure`（及 SameSite），并在 Tomcat 里开启压缩。登录锁定保存在内存（单台服务器）。没有运行依赖漏洞扫描（OWASP）。1.9.0 的“优惠横幅”仍未做。

---

## 1.9.0 — 2026-12-17 (coupons and loyalty points)

### EN
- **Main changes:** (1) **Coupon codes.** Managers and Super admins create codes under *Coupons* (percent off 1-90 or dollars off, optional minimum order, number of uses, start and end; switch on/off). (2) **Checkout box** "Coupon and points": the customer types a code and/or points, presses *Apply*, and sees what each takes off and what they pay, before placing the order. (3) **Loyalty points:** 1 point per $1 of a *completed* order; 10 points = $1 off at checkout, in steps of 10, at most half of the price after the coupon. (4) New customer page *Points* (balance and history) and a Points card on the account overview. (5) Orders show cakes, coupon and points lines above the total, in the customer's and the admin's order view.
- **How it is built:** tables `coupon`, `coupon_use` (one use per customer, key on coupon+customer), `points_ledger` (balance = SUM of changes, unique key on order+reason), and three new columns on `orders` (`discount`, `coupon_code`, `points_used`) — `sql/migrations/1.9.0.sql`. `DiscountService` holds every rule; `OrderService.placeOrder` asks it for the price and takes the coupon use and the points in the same transaction as the order. The payment row is created with the reduced price.
- **Problem 1 (security) — never trust a price from the browser.** The browser only sends *which code* and *how many points*. **Solution:** the discount is calculated again on the server from the database at the moment of ordering; the preview on the checkout page is only a preview.
- **Problem 2 (race) — the last use of a coupon, the same customer in two tabs, the same points spent twice.** **Solution:** the use is taken by one conditional `UPDATE … WHERE used_count < max_uses` (0 rows = used up); the primary key (coupon, customer) stops a second use; points are spent after locking the customer row (`SELECT … FOR UPDATE`) and the balance is checked again. All inside the order transaction, so a failure rolls everything back.
- **Problem 3 — giving things back exactly once.** A cancelled or rejected order must free the coupon and return the points, but never twice. **Solution:** `refund()` deletes the coupon use (and gives the use back) and writes one REFUND row; the unique key (order, reason) makes a second REFUND, or a second EARN, impossible.
- **Problem 4 — odd prices.** A $50 coupon on a $20 cake, a 50% coupon plus points. **Solution:** the customer always pays at least $1.00; points are limited to half of the price *after* the coupon; money uses `BigDecimal` with cents rounding.
- **Problem 5 (security) — the code typed by the customer.** **Solution:** trimmed, upper-cased, checked against `[A-Z0-9_-]{3,20}` before any lookup; SQL-looking text is just "not valid" (checked live). The checkout error says exactly why (unknown, not started, expired, minimum, used up, already used).
- **Problem 6 (found in the browser) — a misleading hint.** The box said "you can use up to 510 points" to a customer with 0 points. **Solution:** the hint is the smaller of the price rule and the points the customer owns.
- **Problem 7 — test detail.** Mockito answers 0 (not null) for an unstubbed `Integer` mapper method, which made a "no coupon" test fail. **Solution:** the test states the database's answer (null) explicitly.
- **Verified:** 232 unit tests (17 new for discounts, 1 for the discounted order); click-through on fresh data, 254 checks with 0 failures (28 new: coupon create/validate/permissions, preview, every refusal, one use per customer, cancel gives the coupon back, points earned/used/returned, totals add up); checkout page viewed in the browser.
- **Not covered:** the home-page banner for a current offer, coupons for one product only, points that expire, and e-mailing coupon codes.

### 中文
- **主要改动：**（1）**优惠码。** 经理和超级管理员在“Coupons”里创建（按百分比 1-90 或固定金额，可设最低订单、使用次数、开始和结束时间，可开关）。（2）**结账页“优惠券和积分”：** 顾客输入优惠码和/或积分，点“应用”，下单前就能看到每项减多少、实付多少。（3）**积分：** 订单**完成**后每 $1 得 1 积分；结账时 10 积分抵 $1，以 10 为单位，最多抵优惠券之后价格的一半。（4）新增顾客页面“积分”（余额和记录），账户总览里有积分卡片。（5）顾客和管理员的订单页在合计上方显示蛋糕金额、优惠券和积分行。
- **实现方式：** 新表 `coupon`、`coupon_use`（每位顾客一次，主键为优惠券+顾客）、`points_ledger`（余额 = 变动之和，订单+原因唯一键），`orders` 增加三列（`discount`、`coupon_code`、`points_used`）——见 `sql/migrations/1.9.0.sql`。所有规则都在 `DiscountService`；`OrderService.placeOrder` 向它要价格，并在订单的同一个事务里扣除优惠券次数和积分。付款记录用折后价格创建。
- **问题 1（安全）— 绝不相信浏览器给的价格。** 浏览器只发送“哪个码”和“多少积分”。**解决：** 下单时服务器根据数据库重新计算；结账页上的只是预览。
- **问题 2（并发）— 优惠券最后一次、同一顾客开两个页面、同一批积分花两次。** **解决：** 用一条带条件的 `UPDATE … WHERE used_count < max_uses` 占用次数（0 行 = 已用完）；主键（优惠券，顾客）阻止第二次使用；扣积分前先锁定顾客行（`SELECT … FOR UPDATE`）并再检查余额。全部在订单事务内，失败则整体回滚。
- **问题 3 — 只退一次。** 取消或拒绝的订单要释放优惠券、退回积分，但不能重复。**解决：** `refund()` 删除优惠券使用记录（并归还次数），只写一条 REFUND；（订单，原因）唯一键使第二次 REFUND 或第二次 EARN 都不可能。
- **问题 4 — 奇怪的价格。** $50 的券用在 $20 的蛋糕上；50% 的券再加积分。**解决：** 顾客至少支付 $1.00；积分最多抵优惠券之后价格的一半；金额用 `BigDecimal` 并按分取整。
- **问题 5（安全）— 顾客输入的优惠码。** **解决：** 先去空格、转大写，并在查询前用 `[A-Z0-9_-]{3,20}` 检查；像 SQL 的文字只会显示“无效”（已实测）。结账页的错误会准确说明原因（不存在、未开始、已过期、未达最低金额、已用完、已使用）。
- **问题 6（在浏览器里发现）— 误导的提示。** 对 0 积分的顾客显示“最多可用 510 积分”。**解决：** 提示取“价格规则”和“顾客实际拥有积分”中较小的一个。
- **问题 7 — 测试细节。** 对没有设定返回值的 `Integer` 方法，Mockito 返回 0 而不是 null，导致“没用优惠券”的测试失败。**解决：** 测试里明确写出数据库的答案（null）。
- **已验证：** 232 个单元测试（折扣新增 17 个，折后订单 1 个）；在全新数据上点击检查 254 项，0 失败（新增 28 项：优惠券创建/校验/权限、预览、每种拒绝原因、每人一次、取消后优惠券归还、积分获得/使用/退回、金额相加正确）；在浏览器里查看了结账页。
- **未覆盖：** 首页的优惠横幅、只适用于某个商品的优惠券、积分过期、用邮件发送优惠码。

---

## 1.8.0 — 2026-12-17 (reviews)

### EN
- **Main changes:** (1) **Rating breakdown** on every cake page: a big average number with stars, "Based on N review(s)", and five bars (5 stars down to 1) with the count for each. (2) **Shop replies:** staff can answer a review; the reply is shown under it for everyone ("Reply from Cake Shop"), can be edited and can be removed. (3) **Review moderation list** (admin "Reviews"): tabs with counters (All, Visible, Hidden, **Needs a reply**, **Low 1-2 stars**), a search box (cake, customer or text), a stars filter, paging (15 per page), inline reply form, Hide/Show — and after every action the admin returns to the same filtered page.
- **How it is built:** three new columns on `comment` (`reply_text`, `reply_time`, `reply_admin_id`; `sql/migrations/1.8.0.sql`); `CommentService.breakdown()` turns one `GROUP BY` query into five ready-to-draw rows; one SQL fragment serves the list and its counter with a `<choose>` on a whitelisted filter; reviews are still hidden, never deleted, so a customer cannot post twice for the same cake. Moderation stays Manager/Super only (Staff already cannot open it).
- **Problem 1 (correctness) — an empty or odd breakdown.** No reviews must not divide by zero; a rating missing from the data must still show a row with 0; a rating that is rare (1 of 501) would draw a 0% bar. **Solution:** always five rows, 5→1; no reviews gives zeros; any non-zero count gets at least a 1% sliver; ratings outside 1-5 in the database are ignored (all unit-tested).
- **Problem 2 (security) — reply text is typed by staff but shown to everyone.** **Solution:** printed with `<c:out>`; checked live with a reply containing `<i>…</i>` (shown as text). Length 1-500 enforced on the server and in the database column.
- **Problem 3 (security) — "return to the same list" address.** Same family as 1.3.0 and 1.7.0: the address comes from the browser. **Solution:** `safeBack()` accepts only `/admin/comments` or `/admin/comments?...` (not `/admin/comments/5/hide`, not `/admin/commentsX`, no `//`, backslash, spaces, control or non-ASCII characters, at most 300 characters); tested with attack strings and live with `https://evil.example/`.
- **Problem 4 — filters coming from the address bar.** **Solution:** the filter is checked against a fixed list (unknown → ALL), the star filter must be a number 1-5, the search text is trimmed, cut to 100 characters and passed as a placeholder; page numbers are clamped. A live test sends `' OR 1=1 --`, `filter=NOPE&rating=99&page=-4` and gets normal pages.
- **Problem 5 (old gap) — acting on a review that does not exist.** The old hide/show silently did nothing for a wrong id and still said "Comment hidden". **Solution:** every action first loads the review; a missing one gives "Review not found." (live-checked for hide and for reply).
- **Problem 6 (found by the click-through) — a lost quote character broke the filter query.** While writing the new SQL with a shell command, the shell ate the single quotes inside `'VISIBLE'` (and `'%'`), producing `filter == VISIBLE`, which MyBatis reads as a parameter name: the admin page answered with a database error (503). The 214 unit tests did not see it because they mock the mapper; the real click-through did, with many failures. **Solution:** fixed the five lines; lesson noted: SQL written through shell commands is checked by running the real mapper, and from now on edits like this go through script files instead of inline shell strings.
- **Problem 7 — wording.** "Based on 1 reviews" read badly in the browser; changed to "review(s)" (中文 has no plural).
- **Verified:** 214 unit tests (11 new for the breakdown, replies, whitelists, safe-back); click-through **226 checks, 0 failed** on fresh data (24 new: breakdown on the cake page, tabs and counters, each filter, SQL-looking search text, odd parameters, empty and missing-review replies, reply saved and returns to the same list, public reply shown and escaped, needs-a-reply list shrinks, hide/show with return address, missing review reported, reply removed, Staff refused, Manager allowed). Looked at in a real browser: the cake page with the bars and the reply, the admin Reviews list.
- **Not covered:** customers editing or deleting their own review, a photo on a review, and telling the customer by message when the shop replies (a good small use of the 1.6.0 messages).

### 中文
- **主要改动：** (1) 每个蛋糕页面都有**评分分布**：大号平均分和星星、“基于 N 条评价”，以及从 5 星到 1 星的五条横条和各自的数量。(2) **店家回复：** 员工可以回复评价；回复显示在评价下面，所有人可见（“蛋糕店的回复”），可以修改也可以删除。(3) **评价管理列表**（后台“Reviews”）：带计数的标签（全部、可见、已隐藏、**待回复**、**低分 1-2 星**）、搜索框（蛋糕、顾客或内容）、星级筛选、分页（每页 15 条）、行内回复表单、隐藏/显示——每次操作之后管理员都回到同一个筛选后的页面。
- **实现方式：** `comment` 表新增三列（`reply_text`、`reply_time`、`reply_admin_id`；见 `sql/migrations/1.8.0.sql`）；`CommentService.breakdown()` 把一个 `GROUP BY` 查询变成五行可直接绘制的数据；列表和它的计数共用一段 SQL，用 `<choose>` 判断白名单中的筛选值；评价仍然只隐藏不删除，所以顾客不能对同一个蛋糕再发一次。管理仍然只限经理和超级管理员（员工本来就打不开）。
- **问题 1（正确性）— 空的或奇怪的分布。** 没有评价时不能除以零；某个星级没有数据时仍要显示 0 的一行；很少见的评分（501 条里只有 1 条）会画出 0% 的横条。**解决：** 永远是 5 行（5→1）；没有评价全是 0；任何非零数量至少显示 1% 的细条；数据库里 1-5 以外的评分被忽略（全部有单元测试）。
- **问题 2（安全）— 回复由员工输入，却展示给所有人。** **解决：** 用 `<c:out>` 输出；已在线上用含 `<i>…</i>` 的回复验证（显示为文字）。长度 1-500 在服务器和数据库列中都有限制。
- **问题 3（安全）—“回到同一个列表”的地址。** 与 1.3.0、1.7.0 同类：地址来自浏览器。**解决：** `safeBack()` 只接受 `/admin/comments` 或 `/admin/comments?...`（不接受 `/admin/comments/5/hide`、`/admin/commentsX`，也不接受 `//`、反斜杠、空格、控制字符或非 ASCII 字符，最长 300 个字符）；已用攻击字符串测试，并在线上用 `https://evil.example/` 验证。
- **问题 4 — 来自地址栏的筛选条件。** **解决：** 筛选值对照固定列表检查（未知的当作“全部”），星级必须是 1-5 的数字，搜索文字去空格、截断到 100 个字符并作为占位参数传入；页码会被限制在范围内。线上测试发送了 `' OR 1=1 --`、`filter=NOPE&rating=99&page=-4`，得到的都是正常页面。
- **问题 5（旧缺口）— 操作不存在的评价。** 旧的隐藏/显示遇到错误的 id 会什么都不做，却仍然提示“评论已隐藏”。**解决：** 每个操作先读取该评价；不存在时提示“Review not found.”（隐藏和回复都已在线上验证）。
- **问题 6（点击检查发现）— 丢失的引号弄坏了筛选查询。** 用 shell 命令写新的 SQL 时，shell 吃掉了 `'VISIBLE'`（和 `'%'`）里的单引号，变成 `filter == VISIBLE`，MyBatis 把它当成参数名：后台页面返回了数据库错误（503）。214 个单元测试没发现，因为它们模拟了 mapper；真实的点击检查发现了（多项失败）。**解决：** 修好了这五行；教训：通过 shell 命令写的 SQL 必须用真实的 mapper 运行来验证，今后这类修改改用脚本文件，而不是命令行里的内联字符串。
- **问题 7 — 措辞。** “Based on 1 reviews” 在浏览器里读起来不顺；英文改为 “review(s)”（中文没有复数）。
- **已验证：** 214 个单元测试（评分分布、回复、白名单、safe-back 新增 11 个）；在全新数据上点击检查 **226 项，0 项失败**（新增 24 项：蛋糕页的评分分布、标签和计数、每个筛选、像 SQL 的搜索文字、奇怪的参数、空回复和不存在的评价、回复保存并回到同一列表、公开显示且被转义的回复、待回复列表减少、带返回地址的隐藏/显示、不存在的评价被提示、删除回复、员工被拒、经理可进入）。在真实浏览器里看过：带横条和回复的蛋糕页、后台评价列表。
- **未覆盖：** 顾客修改或删除自己的评价、评价配图、店家回复时通过消息通知顾客（正好可以小规模利用 1.6.0 的消息功能）。

---

## 1.7.0 — 2026-12-17 (customer overview, avatar, favourites)

### EN
- **Main changes:** (1) **Favourites:** a heart on every cake card and on the cake page (outline = not saved, filled = saved); guests see a heart that leads to sign-in. New page "Favourites" lists the saved cakes as normal cards. (2) **My account overview:** `/account` is now a small dashboard — avatar, member-since date, five number cards (orders, ordered so far, favourites, open custom requests, new shop replies, each a link) and the three most recent orders; the old profile form moved to `/account/profile`, and the account menu has Overview / Profile / Favourites / Addresses / Password / My orders. (3) **Profile picture:** upload (JPG/PNG/GIF/WEBP, up to 2 MB) or remove; it shows on the overview and as a small round picture next to the name in the menu; without one the first letter of the name is shown on a coloured circle.
- **How it is built:** table `favourite` (`sql/migrations/1.7.0.sql`, primary key user+cake so a cake can only be saved once), `FavouriteService`, `AvatarService`, `AccountOverviewService`, `AccountHomeController`; the avatar reuses the existing `user.pic` column and the cake-picture storage; the hearts that are filled come from one extra query per page (`SiteModelAdvice`, errors give "none").
- **Problem 1 (security) — the file name and type of an upload are not to be trusted.** **Solution:** the avatar goes through the same `ImageStorageService` as cake pictures: the type is detected from the first bytes (so `evil.png` containing text is refused, checked live), the stored name is a random UUID outside the web folder, and the picture is served with `nosniff`. `User.getAvatarUrl()` only turns names that look like our own UUID files into an address (a `../..` or `http://` value in the database gives no picture).
- **Problem 2 — orphan files.** Replacing or removing a picture must delete the old file, and a failed database update must not leave the new file behind. **Solution:** `AvatarService` saves the file, updates the row, then deletes the old file; if the update fails it deletes the new one (unit-tested for all three cases). The click-through confirms the old URL no longer exists after "Remove".
- **Problem 3 (security) — "go back to the page I was on" after tapping a heart.** The address comes from the browser. **Solution:** `safeBack()` accepts only plain site paths (starts with one `/`, no `//`, no backslash, no spaces/control/non-ASCII characters, at most 300 characters); anything else goes to the favourites page. Unit-tested with attack strings and checked live with `https://evil.example/`.
- **Problem 4 — what may be saved.** **Solution:** only existing, **listed** cakes can be added; a cake that was saved and later unlisted stays saved but is hidden from the list and can still be removed; at most 100 favourites per customer; double-adding is harmless (`INSERT IGNORE` + the primary key). A customer's favourites are private to them (checked live with a second customer).
- **Problem 5 (found by the click-through) — no feedback on the cake list and home page.** Those two pages never printed the flash messages ("Saved to your favourites", and errors such as "up to 100 favourites"), so a failed heart tap would have looked like nothing happened. This is an old gap: any message sent to those pages was silently lost. **Solution:** both pages now include the flash box; the check "Saved to your favourites" failed first and showed it.
- **Problem 6 — my own test assumption.** The first version of the click-through looked for the filled heart on page 1 of "newest first", but the test cake is the oldest and sits on page 2. **Solution:** the check goes through the cake's own page instead.
- **Problem 7 — a tool detail.** PowerShell 5.1 has no multipart upload command; the click-through builds the multipart body by hand (`Post-File`) so the avatar upload is tested over real HTTP, including the non-image case.
- **Verified:** 203 unit tests (10 new for favourites, safe-back, avatar); click-through **202 checks, 0 failed** on fresh data (19 new: guest heart, overview numbers, heart saves and returns to the same page, list page, separate favourites per customer, toggle off, missing and unlisted cake refused, no redirect to another site, non-image refused, real PNG accepted, served as `image/png` with `nosniff`, avatar in the menu, remove, old file gone). Looked at in a real browser: hearts on the cards, overview with the round picture.
- **Not covered:** drag-and-drop cropping of the picture; loyalty points (planned with coupons in 1.9.0); the heart is a normal form post, so the page reloads on each tap (a small JavaScript upgrade could make it instant).

### 中文
- **主要改动：** (1) **收藏：** 每张蛋糕卡片和蛋糕页面都有一个爱心（空心＝未收藏，实心＝已收藏）；访客看到的爱心会引导去登录。新的“收藏”页面把收藏的蛋糕显示为普通卡片。(2) **“我的账号”总览：** `/account` 现在是一个小仪表盘——头像、注册日期、五个数字卡片（订单、累计下单、收藏、未完成的定制申请、商店新回复，每个都是链接）和最近三个订单；原来的资料表单移到了 `/account/profile`，账号菜单有 总览 / 资料 / 收藏 / 地址 / 密码 / 我的订单。(3) **头像：** 可上传（JPG/PNG/GIF/WEBP，最大 2 MB）或移除；显示在总览页，以及菜单里名字旁边的小圆图；没有头像时，在彩色圆圈里显示名字的第一个字母。
- **实现方式：** 新表 `favourite`（`sql/migrations/1.7.0.sql`，主键是用户+蛋糕，所以一个蛋糕只能收藏一次）、`FavouriteService`、`AvatarService`、`AccountOverviewService`、`AccountHomeController`；头像复用现有的 `user.pic` 列和蛋糕图片的存储；哪些爱心是实心，来自每个页面多一次查询（`SiteModelAdvice`，出错时按“没有收藏”处理）。
- **问题 1（安全）— 上传文件的名字和类型不可信。** **解决：** 头像与蛋糕图片使用同一个 `ImageStorageService`：类型根据开头的字节判断（所以内容是文字的 `evil.png` 会被拒绝，已在线上验证），保存的名字是随机 UUID 且在网站目录之外，并以 `nosniff` 方式提供。`User.getAvatarUrl()` 只会把看起来是我们自己 UUID 文件的名字变成地址（数据库里是 `../..` 或 `http://` 之类的值时不会显示图片）。
- **问题 2 — 遗留文件。** 替换或移除头像时必须删除旧文件，数据库更新失败时也不能留下新文件。**解决：** `AvatarService` 先保存文件，再更新数据库行，然后删除旧文件；如果更新失败就删除新文件（三种情况都有单元测试）。点击检查还确认了“移除”之后旧地址已不存在。
- **问题 3（安全）— 点爱心后“回到刚才的页面”。** 这个地址来自浏览器。**解决：** `safeBack()` 只接受普通的站内路径（以单个 `/` 开头，没有 `//`、反斜杠、空格/控制字符/非 ASCII 字符，最长 300 个字符）；其他情况都回到收藏页。已用攻击字符串做单元测试，并用 `https://evil.example/` 在线上验证。
- **问题 4 — 什么可以收藏。** **解决：** 只有存在且**已上架**的蛋糕才能加入；已收藏后来被下架的蛋糕仍保留在收藏里，但不显示在列表中，仍可移除；每位顾客最多 100 个收藏；重复添加无害（`INSERT IGNORE` 加主键）。顾客的收藏只有自己能看到（已用第二个顾客在线上验证）。
- **问题 5（点击检查发现）— 蛋糕列表页和首页没有反馈信息。** 这两个页面从来不显示提示消息（“已加入收藏”，以及“最多 100 个收藏”之类的错误），所以点爱心失败时看起来就像什么都没发生。这是一个老缺口：发到这两个页面的任何消息都被悄悄丢掉了。**解决：** 两个页面现在都包含提示框；“已加入收藏”这项检查最先失败，才暴露了这个问题。
- **问题 6 — 我自己的测试假设。** 点击检查的第一版在“最新优先”的第 1 页找实心爱心，但测试用的蛋糕是最旧的，在第 2 页。**解决：** 改为在该蛋糕自己的页面上检查。
- **问题 7 — 工具细节。** PowerShell 5.1 没有 multipart 上传命令；点击检查手工构造 multipart 内容（`Post-File`），这样头像上传是通过真实 HTTP 测试的，包括非图片的情况。
- **已验证：** 203 个单元测试（收藏、safe-back、头像新增 10 个）；在全新数据上点击检查 **202 项，0 项失败**（新增 19 项：访客的爱心、总览数字、点爱心保存并回到同一页面、列表页、每位顾客的收藏互相独立、取消收藏、不存在和已下架的蛋糕被拒、不会跳转到其他网站、非图片被拒、真实 PNG 被接受、以 `image/png` 和 `nosniff` 提供、菜单里的头像、移除、旧文件已删除）。在真实浏览器里看过：卡片上的爱心、带圆形头像的总览。
- **未覆盖：** 拖拽裁剪头像；积分（计划与优惠券一起放在 1.9.0）；爱心是普通表单提交，每次点击页面会刷新（以后可以用一点 JavaScript 让它即时生效）。

---

## 1.6.0 — 2026-12-17 (messages)

### EN
- **Main changes:** customers and the shop can now **talk inside the site**. Customer side: a "Messages" link in the menu with a **red number** when the shop has replied; a page with "My conversations" (a "New reply" tag and Open/Closed state) and a form to start a conversation (subject, optional link to one of their own orders, text); a conversation page with chat bubbles and a reply box. Shop side: **Messages** in the admin menu with a red number of conversations waiting, an inbox with tabs (All, Unread, Open, Closed, with counters; unread ones first and in bold), a conversation page with reply, **Close** and **Reopen**. Every role may answer, including Staff (the permission table got `/admin/messages`).
- **How it is built:** tables `message_thread` and `message` (migration `sql/migrations/1.6.0.sql`); each thread keeps one "unread" flag per side, so the menu badges are a single cheap count. `MessageService` holds the rules; two controllers; four JSP pages; the badges come from `SiteModelAdvice` (a failure there gives 0 and never breaks a page).
- **Problem 1 (privacy) — a thread belongs to one customer.** **Solution:** every customer lookup checks the owner and answers "not found" (404) for anything else, for reading and for replying (unit-tested and checked live with a second customer: cannot read, cannot add a message).
- **Problem 2 (privacy) — attaching somebody else's order.** The optional "about order" field is a number from the browser. **Solution:** the server loads the order and refuses it unless it belongs to the same customer; a made-up or foreign number gets the same "not found in your orders" answer.
- **Problem 3 (security) — message text is user-controlled.** **Solution:** every message is printed with `<c:out>`, so `<b>please</b>` shows as plain text (checked live); line breaks are kept with CSS only.
- **Problem 4 — spam and runaway threads.** **Solution:** subject 3-80 and text 1-1000 characters; at most 5 open conversations per customer; at most 200 messages per conversation; a closed conversation accepts no replies from either side (the shop must reopen it, the customer starts a new one). Closing/reopening is a conditional update, so closing twice is reported instead of silently repeated.
- **Problem 5 — "read" marks.** Opening a conversation must clear its mark, and a shop reply must not leave the shop's own mark on. **Solution:** opening marks it read for that side; replying sets the other side's mark and clears your own. Found while writing the click-through: my own check opened the thread as admin first and so cleared the mark before the badge check looked, which looked like a bug but was correct behaviour; the check order was wrong.
- **Problem 6 (found in the browser) — the menu badge was one step behind.** The count is taken before the page marks the conversation read, so the conversation page itself still showed "1". **Solution:** the two conversation pages recount after marking it read (both customer and admin side). A new click-through check guards it.
- **Problem 7 — a tool slip.** My script edit for the new constructor did not match the file's Windows line endings and the build stopped with "cannot find symbol"; fixed with a line-ending-tolerant replace. Also, the click-through must be run on fresh demo data (noted in 1.5.0).
- **Verified:** 193 unit tests (11 new for messages); click-through **185 checks, 0 failed** on fresh data (35 new: sign-in needed, validation, foreign order refused, HTML escaped, other customer gets 404 and cannot add, admin and customer badges, staff reads and replies, customer sees the reply and the mark clears, closed conversation refused from both sides, reopen, 5-conversation limit, customers and guests cannot open the inbox). The pages were looked at in a real browser.
- **Not covered:** e-mail to the customer for a new reply, file/photo attachments, and real-time updates (the page must be reloaded to see a new message).

### 中文
- **主要改动：** 顾客和商店现在可以**在网站内对话**。顾客端：菜单里有“消息”链接，商店回复后出现**红色数字**；“我的对话”页面（有“新回复”标记和 进行中/已关闭 状态）和发起对话的表单（主题、可选的关联自己的某个订单、内容）；对话页面有聊天气泡和回复框。商店端：后台菜单“Messages”带有等待处理的对话数量红色数字，收件箱有标签（全部、未读、进行中、已关闭，带计数；未读的排在最前并加粗），对话页面可回复、**关闭**和**重新打开**。所有角色都能回复，包括员工（权限表增加了 `/admin/messages`）。
- **实现方式：** 新表 `message_thread` 和 `message`（迁移文件 `sql/migrations/1.6.0.sql`）；每个对话在每一方各有一个“未读”标记，所以菜单上的数字只是一次很便宜的计数。`MessageService` 保存规则；两个控制器；四个 JSP 页面；数字来自 `SiteModelAdvice`（它出错时返回 0，绝不会弄坏页面）。
- **问题 1（隐私）— 对话只属于一位顾客。** **解决：** 每次顾客查询都检查所有者，对其他情况（无论读取还是回复）返回“找不到”（404）（已有单元测试，并用第二个顾客在线上验证：不能读取，也不能追加消息）。
- **问题 2（隐私）— 关联别人的订单。** 可选的“关于订单”字段是浏览器发来的数字。**解决：** 服务器读取该订单，除非属于同一位顾客否则拒绝；编造的或别人的号码得到同样的“在你的订单中找不到”提示。
- **问题 3（安全）— 消息文字由用户控制。** **解决：** 每条消息都用 `<c:out>` 输出，所以 `<b>please</b>` 显示为纯文字（已在线上验证）；换行只用 CSS 保留。
- **问题 4 — 垃圾消息和失控的对话。** **解决：** 主题 3-80 字符，内容 1-1000 字符；每位顾客最多 5 个进行中的对话；每个对话最多 200 条消息；已关闭的对话双方都不能回复（商店需要重新打开，顾客则发起新对话）。关闭/重新打开是带条件的更新，所以重复关闭会被提示，而不是悄悄重复执行。
- **问题 5 — “已读”标记。** 打开对话必须清除它的标记，商店回复后不能让商店自己的标记仍然亮着。**解决：** 打开时该方标记清除；回复时设置对方标记并清除自己的。写点击检查时发现：我自己的检查先用管理员打开了对话，于是在检查数字之前就清除了标记，看起来像缺陷，其实行为正确；是检查的顺序错了。
- **问题 6（在浏览器里发现）— 菜单数字慢了一步。** 数字是在页面把对话标为已读之前统计的，所以对话页面本身还显示“1”。**解决：** 两个对话页面（顾客端和后台）在标为已读之后重新统计。新增的点击检查会守住这一点。
- **问题 7 — 工具失误。** 我给新构造函数写的脚本替换没有匹配文件的 Windows 换行符，构建以“找不到符号”停止；改用能容忍换行符的替换后修复。另外，点击检查必须在全新的演示数据上运行（1.5.0 已说明）。
- **已验证：** 193 个单元测试（消息新增 11 个）；在全新数据上点击检查 **185 项，0 项失败**（新增 35 项：需要登录、校验、别人的订单被拒、HTML 被转义、其他顾客得到 404 且不能追加、后台和顾客端的数字、员工读取并回复、顾客看到回复且标记清除、已关闭的对话双方都被拒、重新打开、5 个对话上限、顾客和访客不能打开收件箱）。页面也在真实浏览器里看过。
- **未覆盖：** 新回复的邮件通知、文件/图片附件，以及实时更新（要看到新消息需要刷新页面）。

---

## 1.5.0 — 2026-12-17 (staff roles)

### EN
- **Main changes:** the back office now has **three roles** instead of two: **Super admin** (everything, incl. staff accounts and the audit log), **Manager** (the whole shop: products, customers, reviews, content, orders, custom requests — but not staff accounts or the audit log) and **Staff** (only the daily work: dashboard, orders, custom cake requests, own profile and password). The admin menu shows only what the signed-in role may open and names the role next to the user name; the dashboard hides product links and the "New cake" button from Staff. New page **My profile** (real name, e-mail, phone) for every admin. New staff accounts default to the least powerful role (Staff). Old "Normal" admins become Managers (same access as before; `sql/migrations/1.5.0.sql`).
- **How it is built:** one pure class, `AdminPermissions`, holds the permission table (which role may open which URL area); `AdminRoleInterceptor` applies it to every `/admin/**` request right after the "is this admin still active" check, which re-reads the admin from the database each time. So a promotion, demotion or disabling takes effect on the very next click, with no new sign-in.
- **Problem 1 (security) — hiding a menu item is not protection.** A Staff member could still type `/admin/cakes` or post a form to `/admin/cakes/bulk`. **Solution:** the rule is enforced on the server for every URL, not in the menu; unit tests and the click-through check 9 forbidden pages and a POST with a valid form token (all answer 403).
- **Problem 2 (security) — look-alike and disguised addresses.** A prefix test like "starts with /admin/orders" would also let `/admin/orders-export` through, and tricks such as `//`, `;x=`, `%63akes` or `/orders/../cakes` could slip past a naive check. **Solution:** only whole path segments match (`/admin/orders` and `/admin/orders/...`, not `/admin/ordersx`); the path is read with Spring's `UrlPathHelper` (decodes, removes `;` parameters and doubled slashes); and paths containing `.` or `..` segments are refused outright. Tomcat already removes dot segments, but the table does not depend on that. A first unit test failed on exactly the dot-segment case and led to this extra rule.
- **Problem 3 — an unknown or empty role must get nothing.** **Solution:** the table is "deny by default": only SUPER, MANAGER (and the old NORMAL) and STAFF get access; any other value, or no admin at all, gets 403 (tested).
- **Problem 4 — an admin must not be able to promote themself through the profile page.** The old "edit admin" update also writes the role. **Solution:** the profile page uses a separate statement (`updateOwnProfile`) that can only change name, phone and e-mail; a unit test proves the role and status are not part of it, and a disabled admin cannot save at all.
- **Problem 5 (found by the click-through) — the dashboard still showed product links to Staff** (low-stock list, "New cake" button, customers/products KPI cards), which would only lead to a 403 page. **Solution:** those parts are hidden for Staff; the low-stock names stay visible but without links. The automatic check "Staff menu has no products or staff accounts" failed first and showed this.
- **Problem 6 — the old click-through is not repeatable on the same data.** Re-running it on a database that already had a run failed the "old stock number" check, because the stock was no longer the number the script expects. **Solution:** not a code bug; run it on fresh demo data (`run-site.ps1` after deleting `.demo-db`), now stated here. Making the script self-resetting would be a possible later improvement.
- **Verified:** 182 unit tests (7 new for the permission table and interceptor, 3 for the profile and the roles); click-through **156 checks, 0 failed** on fresh data (33 new: Super adds Staff and Manager, unknown role refused, Staff menu and allowed pages, 9 refused pages, POST refused with a valid token, path trick, profile save and bad e-mail, Manager allowed/refused pages, promotion and demotion effective at once, disabled staff signed out at once, audit log entry). The profile page and menu were looked at in a real browser.
- **Not covered:** per-person permission switches (roles are fixed), and Staff cannot see customers' contact details outside of an order's own page — a deliberate limit.

### 中文
- **主要改动：** 后台现在有**三种角色**，不再只有两种：**超级管理员**（一切，包括员工账号和审计日志）、**经理**（整个商店：商品、顾客、评价、内容、订单、定制申请——但不能管理员工账号和看审计日志）和**员工**（只做日常工作：仪表盘、订单、定制蛋糕申请、自己的资料和密码）。后台菜单只显示当前角色可以打开的内容，并在用户名旁边标明角色；仪表盘对员工隐藏商品链接和“New cake”按钮。所有管理员都有新的**我的资料**页面（姓名、邮箱、电话）。新建的员工账号默认是权限最小的角色（员工）。旧的“普通管理员”变成经理（权限与以前相同；见 `sql/migrations/1.5.0.sql`）。
- **实现方式：** 一个纯逻辑的类 `AdminPermissions` 保存权限表（哪个角色可以打开哪个地址区域）；`AdminRoleInterceptor` 在“该管理员是否仍然有效”的检查之后，对每个 `/admin/**` 请求应用它，而那个检查每次都会从数据库重新读取管理员。所以升级、降级或禁用在下一次点击就生效，不需要重新登录。
- **问题 1（安全）— 隐藏菜单项不等于保护。** 员工仍然可以手动输入 `/admin/cakes`，或者向 `/admin/cakes/bulk` 提交表单。**解决：** 规则在服务器上对每个地址强制执行，而不是只在菜单里；单元测试和点击检查验证了 9 个被禁止的页面，以及带有效表单令牌的 POST（全部返回 403）。
- **问题 2（安全）— 相似地址和伪装地址。** 像“以 /admin/orders 开头”这样的前缀判断也会放行 `/admin/orders-export`，而 `//`、`;x=`、`%63akes`、`/orders/../cakes` 这类花招可能绕过简单的检查。**解决：** 只匹配完整的路径段（`/admin/orders` 和 `/admin/orders/...`，不包括 `/admin/ordersx`）；用 Spring 的 `UrlPathHelper` 读取路径（它会解码、去掉 `;` 参数和重复的斜杠）；含 `.` 或 `..` 段的路径直接拒绝。Tomcat 本来就会去掉点段，但权限表不依赖这一点。第一版单元测试正是在点段这一项失败，才有了这条额外规则。
- **问题 3 — 未知或空的角色什么都不能做。** **解决：** 权限表是“默认拒绝”：只有 SUPER、MANAGER（以及旧的 NORMAL）和 STAFF 有权限；其他值，或根本没有管理员，都返回 403（已测试）。
- **问题 4 — 管理员不能通过资料页提升自己的权限。** 旧的“编辑管理员”更新语句也会写入角色。**解决：** 资料页使用单独的语句（`updateOwnProfile`），只能修改姓名、电话和邮箱；单元测试证明角色和状态不在其中，被禁用的管理员也无法保存。
- **问题 5（点击检查发现）— 仪表盘仍向员工显示商品链接**（低库存列表、“New cake”按钮、顾客/商品指标卡），点进去只会得到 403 页面。**解决：** 这些部分对员工隐藏；低库存名称仍可见，但没有链接。自动检查“员工菜单没有商品和员工账号”最先失败，才暴露了这个问题。
- **问题 6 — 旧的点击检查不能在同一份数据上重复运行。** 在已经跑过一次的数据库上再跑，会在“旧库存数字”检查上失败，因为库存已不是脚本预期的数字。**解决：** 这不是代码缺陷；请在全新的演示数据上运行（删除 `.demo-db` 后用 `run-site.ps1`），现已在此说明。以后可以让脚本自己重置数据。
- **已验证：** 182 个单元测试（权限表和拦截器新增 7 个，资料页和角色新增 3 个）；在全新数据上点击检查 **156 项，0 项失败**（新增 33 项：超级管理员添加员工和经理、未知角色被拒、员工菜单和允许的页面、9 个被拒页面、带有效令牌的 POST 被拒、路径花招、保存资料和错误邮箱、经理允许/被拒的页面、升级和降级立即生效、被禁用的员工立即登出、审计日志记录）。资料页和菜单也在真实浏览器里看过。
- **未覆盖：** 按个人设置权限开关（角色是固定的），以及员工在订单页面之外看不到顾客联系方式——这是有意的限制。

---

## 1.4.0 — 2026-12-17 (custom cake orders)

### EN
- **Main changes:** customers can now **design their own cake**. A "Custom cake" link in the menu (and a pink call-to-action band on the home page) opens a guided form: occasion, flavour, servings (2-60), date needed (at least 48 hours ahead), writing on the cake, optional budget and notes. The shop then answers with a **quote**, and the customer decides. Flow: `REQUESTED` → shop sends price (`QUOTED`) → customer accepts (`ACCEPTED`, a normal order with payment is created) — or the shop declines with a reason (`DECLINED`), or the customer cancels (`CANCELLED`). Customer pages: `/order/custom` (form + my requests) and `/order/custom/{id}` (status, price, accept with pickup/delivery, cancel). Admin pages: **Custom** in the admin menu → `/admin/custom` (status tabs with counters) and a detail page with "Send quote" / "Decline".
- **How it is built:** new table `custom_request` (migration `sql/migrations/1.4.0.sql`), `CustomRequestMapper`, `CustomRequestService`, `CustomOrderController`, `AdminCustomController`, four JSP pages, about 50 new EN/中文 texts. The customer URLs live under `/order/...`, so the existing login guard protects them without touching any configuration.
- **Problem 1 (design) — an order line needs a cake row.** `order_item.cake_id` is a foreign key to `cake`, but a custom cake is not in the catalogue. **Solution:** one hidden, never-listed cake with code `CUSTOM` (status unlisted, made on first use by the service; two requests creating it at the same moment are handled by catching the duplicate-key error and reading the row again). The order line keeps the readable snapshot name "Custom cake CR…" and the quoted price.
- **Problem 2 — the hidden cake must not leak or collect stock.** It would have shown up in the admin product list/counters, and cancelling a custom order would have "given stock back" to it. **Solution:** the admin product list, its filters and counters skip code `CUSTOM`; `incrementStock` ignores it; accepting a custom request never calls `decrementStock` (made to order, no shelf stock). It is unlisted, so the shop never shows it.
- **Problem 3 (money) — the price must not come from the browser, and a double click must not make two orders.** **Solution:** the order total is always the stored quote. Accepting first runs `UPDATE ... SET status='ACCEPTED' WHERE status='QUOTED'`; only the request that changes 1 row goes on to create the order, so a double click or two tabs create exactly one order (unit-tested with the "lost the race" case, and checked live: the second accept is refused). All of it happens in one transaction.
- **Problem 4 — quote and decline racing with the customer.** The shop could quote a request the customer just cancelled. **Solution:** quote, decline and cancel are all conditional updates (`WHERE status IN ('REQUESTED','QUOTED')`); the loser gets "no longer open" / "already closed" instead of silently overwriting. A declined request cannot be quoted afterwards (checked live).
- **Problem 5 (privacy) — customers must not read each other's requests.** **Solution:** every customer lookup checks the owner and answers "not found" (404 page) for someone else's request, the same rule as orders; checked live with a second customer. The customer cannot cancel it either.
- **Problem 6 — spam and silly input.** **Solution:** at most 3 open requests per customer; servings 2-60, writing up to 40 characters, budget 5-10000, notes up to 500, date between 48 hours and 90 days ahead, quote between $5 and $5000 rounded to cents, decline needs a reason. All checked on the server (the browser `min`/`required` attributes are only help); 13 bad inputs are unit-tested.
- **Problem 7 — a past date.** A quote could sit for days; if the wanted date has passed when the customer finally accepts, an order for the past would be created. **Solution:** accept is refused with "the date has passed, please send a new request".
- **Problem 8 — small slips found while building.** (a) The new CSS used a colour variable that does not exist (`--berry`; the real one is `--strawberry`) so the call-to-action band would have had no background; found by reading the diff, fixed before it ran. (b) "My orders" and "Custom cake" both lit up in the menu because both URLs start with `/order`; fixed by excluding `/order/custom` from the orders item. (c) The first version of my unit-test helper compared the whole exception text, but a keyed error also carries its arguments ("err.custom.tooMany [3]"); the helper now compares the key. (d) When I added the new click-through checks with a script, JavaScript's `String.replace` treated `$'` and `$&` inside my PowerShell text as special patterns and duplicated half of the file; I restored the file from git and inserted the text again with a function replacement, which does not interpret `$`.
- **Verified:** 172 unit tests (17 new for the custom flow); click-through **123 checks, 0 failed** (30 new: guest redirected to sign-in, validation errors, request, other customer gets 404, accept before quote refused, admin quote with bad/low/good price, customer sees price, delivery without address refused, accept creates the order at $120.50 with the recipe in the order remark, second accept refused, hidden cake absent from products and shop, decline needs a reason, declined request cannot be quoted, 4th open request refused, cancel and cancel-again). The form and the quoted-price page were looked at in a real browser (English and 中文 menu).
- **Not covered:** e-mail to the customer when the shop quotes (orders already send mail; quotes do not yet), and image upload for a reference photo — both are small candidates for a later version.

### 中文
- **主要改动：** 顾客现在可以**设计自己的蛋糕**。菜单里新增“定制蛋糕”链接（首页也有一条粉色的行动横幅），打开一个引导式表单：场合、口味、份数（2-60）、需要日期（至少提前 48 小时）、蛋糕上的字、选填的预算和备注。然后由店家给出**报价**，由顾客决定。流程：`REQUESTED`（已申请）→ 店家报价（`QUOTED`）→ 顾客接受（`ACCEPTED`，生成一个带付款的普通订单）——或者店家附理由拒绝（`DECLINED`），或者顾客取消（`CANCELLED`）。顾客页面：`/order/custom`（表单和我的申请）、`/order/custom/{id}`（状态、价格、接受并选择自取/配送、取消）。后台页面：后台菜单“Custom”→ `/admin/custom`（带计数的状态标签）和带“发送报价/拒绝”的详情页。
- **实现方式：** 新表 `custom_request`（迁移文件 `sql/migrations/1.4.0.sql`）、`CustomRequestMapper`、`CustomRequestService`、`CustomOrderController`、`AdminCustomController`、四个 JSP 页面、约 50 条新的中英文文字。顾客的地址都在 `/order/...` 下，所以现有的登录拦截自动保护它们，不需要改任何配置。
- **问题 1（设计）— 订单行需要一条蛋糕记录。** `order_item.cake_id` 是指向 `cake` 的外键，但定制蛋糕不在商品目录里。**解决：** 一条隐藏的、永不上架的蛋糕，编号 `CUSTOM`（状态为下架，第一次用到时由服务创建；两个请求同时创建它时，通过捕获重复键错误并重新读取来处理）。订单行保存可读的名称快照“Custom cake CR…”和报价。
- **问题 2 — 隐藏蛋糕不能露出来，也不能累积库存。** 否则它会出现在后台商品列表和计数里，而且取消定制订单时会给它“退回库存”。**解决：** 后台商品列表、筛选和计数都跳过编号 `CUSTOM`；`incrementStock` 忽略它；接受定制申请时绝不调用 `decrementStock`（按单制作，没有现货库存）。它是下架状态，所以商店前台永远不会显示。
- **问题 3（金额）— 价格不能来自浏览器，双击不能产生两个订单。** **解决：** 订单总价永远取自保存的报价。接受时先执行 `UPDATE ... SET status='ACCEPTED' WHERE status='QUOTED'`；只有改到 1 行的那个请求才会继续创建订单，所以双击或两个标签页只会产生一个订单（已用“竞争失败”的情况做单元测试，并在线上验证：第二次接受被拒绝）。整个过程在一个事务里。
- **问题 4 — 报价、拒绝与顾客操作的竞争。** 店家可能给顾客刚取消的申请报价。**解决：** 报价、拒绝、取消都是带条件的更新（`WHERE status IN ('REQUESTED','QUOTED')`）；失败的一方会看到“已不再开放/已结束”，而不是悄悄覆盖。已拒绝的申请之后不能再报价（已在线上验证）。
- **问题 5（隐私）— 顾客不能看到别人的申请。** **解决：** 每次顾客查询都检查所有者，对别人的申请返回“找不到”（404 页面），规则与订单相同；已用第二个顾客在线上验证。他也不能取消别人的申请。
- **问题 6 — 垃圾提交和奇怪的输入。** **解决：** 每位顾客最多 3 个未完成申请；份数 2-60，蛋糕上的字最多 40 字符，预算 5-10000，备注最多 500，日期在 48 小时到 90 天之间，报价在 $5 到 $5000 之间并四舍五入到分，拒绝必须写理由。全部在服务器上检查（浏览器的 `min`/`required` 只是辅助）；13 种错误输入有单元测试。
- **问题 7 — 过期日期。** 报价可能放几天；如果顾客终于接受时想要的日期已过，就会生成一个过去日期的订单。**解决：** 此时拒绝接受，提示“日期已过，请重新提交申请”。
- **问题 8 — 开发中发现的小失误。** (a) 新 CSS 用了不存在的颜色变量（`--berry`，真正的是 `--strawberry`），行动横幅会没有背景；读代码差异时发现，运行前就改了。(b) 菜单里“我的订单”和“定制蛋糕”同时高亮，因为两个地址都以 `/order` 开头；让订单项排除 `/order/custom`。(c) 我的单元测试辅助函数第一版比较整段异常文字，但带键的错误还带着参数（“err.custom.tooMany [3]”）；现在只比较键。(d) 用脚本加入新的点击检查时，JavaScript 的 `String.replace` 把我 PowerShell 文本里的 `$'` 和 `$&` 当作特殊模式，把半个文件复制了一遍；我从 git 恢复了文件，并改用函数式替换（不解释 `$`）重新插入。
- **已验证：** 172 个单元测试（定制流程新增 17 个）；点击检查 **123 项，0 项失败**（新增 30 项：访客被带到登录页、校验错误、提交申请、其他顾客得到 404、报价前接受被拒、后台用错误/过低/正确的价格报价、顾客看到价格、配送没有地址被拒、接受后以 $120.50 生成订单且订单备注里有蛋糕要求、第二次接受被拒、隐藏蛋糕不在商品列表和商店里、拒绝必须有理由、已拒绝的申请不能报价、第 4 个未完成申请被拒、取消与重复取消）。表单和已报价页面在真实浏览器里看过（英文和中文菜单）。
- **未覆盖：** 店家报价时给顾客发邮件（订单已经会发邮件，报价还没有），以及参考图片上传——都是以后版本的小候选项。

---

## 1.3.0 — 2026-12-17 (product management)

### EN
- **Main changes:** the admin "Products" page is now a real working table:
  - **State tabs with counters** (All, Listed, Unlisted, Low stock, Sold out), **search** by name or code, **type filter**, **sort** (newest, name, price up/down, stock fewest/most) and **paging** (20 per page).
  - Each row: picture, name with its badge, code, type, price, **quick stock box** (type a number, press the tick), a "low" / "0" warning, listed state, and View / Edit / Unlist buttons.
  - **Bulk actions** on ticked rows: list, unlist, set the badge (Bestseller / New / Seasonal) or remove it; a "tick all" box; the page remembers your filters after every action.
- **Problem 1 (design risk) — a quick stock edit could undo sales.** Same family as the 1.0.0 bug: the admin sees "stock 10", a customer buys 2, the admin saves "12" and the shop thinks 12 while 8 are really left. **Solution:** the update is `UPDATE cake SET stock = ? WHERE cake_id = ? AND stock = <the number the admin saw>`. If a sale changed it meanwhile, 0 rows change and the admin is told "The stock was changed meanwhile ... check the new number and try again". Unit-tested, and the click-through checks it with an old number.
- **Problem 2 (design risk) — forms cannot be nested in HTML.** The table has one small stock form per row and a bulk form for the ticked rows; wrapping the table in the bulk form would put forms inside a form (the browser silently breaks them). **Solution:** the bulk form is a separate bar above the table and the row tick boxes join it with the HTML5 `form="bulk"` attribute.
- **Problem 3 (security) — the "return to the same page" address.** After an action the admin returns to the filtered list; the address comes from the browser, so it could be abused to redirect somewhere else. **Solution:** `safeBack()` accepts only addresses inside `/admin/cakes` (not `//host`, not `https://`, no line breaks, not other admin pages). Unit-tested with attack strings and also checked live.
- **Problem 4 — bulk actions and SQL.** A list of ids in SQL must never be built from text. **Solution:** MyBatis `<foreach>` with `#{id}` placeholders; the actions are a fixed list (`LIST, UNLIST, TAG_...`), an unknown action, an empty selection or more than 100 cakes is refused with a message. Sort order and state of the table are checked against whitelists, so text like `name; DROP TABLE cake` never reaches SQL (tested).
- **Problem 5 — the click-through script could not send the same field twice** (`ids=3&ids=4`), because a PowerShell hashtable has one value per key. **Solution:** a small `Post-Raw` helper that sends the form body as text.
- **Problem 6 — testing a package-private method.** `safeBack` is deliberately not public. **Solution:** a tiny helper class in the test folder in the same package.
- **Verified:** 155 unit tests, 93 click-through checks (filters, search, sorting, quick stock incl. conflict and negative number, bulk unlist/list/badge, empty/unknown/hostile input, 404 for an unlisted cake), and the page was looked at in a real browser. No defect was found by the tests this time; the problems above were designed against before they could happen, as the earlier versions had taught.

### 中文
- **主要改动：** 后台“商品”页现在是一个真正好用的表格：
  - **带计数的状态标签**（全部、已上架、已下架、低库存、售罄）、按名称或编号**搜索**、**类型筛选**、**排序**（最新、名称、价格高低、库存多少）和**分页**（每页 20 条）。
  - 每一行：图片、名称和角标、编号、类型、价格、**快速库存框**（输入数字，点对勾）、“low”/“0”提醒、上架状态，以及 查看 / 编辑 / 下架 按钮。
  - 对勾选的行进行**批量操作**：上架、下架、设置角标（热卖/新品/当季）或移除角标；有“全选”框；每次操作后页面都会记住你的筛选条件。
- **问题 1（设计风险）— 快速改库存可能抹掉销量。** 与 1.0.0 的 bug 同类：管理员看到“库存 10”，顾客买了 2 个，管理员保存“12”，商店就以为有 12 个，实际只剩 8 个。**解决：** 更新语句是 `UPDATE cake SET stock = ? WHERE cake_id = ? AND stock = <管理员看到的数字>`。如果期间有销售改变了库存，就不会更新任何行，并提示管理员“库存在此期间被修改……请核对新的数字后重试”。已有单元测试，点击检查也用旧数字验证了。
- **问题 2（设计风险）— HTML 中表单不能嵌套。** 表格每行有一个小的库存表单，另有一个批量操作表单；如果用批量表单包住整个表格，就成了表单套表单（浏览器会悄悄把它们弄坏）。**解决：** 批量表单是表格上方独立的一条工具栏，每行的勾选框通过 HTML5 的 `form="bulk"` 属性加入它。
- **问题 3（安全）—“回到原页面”的地址。** 操作之后管理员回到筛选后的列表；这个地址来自浏览器，可能被利用来跳转到别处。**解决：** `safeBack()` 只接受 `/admin/cakes` 内的地址（不接受 `//host`、`https://`、含换行的值、其他后台页面）。已用攻击字符串做单元测试，并在线上验证。
- **问题 4 — 批量操作与 SQL。** SQL 中的 id 列表绝不能用文本拼接。**解决：** 使用 MyBatis 的 `<foreach>` 和 `#{id}` 占位符；操作是固定列表（`LIST, UNLIST, TAG_...`），未知操作、空选择或超过 100 个蛋糕都会被拒绝并提示。表格的排序和状态用白名单检查，所以 `name; DROP TABLE cake` 这样的文字永远到不了 SQL（已测试）。
- **问题 5 — 点击检查脚本无法两次发送同一个字段**（`ids=3&ids=4`），因为 PowerShell 哈希表每个键只有一个值。**解决：** 写了一个小的 `Post-Raw` 函数，把表单内容作为文本发送。
- **问题 6 — 测试包级私有方法。** `safeBack` 故意不是 public。**解决：** 在测试目录同一个包里放一个很小的辅助类。
- **已验证：** 155 个单元测试，93 项点击检查（筛选、搜索、排序、快速库存包括冲突和负数、批量下架/上架/角标、空的/未知的/恶意的输入、已下架蛋糕返回 404），页面也在真实浏览器里看过。这次测试没有发现缺陷；上面的问题都是在发生之前，按前几个版本的教训提前防范的。

---

## 1.2.0 — 2026-12-17 (admin dashboard)

### EN
- **Main changes:** the admin area has its own look (dark top bar, "ADMIN" badge, menu with icons and the current page highlighted) and a real **dashboard**: six KPI cards (sales today, orders waiting, revenue, customers + new in 7 days, cakes on sale, low stock), a **sales bar chart for the last 7 days**, order counts per status (each links to the filtered order list), **best sellers**, **latest orders** and a **low-stock list**. The cake form got a "badge" selector (Bestseller / New / Seasonal) and shows the picture of demo cakes too. Menu groups: Dashboard, Orders, Products (cakes + types), Customers, Reviews, Content (blog + team), Staff and Audit log (Super Admin only), Password.
- **How it is built:** one SQL statement with sub-queries gives all counters (`DashboardMapper.kpis`), three small queries give the chart, the status counts and the best sellers; `DashboardService` turns them into ready-to-draw rows (percent heights). Charts are plain HTML/CSS, no JavaScript library. Cancelled and rejected orders never count as sales.
- **Problem 1 — all chart bars were full height.** The bar element used the class name `col`, which Bootstrap already defines as `flex: 1 0 0%`; in a column layout it stretched every bar. **Solution:** a name of our own (`barfill`). Found by looking at the page in the browser, not by a test.
- **Problem 2 — the language button in the dark admin bar was an empty white pill** (white text on white). **Solution:** a dark text colour for that button in the admin theme.
- **Problem 3 — a number "1 orders today".** **Solution:** wording "Orders today: 1".
- **Problem 4 — dates from MySQL come in two Java types** (`java.sql.Date`, `LocalDate`) depending on driver settings. **Solution:** `DashboardService` accepts both; a unit test covers both. Days without orders are filled in so the chart always has 7 bars (tested, including "no orders at all" without dividing by zero and a tiny day still getting a visible bar).
- **Verified:** 147 unit tests; the click-through now has 78 checks (dashboard sections, cart badge, sorting, related cakes, demo pictures); the dashboard was looked at in a real browser.

### 中文
- **主要改动：** 后台有了自己的外观（深色顶栏、“ADMIN”标记、带图标并高亮当前页的菜单），以及真正的**仪表盘**：六张关键数字卡片（今日销售额、待处理订单、营收、顾客数及 7 天新增、在售蛋糕、低库存）、**最近 7 天销售柱状图**、各状态的订单数（点击进入筛选后的订单列表）、**热卖排行**、**最新订单**和**低库存列表**。蛋糕表单新增“角标”选择（热卖 / 新品 / 当季），并能显示演示蛋糕的图片。菜单分组：仪表盘、订单、商品（蛋糕 + 类型）、顾客、评价、内容（博客 + 团队）、员工和审计日志（仅超级管理员）、密码。
- **实现方式：** 一条带子查询的 SQL 给出所有计数（`DashboardMapper.kpis`），另外三个小查询分别给出图表、状态计数和热卖；`DashboardService` 把它们整理成可直接绘制的行（百分比高度）。图表是纯 HTML/CSS，没有使用 JavaScript 库。已取消和已拒绝的订单不计入销售。
- **问题 1 — 图表柱子全都是满高。** 柱子元素用了类名 `col`，而 Bootstrap 已经定义了 `flex: 1 0 0%`；在纵向布局里它把每根柱子都拉满。**解决：** 改用自己的名字（`barfill`）。这是在浏览器里看页面发现的，测试发现不了。
- **问题 2 — 深色后台顶栏里的语言按钮是一个空白的白色胶囊**（白字配白底）。**解决：** 在后台主题里给该按钮使用深色文字。
- **问题 3 — “1 orders today”的语法。** **解决：** 改为“Orders today: 1”。
- **问题 4 — MySQL 的日期在 Java 里有两种类型**（`java.sql.Date`、`LocalDate`，取决于驱动设置）。**解决：** `DashboardService` 两种都接受，并有单元测试。没有订单的日期会被补齐，因此图表总是 7 根柱子（已测试，包括“完全没有订单”时不除以零，以及金额很小的一天仍有可见的柱子）。
- **已验证：** 147 个单元测试；点击检查现在有 78 项（仪表盘各部分、购物车角标、排序、相关蛋糕、演示图片）；仪表盘已在真实浏览器里查看。

---

## 1.1.0 — 2026-12-17 (storefront redesign, 18 demo cakes)

### EN
- **Why:** the first pages worked but looked plain. Research on bakery sites (Webflow, HubSpot, Hostinger, KrishaWeb design guides; Typeform / Jotform / Paperform cake-order templates) pointed to: a photo-led hero, shopping by **occasion**, short consistent product cards, social proof, a guided "customise and order" path and a simple ordering flow. The numbers in those articles are vendor claims and were not verified; only the ideas were used. Plan for everything up to 2.0.0: [ROADMAP_2.0.md](ROADMAP_2.0.md).
- **Main changes:**
  - **New design system** (`css/style.css`): cream paper background, strawberry-pink call-to-action, cocoa text, pastel tiles per occasion, Playfair Display headings, round shapes, soft shadows, hover lift and picture zoom, scroll fade-in (respects "reduce motion"), sticky blurred menu, big dark footer.
  - **Home page:** hero with a large cake picture and floating badges, **occasion tiles** (emoji per type), **Bestsellers**, "How ordering works" in 3 steps, **New arrivals**, call-to-action band, **Seasonal specials**, "Why people love our cakes", and the newest **real** customer reviews (shown only when they exist - no invented reviews).
  - **Cake list:** page banner, occasion **filter chips**, search box, **sort** (newest, top rated, price low/high, name), cards with picture, badge (Bestseller / New / Seasonal / Sold out), type, rating, making time, price and a round **quick-add "+" button**; the whole card is clickable.
  - **Cake page:** big picture, badge, rating, price, fact boxes (size, time to make, keeps for, availability), quantity stepper, fold-out ingredients / allergens / storage, **"You may also like"**, breadcrumb.
  - **Menu:** active page highlighted, **cart count badge**, account name, language pill, mobile menu.
  - **18 demo cakes in 8 occasions** (`sql/demo-cakes.sql`) with **original SVG pictures** drawn by `tools/make-cake-art.js` (Node.js): birthday, chocolate, fruit, cheesecake, wedding, celebration, seasonal and cupcakes. New column `cake.tag` (badge) and `sql/migrations/1.1.0.sql`. `run-site.ps1` loads the demo cakes automatically.
  - Texts: about 75 new keys, English and 中文 (292 in total, checked for equality by a test).
- **Problem 1 — pictures for the demo cakes.** Stock photos have licences and web links can disappear. **Solution:** the artwork is generated by a script (`tools/make-cake-art.js`: layers, drips, toppings such as strawberries, candles, roses, lemons, pearls, cupcakes, with a seeded random generator so the files are stable). It is original, small (2-8 KB each), sharp at any size and easy to change. `Cake.getImageUrl()` serves uploaded pictures (UUID names) from `/uploads` and demo art from `/images/cakes`. Real photos can be uploaded by the admin at any time.
- **Problem 2 — every redirect got `?cartCount=0` appended** (seen in the browser address bar after signing in). The cart count is added to the model of every page with `@ControllerAdvice`; Spring appends simple model values to `redirect:` addresses. **Solution:** `<mvc:annotation-driven ignore-default-model-on-redirect="true"/>`; flash messages still work. Added a click-through check that the address after sign-in has no stray query string.
- **Problem 3 — the page can be wider than the screen** (horizontal scrollbar) because the full-width hero uses `100vw`, which includes the scrollbar. **Solution:** `overflow-x: hidden` on the body.
- **Problem 4 — the menu does not know which page it is on after a forward.** Spring MVC forwards to the JSP, so `servletPath` becomes `/WEB-INF/jsp/...`. **Solution:** the header reads the original address from `javax.servlet.forward.servlet_path`; it is used to highlight the menu, to switch the admin theme on, and to choose the footer.
- **Problem 5 — occasion tiles broke into 6 + 2.** **Solution:** 4 columns (2 on phones), so 8 occasions form two even rows.
- **Problem 6 — the cakes looked small in their pictures and the cupcakes tiny.** **Solution:** the SVG view box was cropped closer (`viewBox="60 78 480 384"`) and cupcakes are drawn 30 % larger.
- **Problem 7 — browsers kept the old stylesheet.** **Solution:** the CSS/JS links carry a version (`?v=1.2.0`) that changes with each release.
- **Problem 8 — 18 cakes no longer fit on one page** (12 per page), so the click-through that searched for the first demo cake on page 1 failed. **Solution:** the check now looks for the newest cake; sort order and filters got their own checks.
- **Problem 9 — a template mistake caught at once:** `footer.jsp` used the `c:` tag before declaring it. **Solution:** the `taglib` lines come first.
- **Problem 10 — a mobile screenshot looked cut off.** Measuring the page with JavaScript showed the layout is exactly 375 px wide with nothing overflowing; the screenshot tool, not the page, was cropping. No change needed (noted so nobody chases it again).
- **Problem 11 — a leftover test MySQL blocked the port** on the next start. **Solution:** `run-site.ps1 -Stop` finds it by its data folder and stops it.
- **Verified:** looked at the home page, list and cake page in a real browser (English, 中文, phone size) and ran the click-through.

### 中文
- **为什么：** 最初的页面能用但很普通。对烘焙网站的调研（Webflow、HubSpot、Hostinger、KrishaWeb 的设计指南；Typeform / Jotform / Paperform 的蛋糕订单模板）指向：以图片为主的首屏、按**场合**选购、简短统一的商品卡片、社会认同（评价）、引导式的“定制下单”流程和简单的下单流程。文章里的数字是厂商的说法，未经核实，只采用其思路。到 2.0.0 的整体计划见 [ROADMAP_2.0.md](ROADMAP_2.0.md)。
- **主要改动：**
  - **全新的设计体系**（`css/style.css`）：奶油色背景、草莓粉色的行动按钮、可可色文字、每个场合一种柔和色块、Playfair Display 标题、圆角、柔和阴影、悬停上浮和图片放大、滚动淡入（遵守“减少动态效果”设置）、带模糊效果的吸顶菜单、深色的大页脚。
  - **首页：** 带大蛋糕图片和浮动标签的首屏、**场合入口**（每种类型一个表情符号）、**热卖**、三步“如何下单”、**新品上架**、行动号召横幅、**当季特供**、“为什么大家喜欢我们的蛋糕”，以及最新的**真实**顾客评价（有才显示——不编造评价）。
  - **蛋糕列表：** 页面横幅、按场合的**筛选标签**、搜索框、**排序**（最新、好评、价格高低、名称）、带图片/角标（热卖/新品/当季/售罄）/类型/评分/制作时间/价格的卡片，以及圆形的**快速加入按钮“+”**；整张卡片都可点击。
  - **蛋糕详情页：** 大图、角标、评分、价格、信息方块（尺寸、制作时间、保存时间、库存）、数量加减器、可展开的配料/过敏原/保存方法、**“你可能还喜欢”**、面包屑。
  - **菜单：** 高亮当前页、**购物车数量角标**、账户名、语言按钮、手机菜单。
  - **8 个场合共 18 款演示蛋糕**（`sql/demo-cakes.sql`），**原创 SVG 图片**由 `tools/make-cake-art.js`（Node.js）绘制：生日、巧克力、水果、芝士、婚礼、庆典、当季和纸杯蛋糕。新增列 `cake.tag`（角标）和 `sql/migrations/1.1.0.sql`。`run-site.ps1` 会自动导入演示蛋糕。
  - 文字：新增约 75 个键，中英文（共 292 个，由测试检查两边一致）。
- **问题 1 — 演示蛋糕的图片。** 图库照片有版权，网络链接也可能失效。**解决：** 用脚本生成图片（`tools/make-cake-art.js`：蛋糕层、淋面、各种装饰如草莓、蜡烛、玫瑰、柠檬、珍珠糖、纸杯蛋糕，使用带种子的随机数，所以文件稳定）。图片原创、很小（每张 2-8 KB）、任何尺寸都清晰、也容易修改。`Cake.getImageUrl()` 把上传的图片（UUID 文件名）放在 `/uploads`，演示图放在 `/images/cakes`。管理员随时可以上传真实照片。
- **问题 2 — 每次重定向后地址都被加上 `?cartCount=0`**（登录后在浏览器地址栏看到）。购物车数量通过 `@ControllerAdvice` 放进每个页面的 model，而 Spring 会把简单的 model 值追加到 `redirect:` 地址上。**解决：** `<mvc:annotation-driven ignore-default-model-on-redirect="true"/>`；flash 提示仍然有效。并在点击检查中加入“登录后地址没有多余查询参数”的检查。
- **问题 3 — 页面可能比屏幕宽**（出现横向滚动条），因为全宽的首屏使用了包含滚动条的 `100vw`。**解决：** 给 body 加 `overflow-x: hidden`。
- **问题 4 — 转发之后菜单不知道当前页面是哪一个。** Spring MVC 转发到 JSP，`servletPath` 变成 `/WEB-INF/jsp/...`。**解决：** 页头读取 `javax.servlet.forward.servlet_path` 中的原始地址，用来高亮菜单、切换后台主题、选择页脚。
- **问题 5 — 场合入口排成 6 + 2。** **解决：** 改为 4 列（手机 2 列），8 个场合正好两行。
- **问题 6 — 蛋糕在图片里显得小，纸杯蛋糕更小。** **解决：** SVG 的 viewBox 裁得更近（`viewBox="60 78 480 384"`），纸杯蛋糕放大 30%。
- **问题 7 — 浏览器一直使用旧样式表。** **解决：** CSS/JS 链接带版本号（`?v=1.2.0`），每次发布更新。
- **问题 8 — 18 款蛋糕一页放不下**（每页 12 款），原来在第 1 页搜索第一款演示蛋糕的点击检查失败了。**解决：** 检查改为查找最新的蛋糕；排序和筛选各增加了检查。
- **问题 9 — 立刻发现的模板错误：** `footer.jsp` 在声明 `c:` 标签之前就使用了它。**解决：** 把 `taglib` 行放在最前面。
- **问题 10 — 手机截图看起来被截断。** 用 JavaScript 测量后发现布局正好是 375 px 宽，没有任何内容溢出；是截图工具在裁剪，不是页面的问题。无需修改（记录在此，以免有人再去查）。
- **问题 11 — 遗留的测试 MySQL 占用了端口**，下次启动失败。**解决：** `run-site.ps1 -Stop` 通过数据目录找到它并停止。
- **已验证：** 在真实浏览器里查看了首页、列表页和蛋糕页（英文、中文、手机尺寸），并运行了点击检查。

---

## 1.0.1 — 2026-12-17 (run the website with one command; friendly error pages)

### EN
- **Goal:** the owner wants to run the website, not only to see it tested. On the owner's machine MySQL80 was stopped (starting it needs administrator rights) and `jdbc.properties` still held the placeholder password, so every page that reads data showed a raw HTTP 500 error page.
- **Main changes:**
  - **`run-site.ps1`** - one command: finds JDK and Maven, starts a **private demo MySQL** (own data folder `.demo-db\`, port 3399, only reachable from this computer, generated passwords), loads `schema.sql` + `seed.sql` on the first run, compiles, starts the embedded Tomcat 9 and prints the site and admin addresses with the generated admin password. Ctrl+C stops everything. `-UseMyMySQL` uses the owner's own MySQL and `jdbc.properties` instead (with clear messages if MySQL is stopped or the password is still the placeholder); `-Stop` stops a demo MySQL left behind; `-Port` changes the web port.
  - **Friendly error pages:** if the database cannot be reached the visitor sees "We cannot reach our kitchen right now" (HTTP 503, English or 中文) instead of an error with a stack trace; 403 and 404 and 500 have a normal page too. Details go to the server log only.
  - Database connection attempts give up after **5 seconds** instead of 30, so that page appears quickly.
- **Problem 1 — the raw HTTP 500 when the database is down** (the bug seen when trying to run the site). **Solution:** a `@ControllerAdvice` turns every `DataAccessException` into the 503 page; `web.xml` maps 403/404/500 to one error page; a wiring test (`whenTheDatabaseIsDownVisitorsGetAFriendlyPageNotAStackTrace`) proves it and also checks that pages that need no data still work.
- **Problem 2 — PowerShell stops on harmless messages from programs.** `mysqld --initialize-insecure` prints normal progress text on the error stream; with `$ErrorActionPreference = 'Stop'` PowerShell 5.1 turned that into a fatal error. **Solution:** a small `Invoke-Native` helper runs such programs with errors set to "Continue" and the script checks `$LASTEXITCODE` itself.
- **Problem 3 — a half-finished first run could not be repeated.** The script died after creating the data folder, so the next run found a folder but no password file. **Solution:** "first run" now means "no password file yet": the data folder is wiped and created again.
- **Problem 4 — stopping MySQL on Windows left a process behind.** The process that was started had a child process (the real server); stopping only the recorded PID left the server running on port 3399. **Solution:** the demo MySQL is found by its data-folder path in the command line (so the owner's own MySQL service can never be hit), asked to `SHUTDOWN` properly with the generated password, and killed only if that fails. Tested: no process and no listening port remain.
- **Problem 5 — a leftover test server of mine.** An earlier private MySQL used while testing 1.0.0 was still running (same wrapper/child effect). It was identified by its data folder in the temporary directory and stopped.
- **Verified:** from an empty folder the script needs about 35 seconds to a working site; the 67-step click-through passes against it; with MySQL stopped `/cakes` returns 503 with the friendly page after 5.3 s, `/login` still works; `-Stop` leaves nothing running.
- **Still needed for the owner's own MySQL (optional):** start the `MySQL80` service from an administrator PowerShell (`net start MySQL80`), put the password into `jdbc.properties`, load `sql\schema.sql` and `sql\seed.sql`, then `.\run-site.ps1 -UseMyMySQL`.

### 中文
- **目标：** 你想真正把网站运行起来，而不只是看测试结果。你的机器上 MySQL80 是停止状态（启动需要管理员权限），`jdbc.properties` 里还是占位密码，所以所有要读数据的页面都会显示原始的 HTTP 500 错误页。
- **主要改动：**
  - **`run-site.ps1`**——一条命令：自动找到 JDK 和 Maven，启动**私有演示 MySQL**（独立数据目录 `.demo-db\`、3399 端口、只有本机可访问、随机生成密码），首次运行时导入 `schema.sql` + `seed.sql`，编译，启动内嵌 Tomcat 9，并显示网站地址和管理员地址及随机生成的管理员密码。按 Ctrl+C 全部停止。`-UseMyMySQL` 改用你自己的 MySQL 和 `jdbc.properties`（MySQL 未启动或密码仍是占位符时会给出清楚的提示）；`-Stop` 停止遗留的演示 MySQL；`-Port` 修改网页端口。
  - **友好的错误页面：** 数据库连不上时，访客看到“暂时无法连接到我们的厨房”（HTTP 503，中英文），而不是带堆栈信息的错误；403、404、500 也有正常的页面。详细信息只写入服务器日志。
  - 数据库连接尝试 **5 秒**后放弃（原来是 30 秒），错误页面很快出现。
- **问题 1 — 数据库不可用时显示原始 HTTP 500**（尝试运行网站时看到的 bug）。**解决：** 用 `@ControllerAdvice` 把所有 `DataAccessException` 转成 503 页面；`web.xml` 把 403/404/500 映射到同一个错误页；用装配测试（`whenTheDatabaseIsDownVisitorsGetAFriendlyPageNotAStackTrace`）证明这一点，并检查不需要数据的页面仍然正常。
- **问题 2 — PowerShell 因程序的无害输出而中止。** `mysqld --initialize-insecure` 会在错误输出流中打印正常的进度信息；`$ErrorActionPreference = 'Stop'` 时 PowerShell 5.1 把它当成致命错误。**解决：** 用小函数 `Invoke-Native` 在“继续”模式下运行这类程序，由脚本自己检查 `$LASTEXITCODE`。
- **问题 3 — 半途失败的首次运行无法重来。** 脚本在创建数据目录后中断，下一次运行发现有目录却没有密码文件。**解决：** “首次运行”改为“还没有密码文件”：清空数据目录并重新创建。
- **问题 4 — 在 Windows 上停止 MySQL 会遗留进程。** 启动的进程有一个子进程（真正的服务器），只停止记录的 PID 会让服务器继续占用 3399 端口。**解决：** 通过命令行里的数据目录路径找到演示 MySQL（因此绝不会误伤你自己的 MySQL 服务），用生成的密码正常执行 `SHUTDOWN`，失败才强制结束。已测试：不再有遗留进程和监听端口。
- **问题 5 — 我自己遗留的测试服务器。** 测试 1.0.0 时用的私有 MySQL 仍在运行（同样的外壳/子进程现象）。通过它在临时目录中的数据目录识别出来并已停止。
- **已验证：** 从空目录开始，脚本约 35 秒即可得到可用的网站；67 步点击检查对其全部通过；MySQL 停止时 `/cakes` 在 5.3 秒后返回 503 和友好页面，`/login` 仍可使用；`-Stop` 后没有任何进程遗留。
- **使用你自己的 MySQL（可选）还需要：** 用管理员 PowerShell 启动 `MySQL80` 服务（`net start MySQL80`），把密码填进 `jdbc.properties`，导入 `sql\schema.sql` 和 `sql\seed.sql`，然后运行 `.\run-site.ps1 -UseMyMySQL`。

---

## 1.0.0 — 2026-12-16 (verified on real MySQL and Tomcat 9)

### EN
- **What was done:** the database tests and a full click-through were run for the first time, on a **private throw-away MySQL 8** started by the assistant (own data folder, port 3399, generated password; the owner's MySQL80 and password were not used or touched) and on the embedded **Tomcat 9.0.98**. Result: schema and sample data load without errors (14 tables); **5 database tests pass**; the **67-step click-through passes** (`tools/clickthrough.ps1`: public pages, English/中文, register, sign-in, profile, address book, cart, order, demo payment, admin order handling through all states, review, customer disable, CSRF, 404, access rules, picture upload). All 140 tests pass.
- **Problem 1 — the owner's MySQL could not be used.** The service was stopped (starting it needs administrator rights) and `jdbc.properties` still had the placeholder password; passwords must not be guessed.
  **Solution:** a second MySQL server from the same installation, started with `--no-defaults`, its own data folder in a temporary directory, port 3399 and `127.0.0.1` only, root password generated for the test. Stopped again after the run. Written up in `BUILD_AND_RUN.md` section 4a.
- **Problem 2 — `Start-Process` split the MySQL path** `...\MySQL Server 8.0` at the space ("Too many arguments (first extra is 'Server')"). **Solution:** quote the value inside the argument (`"--basedir=`"$base`""`).
- **Problem 3 — Maven could not receive the JDBC URL.** `-Djdbc.url=...&...` was cut at the `&` because `mvn.cmd` is a batch file, so the tests kept using the placeholder password ("Access denied ... using password: YES"). **Solution:** pass the connection through environment variables (`JDBC_URL`, `JDBC_USERNAME`, `JDBC_PASSWORD`, `ADMIN_INIT_PASSWORD`); Spring reads them before `jdbc.properties`. No code change needed. An empty password cannot be an environment variable on Windows, so the test server gets a generated one.
- **Problem 4 — REAL BUG, found by the database test: an admin edit could undo sales ("lost update").** `OrderFlowDbTest` expected stock 5 after "order 2, change the price, cancel" but got 7. The admin cake form sends the stock it showed, and the update wrote `stock = <that number>` every time. If a customer bought a cake while the admin had the form open, saving even a price change put the old stock back, so cakes could be oversold.
  **Solution:** the form now also sends `stockSeen` (the stock it displayed). The SQL is `stock = CASE WHEN #{stock} = #{stockSeen} THEN stock ELSE #{stock} END`: if the admin did not touch the stock field, the current database value (with all sales) is kept; if they typed a new number, it is applied. The database test sends `stockSeen` and now passes.
- **Problem 5 — REAL BUG, found by the click-through: every admin page returned HTTP 500.** `admin-nav.jsp` used `${sessionScope.loginAdmin.super}`; `super` is a Java keyword and Tomcat 9's EL refuses it ("Failed to parse the expression"). Unit tests could not see this because JSPs are only compiled when a page is requested.
  **Solution:** `Admin.isSuperAdmin()` was added for JSP use (Java code keeps `isSuper()`); the page uses `.superAdmin`. A search found no other Java keyword used as an EL property.
- **Problem 6 — the click-through script itself.** (a) PowerShell 5.1 read the UTF-8 script as ANSI and the Chinese text turned into characters that look like quotes, breaking the syntax; (b) `$home` is a read-only PowerShell variable. **Solutions:** the script is plain ASCII and builds Chinese text from `\uXXXX` escapes; the variable was renamed.
- **Problem 7 — a shell trap while editing:** backticks inside a double-quoted bash string ran as commands (`mvn`, `tools/clickthrough.ps1` were "executed" and failed harmlessly). **Solution:** multi-line edits with text containing backticks go through a script file, not a quoted command line.
- **Minor, left as is:** pictures are served as `image/png;charset=UTF-8` (the encoding filter adds the charset; browsers ignore it); `/uploads/..%2f...` is rejected by Tomcat with 400 before it reaches the code, and the code also only serves UUID-pattern names.
- **Cleanup:** the test picture folder in the user's home was removed; the processes started for the test (Tomcat, private MySQL) were stopped; the owner's MySQL80 remains as found (stopped).
- **Still not verified:** a real SMTP server (e-mail is off by default); a real browser with JavaScript; heavy load.

### 中文
- **做了什么：** 第一次运行数据库测试和完整的点击检查，使用的是由助手启动的**独立临时 MySQL 8**（独立数据目录、3399 端口、随机生成的密码；没有使用或改动你自己的 MySQL80 和密码），以及内嵌的 **Tomcat 9.0.98**。结果：建表和示例数据无错误导入（14 张表）；**5 个数据库测试通过**；**67 步点击检查通过**（`tools/clickthrough.ps1`：公开页面、中英文、注册、登录、资料、地址簿、购物车、下单、演示支付、后台处理订单经过所有状态、评价、停用顾客、CSRF、404、访问规则、图片上传）。全部 140 个测试通过。
- **问题 1 — 无法使用你的 MySQL。** 服务是停止状态（启动需要管理员权限），`jdbc.properties` 里还是占位密码；密码不能猜。
  **解决：** 用同一安装目录启动第二个 MySQL 服务器：`--no-defaults`、临时目录中的独立数据目录、3399 端口、仅 `127.0.0.1`，测试用的 root 密码随机生成；运行结束后已停止。写在 `BUILD_AND_RUN.md` 的 4a 节。
- **问题 2 — `Start-Process` 在空格处拆开了 MySQL 路径** `...\MySQL Server 8.0`（“Too many arguments (first extra is 'Server')”）。**解决：** 在参数值内部加引号（`"--basedir=`"$base`""`）。
- **问题 3 — Maven 收不到 JDBC 地址。** `-Djdbc.url=...&...` 在 `&` 处被截断（因为 `mvn.cmd` 是批处理文件），测试一直使用占位密码（“Access denied ... using password: YES”）。**解决：** 改用环境变量传递连接信息（`JDBC_URL`、`JDBC_USERNAME`、`JDBC_PASSWORD`、`ADMIN_INIT_PASSWORD`），Spring 会优先于 `jdbc.properties` 读取。无需改代码。Windows 上环境变量不能为空，所以测试服务器使用随机密码。
- **问题 4 — 真正的 BUG，由数据库测试发现：管理员保存蛋糕可能抹掉已卖出的数量（“丢失更新”）。** `OrderFlowDbTest` 预期“下单 2 个、改价格、取消”之后库存为 5，实际是 7。后台蛋糕表单会提交它显示的库存数，更新语句每次都写 `stock = 该数字`。如果管理员打开表单期间有顾客买了蛋糕，哪怕只改价格，保存后也会把旧库存写回去，造成超卖。
  **解决：** 表单现在同时提交 `stockSeen`（显示时的库存）。SQL 为 `stock = CASE WHEN #{stock} = #{stockSeen} THEN stock ELSE #{stock} END`：管理员没改库存框时，保留数据库当前值（包含期间的销量）；输入了新数字则按新数字更新。数据库测试现在提交 `stockSeen` 并通过。
- **问题 5 — 真正的 BUG，由点击检查发现：所有后台页面都返回 HTTP 500。** `admin-nav.jsp` 使用了 `${sessionScope.loginAdmin.super}`；`super` 是 Java 关键字，Tomcat 9 的 EL 不接受（“Failed to parse the expression”）。单元测试发现不了，因为 JSP 只有在页面被请求时才会编译。
  **解决：** 为 JSP 增加 `Admin.isSuperAdmin()`（Java 代码仍用 `isSuper()`），页面改用 `.superAdmin`。已搜索确认没有其他 Java 关键字被用作 EL 属性名。
- **问题 6 — 点击检查脚本本身。** (a) PowerShell 5.1 把 UTF-8 脚本当作 ANSI 读取，中文变成了看起来像引号的字符，破坏了语法；(b) `$home` 是 PowerShell 只读变量。**解决：** 脚本改为纯 ASCII，中文由 `\uXXXX` 转义生成；变量改名。
- **问题 7 — 编辑时的 shell 陷阱：** 双引号 bash 字符串中的反引号被当作命令执行（`mvn`、`tools/clickthrough.ps1` 被“执行”，无害地失败）。**解决：** 含反引号的多行编辑通过脚本文件完成，不再放在带引号的命令行里。
- **小问题，暂不处理：** 图片以 `image/png;charset=UTF-8` 返回（编码过滤器添加了字符集，浏览器会忽略）；`/uploads/..%2f...` 在到达代码之前就被 Tomcat 以 400 拒绝，代码本身也只提供符合 UUID 格式的文件名。
- **清理：** 已删除测试时在用户主目录创建的图片文件夹；为测试启动的进程（Tomcat、临时 MySQL）已停止；你的 MySQL80 保持原样（已停止）。
- **仍未验证：** 真实的 SMTP 服务器（邮件默认关闭）；带 JavaScript 的真实浏览器；高负载。

---

## 0.9.1 — 2026-12-16 (README, Tomcat 9 run, first browser-level check)

### EN
- **Main changes:** new `README.md` (what the project is, features, technology, structure, security, quick start, status; English + 中文); `-Prun` Maven profile with an **embedded Tomcat 9.0.98** and `src/dev/java/.../DevServer.java`, so the site can be started without installing Tomcat; commands in `docs/BUILD_AND_RUN.md`; one-line `<title>` in the page header. The personal file `Min_Wu_Resume1.docx` is no longer in the project folder.
- **Checked on a real Tomcat 9 for the first time:** the Spring configuration starts (root + MVC context, 3.8 s + 1.7 s); JSPs compile; `/login`, `/register` and `/admin/login` return 200 with the CSRF field, translated texts and the page title; `?lang=zh` switches to Chinese and sets an HttpOnly `lang` cookie, `?lang=en` switches back.
- **Problem 1 — no Tomcat installed.** Only MySQL and Maven were found on the machine, and downloading and installing Tomcat by hand was not wanted.
  **Solution:** an embedded Tomcat from Maven Central in an opt-in profile (`-Prun`). The dev launcher lives in `src/dev/java` and is added as a test source only in that profile (build-helper plugin), so normal builds and the WAR do not contain Tomcat classes.
- **Problem 2 — PowerShell breaks Maven options that contain a dot.** `-Dmdep.includeScope=test` was cut at the dot and Maven reported "Unknown lifecycle phase".
  **Solution:** put the option in single quotes. Written into `BUILD_AND_RUN.md`.
- **Problem 3 — the `<title>` contained line breaks and spaces** (from the multi-line `<c:choose>`). Harmless, but untidy. **Solution:** the tag is written on one line.
- **Problem 4 (still open) — the database login.** `jdbc.properties` still holds the placeholder password, so every page that reads the database (home, cakes, cart...) answers HTTP 500, as expected. MySQL80 itself is now running (listening on 3306). The password must be typed by the owner; nothing was guessed or tried.
- **Not yet done for 1.0.0:** load `schema.sql` + `seed.sql`, run `mvn test -Pdb`, click through every customer and admin page.

### 中文
- **主要改动：** 新增 `README.md`（项目介绍、功能、技术、结构、安全、快速开始、状态；英文 + 中文）；新增 `-Prun` Maven profile，带**内嵌 Tomcat 9.0.98** 和 `src/dev/java/.../DevServer.java`，无需安装 Tomcat 即可启动网站；命令写在 `docs/BUILD_AND_RUN.md`；页面头部的 `<title>` 改为一行。个人文件 `Min_Wu_Resume1.docx` 已不在项目文件夹中。
- **第一次在真实的 Tomcat 9 上检查：** Spring 配置可启动（根容器 + MVC 容器，3.8 秒 + 1.7 秒）；JSP 可编译；`/login`、`/register`、`/admin/login` 返回 200，带有 CSRF 字段、已翻译的文字和页面标题；`?lang=zh` 切换为中文并设置 HttpOnly 的 `lang` Cookie，`?lang=en` 可切换回来。
- **问题 1 — 没有安装 Tomcat。** 机器上只找到 MySQL 和 Maven，也不想手动下载安装 Tomcat。
  **解决：** 在一个需主动开启的 profile（`-Prun`）里使用 Maven 中央库的内嵌 Tomcat。启动器放在 `src/dev/java`，只在该 profile 中（通过 build-helper 插件）作为测试源码加入，所以正常构建和 WAR 都不含 Tomcat 类。
- **问题 2 — PowerShell 会拆开含点号的 Maven 参数。** `-Dmdep.includeScope=test` 在点号处被截断，Maven 报 “Unknown lifecycle phase”。
  **解决：** 给参数加单引号。已写入 `BUILD_AND_RUN.md`。
- **问题 3 — `<title>` 中含有换行和空格**（来自多行的 `<c:choose>`）。无害但不整洁。**解决：** 把标签写在一行里。
- **问题 4（仍未解决）— 数据库登录。** `jdbc.properties` 里仍是占位密码，所以所有要读数据库的页面（首页、蛋糕、购物车等）按预期返回 HTTP 500。MySQL80 现在已运行（监听 3306）。密码必须由你本人填写；没有猜测或尝试任何密码。
- **1.0.0 还差：** 执行 `schema.sql` + `seed.sql`，运行 `mvn test -Pdb`，逐页点击检查所有顾客和管理员页面。

---

## 0.9.0 — 2026-12-16

### EN
- **Main changes:**
  - **Audit log** (`/admin/audit`, Super Admin only): every state-changing admin request is recorded (who, what, target id, result OK / FAILED / ERROR, IP, time), including sign-in attempts. New table `audit_log` (`sql/migrations/0.9.0.sql`).
  - **Order e-mails:** the customer is e-mailed when an order is placed and whenever its status changes (accepted, preparing, ready, completed, rejected, cancelled). The mail is bilingual (English + 中文). **Off by default**: with `mail.enabled=false` the mail is only written to the server log; set `mail.*` in `jdbc.properties` to use a real SMTP server.
  - **Full-context test (`WebWiringTest`):** starts the real Spring configuration and sends requests through the real interceptors without a database. It checks wiring, all mapper XML files, CSRF, login redirects, POST-only sign-out and the language cookie.
  - New: `AuditInterceptor`, `AuditService`, `AuditMapper`, `MailService`, `OrderNotifier`; tests `AuditInterceptorTest`, `AuditServiceTest`, `MailServiceTest`, `OrderNotifierTest`, `WebWiringTest`. Now **135 unit tests, all passing** (run with real Maven this time).
- **Challenges / improvements:**
  - Logging admin actions in about 25 controller methods would be repetitive and easy to forget.
  - Passwords or private text must never end up in a log.
  - Sign-out removes the admin from the session, so afterwards nobody knows who signed out; failed sign-ins have no admin at all.
  - A mail must not be sent for an order that is rolled back, and a broken mail server must not break or slow down ordering.
  - Mail headers can be attacked with line breaks in addresses.
  - Customers' e-mail addresses are optional; their language is not stored.
- **Solutions:**
  - One `AuditInterceptor` on `/admin/**` derives the action from the URL (`/admin/orders/12/status` → `orders:status`, target `12`), takes the result from the flash message ("error" = FAILED) and so needs **no change in any controller**. It runs after the CSRF and login checks.
  - Only a whitelist of request values (`to`, `role`, `status`, `adminName`, ...) is kept; control characters are removed and each value is cut to 40 characters. A test proves that password fields and remarks are not logged. A failure to write the log is caught and only goes to the server log.
  - The acting admin is remembered *before* the controller runs (`preHandle`), so sign-out is attributed correctly; for failed sign-ins the tried name is kept (cleaned) which helps to spot guessing.
  - `OrderNotifier` registers the send as a transaction `afterCommit` callback; a rolled-back order sends nothing (tested). Sending runs on a background thread and all errors are caught and logged without the mail text or password.
  - `MailService` accepts only simple single addresses (no `\n`, `,`, `<`), removes line breaks from the subject and hides addresses in logs (`a***@example.com`).
  - The mail contains English and 中文 one after the other; no free text from the customer is put in it.
- **Problems met while building (first time with a real compiler for this code):**
  1. `javax.annotation.PreDestroy` does not exist on JDK 11+ (compile error). **Solution:** `MailService` implements Spring's `DisposableBean` instead, no extra library.
  2. `WebWiringTest`: `getBeansOfType` returned nothing because it searches only the child (MVC) context, not the root. **Solution:** use `getBean(Class)`, which also asks the parent. (Test mistake, not an application bug.)
  3. The context needs `jdbc.properties`, which does not exist on a fresh clone. **Solution:** `ignore-resource-not-found="true"` on the placeholder; real values still come from the file, tests pass them as properties. The pool connects lazily, so no database is needed for the wiring test.
- **Known gaps (planned):** the database tests (`mvn test -Pdb`) have been **skipped on request** (MySQL was stopped and no password was configured), so the SQL in the mapper XML files has still never run against MySQL; the audit log has no retention/cleanup; no e-mail verification of customers' addresses; no "forgot password" mail yet.
- **Upgrade note:** existing databases run `sql/migrations/0.9.0.sql`.

### 中文
- **主要改动：**
  - **审计日志**（`/admin/audit`，仅超级管理员）：记录每一个修改数据的后台请求（谁、做了什么、目标 ID、结果 OK / FAILED / ERROR、IP、时间），包括登录尝试。新增表 `audit_log`（`sql/migrations/0.9.0.sql`）。
  - **订单邮件：** 订单提交以及状态每次变化（已接单、制作中、已备好、已完成、已拒绝、已取消）时，会给顾客发邮件，内容为中英双语。**默认关闭**：`mail.enabled=false` 时邮件只写入服务器日志；要真正发送，请在 `jdbc.properties` 中配置 `mail.*` 的 SMTP 服务器。
  - **完整上下文测试（`WebWiringTest`）：** 启动真实的 Spring 配置，让请求通过真实的拦截器，但不需要数据库。检查装配、所有 mapper XML、CSRF、登录跳转、POST 退出登录和语言 Cookie。
  - 新增：`AuditInterceptor`、`AuditService`、`AuditMapper`、`MailService`、`OrderNotifier`；测试 `AuditInterceptorTest`、`AuditServiceTest`、`MailServiceTest`、`OrderNotifierTest`、`WebWiringTest`。现在共 **135 个单元测试，全部通过**（这次用真实的 Maven 运行）。
- **难点 / 改进点：**
  - 在大约 25 个控制器方法里分别记录日志，既重复又容易遗漏。
  - 密码或私人文字绝不能进入日志。
  - 退出登录会把管理员从会话中移除，之后就不知道是谁退出的；登录失败时根本没有管理员。
  - 回滚的订单不应发邮件；邮件服务器出问题也不能拖慢或破坏下单。
  - 地址中的换行符可能被用来攻击邮件头。
  - 顾客的邮箱是可选的，而且没有保存他们的语言。
- **解决方案：**
  - 在 `/admin/**` 上放一个 `AuditInterceptor`，从 URL 推出操作名（`/admin/orders/12/status` → `orders:status`，目标 `12`），从 flash 消息得出结果（含 “error” 即 FAILED），因此**不需要修改任何控制器**。它在 CSRF 和登录检查之后运行。
  - 只保留白名单中的请求值（`to`、`role`、`status`、`adminName` 等）；清除控制字符，每个值最多 40 个字符。测试证明密码字段和备注不会被记录。写日志失败时只记录到服务器日志，不影响操作。
  - 在控制器运行**之前**（`preHandle`）记住操作者，所以退出登录也能正确归属；登录失败时保留（清理后的）尝试用户名，便于发现猜密码行为。
  - `OrderNotifier` 把发送注册为事务的 `afterCommit` 回调；回滚的订单不会发邮件（已测试）。发送在后台线程执行，所有错误都被捕获并记录，日志里不含邮件正文和密码。
  - `MailService` 只接受简单的单个地址（不含 `\n`、`,`、`<`），主题中的换行会被去掉，日志中的地址会被隐藏（`a***@example.com`）。
  - 邮件依次包含英文和中文；不放入顾客输入的自由文本。
- **构建时遇到的问题（这批代码第一次有真实编译器）：**
  1. `javax.annotation.PreDestroy` 在 JDK 11+ 中不存在（编译错误）。**解决：** `MailService` 改为实现 Spring 的 `DisposableBean`，无需额外库。
  2. `WebWiringTest`：`getBeansOfType` 什么都没返回，因为它只搜索子容器（MVC），不搜索根容器。**解决：** 改用 `getBean(Class)`，它也会向父容器查找。（测试写错，不是程序的 bug。）
  3. 上下文需要 `jdbc.properties`，而刚克隆的仓库里没有这个文件。**解决：** 占位符配置加 `ignore-resource-not-found="true"`；真实值仍来自该文件，测试则用属性传入。连接池是懒连接，所以装配测试不需要数据库。
- **已知不足（计划处理）：** 数据库测试（`mvn test -Pdb`）已**按你的要求跳过**（MySQL 当时未启动，也没有配置密码），所以 mapper XML 里的 SQL 仍从未在 MySQL 上运行过；审计日志没有保留期限/清理；没有验证顾客邮箱是否真实；还没有“忘记密码”邮件。
- **升级说明：** 已有数据库执行 `sql/migrations/0.9.0.sql`。

---

## 0.8.1 — 2026-12-07 (first real build)

### EN
- **What was done:** for the first time the project was compiled and its tests were run (JDK 21, Maven 3.9.16). Steps and commands are in [BUILD_AND_RUN.md](BUILD_AND_RUN.md).
- **Result:** all main and test code (about 150 files written without a compiler) **compiled on the first try**; 102 unit tests ran, 101 passed and 1 failed.
- **Problem 1 — Maven and MySQL clients are not on the PATH.** `mvn` and `mysql` were "not found" even though both are installed.
  **Solution:** Maven was found in `C:\Users\minwu\.m2\wrapper\dists\...` and MySQL in `D:\minwu\App\MySQL\MySQL Server 8.0\bin`; both are called by full path, and `JAVA_HOME` is set per window. Written down in `BUILD_AND_RUN.md` (no system settings were changed).
- **Problem 2 — `AdminServiceTest.createsAdminWithHashedPassword` failed.** The test read the password hash from an ArgumentCaptor *after* `AdminService.create` had finished; but `create` deliberately clears the hash from the object (so it never leaks to a page or session), and the captor holds that same object, so it saw `null`.
  **Solution:** the code was correct, the test was wrong. The test now records the hash at the moment of the insert (`doAnswer`) and also asserts that the returned object has no hash. Lesson: a captor stores a reference, not a copy.
- **Not yet done:** the database tests (`mvn test -Pdb`). They need `jdbc.properties` with the local MySQL password, which only the owner should enter (see below). SQL in the mapper XML files has therefore still **not** been executed against MySQL.
- **Housekeeping noticed:** an unrelated file `Min_Wu_Resume1.docx` sits in the project folder; it is deliberately **not** committed. Git prints "LF will be replaced by CRLF" warnings on Windows (harmless; a `.gitattributes` can silence them later).

### 中文
- **做了什么：** 项目第一次被真正编译并运行测试（JDK 21、Maven 3.9.16）。步骤和命令见 [BUILD_AND_RUN.md](BUILD_AND_RUN.md)。
- **结果：** 之前没有编译器时写的约 150 个文件，**一次编译通过**；运行了 102 个单元测试，101 个通过，1 个失败。
- **问题 1 — Maven 和 MySQL 客户端不在 PATH 中。** 虽然都已安装，但 `mvn`、`mysql` 命令提示“找不到”。
  **解决：** Maven 位于 `C:\Users\minwu\.m2\wrapper\dists\...`，MySQL 位于 `D:\minwu\App\MySQL\MySQL Server 8.0\bin`；用完整路径调用，并在每个窗口设置 `JAVA_HOME`。已写入 `BUILD_AND_RUN.md`（没有修改任何系统设置）。
- **问题 2 — `AdminServiceTest.createsAdminWithHashedPassword` 失败。** 测试在 `AdminService.create` 执行完之后才从 ArgumentCaptor 读取密码哈希；但 `create` 会故意把哈希从对象中清除（避免泄露到页面或会话），而 captor 保存的正是同一个对象，所以读到 `null`。
  **解决：** 代码是对的，错的是测试。测试现在用 `doAnswer` 在插入的那一刻记录哈希，并断言返回的对象不含哈希。经验：captor 保存的是引用，不是副本。
- **尚未完成：** 数据库测试（`mvn test -Pdb`）。它需要带本机 MySQL 密码的 `jdbc.properties`，密码应由你本人填写（见下）。因此 mapper XML 中的 SQL **仍未**在 MySQL 上执行过。
- **顺便发现：** 项目文件夹里有一个无关的文件 `Min_Wu_Resume1.docx`，已刻意**不**提交。Windows 上 git 会提示“LF 将被替换为 CRLF”（无害；以后可用 `.gitattributes` 消除）。

---

## 0.8.0 — 2026-12-01

### EN
- **Main changes:**
  - **My account** (`/account/**`): edit profile (sex, birthday, phone, email), **change password** (needs the current password), and an **address book** (add / edit / delete, up to 10, one default).
  - **Checkout** now offers a "Choose a saved address" drop-down and pre-fills the default address; the order still stores a plain text copy of the address.
  - **More translation:** all account pages and the success messages of cart, order, payment, review and registration (`msg.*`, via the new `Texts` helper) now follow the visitor's language.
  - New: `Address`, `AddressMapper`, `AddressService`, `AccountController`, `Texts`; `UserService.updateProfile/changePassword`; tests `AddressServiceTest`, `UserAccountTest`. No database change (the `address` table has existed since 0.1.1).
- **Challenges / improvements:**
  - Address ids come from the browser, so another customer's id could be sent.
  - Exactly one default address must always exist, also after deleting the default.
  - A stolen open session must not be able to change the password silently.
  - The order's address column is 255 characters; address-book entries must always fit.
  - Birthday input could be nonsense (future date, year 1800, wrong format).
- **Solutions:**
  - Every address SQL statement has `AND user_id = ?` (update, delete, select, set-default); services also check ownership first and answer "Address not found" for foreign ids.
  - Adding the first address makes it default; deleting the default promotes the newest remaining address; changing the default clears the old flag first, all inside one transaction.
  - Password change re-checks the current password with BCrypt; the new one must be 6-64 characters and repeated correctly.
  - Receiver max 50 + phone max 20 + detail max 180 + separators = 254 characters, so "Receiver, phone, detail" always fits.
  - Birthday must be a real date between 1900-01-01 and today; sex only M / F / O or empty.
- **Decisions to note:** the old `user.address` column is no longer edited (kept so old data is not lost; checkout uses the address book); profile changes show up at once because the customer interceptor reloads the user each request; admin-screen texts are still English only.
- **Known gaps (planned):** no email (no confirmation or "forgot password"); no admin audit log; no avatar upload (`pic` unused); flash messages on admin screens are English; nothing has been compiled or run yet.
- **Not verified:** not compiled or run (Maven/MySQL not installed here), including all new tests.

### 中文
- **主要改动：**
  - **我的账户**（`/account/**`）：编辑个人资料（性别、生日、电话、邮箱）、**修改密码**（需要当前密码）、**地址簿**（添加/修改/删除，最多 10 个，其中 1 个默认）。
  - **结算页**现在提供“选择已保存的地址”下拉框，并预填默认地址；订单仍保存地址的纯文本副本。
  - **更多翻译：** 所有账户页面，以及购物车、订单、支付、评价、注册的成功提示（`msg.*`，通过新的 `Texts` 辅助类）现在都跟随访客语言。
  - 新增：`Address`、`AddressMapper`、`AddressService`、`AccountController`、`Texts`；`UserService.updateProfile/changePassword`；测试 `AddressServiceTest`、`UserAccountTest`。数据库无变化（`address` 表自 0.1.1 起就存在）。
- **难点 / 改进点：**
  - 地址 ID 来自浏览器，别人可能提交其他顾客的 ID。
  - 必须始终有且只有一个默认地址，删除默认地址后也一样。
  - 被盗用的已登录会话不应能悄悄修改密码。
  - 订单的地址列最长 255 个字符，地址簿内容必须总是放得下。
  - 生日输入可能是无意义的值（未来日期、1800 年、格式错误）。
- **解决方案：**
  - 每条地址 SQL（修改、删除、查询、设为默认）都带 `AND user_id = ?`；服务层也先检查归属，对他人的 ID 一律提示“找不到该地址”。
  - 添加第一个地址时自动设为默认；删除默认地址时把最新的剩余地址升为默认；更改默认地址时先清除旧标记，全部在一个事务中完成。
  - 修改密码时用 BCrypt 重新验证当前密码；新密码须为 6-64 个字符并正确重复输入。
  - 收件人最多 50 + 电话最多 20 + 详细地址最多 180 + 分隔符 = 254 个字符，所以“收件人, 电话, 地址”总能放进订单列。
  - 生日必须是 1900-01-01 到今天之间的真实日期；性别只能是 M / F / O 或留空。
- **需要注意的决定：** 旧的 `user.address` 列不再编辑（保留以免丢失旧数据；结算使用地址簿）；因为顾客拦截器每次请求都会重新加载用户，资料修改立即生效；后台页面的文字仍只有英文。
- **已知不足（计划处理）：** 无邮件（无确认邮件和“忘记密码”）；无管理员操作审计日志；无头像上传（`pic` 未使用）；后台的提示信息仍是英文；至今尚未编译或运行。
- **未验证：** 尚未编译或运行（本机未安装 Maven/MySQL），包括全部新增测试。

---

## 0.7.0 — 2026-12-01

### EN
- **Main changes:**
  - **Administrator management** (`/admin/admins`, Super Admin only): add admins, edit profile and role, disable/enable, reset another admin's password. Any admin can change their own password (`/admin/password`).
  - **Customer management** (`/admin/users`, every admin): search by name/email/phone, paged list, disable/enable.
  - **Live account checks:** the customer and admin interceptors now re-read the account from the database on every request. Disabling an account (or changing an admin's role) takes effect immediately; the session no longer keeps a password hash and shows fresh data.
  - **Translated server messages:** 30 customer-facing errors (sign-in, register, cart, order, payment, review, lockout) are now message keys shown in English or 中文 (`err.*` in `messages*.properties`, via `BusinessException.of(...)` and `MessageHolder`).
  - New: `AdminAdminController`, `AdminUserController`, `SuperAdminInterceptor`, `MessageHolder`; tests `AdminServiceTest`, `AuthInterceptorsTest`, `BusinessExceptionTest`.
- **Challenges / improvements:**
  - A Super Admin could lock everyone out (disable or demote the last Super Admin, or themself).
  - Two Super Admins could remove each other at the same moment.
  - A session kept working after the account was disabled or demoted.
  - Rights must not depend only on the session or on the page hiding a button.
  - Services need translated messages, but only controllers know the visitor's language.
- **Solutions:**
  - Rules in `AdminService`: you cannot disable yourself or change your own role; at least one **other** active Super Admin must remain; the check uses `SELECT ... FOR UPDATE` on the super-admin rows inside the transaction, so simultaneous removals are serialised.
  - Every management method re-reads the acting admin from the database and requires active + SUPER (the interceptor and the hidden menu link are only convenience).
  - `AdminAuthInterceptor` / `UserAuthInterceptor` take the mapper, reload the account each request, drop the session login if it is disabled or gone, and store a fresh copy without the hash. Cost: one small indexed query per protected request.
  - `BusinessException` carries a key plus arguments; `MessageHolder` (given the `MessageSource` by Spring) resolves it with the current request's locale when `getMessage()` is called, so no controller had to change. `messageSource` moved to the root context so services' exceptions and JSP pages share it. Without Spring (unit tests) the message falls back to key + arguments.
- **Decisions to note:** admin-screen messages stay plain English (about 35 sites); password reset by a Super Admin is "type a new password and tell them in person" (no email yet); disabled customers keep their data and orders.
- **Known gaps (planned):** customers cannot yet edit their profile, change their password or keep several addresses (next); no email; no audit log of admin actions; no "forgot password".
- **Not verified:** not compiled or run (Maven/MySQL not installed here), including all new tests.

### 中文
- **主要改动：**
  - **管理员管理**（`/admin/admins`，仅超级管理员）：添加管理员、修改资料和角色、停用/启用、重置其他管理员的密码；任何管理员都可修改自己的密码（`/admin/password`）。
  - **顾客管理**（`/admin/users`，所有管理员）：按用户名/邮箱/电话搜索，分页列表，停用/启用。
  - **实时账号检查：** 顾客和管理员拦截器每次请求都会重新从数据库读取账号。停用账号（或更改管理员角色）立即生效；会话中不再保存密码哈希，且显示最新数据。
  - **服务器提示翻译：** 30 条面向顾客的错误（登录、注册、购物车、订单、支付、评价、锁定）现在使用消息键，按访客语言显示中文或英文（`messages*.properties` 中的 `err.*`，通过 `BusinessException.of(...)` 和 `MessageHolder`）。
  - 新增：`AdminAdminController`、`AdminUserController`、`SuperAdminInterceptor`、`MessageHolder`；测试 `AdminServiceTest`、`AuthInterceptorsTest`、`BusinessExceptionTest`。
- **难点 / 改进点：**
  - 超级管理员可能把所有人锁在外面（停用或降级最后一个超级管理员，或停用自己）。
  - 两个超级管理员可能在同一时刻互相移除。
  - 账号被停用或降级后，已登录的会话仍然可用。
  - 权限不能只依赖会话，或只靠页面隐藏按钮。
  - 服务层需要翻译提示，但只有控制器知道访客的语言。
- **解决方案：**
  - `AdminService` 规则：不能停用自己或修改自己的角色；至少要保留**另一位**启用的超级管理员；检查在事务内对超级管理员行使用 `SELECT ... FOR UPDATE`，同时发生的移除会被串行化。
  - 每个管理方法都从数据库重新读取操作者，并要求“启用 + SUPER”（拦截器和隐藏菜单链接只是方便）。
  - `AdminAuthInterceptor` / `UserAuthInterceptor` 注入 Mapper，每次请求重新加载账号；若已停用或不存在则清除会话登录，并保存不含哈希的最新副本。代价：每个受保护请求多一次很小的主键查询。
  - `BusinessException` 携带键和参数；`MessageHolder`（由 Spring 注入 `MessageSource`）在调用 `getMessage()` 时按当前请求的语言解析，因此无需修改任何控制器。`messageSource` 移到根容器，使服务层异常和 JSP 页面共用。没有 Spring（单元测试）时，消息退化为“键 + 参数”。
- **需要注意的决定：** 后台页面的提示保持英文纯文本（约 35 处）；超级管理员重置密码的方式是“输入新密码并当面告知”（暂无邮件）；被停用的顾客保留其数据和订单。
- **已知不足（计划处理）：** 顾客还不能编辑个人资料、修改密码或保存多个地址（下一版）；无邮件；无管理员操作审计日志；无“忘记密码”。
- **未验证：** 尚未编译或运行（本机未安装 Maven/MySQL），包括全部新增测试。

---

## 0.6.0 — 2026-11-30

### EN
- **Main changes:**
  - **CSRF protection:** every POST needs a per-session secret token (`_csrf` hidden field, checked by `CsrfInterceptor`); 22 forms were updated.
  - **Sign-out is now POST** (customer and admin), so a link on another site cannot sign anyone out.
  - **Login attempt limit:** 5 wrong passwords for the same name from the same address lock sign-in for 15 minutes (`LoginGuard`), for customers and admins separately.
  - **English / 中文 switch** (`?lang=en|zh`, remembered in an HttpOnly cookie for a year): navigation, home, sign-in/register, account, cake list/detail/card, reviews form, cart, confirm order, orders, payment, knowledge and team pages. Order and payment status words are translated too. Texts live in `src/main/resources/i18n/messages*.properties` (135 keys each).
  - **Pagination:** cake list (12 per page), my orders (10), admin orders (10).
  - **Responsive navbar** (collapses on phones) and small-screen spacing.
  - **Tests:** `CsrfInterceptorTest`, `LoginGuardTest`, `PageTest`, `LanguageInterceptorTest`, `MessageBundleTest` (fails if a text exists in only one language); `OrderFlowDbTest` runs the real order flow against MySQL.
  - **DB tests are opt-in:** files named `*DbTest` (`ConnectionDbTest`, `OrderFlowDbTest`) are skipped by `mvn test`, so it works without MySQL; run them with `mvn test -Pdb`.
- **Challenges / improvements:**
  - A hidden token field had to be added to every POST form, including multipart (upload) forms, without forgetting any.
  - Password guessing was unlimited.
  - A wrong-password lockout can itself be abused to lock someone out.
  - Language links must keep the current page and filters.
  - A translated site must not silently lose a text in one language.
  - Page numbers can be 0, negative or huge; list pages could become very long.
  - `mvn test` failed on machines without a database.
- **Solutions:**
  - A script inserted `_csrf` after every `<form ... method="post">`; a check confirmed that every POST form has the field. Multipart works because the interceptor runs after Spring has parsed the upload. The token is compared in constant time.
  - Lock key = lower-case name + client address, so an attacker at another address cannot lock the real owner out from the owner's own address; the lock expires by itself and a success clears the counter.
  - A small script rewrites only the `lang` query parameter; the page works without JavaScript too (plain `?lang=` link).
  - `MessageBundleTest` compares both property files (same keys, none empty, same `{n}` arguments).
  - Page numbers are clamped into range; page links use URL-encoded filter values.
  - Slow DB tests are excluded by a Maven property; profile `db` turns them back on.
- **Decisions to note:** the **admin area stays English**; server messages such as "Username is already taken" and form-validation errors are still English (planned: message keys for `BusinessException`); the lockout is kept in memory (resets on restart; with a reverse proxy all visitors share the proxy address unless `X-Forwarded-For` support is added); the sign-in lock applies to both the customer and the admin sign-in forms but not to registration.
- **Known gaps (planned):** no email or SMS; blog has no images; reviews cannot be edited; no "forgot password"; no admin management of other admins yet (the 0.1.0 plan: Super Admin adds/edits/disables admins and users); no order-status emails; the browser loads Bootstrap from a CDN without integrity hashes.
- **Not verified:** not compiled or run (Maven/MySQL not installed here), including all new tests.

### 中文
- **主要改动：**
  - **CSRF 防护：** 每个 POST 都需要会话专属的随机令牌（隐藏字段 `_csrf`，由 `CsrfInterceptor` 检查）；已更新 22 个表单。
  - **退出登录改为 POST**（顾客和管理员），别的网站上的链接无法再让人退出登录。
  - **登录次数限制：** 同一用户名在同一地址连续输错 5 次密码，锁定登录 15 分钟（`LoginGuard`），顾客与管理员分别计算。
  - **中文 / English 切换**（`?lang=en|zh`，用 HttpOnly Cookie 记住一年）：导航、首页、登录/注册、账户、蛋糕列表/详情/卡片、评价表单、购物车、确认订单、订单、支付、知识页和团队页；订单状态和支付状态也已翻译。文字放在 `src/main/resources/i18n/messages*.properties`（各 135 个键）。
  - **分页：** 蛋糕列表（每页 12 个）、我的订单（10）、后台订单（10）。
  - **响应式导航栏**（手机上可折叠）和小屏幕间距。
  - **测试：** `CsrfInterceptorTest`、`LoginGuardTest`、`PageTest`、`LanguageInterceptorTest`、`MessageBundleTest`（只在一种语言里有的文字会让测试失败）；`OrderFlowDbTest` 用真实 MySQL 跑完整订单流程。
  - **数据库测试需手动开启：** 名为 `*DbTest` 的测试（`ConnectionDbTest`、`OrderFlowDbTest`）默认被 `mvn test` 跳过，因此没有 MySQL 也能运行；需要时执行 `mvn test -Pdb`。
- **难点 / 改进点：**
  - 每个 POST 表单（包括上传用的 multipart 表单）都要加隐藏令牌，且不能遗漏。
  - 密码猜测原本没有次数限制。
  - 输错密码就锁定的机制本身也可能被用来锁别人。
  - 语言链接必须保留当前页面和筛选条件。
  - 多语言网站不能悄悄丢掉某一种语言的文字。
  - 页码可能是 0、负数或特别大；列表页可能很长。
  - 没有数据库的电脑上 `mvn test` 会失败。
- **解决方案：**
  - 用脚本在每个 `<form ... method="post">` 后插入 `_csrf`，并检查确认每个 POST 表单都有该字段。multipart 也可用，因为拦截器在 Spring 解析上传之后才运行。令牌用恒定时间比较。
  - 锁定键 = 小写用户名 + 客户端地址，所以别的地址上的攻击者无法让本人在自己的地址上被锁；锁定会自动过期，登录成功会清零。
  - 一小段脚本只改 `lang` 参数；没有 JavaScript 时普通的 `?lang=` 链接也能用。
  - `MessageBundleTest` 对比两个属性文件（键相同、无空值、`{n}` 参数一致）。
  - 页码被限制在有效范围内；分页链接中的筛选值经过 URL 编码。
  - 用 Maven 属性排除慢速的数据库测试；`db` profile 重新启用。
- **需要注意的决定：** **后台保持英文**；服务器提示（如“用户名已被占用”）和表单校验错误仍是英文（计划：给 `BusinessException` 加消息键）；锁定信息保存在内存中（重启后清空；若使用反向代理，所有访客共用代理地址，除非支持 `X-Forwarded-For`）；登录锁定适用于顾客和管理员登录，但不适用于注册。
- **已知不足（计划处理）：** 无邮件或短信；博客无图片；评价不可编辑；无“忘记密码”；后台尚不能管理其他管理员（0.1.0 规划：超级管理员可添加/修改/禁用管理员和用户）；无订单状态邮件；浏览器从 CDN 加载 Bootstrap 且没有完整性校验。
- **未验证：** 尚未编译或运行（本机未安装 Maven/MySQL），包括全部新增测试。

---

## 0.5.0 — 2026-11-30

### EN
- **Main changes:**
  - **Demo payment** (`/order/{id}/pay`): after placing an order the customer chooses "Pay now (demo)" or "Pay in store / on delivery"; a payment row (UNPAID / PAID / REFUNDED) is created with every order; admin sees the payment state and can "Mark paid (cash)".
  - **Reviews and ratings** on the cake page (1-5 stars + text), average rating, admin moderation (`/admin/comments`, hide/show).
  - **Cake knowledge** (`/knowledge`), **team blog and members** (`/blog`, `/blog/{id}`).
  - **Admin** blog posts (`/admin/blogs`) and team members with photos (`/admin/team`).
  - New: `PaymentService`, `CommentService`, `BlogService`, `TeamService`, mappers and entities for payment/comment/blog/team; tests `PaymentServiceTest`, `CommentServiceTest`, `BlogServiceTest`; `sql/migrations/0.5.0.sql`; sample knowledge posts in `seed.sql`.
- **Challenges / improvements:**
  - Payment data is dangerous to handle; a real gateway is not available yet.
  - A customer could pay twice (two tabs) or pay for a cancelled order.
  - Fake reviews: only people who really received the cake should review, once.
  - A hidden review must not let the author post again.
  - Blog text typed by an admin could contain HTML/scripts (XSS).
  - Cancelling a paid order must not leave the money "paid".
  - Existing 0.4.0 orders have no payment row.
- **Solutions:**
  - The demo payment page asks for **no card or personal payment data at all**; it is clearly labelled "Demo only". A hosted provider checkout replaces `MOCK_CARD` later.
  - Payment changes are conditional updates (`UNPAID -> PAID`, `PAID -> REFUNDED`); a second payment changes 0 rows and shows an error. Only live orders (PENDING..READY) can be paid.
  - A review requires a COMPLETED order that contains the cake; one review per customer per cake (service check + new unique key `uk_comment_user_cake`).
  - Reviews are hidden, not deleted, and hidden ones still count for the one-review rule.
  - Blog content is stored and shown as **plain text** (`<c:out>` + `white-space: pre-wrap`), so no HTML can run.
  - Cancel/reject calls `refundIfPaid` in the same transaction as the stock return.
  - `insertIfAbsent` (INSERT IGNORE on the unique `order_id`) creates the missing payment row the first time an old order is paid.
- **Upgrade note:** existing databases run `sql/migrations/0.5.0.sql` (adds the unique review key). New databases use `sql/schema.sql` + `sql/seed.sql`.
- **Known gaps (planned):** no CSRF tokens (0.6.0); no real payment gateway; admin can mark cash paid but there is no partial payment or receipt; blog has no pictures (the `cover` column is unused); no review editing; English only (0.6.0).
- **Not verified:** not compiled or run (Maven/MySQL not installed here), including the new tests.

### 中文
- **主要改动：**
  - **模拟支付**（`/order/{id}/pay`）：下单后顾客选择“立即支付（演示）”或“到店/送货时付款”；每个订单都会创建支付记录（UNPAID / PAID / REFUNDED）；管理员可查看支付状态，并可“标记已付款（现金）”。
  - 蛋糕页的**评论与评分**（1-5 星 + 文字）、平均分、后台评论管理（`/admin/comments`，隐藏/显示）。
  - **蛋糕知识**（`/knowledge`）、**团队博客与成员**（`/blog`、`/blog/{id}`）。
  - **后台**博客文章管理（`/admin/blogs`）和团队成员（含照片）管理（`/admin/team`）。
  - 新增：`PaymentService`、`CommentService`、`BlogService`、`TeamService`，以及支付/评论/博客/团队的 Mapper 与实体；测试 `PaymentServiceTest`、`CommentServiceTest`、`BlogServiceTest`；`sql/migrations/0.5.0.sql`；`seed.sql` 中的示例知识文章。
- **难点 / 改进点：**
  - 支付数据很敏感，而且目前没有真实支付网关。
  - 顾客可能重复支付（两个标签页）或为已取消的订单付款。
  - 虚假评论：只有真正收到蛋糕的人才能评论，且只能一次。
  - 被隐藏的评论不应让作者再发一条。
  - 管理员输入的博客文字可能含有 HTML/脚本（XSS）。
  - 取消已付款订单时，付款状态不能一直是“已付款”。
  - 0.4.0 的旧订单没有支付记录。
- **解决方案：**
  - 演示支付页**完全不收集银行卡或任何支付信息**，并明确标注“仅演示”；以后用支付服务商的托管收银台替换 `MOCK_CARD`。
  - 支付状态用条件更新（`UNPAID -> PAID`、`PAID -> REFUNDED`）；第二次支付影响 0 行并提示错误；只有进行中的订单（PENDING..READY）可支付。
  - 评论必须有包含该蛋糕的 COMPLETED 订单；每位顾客每款蛋糕一条（服务层检查 + 新唯一键 `uk_comment_user_cake`）。
  - 评论只隐藏不删除，被隐藏的评论仍计入“一条评论”规则。
  - 博客内容按**纯文本**保存和显示（`<c:out>` + `white-space: pre-wrap`），不会执行任何 HTML。
  - 取消/拒绝时，在归还库存的同一事务中调用 `refundIfPaid`。
  - 旧订单第一次付款时，由 `insertIfAbsent`（对唯一的 `order_id` 做 INSERT IGNORE）补建支付记录。
- **升级说明：** 已有数据库执行 `sql/migrations/0.5.0.sql`（添加评论唯一键）；新数据库使用 `sql/schema.sql` + `sql/seed.sql`。
- **已知不足（计划处理）：** 暂无 CSRF 令牌（0.6.0）；没有真实支付网关；管理员可标记现金已付，但无分期付款和收据；博客暂无图片（`cover` 列未使用）；评论不可编辑；仅英文（0.6.0）。
- **未验证：** 尚未编译或运行（本机未安装 Maven/MySQL），包括新增测试。

---

## 0.4.0 — 2026-11-30

### EN
- **Main changes:** Shopping cart (`/cart`: add, change quantity, remove, stored per user in the database); confirm-order page (`/order/confirm`: re-check codes, quantities, total; choose pickup or delivery; address; date/time; remark); transactional order submit (`/order/submit`); customer order history and detail (`/order/list`, `/order/{id}`) with cancel while PENDING; admin order list with status filter, order detail and status buttons (`/admin/orders`); dashboard now shows pending orders and revenue (completed orders); "Add to cart" on the cake page; new `CartService`, `OrderService`, `CartMapper`, `OrderMapper`, `OrderStatus`, entities `CartItem`, `Orders`, `OrderItem`; tests `CartServiceTest`, `OrderServiceTest`.
- **Challenges / improvements:**
  - Prices and totals must never come from the browser.
  - Two customers may buy the last cake at the same time (overselling).
  - An order must never be half saved (order without items, stock taken but no order).
  - A cancelled or rejected order must give the stock back, but only once.
  - Two admins (or admin + customer) may change the same order at the same moment.
  - Customers must not open other customers' orders.
  - Cakes need time to make, so the requested time cannot be "now".
- **Solutions:**
  - The server reads the cart and live prices from the database and recalculates the total; order lines store a snapshot of name and price.
  - `UPDATE cake SET stock = stock - ? WHERE stock >= ? AND status = 1` is atomic; 0 rows changed means sold out. Cart lines are processed in cake-id order to avoid deadlocks.
  - `@Transactional` on `placeOrder`, `cancelByUser`, `adminChangeStatus`: any error rolls everything back.
  - Status changes use `UPDATE ... WHERE order_status = <expected>`; if 0 rows change, the user is told the order changed. Stock is returned only when that update succeeds.
  - Order lookups for customers check `user_id`; other people's orders give 404.
  - Requested time must be at least now + the longest making time in the cart, and within 90 days.
  - Admin transitions: PENDING→ACCEPTED/REJECTED→…, ACCEPTED→PREPARING→READY→COMPLETED (no skipping).
- **Decisions to note:** the date/time field is required for both pickup and delivery (the 0.1.0 plan only listed pickup time); stock is taken when the order is placed and returned on cancel/reject; payment is NOT part of 0.4.0 and moves to 0.5.0 (the `payment` table is still unused).
- **Known gaps (planned):** no CSRF tokens (0.6.0); order number uses time + 4 random digits (a duplicate would show an error and the customer can retry); no email notification; no pagination on order lists; English only.
- **Not verified:** not compiled or run (Maven/MySQL not installed here), including the new tests; the transaction and SQL have only been reviewed by reading.

### 中文
- **主要改动：** 购物车（`/cart`：添加、改数量、删除，按用户保存在数据库）；确认订单页（`/order/confirm`：再次核对编号、数量、总价；选择自取或配送；地址；日期时间；备注）；事务化提交订单（`/order/submit`）；顾客订单历史与详情（`/order/list`、`/order/{id}`），待处理时可取消；后台订单列表（可按状态筛选）、订单详情和状态按钮（`/admin/orders`）；后台首页显示待处理订单数和营收（已完成订单）；蛋糕页的“加入购物车”；新增 `CartService`、`OrderService`、`CartMapper`、`OrderMapper`、`OrderStatus`，实体 `CartItem`、`Orders`、`OrderItem`；测试 `CartServiceTest`、`OrderServiceTest`。
- **难点 / 改进点：**
  - 价格和总价绝不能来自浏览器。
  - 两位顾客可能同时购买最后一个蛋糕（超卖）。
  - 订单不能只保存一半（有订单没明细，或扣了库存却没订单）。
  - 取消或拒绝的订单要归还库存，且只能归还一次。
  - 两位管理员（或管理员与顾客）可能同时修改同一订单。
  - 顾客不能打开别人的订单。
  - 蛋糕需要制作时间，所以取货时间不能是“现在”。
- **解决方案：**
  - 服务端从数据库读取购物车和最新价格并重新计算总价；订单明细保存名称和价格快照。
  - `UPDATE cake SET stock = stock - ? WHERE stock >= ? AND status = 1` 是原子操作，影响 0 行表示已售罄；购物车按蛋糕 ID 顺序处理以避免死锁。
  - `placeOrder`、`cancelByUser`、`adminChangeStatus` 使用 `@Transactional`：任何错误都会整体回滚。
  - 状态变更使用 `UPDATE ... WHERE order_status = <期望状态>`；影响 0 行时提示订单已被修改；只有更新成功才归还库存。
  - 顾客查询订单时校验 `user_id`；别人的订单返回 404。
  - 要求的时间至少为 现在 + 购物车中最长制作时间，并且在 90 天以内。
  - 管理员状态流转：PENDING→ACCEPTED/REJECTED，ACCEPTED→PREPARING→READY→COMPLETED（不能跳步）。
- **需要注意的决定：** 自取和配送都必须填写日期时间（0.1.0 规划只提到自取时间）；下单时扣库存，取消/拒绝时归还；支付不在 0.4.0，移到 0.5.0（`payment` 表暂未使用）。
- **已知不足（计划处理）：** 暂无 CSRF 令牌（0.6.0）；订单号为时间 + 4 位随机数（若重复会提示错误，顾客可重试）；无邮件通知；订单列表无分页；仅英文。
- **未验证：** 尚未编译或运行（本机未安装 Maven/MySQL），包括新增测试；事务与 SQL 仅通过阅读检查。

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

## 1.1.0 — ideas / 想法
### EN
- "Forgot password" by e-mail; audit-log retention; English admin screens translated; real SMTP test; browser (JavaScript) test; deploy to a real server.
### 中文
- 邮件“忘记密码”；审计日志保留期限；后台页面翻译；真实 SMTP 测试；浏览器（JavaScript）测试；部署到真实服务器。
