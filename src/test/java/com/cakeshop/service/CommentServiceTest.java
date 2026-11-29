package com.cakeshop.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Comment;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CommentMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DuplicateKeyException;

public class CommentServiceTest {

    private CommentMapper mapper;
    private CommentService service;

    @Before
    public void setUp() {
        mapper = mock(CommentMapper.class);
        service = new CommentService(mapper);
    }

    private void assertRejected(int rating, String content) {
        try {
            service.add(7, 1, rating, content);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(mapper, never()).insert(any(Comment.class));
        }
    }

    @Test
    public void reviewLinksToTheCompletedOrder() {
        when(mapper.selectCompletedOrderId(7, 1)).thenReturn(55);
        service.add(7, 1, 4, "  Lovely!  ");
        ArgumentCaptor<Comment> c = ArgumentCaptor.forClass(Comment.class);
        verify(mapper).insert(c.capture());
        org.junit.Assert.assertEquals(Integer.valueOf(55), c.getValue().getOrderId());
        org.junit.Assert.assertEquals("Lovely!", c.getValue().getContent());
    }

    @Test
    public void rejectsBadRatingEmptyOrTooLongText() {
        when(mapper.selectCompletedOrderId(7, 1)).thenReturn(55);
        assertRejected(0, "ok");
        assertRejected(6, "ok");
        assertRejected(5, "   ");
        assertRejected(5, new String(new char[1001]).replace('\0', 'x'));
    }

    @Test
    public void onlyCustomersWhoReceivedTheCakeMayReview() {
        when(mapper.selectCompletedOrderId(7, 1)).thenReturn(null);
        assertRejected(5, "great");
        assertFalse(service.canComment(7, 1));
    }

    @Test
    public void onlyOneReviewPerCake() {
        when(mapper.selectCompletedOrderId(7, 1)).thenReturn(55);
        when(mapper.countByUserAndCake(7, 1)).thenReturn(1L);
        assertRejected(5, "again");
        assertFalse(service.canComment(7, 1));
    }

    @Test
    public void canCommentWhenCompletedAndNotYetReviewed() {
        when(mapper.selectCompletedOrderId(7, 1)).thenReturn(55);
        when(mapper.countByUserAndCake(7, 1)).thenReturn(0L);
        assertTrue(service.canComment(7, 1));
    }

    @Test
    public void doubleSubmitIsCaughtByTheUniqueKey() {
        when(mapper.selectCompletedOrderId(7, 1)).thenReturn(55);
        doThrow(new DuplicateKeyException("dup")).when(mapper).insert(any(Comment.class));
        try {
            service.add(7, 1, 5, "x");
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }
}
