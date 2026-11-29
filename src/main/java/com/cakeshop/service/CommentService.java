package com.cakeshop.service;

import com.cakeshop.entity.Comment;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CommentMapper;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private static final String ALREADY = "You have already reviewed this cake.";

    private final CommentMapper mapper;

    public CommentService(CommentMapper mapper) {
        this.mapper = mapper;
    }

    public List<Comment> forCake(Integer cakeId) {
        return mapper.selectVisibleByCake(cakeId);
    }

    public Double average(Integer cakeId) {
        return mapper.averageRating(cakeId);
    }

    public long count(Integer cakeId) {
        return mapper.countVisible(cakeId);
    }

    /** A customer may review a cake once, and only after an order containing it was COMPLETED. */
    public boolean canComment(Integer userId, Integer cakeId) {
        return mapper.selectCompletedOrderId(userId, cakeId) != null
                && mapper.countByUserAndCake(userId, cakeId) == 0;
    }

    public void add(Integer userId, Integer cakeId, int rating, String content) {
        if (rating < 1 || rating > 5) {
            throw new BusinessException("Please give 1 to 5 stars.");
        }
        String text = content == null ? "" : content.trim();
        if (text.isEmpty() || text.length() > 1000) {
            throw new BusinessException("Please write a comment (1-1000 characters).");
        }
        Integer orderId = mapper.selectCompletedOrderId(userId, cakeId);
        if (orderId == null) {
            throw new BusinessException("You can review a cake after your order with it is completed.");
        }
        if (mapper.countByUserAndCake(userId, cakeId) > 0) {
            throw new BusinessException(ALREADY);
        }
        Comment c = new Comment();
        c.setUserId(userId);
        c.setCakeId(cakeId);
        c.setOrderId(orderId);
        c.setRating(rating);
        c.setContent(text);
        try {
            mapper.insert(c);
        } catch (DuplicateKeyException e) { // double click / two tabs
            throw new BusinessException(ALREADY);
        }
    }

    // ---------- admin ----------

    public List<Comment> listForAdmin() {
        return mapper.selectAllForAdmin();
    }

    public void setVisible(Integer commentId, boolean visible) {
        mapper.updateStatus(commentId, visible ? 1 : 0);
    }
}
