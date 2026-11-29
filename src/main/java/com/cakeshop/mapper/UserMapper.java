package com.cakeshop.mapper;

import com.cakeshop.entity.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
    User selectByName(@Param("userName") String userName);

    int insert(User user);

    long countAll();
}
