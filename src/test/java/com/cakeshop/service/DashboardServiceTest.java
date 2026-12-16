package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.cakeshop.service.DashboardService.BarRow;
import com.cakeshop.service.DashboardService.DayBar;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.Test;

public class DashboardServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 17); // a Thursday

    private Map<String, Object> day(Object date, int orders, String sales) {
        Map<String, Object> m = new HashMap<>();
        m.put("day", date);
        m.put("orders", orders);
        m.put("sales", new BigDecimal(sales));
        return m;
    }

    @Test
    public void weekAlwaysHasSevenBarsOldestFirstAndMissingDaysAreZero() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(day(java.sql.Date.valueOf("2026-12-17"), 1, "90.00"));
        rows.add(day(LocalDate.of(2026, 12, 15), 2, "45.00")); // both date types are understood
        List<DayBar> week = DashboardService.buildWeek(TODAY, rows, Locale.ENGLISH);

        assertEquals(7, week.size());
        assertEquals("Fri 11", week.get(0).getLabel());
        assertEquals("Thu 17", week.get(6).getLabel());
        assertEquals(100, week.get(6).getHeightPct());   // the best day
        assertEquals(50, week.get(4).getHeightPct());    // half of the best day
        assertEquals(0, week.get(5).getHeightPct());     // no orders on the 16th
        assertEquals(2, week.get(4).getOrders());
        assertEquals(0, new BigDecimal("90.00").compareTo(week.get(6).getSales()));
    }

    @Test
    public void aTinyDayStillGetsAVisibleBar() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(day(LocalDate.of(2026, 12, 17), 1, "1000.00"));
        rows.add(day(LocalDate.of(2026, 12, 16), 1, "1.00"));
        List<DayBar> week = DashboardService.buildWeek(TODAY, rows, Locale.ENGLISH);
        assertTrue(week.get(5).getHeightPct() >= 4);
    }

    @Test
    public void noOrdersGivesSevenEmptyBarsWithoutDividingByZero() {
        List<DayBar> week = DashboardService.buildWeek(TODAY, Collections.<Map<String, Object>>emptyList(), Locale.ENGLISH);
        assertEquals(7, week.size());
        for (DayBar b : week) {
            assertEquals(0, b.getHeightPct());
        }
    }

    @Test
    public void statusesFollowTheShopOrderAndCountZeroWhenMissing() {
        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> a = new HashMap<>(); a.put("status", "COMPLETED"); a.put("cnt", 4L); rows.add(a);
        Map<String, Object> b = new HashMap<>(); b.put("status", "PENDING"); b.put("cnt", 2L); rows.add(b);
        List<BarRow> out = DashboardService.buildStatuses(rows);

        assertEquals(7, out.size());
        assertEquals("PENDING", out.get(0).getName());
        assertEquals(2, out.get(0).getValue());
        assertEquals(50, out.get(0).getPct());
        assertEquals("ACCEPTED", out.get(1).getName());
        assertEquals(0, out.get(1).getValue());
        assertEquals("COMPLETED", out.get(4).getName());
        assertEquals(100, out.get(4).getPct());
    }
}
