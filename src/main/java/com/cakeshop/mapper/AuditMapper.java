package com.cakeshop.mapper;

import com.cakeshop.entity.AuditLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** Insert and read only: the audit trail is never updated or deleted by the application. */
public interface AuditMapper {
    int insert(AuditLog log);

    /** action is an optional "starts with" filter. */
    List<AuditLog> selectPage(@Param("action") String action, @Param("offset") int offset, @Param("limit") int limit);

    long count(@Param("action") String action);
}
