package com.cakeshop.mapper;

import com.cakeshop.entity.OrderItem;
import com.cakeshop.entity.Orders;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OrderMapper {
    int insertOrder(Orders order);

    int insertItem(OrderItem item);

    List<Orders> selectByUser(@Param("userId") Integer userId, @Param("offset") int offset, @Param("limit") int limit);

    /** What the customer has ordered so far (cancelled and rejected orders do not count). */
    BigDecimal sumSpentByUser(@Param("userId") Integer userId);

    long countByUser(@Param("userId") Integer userId);

    /** status is an optional filter. */
    List<Orders> selectForAdmin(@Param("status") String status, @Param("offset") int offset, @Param("limit") int limit);

    long countForAdmin(@Param("status") String status);

    Orders selectById(@Param("orderId") Integer orderId);

    List<OrderItem> selectItems(@Param("orderId") Integer orderId);

    /** Moves the order from one status to another ONLY if it is still in "from". Returns rows changed (0 or 1). */
    int updateStatus(@Param("orderId") Integer orderId, @Param("from") String from, @Param("to") String to);

    long countByStatus(@Param("status") String status);

    BigDecimal sumRevenue();
}
