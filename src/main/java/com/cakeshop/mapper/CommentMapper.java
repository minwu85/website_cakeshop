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

    /** Newest visible reviews of any cake (home page), with the cake name. */
    List<Comment> selectLatestVisible(@Param("limit") int limit);

    int updateStatus(@Param("commentId") Integer commentId, @Param("status") int status);

    // ---------- 1.8.0: breakdown, replies, moderation list ----------

    /** Rows with keys stars (1-5) and n (how many visible reviews have that rating). */
    List<java.util.Map<String, Object>> ratingBreakdown(@Param("cakeId") Integer cakeId);

    Comment selectById(@Param("commentId") Integer commentId);

    int updateReply(@Param("commentId") Integer commentId, @Param("text") String text, @Param("adminId") Integer adminId);

    int clearReply(@Param("commentId") Integer commentId);

    /** filter: ALL | VISIBLE | HIDDEN | UNREPLIED (visible, no answer yet) | LOW (1-2 stars). rating 1-5 or null. */
    List<Comment> selectAdminPage(@Param("filter") String filter, @Param("rating") Integer rating, @Param("keyword") String keyword,
                                  @Param("offset") int offset, @Param("limit") int limit);

    long countAdmin(@Param("filter") String filter, @Param("rating") Integer rating, @Param("keyword") String keyword);

    /** Keys allCount, visible, hidden, unreplied, low. */
    java.util.Map<String, Object> adminCounts();
}
