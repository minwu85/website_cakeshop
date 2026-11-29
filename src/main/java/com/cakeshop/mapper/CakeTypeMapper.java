package com.cakeshop.mapper;

import com.cakeshop.entity.CakeType;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CakeTypeMapper {
    /** Active types only (customer filter, cake form drop-down). */
    List<CakeType> selectAll();

    /** Active and disabled types (admin screen). */
    List<CakeType> selectAllForAdmin();

    CakeType selectById(@Param("typeId") Integer typeId);

    int insert(CakeType type);

    int update(CakeType type);

    int updateStatus(@Param("typeId") Integer typeId, @Param("status") int status);
}
