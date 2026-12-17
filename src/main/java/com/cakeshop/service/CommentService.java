package com.cakeshop.service;

import com.cakeshop.entity.Comment;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CommentMapper;
import com.cakeshop.util.Page;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        mustExist(commentId);
        mapper.updateStatus(commentId, visible ? 1 : 0);
    }

    // ---------- 1.8.0: rating breakdown ----------

    /** One line of the "5 stars: 12" bars. percent is 0-100 of all visible reviews. */
    public static class StarRow {
        private final int stars;
        private final long count;
        private final int percent;

        StarRow(int stars, long count, int percent) {
            this.stars = stars;
            this.count = count;
            this.percent = percent;
        }

        public int getStars() { return stars; }
        public long getCount() { return count; }
        public int getPercent() { return percent; }
    }

    /** The breakdown for the cake page: five rows (5 stars first, 0 where nobody voted), the total and the average. */
    public static class Breakdown {
        private final List<StarRow> rows;
        private final long total;
        private final double average;

        Breakdown(List<StarRow> rows, long total, double average) {
            this.rows = rows;
            this.total = total;
            this.average = average;
        }

        public List<StarRow> getRows() { return rows; }
        public long getTotal() { return total; }
        public double getAverage() { return average; }

        /** Whole stars for drawing the star icons. */
        public int getRounded() { return (int) Math.round(average); }
    }

    public Breakdown breakdown(Integer cakeId) {
        Map<Integer, Long> byStars = new HashMap<>();
        long total = 0;
        long sum = 0;
        for (Map<String, Object> row : mapper.ratingBreakdown(cakeId)) {
            int stars = ((Number) row.get("stars")).intValue();
            long n = ((Number) row.get("n")).longValue();
            if (stars >= 1 && stars <= 5) {
                byStars.put(stars, n);
                total += n;
                sum += stars * n;
            }
        }
        List<StarRow> rows = new ArrayList<>();
        for (int stars = 5; stars >= 1; stars--) {
            long n = byStars.getOrDefault(stars, 0L);
            int pct = total == 0 ? 0 : (int) Math.round(100.0 * n / total);
            if (n > 0 && pct == 0) {
                pct = 1; // a rare rating still gets a visible sliver
            }
            rows.add(new StarRow(stars, n, pct));
        }
        return new Breakdown(rows, total, total == 0 ? 0 : (double) sum / total);
    }

    // ---------- 1.8.0: moderation list and shop replies (admin, English-only messages) ----------

    public static final List<String> FILTERS = Arrays.asList("ALL", "VISIBLE", "HIDDEN", "UNREPLIED", "LOW");
    public static final int ADMIN_PAGE_SIZE = 15;
    public static final int MAX_REPLY = 500;

    public Page<Comment> pageForAdmin(String filter, String ratingText, String keyword, int requestedPage) {
        String f = filter != null && FILTERS.contains(filter) ? filter : "ALL";
        Integer rating = parseRating(ratingText);
        String q = keyword == null || keyword.trim().isEmpty() ? null : keyword.trim();
        if (q != null && q.length() > 100) {
            q = q.substring(0, 100);
        }
        long total = mapper.countAdmin(f, rating, q);
        int pageNo = Page.clamp(requestedPage, total, ADMIN_PAGE_SIZE);
        return new Page<>(mapper.selectAdminPage(f, rating, q, Page.offset(pageNo, ADMIN_PAGE_SIZE), ADMIN_PAGE_SIZE),
                pageNo, ADMIN_PAGE_SIZE, total);
    }

    public Map<String, Long> adminCounts() {
        Map<String, Object> row = mapper.adminCounts();
        Map<String, Long> out = new HashMap<>();
        out.put("ALL", num(row, "allCount"));
        out.put("VISIBLE", num(row, "visible"));
        out.put("HIDDEN", num(row, "hidden"));
        out.put("UNREPLIED", num(row, "unreplied"));
        out.put("LOW", num(row, "low"));
        return out;
    }

    public void reply(Integer commentId, Integer adminId, String text) {
        mustExist(commentId);
        String t = text == null ? "" : text.trim();
        if (t.isEmpty() || t.length() > MAX_REPLY) {
            throw new BusinessException("The reply must be 1-" + MAX_REPLY + " characters.");
        }
        mapper.updateReply(commentId, t, adminId);
    }

    public void deleteReply(Integer commentId) {
        mustExist(commentId);
        mapper.clearReply(commentId);
    }

    private void mustExist(Integer commentId) {
        if (commentId == null || mapper.selectById(commentId) == null) {
            throw new BusinessException("Review not found.");
        }
    }

    private static Integer parseRating(String text) {
        try {
            int r = Integer.parseInt(text == null ? "" : text.trim());
            return r >= 1 && r <= 5 ? r : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static long num(Map<String, Object> row, String key) {
        Object v = row == null ? null : row.get(key);
        return v instanceof Number ? ((Number) v).longValue() : 0L;
    }
}
