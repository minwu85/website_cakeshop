package com.cakeshop.mapper;

import com.cakeshop.entity.PointsEntry;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PointsMapper {

    long balance(@Param("userId") Integer userId);

    /** Locks the customer row so two checkouts at the same moment cannot spend the same points. */
    Integer lockUser(@Param("userId") Integer userId);

    /** Returns 0 instead of failing if this (order, reason) entry already exists (double processing). */
    int insertIgnore(@Param("userId") Integer userId, @Param("orderId") Integer orderId,
                     @Param("reason") String reason, @Param("delta") int delta);

    int countByOrderAndReason(@Param("orderId") Integer orderId, @Param("reason") String reason);

    List<PointsEntry> selectRecent(@Param("userId") Integer userId, @Param("limit") int limit);
}
