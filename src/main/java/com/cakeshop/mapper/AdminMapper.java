package com.cakeshop.mapper;

import com.cakeshop.entity.Admin;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface AdminMapper {
    Admin selectByName(@Param("adminName") String adminName);

    Admin selectById(@Param("adminId") Integer adminId);

    /** All administrators, without the password hash. */
    List<Admin> selectAll();

    int insert(Admin admin);

    long countAll();

    /** Profile fields and role (not name, password or status). */
    int updateProfile(Admin admin);

    /** Name, phone and e-mail only: an admin must never be able to change their own role or status. */
    int updateOwnProfile(Admin admin);

    int updatePassword(@Param("adminId") Integer adminId, @Param("hash") String hash);

    int updateStatus(@Param("adminId") Integer adminId, @Param("status") int status);

    /** Ids of the active SUPER admins; the rows stay locked until the transaction ends, so two admins cannot
     *  remove the last two supers at the same moment. Must be called inside a transaction. */
    List<Integer> selectActiveSuperIdsForUpdate();
}
