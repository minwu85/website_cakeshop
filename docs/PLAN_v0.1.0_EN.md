# Cake Shop Website — Master Plan (English)

**Version:** 0.1.0 (planning baseline) · **Date:** 2026-11-27 · **Chinese version:** [PLAN_v0.1.0_ZH.md](PLAN_v0.1.0_ZH.md) · **Change log:** [web_log.md](web_log.md)

> Goal: learn Java + MySQL by building an online cake ordering and management system on **SSM** (Spring + Spring MVC + MyBatis), with two roles: **User** and **Admin**.

---

## 1. Scope at a glance

| Item | Decision |
| --- | --- |
| Roles | User (customer), Admin (Super Admin + Normal Admin) |
| Backend | Java 8/11, Spring, Spring MVC, MyBatis, Maven |
| Database | MySQL 8 |
| Frontend | JSP + JSTL, HTML/CSS/JS, Bootstrap 5 |
| Server | Tomcat 9 |
| Languages | Site UI in **English and Chinese** (i18n via message bundles) |
| Out of scope for 0.1.x | Real payment gateway (mock payment first), coupons, delivery tracking |

### Role permissions

| Capability | Guest | User | Admin | Super Admin |
| --- | :-: | :-: | :-: | :-: |
| View home, cake knowledge, cake list/detail, team blog | ✅ | ✅ | ✅ | ✅ |
| Register / sign in | ✅ | – | – | – |
| Cart, order, pay, view own orders | ❌ | ✅ | – | – |
| Comment on a cake (only after buying it) | ❌ | ✅ | – | – |
| View all users, disable/enable users | ❌ | ❌ | ✅ | ✅ |
| Manage cakes, types, blog, comments | ❌ | ❌ | ✅ | ✅ |
| Accept / reject / update orders | ❌ | ❌ | ✅ | ✅ |
| Add / edit / delete admins | ❌ | ❌ | ❌ | ✅ |

---

## 2. Site map (web pages)

```mermaid
flowchart TD
    H[Home] --> K[Cake Knowledge]
    H --> L[Cake List / Purchase]
    H --> B[Team Blog & Members]
    H --> A{Signed in?}
    A -- no --> R[Register]
    A -- no --> S[Sign in]
    A -- yes --> M[My Account]
    L --> D[Cake Detail<br/>ingredients, type, code ID,<br/>made-in time, storage, comments]
    D --> C[Shopping Cart]
    C --> O[Confirm Order<br/>check IDs, qty, address / pickup time]
    O --> P[Payment]
    P --> T[Order Submitted]
    T --> M
    M --> OH[Order History & Status]
    D -.comment after purchase.-> CM[Comment form]
```

### Page list

| # | Page | Key content |
| --- | --- | --- |
| 1 | Home | Hero banner, popular / new cakes, promotions, quick links |
| 2 | Cake Knowledge | Cake types, ingredients, storage tips, allergen guide |
| 3 | Cake List / Purchase | Filter by type, search, price, availability |
| 4 | Cake Detail | Code ID, name, picture, type, price, size, ingredients, allergens, **time to make**, **storage time**, status, comments + ratings |
| 5 | Shopping Cart | Add, remove, change quantity, subtotal |
| 6 | Confirm Order | Re-check cake IDs, quantities, total; choose delivery or pickup; address / pickup time |
| 7 | Payment | Method, amount, status (mock first) |
| 8 | Team Blog / Members | Articles, team member cards |
| 9 | Register / Sign in | Validation, hashed password |
| 10 | My Account | Profile, addresses, order history, cancel pending order |
| A1 | Admin Dashboard | Users, orders, revenue counters |
| A2 | Admin: Users / Admins / Cakes / Types / Orders / Comments / Blog | CRUD + status actions |

---

## 3. Core flows

### 3.1 Order flow (user side)

```mermaid
flowchart LR
    A[Browse cakes] --> B[Add to cart]
    B --> C[Cart: edit qty / remove]
    C --> D[Confirm: IDs, qty, total]
    D --> E{Delivery or pickup?}
    E -- delivery --> F[Enter address]
    E -- pickup --> G[Choose pickup time<br/>>= preparation hours]
    F --> H[Payment]
    G --> H
    H --> I[(Save orders + order_item<br/>in ONE transaction)]
    I --> J[Status: PENDING]
```

### 3.2 Order status (admin side)

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> ACCEPTED: admin accepts
    PENDING --> REJECTED: admin rejects
    PENDING --> CANCELLED: user cancels
    ACCEPTED --> PREPARING
    PREPARING --> READY
    READY --> COMPLETED
    COMPLETED --> [*]
    REJECTED --> [*]
    CANCELLED --> [*]
```

### 3.3 Request flow and access control

```mermaid
flowchart LR
    Browser --> Interceptor{{Login / role<br/>interceptor}}
    Interceptor -- not allowed --> Login[Redirect to sign in]
    Interceptor -- ok --> Controller --> Service --> Mapper --> DB[(MySQL)]
    Controller --> JSP
```

---

## 4. Database design

Your original tables: `admin, cake_type, apply, blog, comment, cake, test, user`.
Mapping decisions:

| Original | New | Note |
| --- | --- | --- |
| admin | `admin` | add `role` (SUPER / NORMAL), `status`, hashed pwd |
| user | `user` | `state(order_cake)` and `state(order_num_cake)` are **not stored**; they are calculated from `orders` / `order_item` |
| cake_type | `cake_type` | unchanged |
| cake | `cake` | add ingredients, allergens, make hours, storage days |
| apply | `orders` + `order_item` | "apply" (order application) split into header + lines |
| comment | `comment` | add rating, link to order |
| blog | `blog` + `team_member` | blog posts and team cards |
| test | removed | only for experiments |
| – | `cart`, `cart_item`, `payment`, `address` | new |

### ER diagram

```mermaid
erDiagram
    USER ||--o{ ORDERS : places
    USER ||--o{ COMMENT : writes
    USER ||--o| CART : owns
    USER ||--o{ ADDRESS : has
    CART ||--o{ CART_ITEM : contains
    CAKE_TYPE ||--o{ CAKE : groups
    CAKE ||--o{ CART_ITEM : in
    CAKE ||--o{ ORDER_ITEM : sold_as
    CAKE ||--o{ COMMENT : receives
    ORDERS ||--o{ ORDER_ITEM : has
    ORDERS ||--o| PAYMENT : paid_by
    ADMIN ||--o{ BLOG : publishes
```

### Table summary

| Table | Main columns |
| --- | --- |
| admin | admin_id, admin_name, admin_pwd, real_name, sex, birthday, telephone, email, pic, remark, role, status |
| user | user_id, user_name, password, sex, birthday, telephone, email, address, pic, status |
| cake_type | type_id, type_name, description, status |
| cake | cake_id, cake_code (e.g. C001), cake_name, type_id, price, size, ingredients, allergens, description, make_hours, storage_days, storage_tip, image, stock, status |
| cart / cart_item | cart_id, user_id / item_id, cart_id, cake_id, quantity |
| orders | order_id, order_no, user_id, total_price, order_status, delivery_method, delivery_address, pickup_time, remark, create_time |
| order_item | item_id, order_id, cake_id, cake_name, unit_price, quantity, subtotal (**price snapshot**) |
| payment | payment_id, order_id, method, amount, pay_status, pay_time |
| comment | comment_id, user_id, cake_id, order_id, rating, content, status |
| blog | blog_id, admin_id, title, content, cover, category (KNOWLEDGE / TEAM), status |
| team_member | member_id, name, role, bio, photo |
| address | address_id, user_id, receiver, phone, detail, is_default |

Rules: passwords hashed (BCrypt); order totals recalculated on the server; comment allowed only if the user has a COMPLETED order containing the cake.

---

## 5. Architecture and project structure

```mermaid
flowchart TB
    subgraph Presentation
      JSP[JSP + Bootstrap + JS]
    end
    subgraph Web
      I[Interceptors] --> C[Controllers]
    end
    subgraph Business
      S[Services @Transactional]
    end
    subgraph Data
      M[MyBatis Mappers + XML] --> DB[(MySQL)]
    end
    JSP --> I
    C --> S --> M
```

```text
website_cakeshop/
├── docs/                      plan, style guide, web_log
├── sql/                       schema.sql, seed.sql
├── src/main/java/com/cakeshop/
│   ├── controller/ service/ service/impl/ mapper/ entity/ interceptor/ util/
├── src/main/resources/        mapper/*.xml, spring/*.xml, jdbc.properties, i18n/messages_en|zh
└── src/main/webapp/           WEB-INF/jsp/{user,admin}, css, js, images
```

---

## 6. Web style guide (kept for consistency)

**Mood:** warm, soft bakery — cream background, strawberry accent, chocolate text.

| Token | Value | Use |
| --- | --- | --- |
| `--cream` | `#FFF8F0` | page background |
| `--strawberry` | `#E8788A` | primary buttons, highlights |
| `--chocolate` | `#5B3A29` | text, headings, footer |
| `--caramel` | `#D9A066` | secondary accents, ratings |
| `--mint` | `#8FC9B0` | success / "available" badge |
| `--danger` | `#C94C4C` | errors, "sold out" |

- **Fonts:** headings *Playfair Display*; body *Nunito*; Chinese *Noto Sans SC*.
- **Shape:** 12 px rounded cards, soft shadow, large cake photos (4:3).
- **Layout:** Bootstrap 5 grid, mobile first; sticky navbar (Logo · Home · Knowledge · Cakes · Blog · Cart · Sign in).
- **Components:** cake card, status badge (colour per order status), star rating, quantity stepper, order timeline.
- **Language switch:** EN / 中文 toggle in navbar, stored in session/cookie.

### Wireframes

```text
HOME                                   CAKE DETAIL
┌───────────────────────────────┐      ┌───────────────────────────────┐
│ Logo  Home Know Cakes Blog 🛒 EN│      │ navbar                         │
├───────────────────────────────┤      ├───────────────┬───────────────┤
│        HERO  "Fresh daily"    │      │               │ C001 Choc Cake │
├───────────────────────────────┤      │   big photo   │ $45 · 8 inch   │
│ [card][card][card][card] popular│      │               │ Made in: 24 h  │
│ [card][card][card][card] new    │      │               │ Keep: 3 days   │
├───────────────────────────────┤      │               │ Ingredients…   │
│ Team strip     footer          │      │               │ [-1+][Add cart]│
└───────────────────────────────┘      ├───────────────┴───────────────┤
                                       │ Comments ★★★★☆  [write comment]│
                                       └───────────────────────────────┘
```

---

## 7. Roadmap

| Version | Stage | Deliverable |
| --- | --- | --- |
| **0.1.0** | Plan | This document, style guide, flowcharts |
| 0.1.1 | Setup | Maven SSM skeleton, `schema.sql`, DB connection test |
| 0.2.0 | Auth | Register / login / logout, interceptors, admin login |
| 0.3.0 | Cakes | List, detail, types, admin cake CRUD, image upload |
| 0.4.0 | Orders | Cart, confirm, transactional submit, admin order handling |
| 0.5.0 | Extras | Mock payment, comments, knowledge, team blog |
| 0.6.0 | Polish | EN/中文 switch, validation, tests, responsive tuning |

Rule: every version bump updates [web_log.md](web_log.md) in **both** English and Chinese.

## 8. Risks and mitigations

| Risk | Mitigation |
| --- | --- |
| Too many features at once | Build by version; essentials first |
| Plain-text passwords | BCrypt from day one |
| Price changes break old orders | Snapshot in `order_item` |
| Partial order saved on error | `@Transactional` on submit |
| Users reach admin URLs | Role interceptor + tests |
| Card data handling | Never store cards; use provider checkout later |

## 9. Working rules

- Git: **Claude never commits or pushes.** The owner (min…) commits, or asks to do so under their own identity.
- Keep EN and ZH docs in sync.
