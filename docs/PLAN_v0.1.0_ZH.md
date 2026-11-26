# 蛋糕店网站 — 总体规划（中文）

**版本：** 0.1.0（规划基线） · **日期：** 2026-11-27 · **英文版：** [PLAN_v0.1.0_EN.md](PLAN_v0.1.0_EN.md) · **更新日志：** [web_log.md](web_log.md)

> 目标：通过 **SSM**（Spring + Spring MVC + MyBatis）搭建在线蛋糕订购与管理系统，学习 Java + MySQL。系统有两种角色：**用户** 和 **管理员**。

---

## 1. 范围概览

| 项目 | 决定 |
| --- | --- |
| 角色 | 用户（顾客）、管理员（超级管理员 + 普通管理员） |
| 后端 | Java 8/11、Spring、Spring MVC、MyBatis、Maven |
| 数据库 | MySQL 8 |
| 前端 | JSP + JSTL、HTML/CSS/JS、Bootstrap 5 |
| 服务器 | Tomcat 9 |
| 语言 | 网站界面支持 **中文 / 英文**（i18n 资源文件） |
| 0.1.x 不做 | 真实支付接口（先做模拟支付）、优惠券、物流跟踪 |

### 角色权限

| 功能 | 游客 | 用户 | 管理员 | 超级管理员 |
| --- | :-: | :-: | :-: | :-: |
| 浏览首页、蛋糕知识、蛋糕列表/详情、团队博客 | ✅ | ✅ | ✅ | ✅ |
| 注册 / 登录 | ✅ | – | – | – |
| 购物车、下单、支付、查看自己的订单 | ❌ | ✅ | – | – |
| 评论蛋糕（购买后才可评论） | ❌ | ✅ | – | – |
| 查看全部用户、启用/禁用用户 | ❌ | ❌ | ✅ | ✅ |
| 管理蛋糕、分类、博客、评论 | ❌ | ❌ | ✅ | ✅ |
| 接受 / 拒绝 / 更新订单 | ❌ | ❌ | ✅ | ✅ |
| 添加 / 修改 / 删除管理员 | ❌ | ❌ | ❌ | ✅ |

---

## 2. 网站地图（页面）

```mermaid
flowchart TD
    H[首页] --> K[蛋糕知识]
    H --> L[蛋糕列表 / 购买]
    H --> B[团队博客与成员]
    H --> A{已登录?}
    A -- 否 --> R[注册]
    A -- 否 --> S[登录]
    A -- 是 --> M[我的账户]
    L --> D[蛋糕详情<br/>配料、类型、编号、<br/>制作时间、保存时间、评论]
    D --> C[购物车]
    C --> O[确认订单<br/>核对编号、数量、地址/取货时间]
    O --> P[支付页面]
    P --> T[订单已提交]
    T --> M
    M --> OH[订单历史与状态]
    D -.购买后评论.-> CM[评论表单]
```

### 页面清单

| # | 页面 | 主要内容 |
| --- | --- | --- |
| 1 | 首页 | 横幅、热卖/新品、促销、快捷入口 |
| 2 | 蛋糕知识 | 蛋糕种类、配料、保存方法、过敏原说明 |
| 3 | 蛋糕列表/购买 | 按类型筛选、搜索、价格、是否可售 |
| 4 | 蛋糕详情 | 编号、名称、图片、类型、价格、尺寸、配料、过敏原、**制作所需时间**、**保存时间**、状态、评论与评分 |
| 5 | 购物车 | 添加、删除、修改数量、小计 |
| 6 | 确认订单 | 再次核对蛋糕编号、数量、总价；选择配送或自取；填写地址/取货时间 |
| 7 | 支付 | 方式、金额、状态（先做模拟） |
| 8 | 团队博客/成员 | 文章、团队成员卡片 |
| 9 | 注册 / 登录 | 表单验证、密码加密 |
| 10 | 我的账户 | 个人资料、地址、订单历史、取消待处理订单 |
| A1 | 管理后台首页 | 用户、订单、营收统计 |
| A2 | 后台：用户/管理员/蛋糕/分类/订单/评论/博客 | 增删改查 + 状态操作 |

---

## 3. 核心流程

### 3.1 下单流程（用户端）

```mermaid
flowchart LR
    A[浏览蛋糕] --> B[加入购物车]
    B --> C[购物车：改数量/删除]
    C --> D[确认：编号、数量、总价]
    D --> E{配送还是自取?}
    E -- 配送 --> F[填写地址]
    E -- 自取 --> G[选择取货时间<br/>须晚于制作时长]
    F --> H[支付]
    G --> H
    H --> I[(同一事务中保存<br/>orders + order_item)]
    I --> J[状态：待处理 PENDING]
```

### 3.2 订单状态（管理端）

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> ACCEPTED: 管理员接受
    PENDING --> REJECTED: 管理员拒绝
    PENDING --> CANCELLED: 用户取消
    ACCEPTED --> PREPARING
    PREPARING --> READY
    READY --> COMPLETED
    COMPLETED --> [*]
    REJECTED --> [*]
    CANCELLED --> [*]
```

状态含义：PENDING 待处理 → ACCEPTED 已接单 → PREPARING 制作中 → READY 可取/已发出 → COMPLETED 完成；另有 REJECTED 已拒绝、CANCELLED 已取消。

### 3.3 请求与权限控制

```mermaid
flowchart LR
    Browser[浏览器] --> Interceptor{{登录/角色<br/>拦截器}}
    Interceptor -- 无权限 --> Login[跳转登录]
    Interceptor -- 通过 --> Controller --> Service --> Mapper --> DB[(MySQL)]
    Controller --> JSP
```

---

## 4. 数据库设计

原有表：`admin, cake_type, apply, blog, comment, cake, test, user`。调整说明：

| 原表 | 新表 | 说明 |
| --- | --- | --- |
| admin | `admin` | 增加 `role`（SUPER / NORMAL）、`status`，密码加密 |
| user | `user` | 原 `state(order_cake)`、`state(order_num_cake)` **不再存储**，由 `orders` / `order_item` 统计得出 |
| cake_type | `cake_type` | 不变 |
| cake | `cake` | 增加配料、过敏原、制作时长、保存天数 |
| apply | `orders` + `order_item` | “申请/订单”拆为订单头 + 订单明细 |
| comment | `comment` | 增加评分、关联订单 |
| blog | `blog` + `team_member` | 博客文章与团队成员 |
| test | 删除 | 仅用于实验 |
| – | `cart`、`cart_item`、`payment`、`address` | 新增 |

### ER 图

```mermaid
erDiagram
    USER ||--o{ ORDERS : 下单
    USER ||--o{ COMMENT : 评论
    USER ||--o| CART : 拥有
    USER ||--o{ ADDRESS : 拥有
    CART ||--o{ CART_ITEM : 包含
    CAKE_TYPE ||--o{ CAKE : 分类
    CAKE ||--o{ CART_ITEM : 位于
    CAKE ||--o{ ORDER_ITEM : 售出
    CAKE ||--o{ COMMENT : 获得
    ORDERS ||--o{ ORDER_ITEM : 包含
    ORDERS ||--o| PAYMENT : 支付
    ADMIN ||--o{ BLOG : 发布
```

### 表摘要

| 表 | 主要字段 |
| --- | --- |
| admin | admin_id, admin_name, admin_pwd, real_name, sex, birthday, telephone, email, pic, remark, role, status |
| user | user_id, user_name, password, sex, birthday, telephone, email, address, pic, status |
| cake_type | type_id, type_name, description, status |
| cake | cake_id, cake_code（如 C001）, cake_name, type_id, price, size, ingredients, allergens, description, make_hours, storage_days, storage_tip, image, stock, status |
| cart / cart_item | cart_id, user_id / item_id, cart_id, cake_id, quantity |
| orders | order_id, order_no, user_id, total_price, order_status, delivery_method, delivery_address, pickup_time, remark, create_time |
| order_item | item_id, order_id, cake_id, cake_name, unit_price, quantity, subtotal（**价格快照**） |
| payment | payment_id, order_id, method, amount, pay_status, pay_time |
| comment | comment_id, user_id, cake_id, order_id, rating, content, status |
| blog | blog_id, admin_id, title, content, cover, category（KNOWLEDGE / TEAM）, status |
| team_member | member_id, name, role, bio, photo |
| address | address_id, user_id, receiver, phone, detail, is_default |

规则：密码使用 BCrypt 加密；订单总价由服务端重新计算；只有拥有包含该蛋糕的 COMPLETED 订单的用户才能评论。

---

## 5. 架构与项目结构

```mermaid
flowchart TB
    subgraph 表现层
      JSP[JSP + Bootstrap + JS]
    end
    subgraph Web层
      I[拦截器] --> C[Controller]
    end
    subgraph 业务层
      S[Service @Transactional]
    end
    subgraph 数据层
      M[MyBatis Mapper + XML] --> DB[(MySQL)]
    end
    JSP --> I
    C --> S --> M
```

```text
website_cakeshop/
├── docs/                      规划、风格指南、web_log
├── sql/                       schema.sql, seed.sql
├── src/main/java/com/cakeshop/
│   ├── controller/ service/ service/impl/ mapper/ entity/ interceptor/ util/
├── src/main/resources/        mapper/*.xml, spring/*.xml, jdbc.properties, i18n/messages_en|zh
└── src/main/webapp/           WEB-INF/jsp/{user,admin}, css, js, images
```

---

## 6. 网站风格指南（保持一致）

**氛围：** 温暖柔和的烘焙店风格——奶油色背景、草莓粉强调色、巧克力色文字。

| 变量 | 色值 | 用途 |
| --- | --- | --- |
| `--cream` | `#FFF8F0` | 页面背景 |
| `--strawberry` | `#E8788A` | 主按钮、高亮 |
| `--chocolate` | `#5B3A29` | 文字、标题、页脚 |
| `--caramel` | `#D9A066` | 次要强调、评分星 |
| `--mint` | `#8FC9B0` | 成功/“可售”标签 |
| `--danger` | `#C94C4C` | 错误、“售罄” |

- **字体：** 标题 *Playfair Display*；正文 *Nunito*；中文 *Noto Sans SC*。
- **形状：** 12px 圆角卡片、柔和阴影、4:3 大图。
- **布局：** Bootstrap 5 栅格，移动端优先；固定导航栏（Logo · 首页 · 知识 · 蛋糕 · 博客 · 购物车 · 登录）。
- **组件：** 蛋糕卡片、订单状态徽章（每种状态一种颜色）、星级评分、数量加减器、订单时间线。
- **语言切换：** 导航栏 EN / 中文 按钮，保存在 session/cookie。

### 线框图

```text
首页                                    蛋糕详情
┌───────────────────────────────┐      ┌───────────────────────────────┐
│ Logo 首页 知识 蛋糕 博客 🛒 中文 │      │ 导航栏                         │
├───────────────────────────────┤      ├───────────────┬───────────────┤
│        横幅  “每日新鲜现做”     │      │               │ C001 巧克力蛋糕 │
├───────────────────────────────┤      │    大图       │ ¥45 · 8寸      │
│ [卡片][卡片][卡片][卡片] 热卖   │      │               │ 制作：24小时   │
│ [卡片][卡片][卡片][卡片] 新品   │      │               │ 保存：3天      │
├───────────────────────────────┤      │               │ 配料……         │
│ 团队展示          页脚         │      │               │ [-1+][加入购物车]│
└───────────────────────────────┘      ├───────────────┴───────────────┤
                                       │ 评论 ★★★★☆   [写评论]          │
                                       └───────────────────────────────┘
```

---

## 7. 路线图

| 版本 | 阶段 | 交付物 |
| --- | --- | --- |
| **0.1.0** | 规划 | 本文档、风格指南、流程图 |
| 0.1.1 | 搭建 | Maven SSM 骨架、`schema.sql`、数据库连接测试 |
| 0.2.0 | 认证 | 注册/登录/退出、拦截器、管理员登录 |
| 0.3.0 | 蛋糕 | 列表、详情、分类、后台蛋糕管理、图片上传 |
| 0.4.0 | 订单 | 购物车、确认、事务提交、后台订单处理 |
| 0.5.0 | 扩展 | 模拟支付、评论、知识页、团队博客 |
| 0.6.0 | 打磨 | 中英切换、校验、测试、响应式优化 |

规则：每次版本升级，都要同时用 **中文和英文** 更新 [web_log.md](web_log.md)。

## 8. 风险与对策

| 风险 | 对策 |
| --- | --- |
| 一次做太多功能 | 按版本推进，先做核心功能 |
| 明文密码 | 一开始就用 BCrypt |
| 改价格影响历史订单 | `order_item` 保存价格快照 |
| 出错时订单只保存一半 | 提交订单使用 `@Transactional` |
| 用户访问后台地址 | 角色拦截器 + 测试 |
| 银行卡信息安全 | 不保存卡信息，以后使用支付服务商的收银台 |

## 9. 工作规则

- Git：**Claude 不得 commit 或 push。** 由所有者（min…）自己提交，或以其本人身份提交。
- 中英文文档保持同步。
