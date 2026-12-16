package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Message;
import com.cakeshop.entity.MessageThread;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.MessageMapper;
import com.cakeshop.mapper.OrderMapper;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class MessageServiceTest {

    private MessageMapper messages;
    private OrderMapper orders;
    private MessageService service;

    @Before
    public void setUp() {
        messages = mock(MessageMapper.class);
        orders = mock(OrderMapper.class);
        service = new MessageService(messages, orders);
    }

    private MessageThread thread(int id, int userId, String status, int count) {
        MessageThread t = new MessageThread();
        t.setThreadId(id);
        t.setUserId(userId);
        t.setStatus(status);
        t.setMessageCount(count);
        t.setSubject("Question");
        when(messages.selectThreadById(id)).thenReturn(t);
        return t;
    }

    private void assertRejected(String keyStart, Runnable r) {
        try {
            r.run();
            fail("expected " + keyStart);
        } catch (BusinessException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith(keyStart));
        }
    }

    @Test
    public void startingAThreadSavesTheFirstMessageAndFlagsTheShop() {
        service.start(7, "  Late cake?  ", "  Where is it?  ", "");
        ArgumentCaptor<MessageThread> t = ArgumentCaptor.forClass(MessageThread.class);
        verify(messages).insertThread(t.capture());
        assertEquals("Late cake?", t.getValue().getSubject());
        assertNull(t.getValue().getOrderId());
        ArgumentCaptor<Message> m = ArgumentCaptor.forClass(Message.class);
        verify(messages).insertMessage(m.capture());
        assertEquals("Where is it?", m.getValue().getBody());
        assertEquals(Message.CUSTOMER, m.getValue().getSender());
        verify(messages).touchByCustomer(any());
    }

    @Test
    public void badInputIsRefusedAndNothingSaved() {
        assertRejected("err.msg.subject", () -> service.start(7, "ab", "hello", ""));
        assertRejected("err.msg.subject", () -> service.start(7, new String(new char[81]).replace('\0', 'x'), "hello", ""));
        assertRejected("err.msg.body", () -> service.start(7, "Hello", "   ", ""));
        assertRejected("err.msg.body", () -> service.start(7, "Hello", new String(new char[1001]).replace('\0', 'x'), ""));
        assertRejected("err.msg.order", () -> service.start(7, "Hello", "text", "abc"));
        verify(messages, never()).insertThread(any());
    }

    @Test
    public void aThreadMayOnlyPointToTheCustomersOwnOrder() {
        Orders other = new Orders();
        other.setUserId(8);
        when(orders.selectById(5)).thenReturn(other);
        assertRejected("err.msg.order", () -> service.start(7, "Hello", "text", "5"));   // someone else's order
        assertRejected("err.msg.order", () -> service.start(7, "Hello", "text", "99"));  // no such order
        Orders mine = new Orders();
        mine.setUserId(7);
        when(orders.selectById(6)).thenReturn(mine);
        service.start(7, "Hello", "text", "6");
        ArgumentCaptor<MessageThread> t = ArgumentCaptor.forClass(MessageThread.class);
        verify(messages).insertThread(t.capture());
        assertEquals(Integer.valueOf(6), t.getValue().getOrderId());
    }

    @Test
    public void tooManyOpenThreadsAreRefused() {
        when(messages.countOpenByUser(7)).thenReturn(5L);
        assertRejected("err.msg.tooMany", () -> service.start(7, "Hello", "text", ""));
    }

    @Test
    public void onlyTheOwnerOpensAThreadAndItIsMarkedRead() {
        thread(1, 7, "OPEN", 2);
        when(messages.selectMessages(1)).thenReturn(Collections.emptyList());
        assertNull(service.openForCustomer(8, 1));
        verify(messages, never()).markCustomerRead(any());
        assertEquals(Integer.valueOf(1), service.openForCustomer(7, 1).getThreadId());
        verify(messages).markCustomerRead(1);
        assertNull(service.openForCustomer(7, 404));
    }

    @Test
    public void customerRepliesOnlyToOwnOpenThreads() {
        thread(1, 7, "OPEN", 2);
        thread(2, 7, "CLOSED", 2);
        thread(3, 7, "OPEN", MessageService.MAX_MESSAGES);
        service.replyAsCustomer(7, 1, " thanks ");
        verify(messages).touchByCustomer(1);
        assertRejected("err.msg.notFound", () -> service.replyAsCustomer(8, 1, "hi"));
        assertRejected("err.msg.closed", () -> service.replyAsCustomer(7, 2, "hi"));
        assertRejected("err.msg.full", () -> service.replyAsCustomer(7, 3, "hi"));
        assertRejected("err.msg.body", () -> service.replyAsCustomer(7, 1, ""));
    }

    // ---------- shop ----------

    @Test
    public void shopReplyFlagsTheCustomerAndClearsTheShopFlag() {
        thread(1, 7, "OPEN", 1);
        service.replyAsShop(3, 1, " It is on the way ");
        ArgumentCaptor<Message> m = ArgumentCaptor.forClass(Message.class);
        verify(messages).insertMessage(m.capture());
        assertEquals(Message.SHOP, m.getValue().getSender());
        assertEquals(Integer.valueOf(3), m.getValue().getAdminId());
        assertEquals("It is on the way", m.getValue().getBody());
        verify(messages).touchByShop(1);
        verify(messages).markShopRead(1);
    }

    @Test
    public void shopCannotReplyToClosedOrMissingOrWithEmptyText() {
        thread(1, 7, "OPEN", 1);
        thread(2, 7, "CLOSED", 1);
        for (Runnable r : new Runnable[]{() -> service.replyAsShop(3, 2, "hi"), () -> service.replyAsShop(3, 99, "hi"),
                () -> service.replyAsShop(3, 1, "  "), () -> service.replyAsShop(3, 1, new String(new char[1001]).replace('\0', 'x'))}) {
            try {
                r.run();
                fail();
            } catch (BusinessException expected) {
                // fine
            }
        }
        verify(messages, never()).insertMessage(any());
    }

    @Test
    public void closeAndReopenReportAWrongState() {
        thread(1, 7, "OPEN", 1);
        when(messages.moveStatus(1, "OPEN", "CLOSED")).thenReturn(1);
        service.close(1);
        when(messages.moveStatus(1, "OPEN", "CLOSED")).thenReturn(0);
        try {
            service.close(1);
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("already closed"));
        }
        try {
            service.reopen(404);
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("not found"));
        }
    }

    @Test
    public void openingForTheShopMarksItRead() {
        thread(1, 7, "OPEN", 1);
        assertEquals(Integer.valueOf(1), service.openForAdmin(1).getThreadId());
        verify(messages).markShopRead(1);
        assertNull(service.openForAdmin(404));
    }

    @Test
    public void countsAreNeverMissing() {
        Map<String, Object> row = new HashMap<>();
        row.put("allCount", 5L);
        row.put("unread", 2L);
        when(messages.adminCounts()).thenReturn(row);
        Map<String, Long> c = service.counts();
        assertEquals(Long.valueOf(5), c.get("ALL"));
        assertEquals(Long.valueOf(2), c.get("UNREAD"));
        assertEquals(Long.valueOf(0), c.get("CLOSED"));
    }
}
