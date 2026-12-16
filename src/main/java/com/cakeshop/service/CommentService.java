package com.cakeshop.service;

import com.cakeshop.entity.Comment;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CommentMapper;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private static final String ALREADY = "err.review.already";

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
            throw BusinessException.of("err.review.stars");
        }
        String text = content == null ? "" : content.trim();
        if (text.isEmpty() || text.length() > 1000) {
            throw BusinessException.of("err.review.text");
        }
        Integer orderId = mapper.selectCompletedOrderId(userId, cakeId);
        if (orderId == null) {
            throw BusinessException.of("err.review.notBought");
        }
        if (mapper.countByUserAndCake(userId, cakeId) > 0) {
            throw BusinessException.of(ALREADY);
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
            throw BusinessException.of(ALREADY);
        }
    }

    // ---------- admin ----------

    public List<Comment> latest(int limit) {
        return mapper.selectLatestVisible(limit);
    }

    public List<Comment> listForAdmin() {
        return mapper.selectAllForAdmin();
    }

    public void setVisible(Integer commentId, boolean visible) {
        mapper.updateStatus(commentId, visible ? 1 : 0);
    }
}
