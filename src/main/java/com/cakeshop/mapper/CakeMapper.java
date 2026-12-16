package com.cakeshop.mapper;

import com.cakeshop.entity.Cake;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CakeMapper {
    /** typeId and keyword are optional filters; listedOnly hides unlisted cakes (customer view). */
    List<Cake> selectList(@Param("typeId") Integer typeId,
                          @Param("keyword") String keyword,
                          @Param("listedOnly") boolean listedOnly,
                          @Param("offset") int offset,
                          @Param("limit") Integer limit,
                          @Param("sort") String sort);

    /** Same filters as selectList, for the page count. */
    long countList(@Param("typeId") Integer typeId,
                   @Param("keyword") String keyword,
                   @Param("listedOnly") boolean listedOnly);

    List<Cake> selectLatest(@Param("limit") int limit);

    /** Listed cakes with this badge (BESTSELLER, NEW, SEASONAL), newest first. */
    List<Cake> selectByTag(@Param("tag") String tag, @Param("limit") int limit);

    /** Other listed cakes of the same type, for "you may also like". */
    List<Cake> selectRelated(@Param("typeId") Integer typeId, @Param("excludeId") Integer excludeId, @Param("limit") int limit);

    Cake selectById(@Param("cakeId") Integer cakeId);

    int insert(Cake cake);

    /** Updates every column except cake_id/create_time; image is kept when null. */
    int update(Cake cake);

    int updateStatus(@Param("cakeId") Integer cakeId, @Param("status") int status);

    /** Takes stock atomically; returns 0 if the cake is unlisted or has less than qty left. */
    int decrementStock(@Param("cakeId") Integer cakeId, @Param("qty") int qty);

    /** Gives stock back (cancelled or rejected order). */
    int incrementStock(@Param("cakeId") Integer cakeId, @Param("qty") int qty);
}
