package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Comment;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CommentMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

public class ReviewModerationTest {

    private CommentMapper mapper;
    private CommentService service;

    @Before
    public void setUp() {
        mapper = mock(CommentMapper.class);
        service = new CommentService(mapper);
    }

    private static Map<String, Object> row(int stars, long n) {
        Map<String, Object> m = new HashMap<>();
        m.put("stars", stars);
        m.put("n", n);
        return m;
    }

    @Test
    public void breakdownHasFiveRowsHighestFirstAndTheRightAverage() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(row(5, 6L));
        rows.add(row(4, 2L));
        rows.add(row(1, 2L));
        when(mapper.ratingBreakdown(7)).thenReturn(rows);
        CommentService.Breakdown b = service.breakdown(7);
        assertEquals(10, b.getTotal());
        assertEquals((6 * 5 + 2 * 4 + 2 * 1) / 10.0, b.getAverage(), 0.0001);
        assertEquals(4, b.getRounded());
        assertEquals(5, b.getRows().size());
        assertEquals(5, b.getRows().get(0).getStars());
        assertEquals(60, b.getRows().get(0).getPercent());
        assertEquals(0, b.getRows().get(2).getCount()); // 3 stars: nobody
        assertEquals(1, b.getRows().get(4).getStars());
        assertEquals(20, b.getRows().get(4).getPercent());
    }

    @Test
    public void noReviewsGivesZerosWithoutDividingByZero() {
        when(mapper.ratingBreakdown(7)).thenReturn(new ArrayList<>());
        CommentService.Breakdown b = service.breakdown(7);
        assertEquals(0, b.getTotal());
        assertEquals(0.0, b.getAverage(), 0.0);
        assertEquals(0, b.getRows().get(0).getPercent());
    }

    @Test
    public void aRareRatingStillGetsAVisibleSliver() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(row(5, 500L));
        rows.add(row(1, 1L));
        when(mapper.ratingBreakdown(7)).thenReturn(rows);
        assertEquals(1, service.breakdown(7).getRows().get(4).getPercent());
    }

    @Test
    public void strangeRatingsInTheDatabaseAreIgnored() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(row(9, 4L));
        rows.add(row(0, 4L));
        rows.add(row(3, 1L));
        when(mapper.ratingBreakdown(7)).thenReturn(rows);
        assertEquals(1, service.breakdown(7).getTotal());
    }

    // ---------- replies ----------

    private void reviewExists() {
        when(mapper.selectById(5)).thenReturn(new Comment());
    }

    @Test
    public void replyIsTrimmedAndSavedWithTheAdmin() {
        reviewExists();
        service.reply(5, 3, "  Thank you!  ");
        verify(mapper).updateReply(5, "Thank you!", 3);
    }

    @Test
    public void badRepliesAndMissingReviewsAreRefused() {
        reviewExists();
        for (String bad : new String[]{null, "", "   ", new String(new char[501]).replace('\0', 'x')}) {
            try {
                service.reply(5, 3, bad);
                fail("must refuse");
            } catch (BusinessException expected) {
                // fine
            }
        }
        try {
            service.reply(404, 3, "hello");
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("not found"));
        }
        verify(mapper, never()).updateReply(anyInt(), any(), anyInt());
    }

    @Test
    public void replyCanBeRemovedAndHidingNeedsAnExistingReview() {
        reviewExists();
        service.deleteReply(5);
        verify(mapper).clearReply(5);
        service.setVisible(5, false);
        verify(mapper).updateStatus(5, 0);
        try {
            service.setVisible(404, true);
            fail();
        } catch (BusinessException expected) {
            verify(mapper, never()).updateStatus(eq(404), anyInt());
        }
    }

    // ---------- moderation list ----------

    @Test
    public void filtersAreWhitelistedAndInputIsCleaned() {
        when(mapper.countAdmin("ALL", null, null)).thenReturn(0L);
        service.pageForAdmin("DROP TABLE", "9", "   ", 1);
        verify(mapper).countAdmin("ALL", null, null);
        service.pageForAdmin("LOW", "2", "  cake  ", 1);
        verify(mapper).countAdmin("LOW", 2, "cake");
        service.pageForAdmin("UNREPLIED", "abc", null, 1);
        verify(mapper).countAdmin("UNREPLIED", null, null);
        service.pageForAdmin(null, null, new String(new char[300]).replace('\0', 'a'), 1);
        verify(mapper).countAdmin(eq("ALL"), isNull(), org.mockito.ArgumentMatchers.argThat((String s) -> s != null && s.length() == 100));
    }

    @Test
    public void countsAlwaysContainEveryKey() {
        Map<String, Object> row = new HashMap<>();
        row.put("allCount", 9L);
        row.put("unreplied", 4L);
        when(mapper.adminCounts()).thenReturn(row);
        Map<String, Long> c = service.adminCounts();
        assertEquals(Long.valueOf(9), c.get("ALL"));
        assertEquals(Long.valueOf(4), c.get("UNREPLIED"));
        assertEquals(Long.valueOf(0), c.get("HIDDEN"));
    }
}
