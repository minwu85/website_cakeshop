package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.CartItem;
import com.cakeshop.entity.OrderItem;
import com.cakeshop.entity.OrderStatus;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CartMapper;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.mapper.PaymentMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

/** Pure unit tests with mocked mappers (the transaction itself is not exercised here). */
public class OrderServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    private OrderMapper orderMapper;
    private CartMapper cartMapper;
    private CakeMapper cakeMapper;
    private PaymentMapper paymentMapper;
    private OrderNotifier notifier;
    private DiscountService discounts;
    private OrderService service;

    @Before
    public void setUp() {
        orderMapper = mock(OrderMapper.class);
        cartMapper = mock(CartMapper.class);
        cakeMapper = mock(CakeMapper.class);
        paymentMapper = mock(PaymentMapper.class);
        notifier = mock(OrderNotifier.class);
        discounts = mock(DiscountService.class);
        when(discounts.price(any(), any(), any(), anyInt())).thenReturn(DiscountService.Discount.NONE);
        service = new OrderService(orderMapper, cartMapper, cakeMapper, paymentMapper, notifier, discounts) {
            @Override
            protected LocalDateTime now() {
                return NOW;
            }
        };
        when(cartMapper.selectCartId(7)).thenReturn(70);
        when(cakeMapper.decrementStock(1, 2)).thenReturn(1);
    }

    private CartItem line(int stock, int status) {
        CartItem i = new CartItem();
        i.setCakeId(1);
        i.setCakeName("Choc");
        i.setCakeCode("C001");
        i.setPrice(new BigDecimal("45.00"));
        i.setQuantity(2);
        i.setStock(stock);
        i.setStatus(status);
        i.setMakeHours(24);
        return i;
    }

    private void cartHas(CartItem... items) {
        when(cartMapper.selectItems(7)).thenReturn(java.util.Arrays.asList(items));
    }

    private void assertPlaceRejected(String method, String address, String time) {
        try {
            service.placeOrder(7, method, address, time, "");
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(orderMapper, never()).insertOrder(any(Orders.class));
        }
    }

    @Test
    public void placesOrderWithServerSidePricesAndTakesStock() {
        cartHas(line(5, 1));
        service.placeOrder(7, "PICKUP", "ignored address", "2026-12-02T10:00", " birthday ");

        ArgumentCaptor<Orders> o = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insertOrder(o.capture());
        assertEquals(0, new BigDecimal("90.00").compareTo(o.getValue().getTotalPrice()));
        assertEquals(OrderStatus.PENDING, o.getValue().getOrderStatus());
        assertNull(o.getValue().getDeliveryAddress()); // pickup orders keep no address
        assertEquals("birthday", o.getValue().getRemark());
        assertTrue(o.getValue().getOrderNo().startsWith("CK20261201100000"));

        ArgumentCaptor<OrderItem> it = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderMapper).insertItem(it.capture());
        assertEquals("Choc", it.getValue().getCakeName());
        assertEquals(0, new BigDecimal("45.00").compareTo(it.getValue().getUnitPrice()));
        assertEquals(0, new BigDecimal("90.00").compareTo(it.getValue().getSubtotal()));

        verify(cakeMapper).decrementStock(1, 2);
        verify(cartMapper).clear(70);
        verify(notifier).orderPlaced(any(Orders.class)); // customer is told (after commit)
        verify(paymentMapper).insertIfAbsent(any(), org.mockito.ArgumentMatchers.argThat(
                (BigDecimal b) -> b.compareTo(new BigDecimal("90.00")) == 0)); // UNPAID row with the server total
    }

    @Test
    public void rejectsEmptyCart() {
        when(cartMapper.selectItems(7)).thenReturn(Collections.<CartItem>emptyList());
        assertPlaceRejected("PICKUP", "", "2026-12-05T10:00");
    }

    @Test
    public void rejectsItemsWithoutEnoughStockOrUnlisted() {
        cartHas(line(1, 1));   // wants 2, only 1 left
        assertPlaceRejected("PICKUP", "", "2026-12-05T10:00");
        cartHas(line(9, 0));   // unlisted
        assertPlaceRejected("PICKUP", "", "2026-12-05T10:00");
        verify(cakeMapper, never()).decrementStock(anyInt(), anyInt());
    }

    @Test
    public void rejectsBadMethodAddressAndTimes() {
        cartHas(line(5, 1));
        assertPlaceRejected("TELEPORT", "", "2026-12-05T10:00");
        assertPlaceRejected("DELIVERY", "x", "2026-12-05T10:00");          // address too short
        assertPlaceRejected("PICKUP", "", "2026-12-02T09:59");             // before now + 24 h
        assertPlaceRejected("PICKUP", "", "not a date");
        assertPlaceRejected("PICKUP", "", "");
        assertPlaceRejected("PICKUP", "", "2027-06-01T10:00");             // more than 90 days ahead
    }

    @Test
    public void deliveryOrderKeepsTrimmedAddress() {
        cartHas(line(5, 1));
        service.placeOrder(7, "DELIVERY", "  12 Baker Street  ", "2026-12-03T12:00", "");
        ArgumentCaptor<Orders> o = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insertOrder(o.capture());
        assertEquals("12 Baker Street", o.getValue().getDeliveryAddress());
    }

    @Test
    public void failsWhenStockIsTakenByAnotherCustomerFirst() {
        cartHas(line(5, 1));
        when(cakeMapper.decrementStock(1, 2)).thenReturn(0); // lost the race
        try {
            service.placeOrder(7, "PICKUP", "", "2026-12-03T12:00", "");
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(cartMapper, never()).clear(anyInt()); // @Transactional rolls the rest back
        }
    }

    // ---------- cancel / admin ----------

    private Orders order(int userId, String status) {
        Orders o = new Orders();
        o.setOrderId(10);
        o.setUserId(userId);
        o.setOrderStatus(status);
        when(orderMapper.selectById(10)).thenReturn(o);
        OrderItem i = new OrderItem();
        i.setCakeId(1);
        i.setQuantity(2);
        when(orderMapper.selectItems(10)).thenReturn(Collections.singletonList(i));
        return o;
    }

    @Test
    public void customerSeesOnlyOwnOrders() {
        order(7, "PENDING");
        assertEquals(Integer.valueOf(10), service.findForUser(7, 10).getOrderId());
        assertNull(service.findForUser(8, 10));
    }

    @Test
    public void cancelPendingOrderGivesStockBack() {
        order(7, "PENDING");
        when(orderMapper.updateStatus(10, "PENDING", "CANCELLED")).thenReturn(1);
        service.cancelByUser(7, 10);
        verify(cakeMapper).incrementStock(1, 2);
        verify(paymentMapper).refundIfPaid(10); // a paid order is refunded (mock)
        verify(notifier).statusChanged(any(Orders.class), org.mockito.ArgumentMatchers.eq("CANCELLED"));
    }

    @Test
    public void cancelFailsOnceOrderIsAcceptedOrBelongsToSomeoneElse() {
        order(7, "ACCEPTED");
        when(orderMapper.updateStatus(10, "PENDING", "CANCELLED")).thenReturn(0);
        try {
            service.cancelByUser(7, 10);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
        try {
            service.cancelByUser(8, 10);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
        verify(cakeMapper, never()).incrementStock(anyInt(), anyInt());
    }

    @Test
    public void adminFollowsAllowedTransitionsOnly() {
        order(7, "PENDING");
        try {
            service.adminChangeStatus(10, "READY");   // cannot skip steps
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
        verify(orderMapper, never()).updateStatus(anyInt(), any(String.class), any(String.class));

        when(orderMapper.updateStatus(10, "PENDING", "ACCEPTED")).thenReturn(1);
        service.adminChangeStatus(10, "ACCEPTED");
        verify(cakeMapper, never()).incrementStock(anyInt(), anyInt());
        verify(notifier).statusChanged(any(Orders.class), org.mockito.ArgumentMatchers.eq("ACCEPTED"));
    }

    @Test
    public void rejectingAnOrderGivesStockBack() {
        order(7, "PENDING");
        when(orderMapper.updateStatus(10, "PENDING", "REJECTED")).thenReturn(1);
        service.adminChangeStatus(10, "REJECTED");
        verify(cakeMapper).incrementStock(1, 2);
    }

    @Test
    public void adminChangeFailsWhenSomeoneElseChangedTheOrderFirst() {
        order(7, "PENDING");
        when(orderMapper.updateStatus(10, "PENDING", "ACCEPTED")).thenReturn(0);
        try {
            service.adminChangeStatus(10, "ACCEPTED");
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(cakeMapper, never()).incrementStock(anyInt(), anyInt());
            verify(notifier, never()).statusChanged(any(Orders.class), org.mockito.ArgumentMatchers.anyString());
        }
    }

    @Test
    public void earliestTimeUsesLongestMakingTime() {
        CartItem a = line(5, 1);
        CartItem b = line(5, 1);
        b.setMakeHours(48);
        List<CartItem> items = java.util.Arrays.asList(a, b);
        assertEquals(NOW.plusHours(48), service.earliestTime(items));
    }

    @Test
    public void discountedOrderStoresTheReducedTotalAndTakesTheCouponInTheSameTransaction() {
        cartHas(line(5, 1)); // 2 x 45.00 = 90.00
        DiscountService.Discount d = new DiscountService.Discount(4, "SAVE", new BigDecimal("9.00"), 30, new BigDecimal("3.00"));
        when(discounts.price(any(), any(), any(), anyInt())).thenReturn(d);
        service.placeOrder(7, OrderService.PICKUP, "", "2026-12-05T10:00", "", "save", 30);

        ArgumentCaptor<Orders> o = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insertOrder(o.capture());
        assertEquals(0, new BigDecimal("78.00").compareTo(o.getValue().getTotalPrice()));
        assertEquals(0, new BigDecimal("9.00").compareTo(o.getValue().getDiscount()));
        assertEquals("SAVE", o.getValue().getCouponCode());
        assertEquals(30, o.getValue().getPointsUsed().intValue());
        verify(discounts).commit(any(), any(), org.mockito.ArgumentMatchers.same(d));
        verify(paymentMapper).insertIfAbsent(any(), org.mockito.ArgumentMatchers.argThat(
                (BigDecimal b) -> b.compareTo(new BigDecimal("78.00")) == 0)); // the customer pays the reduced price
    }
}
