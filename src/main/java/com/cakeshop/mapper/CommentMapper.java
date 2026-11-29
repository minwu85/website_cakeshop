package com.cakeshop.mapper;

import com.cakeshop.entity.Comment;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CommentMapper {
    /** Visible comments of one cake, newest first. */
    List<Comment> selectVisibleByCake(@Param("cakeId") Integer cakeId);

    /** Average of visible ratings, or null when there are none. */
    Double averageRating(@Param("cakeId") Integer cakeId);

    long countVisible(@Param("cakeId") Integer cakeId);

    /** Newest COMPLETED order of this user that contains the cake, or null if they never received it. */
    Integer selectCompletedOrderId(@Param("userId") Integer userId, @Param("cakeId") Integer cakeId);

    /** Counts hidden comments too, so hiding a review does not let the author post another. */
    long countByUserAndCake(@Param("userId") Integer userId, @Param("cakeId") Integer cakeId);

    int insert(Comment comment);

    List<Comment> selectAllForAdmin();

    int updateStatus(@Param("commentId") Integer commentId, @Param("status") int status);
}
