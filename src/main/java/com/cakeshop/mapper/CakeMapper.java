package com.cakeshop.mapper;

import com.cakeshop.entity.Cake;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CakeMapper {
    /** typeId and keyword are optional filters; listedOnly hides unlisted cakes (customer view). */
    List<Cake> selectList(@Param("typeId") Integer typeId,
                          @Param("keyword") String keyword,
                          @Param("listedOnly") boolean listedOnly);

    List<Cake> selectLatest(@Param("limit") int limit);

    Cake selectById(@Param("cakeId") Integer cakeId);

    int insert(Cake cake);

    /** Updates every column except cake_id/create_time; image is kept when null. */
    int update(Cake cake);

    int updateStatus(@Param("cakeId") Integer cakeId, @Param("status") int status);
}
