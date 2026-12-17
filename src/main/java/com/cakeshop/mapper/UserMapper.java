package com.cakeshop.mapper;

import com.cakeshop.entity.User;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
    User selectByName(@Param("userName") String userName);

    User selectById(@Param("userId") Integer userId);

    int insert(User user);

    long countAll();

    /** Customers for the admin list, without password hashes. keyword matches name, email or phone (optional). */
    List<User> selectPage(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);

    long countSearch(@Param("keyword") String keyword);

    int updateStatus(@Param("userId") Integer userId, @Param("status") int status);

    /** Profile fields the customer may edit themself. */
    int updateProfile(User user);

    int updatePassword(@Param("userId") Integer userId, @Param("hash") String hash);

    /** Sets (or with null clears) the profile picture file name. */
    int updatePic(@Param("userId") Integer userId, @Param("pic") String pic);
}
