package com.cakeshop.service;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.mapper.PaymentMapper;
import java.math.BigDecimal;
import org.junit.Before;
import org.junit.Test;

public class PaymentServiceTest {

    private OrderMapper orderMapper;
    private PaymentMapper paymentMapper;
    private PaymentService service;

    @Before
    public void setUp() {
        orderMapper = mock(OrderMapper.class);
        paymentMapper = mock(PaymentMapper.class);
        service = new PaymentService(orderMapper, paymentMapper);
    }

    private void order(int userId, String status, String payStatus) {
        Orders o = new Orders();
        o.setOrderId(10);
        o.setUserId(userId);
        o.setOrderStatus(status);
        o.setPayStatus(payStatus);
        o.setTotalPrice(new BigDecimal("90.00"));
        when(orderMapper.selectById(10)).thenReturn(o);
    }

    private void assertPayRejected(Integer userId, String method) {
        try {
            service.pay(userId, 10, method);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(paymentMapper, never()).markPaid(anyInt(), anyString());
            verify(paymentMapper, never()).setMethod(anyInt(), anyString());
        }
    }

    @Test
    public void demoPaymentMarksOrderPaid() {
        order(7, "PENDING", "UNPAID");
        when(paymentMapper.markPaid(10, "MOCK_CARD")).thenReturn(1);
        service.pay(7, 10, "MOCK_CARD");
        verify(paymentMapper).markPaid(10, "MOCK_CARD");
    }

    @Test
    public void payAtPickupOnlyRemembersTheMethod() {
        order(7, "PENDING", "UNPAID");
        when(paymentMapper.setMethod(10, "PAY_AT_PICKUP")).thenReturn(1);
        service.pay(7, 10, "PAY_AT_PICKUP");
        verify(paymentMapper, never()).markPaid(anyInt(), anyString());
    }

    @Test
    public void refusesOtherPeoplesOrdersUnknownMethodsAndDeadOrders() {
        order(7, "PENDING", "UNPAID");
        assertPayRejected(8, "MOCK_CARD");      // someone else's order
        assertPayRejected(7, "BITCOIN");        // unknown method
        order(7, "CANCELLED", "UNPAID");
        assertPayRejected(7, "MOCK_CARD");      // cancelled
        order(7, "PENDING", "PAID");
        assertPayRejected(7, "MOCK_CARD");      // already paid
    }

    @Test
    public void doublePaymentRaceIsStoppedByTheConditionalUpdate() {
        order(7, "PENDING", "UNPAID");
        when(paymentMapper.markPaid(10, "MOCK_CARD")).thenReturn(0); // another tab paid first
        try {
            service.pay(7, 10, "MOCK_CARD");
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }

    @Test
    public void adminCanMarkCashOnlyOnLiveOrders() {
        order(7, "READY", "UNPAID");
        when(paymentMapper.markPaid(10, "CASH")).thenReturn(1);
        service.adminMarkPaid(10);
        verify(paymentMapper).markPaid(10, "CASH");

        order(7, "REJECTED", "UNPAID");
        try {
            service.adminMarkPaid(10);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }
}
