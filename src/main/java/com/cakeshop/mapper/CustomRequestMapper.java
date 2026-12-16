package com.cakeshop.mapper;

import com.cakeshop.entity.CustomRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface CustomRequestMapper {

    int insert(CustomRequest r);

    CustomRequest selectById(@Param("requestId") Integer requestId);

    List<CustomRequest> selectByUser(@Param("userId") Integer userId);

    long countOpenByUser(@Param("userId") Integer userId);

    List<CustomRequest> selectAdminPage(@Param("status") String status, @Param("offset") int offset, @Param("limit") int limit);

    long countAdmin(@Param("status") String status);

    /** Keys: REQUESTED, QUOTED, ACCEPTED, DECLINED, CANCELLED, ALL (counts, missing statuses absent). */
    List<Map<String, Object>> countsByStatus();

    /** Quote: only while REQUESTED or QUOTED. Returns 0 if the request moved on meanwhile. */
    int quote(@Param("requestId") Integer requestId, @Param("price") BigDecimal price, @Param("note") String note);

    /** Moves status from -> to ONLY if it is still "from" (guards double clicks and races). Returns rows changed. */
    int moveStatus(@Param("requestId") Integer requestId, @Param("from") String from, @Param("to") String to);

    /** Declines or cancels an OPEN request (REQUESTED or QUOTED); note may be null. */
    int closeOpen(@Param("requestId") Integer requestId, @Param("to") String to, @Param("note") String note);

    int linkOrder(@Param("requestId") Integer requestId, @Param("orderId") Integer orderId);
}
