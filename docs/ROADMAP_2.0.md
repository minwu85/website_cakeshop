# Roadmap 1.0.1 → 2.0.0 / 路线图

Goal: turn the working shop into an attractive, easy-to-manage cake business site. Each version is small, tested, documented in `web_log.md` (problems + solutions) and runnable with `.\run-site.ps1`.
目标：把已经能运行的商店变成好看、好管理的蛋糕店网站。每个版本都小步前进、有测试、在 `web_log.md` 记录问题与解决，并可用 `.\run-site.ps1` 运行。

## What the research says (and how we use it) / 调研结论与用法

| Finding (sources: Webflow, HubSpot, Hostinger, KrishaWeb bakery-design guides; Typeform / Jotform / Paperform cake-order templates) | Used in |
| --- | --- |
| Let the **product picture lead** the hero; name the bakery and its speciality at once | 1.1.0 hero with large cake artwork |
| Organise by **occasion** (birthday, wedding, celebration, seasonal) not only by product type | 1.1.0 occasion tiles + filter chips |
| Keep product cards **consistent and short**: picture, name, price, rating, one clear button | 1.1.0 card redesign, quick "add" button |
| **Social proof** (reviews, ratings) builds trust | 1.1.0 stars on cards, 1.8.0 rating breakdown + shop replies |
| A **"Customise & order"** path with a guided form (occasion, size, flavour, message, date, picture idea) and a **price estimate / quote** before payment | 1.4.0 custom cake requests |
| Ordering should feel like an experience, not a transaction; small UX details (clear errors) | 1.1.0 visual polish, all versions |
| Admins need an at-a-glance **dashboard** (sales, orders waiting, low stock, best sellers) | 1.2.0 |

Honest note: the numbers quoted in those articles are vendor/portfolio claims and were not verified; we use the ideas, not the numbers.
说明：文章中的数据多为厂商或作品集的说法，未经核实；我们只采用其思路，不采用数字。

## Versions / 版本

| Version | Theme | Main content | Status |
| --- | --- | --- | --- |
| **1.1.0** | Storefront redesign | New design system (colour, type, spacing, motion), photo-led hero, occasion tiles, bestseller/new rows, filter chips + sort, rating stars on cards, quick add, related cakes, cart count in the menu, **16 demo cakes with hand-made SVG artwork**, product tags (Bestseller / New / Seasonal) | **done** |
| **1.2.0** | Admin dashboard | Admin look of its own, KPI cards, 7-day sales bars, orders by status, best sellers, low-stock list, recent orders | **done** |
| 1.3.0 | Products | Product table with search / filter / sort, stock badges, quick stock edit, bulk list/unlist, image preview, tags | **done** |
| 1.4.0 | Customise order | Custom cake request form (occasion, size, flavour, message on cake, date, notes) → shop quotes a price → customer accepts → normal order and payment | **done** |
| 1.5.0 | Staff | Roles Super Admin / Manager / Staff with a permission table (staff: orders + messages only), staff list and own profile, who-did-what in the audit log | **done** |
| 1.6.0 | Messages | Customer ⇄ shop message threads (question about an order or cake), unread badges for both sides | **done** |
| 1.7.0 | Customer profile | Customer dashboard (orders, points, favourites), avatar upload, **favourites / wishlist** heart on cards | **done** |
| 1.8.0 | Reviews | Rating breakdown bars, shop replies to reviews, review moderation list with filters | **done** |
| 1.9.0 | Promotions | Coupon codes and loyalty points at checkout (home-page banner left for later) | **done** |
| **2.0.0** | Release | Accessibility pass, performance (image sizes, caching), dark mode, full regression click-through, documentation, final security review | **done** |

## Working rules / 工作规则

1. One version = one theme. Code + tests + `web_log.md` entry (EN + 中文, problems and solutions) + version bump.
2. Every step is checked three ways: unit tests (`mvn test`), the scripted click-through (`tools/clickthrough.ps1`, extended each version) and a look at the real pages in a browser.
3. Java stays the main language. Other languages are used where they are clearly better: **JavaScript** in the browser (small, no framework) for interactions, **SVG** for artwork, **Node.js** only for developer tools (artwork generator), **SQL** for reports.
4. If a problem appears it is written down with its solution in the web log before moving on.
5. The owner commits and pushes under their own name.
