package com.cakeshop.mapper;

import com.cakeshop.entity.Blog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface BlogMapper {
    /** Published posts of one category, newest first. */
    List<Blog> selectPublished(@Param("category") String category);

    List<Blog> selectAllForAdmin();

    Blog selectById(@Param("blogId") Integer blogId);

    int insert(Blog blog);

    int update(Blog blog);

    int updateStatus(@Param("blogId") Integer blogId, @Param("status") int status);
}
