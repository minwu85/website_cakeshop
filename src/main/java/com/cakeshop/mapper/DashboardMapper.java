package com.cakeshop.mapper;

import com.cakeshop.entity.Cake;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/** Read-only numbers for the admin dashboard. Cancelled and rejected orders never count as sales. */
public interface DashboardMapper {
    /** One row of counters (keys: salesToday, ordersToday, pending, revenueTotal, customers, newCustomers7d, products, lowStock). */
    Map<String, Object> kpis();

    /** Orders and sales per day for the last 7 days (today included); days without orders are missing. */
    List<Map<String, Object>> salesByDay();

    /** How many orders are in each status. */
    List<Map<String, Object>> statusCounts();

    /** Best selling cakes by quantity, from order lines of orders that were not cancelled or rejected. */
    List<Map<String, Object>> topProducts(@Param("limit") int limit);

    /** Listed cakes with little stock, fewest first. */
    List<Cake> lowStock(@Param("threshold") int threshold, @Param("limit") int limit);
}
