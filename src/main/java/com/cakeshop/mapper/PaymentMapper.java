package com.cakeshop.mapper;

import java.math.BigDecimal;
import org.apache.ibatis.annotations.Param;

/** Payment rows are one per order (unique order_id). All status changes are conditional updates. */
public interface PaymentMapper {
    /** Creates the UNPAID row if the order has none yet. */
    int insertIfAbsent(@Param("orderId") Integer orderId, @Param("amount") BigDecimal amount);

    /** UNPAID -> PAID. Returns 0 if it was not UNPAID (already paid, refunded). */
    int markPaid(@Param("orderId") Integer orderId, @Param("method") String method);

    /** Remembers the chosen method while still UNPAID. Returns 0 if not UNPAID. */
    int setMethod(@Param("orderId") Integer orderId, @Param("method") String method);

    /** PAID -> REFUNDED (mock). Returns 0 if nothing was paid. */
    int refundIfPaid(@Param("orderId") Integer orderId);
}
