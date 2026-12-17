package com.cakeshop.mapper;

import com.cakeshop.entity.Coupon;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CouponMapper {

    int insert(Coupon c);

    Coupon selectByCode(@Param("code") String code);

    Coupon selectById(@Param("couponId") Integer couponId);

    List<Coupon> selectAll();

    int setActive(@Param("couponId") Integer couponId, @Param("active") int active);

    long countUseByUser(@Param("couponId") Integer couponId, @Param("userId") Integer userId);

    /** Takes one use ONLY while the limit is not reached. 0 rows = used up. */
    int takeUse(@Param("couponId") Integer couponId);

    int giveBackUse(@Param("couponId") Integer couponId);

    int insertUse(@Param("couponId") Integer couponId, @Param("userId") Integer userId,
                  @Param("orderId") Integer orderId, @Param("discount") BigDecimal discount);

    /** Removes the use of this order; returns the coupon id or null if the order used no coupon. */
    Integer selectUseCouponByOrder(@Param("orderId") Integer orderId);

    int deleteUseByOrder(@Param("orderId") Integer orderId);
}
