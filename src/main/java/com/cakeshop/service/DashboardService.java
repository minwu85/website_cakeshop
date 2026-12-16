package com.cakeshop.service;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.OrderStatus;
import com.cakeshop.mapper.DashboardMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

/** Prepares the numbers of the admin dashboard so that the page only has to draw them. */
@Service
public class DashboardService {

    public static final int LOW_STOCK_LIMIT = 3;

    private final DashboardMapper mapper;

    public DashboardService(DashboardMapper mapper) {
        this.mapper = mapper;
    }

    /** One bar of the "last 7 days" chart. heightPct is 0-100, relative to the best day. */
    public static class DayBar {
        private final LocalDate date;
        private final String label;
        private final long orders;
        private final BigDecimal sales;
        private final int heightPct;

        DayBar(LocalDate date, String label, long orders, BigDecimal sales, int heightPct) {
            this.date = date; this.label = label; this.orders = orders; this.sales = sales; this.heightPct = heightPct;
        }
        public LocalDate getDate() { return date; }
        public String getLabel() { return label; }
        public long getOrders() { return orders; }
        public BigDecimal getSales() { return sales; }
        public int getHeightPct() { return heightPct; }
    }

    /** A row of a horizontal bar list (best sellers, order statuses). pct is 0-100 relative to the largest value. */
    public static class BarRow {
        private final String name;
        private final long value;
        private final int pct;

        BarRow(String name, long value, int pct) { this.name = name; this.value = value; this.pct = pct; }
        public String getName() { return name; }
        public long getValue() { return value; }
        public int getPct() { return pct; }
    }

    public Map<String, Object> kpis() {
        Map<String, Object> m = mapper.kpis();
        return m == null ? new HashMap<String, Object>() : m;
    }

    public List<DayBar> lastSevenDays() {
        return buildWeek(LocalDate.now(), mapper.salesByDay(), Locale.ENGLISH);
    }

    public List<BarRow> orderStatuses() {
        return buildStatuses(mapper.statusCounts());
    }

    public List<BarRow> bestSellers(int limit) {
        List<Map<String, Object>> rows = mapper.topProducts(limit);
        long max = 1;
        for (Map<String, Object> r : rows) {
            max = Math.max(max, number(r.get("qty")));
        }
        List<BarRow> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            long q = number(r.get("qty"));
            out.add(new BarRow(String.valueOf(r.get("name")), q, (int) Math.round(q * 100.0 / max)));
        }
        return out;
    }

    public List<Cake> lowStock(int limit) {
        return mapper.lowStock(LOW_STOCK_LIMIT, limit);
    }

    // ---------- pure functions (unit tested) ----------

    /** Always 7 bars, oldest first, today last; days without orders are zero bars. */
    static List<DayBar> buildWeek(LocalDate today, List<Map<String, Object>> rows, Locale locale) {
        Map<LocalDate, Map<String, Object>> byDay = new HashMap<>();
        for (Map<String, Object> r : rows) {
            byDay.put(toDate(r.get("day")), r);
        }
        BigDecimal max = BigDecimal.ZERO;
        List<LocalDate> days = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            days.add(d);
            Map<String, Object> r = byDay.get(d);
            if (r != null) {
                max = max.max(decimal(r.get("sales")));
            }
        }
        List<DayBar> out = new ArrayList<>();
        for (LocalDate d : days) {
            Map<String, Object> r = byDay.get(d);
            BigDecimal sales = r == null ? BigDecimal.ZERO : decimal(r.get("sales"));
            long orders = r == null ? 0 : number(r.get("orders"));
            int pct = max.signum() == 0 ? 0 : sales.multiply(BigDecimal.valueOf(100)).divide(max, 0, java.math.RoundingMode.HALF_UP).intValue();
            String label = d.getDayOfWeek().getDisplayName(TextStyle.SHORT, locale) + " " + d.getDayOfMonth();
            out.add(new DayBar(d, label, orders, sales, sales.signum() > 0 ? Math.max(pct, 4) : 0));
        }
        return out;
    }

    /** Every status in the shop's order, with its count (0 when there is none). */
    static List<BarRow> buildStatuses(List<Map<String, Object>> rows) {
        Map<String, Long> counts = new HashMap<>();
        for (Map<String, Object> r : rows) {
            counts.put(String.valueOf(r.get("status")), number(r.get("cnt")));
        }
        long max = 1;
        for (Long v : counts.values()) {
            max = Math.max(max, v);
        }
        List<BarRow> out = new ArrayList<>();
        for (String s : OrderStatus.ALL) {
            long v = counts.containsKey(s) ? counts.get(s) : 0L;
            out.add(new BarRow(s, v, (int) Math.round(v * 100.0 / max)));
        }
        return out;
    }

    private static LocalDate toDate(Object v) {
        if (v instanceof java.sql.Date) {
            return ((java.sql.Date) v).toLocalDate();
        }
        if (v instanceof LocalDate) {
            return (LocalDate) v;
        }
        return LocalDate.parse(String.valueOf(v).substring(0, 10));
    }

    private static BigDecimal decimal(Object v) {
        return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v));
    }

    private static long number(Object v) {
        return v == null ? 0 : (v instanceof Number ? ((Number) v).longValue() : Long.parseLong(String.valueOf(v)));
    }
}
