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

## 0.1.1 — planned / 计划
### EN
- Maven SSM skeleton, `sql/schema.sql`, DB connection test.
### 中文
- Maven SSM 项目骨架、`sql/schema.sql`、数据库连接测试。
