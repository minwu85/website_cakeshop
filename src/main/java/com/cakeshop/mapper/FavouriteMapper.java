package com.cakeshop.mapper;

import com.cakeshop.entity.Cake;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface FavouriteMapper {

    /** Adds the favourite; adding twice is harmless (returns 0 the second time). */
    int insertIgnore(@Param("userId") Integer userId, @Param("cakeId") Integer cakeId);

    int delete(@Param("userId") Integer userId, @Param("cakeId") Integer cakeId);

    List<Integer> selectIds(@Param("userId") Integer userId);

    long count(@Param("userId") Integer userId);

    /** Listed cakes only, newest favourite first (unlisted ones stay saved but are not shown). */
    List<Cake> selectCakes(@Param("userId") Integer userId);
}
