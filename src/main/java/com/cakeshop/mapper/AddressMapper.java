package com.cakeshop.mapper;

import com.cakeshop.entity.Address;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** Every statement that targets one address also checks user_id, so nobody can touch another customer's address. */
public interface AddressMapper {
    /** Default address first, then newest. */
    List<Address> selectByUser(@Param("userId") Integer userId);

    Address selectOwned(@Param("addressId") Integer addressId, @Param("userId") Integer userId);

    long countByUser(@Param("userId") Integer userId);

    int insert(Address address);

    int update(Address address);

    int delete(@Param("addressId") Integer addressId, @Param("userId") Integer userId);

    int clearDefault(@Param("userId") Integer userId);

    int setDefault(@Param("addressId") Integer addressId, @Param("userId") Integer userId);
}
