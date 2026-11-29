package com.cakeshop.mapper;

import com.cakeshop.entity.Admin;
import org.apache.ibatis.annotations.Param;

public interface AdminMapper {
    Admin selectByName(@Param("adminName") String adminName);

    int insert(Admin admin);

    long countAll();
}
