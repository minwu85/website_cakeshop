package com.cakeshop.service;

import com.cakeshop.entity.Blog;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.BlogMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BlogService {

    private final BlogMapper mapper;

    public BlogService(BlogMapper mapper) {
        this.mapper = mapper;
    }

    public List<Blog> published(String category) {
        return mapper.selectPublished(category);
    }

    /** A published post, or null when missing or hidden. */
    public Blog findPublished(Integer id) {
        Blog b = id == null ? null : mapper.selectById(id);
        return b != null && b.getStatus() != null && b.getStatus() == 1 ? b : null;
    }

    public List<Blog> listForAdmin() {
        return mapper.selectAllForAdmin();
    }

    public Blog findForAdmin(Integer id) {
        return id == null ? null : mapper.selectById(id);
    }

    public void setPublished(Integer id, boolean published) {
        mapper.updateStatus(id, published ? 1 : 0);
    }

    /** Creates (blogId == null) or updates a post. adminId is set by the controller from the session. */
    public Blog save(Blog b) {
        b.setTitle(b.getTitle() == null ? "" : b.getTitle().trim());
        b.setContent(b.getContent() == null ? "" : b.getContent().trim());
        if (b.getTitle().isEmpty() || b.getTitle().length() > 200) {
            throw new BusinessException("Title is required (max 200 characters).");
        }
        if (b.getContent().isEmpty() || b.getContent().length() > 20000) {
            throw new BusinessException("Content is required (max 20000 characters).");
        }
        if (!Blog.KNOWLEDGE.equals(b.getCategory()) && !Blog.TEAM.equals(b.getCategory())) {
            throw new BusinessException("Please choose a category.");
        }
        if (b.getStatus() == null || (b.getStatus() != 0 && b.getStatus() != 1)) {
            throw new BusinessException("Status must be published or hidden.");
        }
        if (b.getBlogId() == null) {
            mapper.insert(b);
        } else {
            if (mapper.selectById(b.getBlogId()) == null) {
                throw new BusinessException("That post no longer exists.");
            }
            mapper.update(b);
        }
        return b;
    }
}
