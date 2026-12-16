package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.CustomRequest;
import com.cakeshop.entity.OrderItem;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CustomRequestMapper;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.mapper.PaymentMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DuplicateKeyException;

public class CustomRequestServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);
    private static final String OK_TIME = "2026-12-10T15:00";

    private CustomRequestMapper requests;
    private OrderMapper orderMapper;
    private PaymentMapper paymentMapper;
    private CakeMapper cakeMapper;
    private OrderNotifier notifier;
    private CustomRequestService service;

    @Before
    public void setUp() {
        requests = mock(CustomRequestMapper.class);
        orderMapper = mock(OrderMapper.class);
        paymentMapper = mock(PaymentMapper.class);
        cakeMapper = mock(CakeMapper.class);
        notifier = mock(OrderNotifier.class);
        service = new CustomRequestService(requests, orderMapper, paymentMapper, cakeMapper, notifier) {
            @Override
            protected LocalDateTime now() {
                return NOW;
            }
        };
    }

    private void assertSubmitRejected(String key, String occasion, String servings, String flavour, String message,
                                      String time, String budget, String notes) {
        try {
            service.submit(7, occasion, servings, flavour, message, time, budget, notes);
            fail("expected " + key);
        } catch (BusinessException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith(key));
        }
        verify(requests, never()).insert(any());
    }

    @Test
    public void validRequestIsSavedAsRequested() {
        CustomRequest r = service.submit(7, "BIRTHDAY", " 12 ", "MATCHA", "  Happy 30th  ", OK_TIME, "80.5", "no nuts");
        ArgumentCaptor<CustomRequest> c = ArgumentCaptor.forClass(CustomRequest.class);
        verify(requests).insert(c.capture());
        CustomRequest saved = c.getValue();
        assertEquals(CustomRequest.REQUESTED, saved.getStatus());
        assertEquals(Integer.valueOf(12), saved.getServings());
        assertEquals("Happy 30th", saved.getCakeMessage());
        assertEquals(0, new BigDecimal("80.50").compareTo(saved.getBudget()));
        assertTrue(r.getRequestNo().startsWith("CR20261201100000"));
        assertEquals(LocalDateTime.of(2026, 12, 10, 15, 0), saved.getNeededTime());
    }

    @Test
    public void optionalFieldsMayBeEmpty() {
        service.submit(7, "OTHER", "4", "LEMON", "", OK_TIME, "", "  ");
        ArgumentCaptor<CustomRequest> c = ArgumentCaptor.forClass(CustomRequest.class);
        verify(requests).insert(c.capture());
        assertNull(c.getValue().getCakeMessage());
        assertNull(c.getValue().getBudget());
        assertNull(c.getValue().getNotes());
    }

    @Test
    public void badInputIsRejectedAndNothingSaved() {
        assertSubmitRejected("err.custom.occasion", "PARTY", "8", "VANILLA", "", OK_TIME, "", "");
        assertSubmitRejected("err.custom.flavour", "BIRTHDAY", "8", "MUD", "", OK_TIME, "", "");
        assertSubmitRejected("err.custom.servings", "BIRTHDAY", "1", "VANILLA", "", OK_TIME, "", "");
        assertSubmitRejected("err.custom.servings", "BIRTHDAY", "61", "VANILLA", "", OK_TIME, "", "");
        assertSubmitRejected("err.custom.servings", "BIRTHDAY", "ten", "VANILLA", "", OK_TIME, "", "");
        assertSubmitRejected("err.custom.message", "BIRTHDAY", "8", "VANILLA", new String(new char[41]).replace('\0', 'x'), OK_TIME, "", "");
        assertSubmitRejected("err.time.invalid", "BIRTHDAY", "8", "VANILLA", "", "tomorrow", "", "");
        assertSubmitRejected("err.custom.tooEarly", "BIRTHDAY", "8", "VANILLA", "", "2026-12-02T10:00", "", ""); // < 48 h
        assertSubmitRejected("err.time.tooFar", "BIRTHDAY", "8", "VANILLA", "", "2027-06-01T10:00", "", "");
        assertSubmitRejected("err.custom.budget", "BIRTHDAY", "8", "VANILLA", "", OK_TIME, "abc", "");
        assertSubmitRejected("err.custom.budget", "BIRTHDAY", "8", "VANILLA", "", OK_TIME, "1", "");
        assertSubmitRejected("err.custom.budget", "BIRTHDAY", "8", "VANILLA", "", OK_TIME, "99999", "");
        assertSubmitRejected("err.remark.long", "BIRTHDAY", "8", "VANILLA", "", OK_TIME, "", new String(new char[501]).replace('\0', 'x'));
    }

    @Test
    public void exactlyFortyEightHoursNoticeIsAllowed() {
        service.submit(7, "BIRTHDAY", "8", "VANILLA", "", "2026-12-03T10:00", "", "");
        verify(requests).insert(any());
    }

    @Test
    public void tooManyOpenRequestsAreRefused() {
        when(requests.countOpenByUser(7)).thenReturn(3L);
        assertSubmitRejected("err.custom.tooMany", "BIRTHDAY", "8", "VANILLA", "", OK_TIME, "", "");
    }

    // ---------- accept ----------

    private CustomRequest quoted() {
        CustomRequest r = new CustomRequest();
        r.setRequestId(5);
        r.setRequestNo("CR1");
        r.setUserId(7);
        r.setOccasion("WEDDING");
        r.setServings(30);
        r.setFlavour("VANILLA");
        r.setCakeMessage("A and B");
        r.setNeededTime(LocalDateTime.of(2026, 12, 20, 12, 0));
        r.setStatus(CustomRequest.QUOTED);
        r.setQuotePrice(new BigDecimal("180.00"));
        r.setShopNote("three tiers");
        return r;
    }

    private void acceptSetup(CustomRequest r) {
        when(requests.selectById(5)).thenReturn(r);
        when(requests.moveStatus(5, "QUOTED", "ACCEPTED")).thenReturn(1);
        Cake custom = new Cake();
        custom.setCakeId(99);
        when(cakeMapper.selectByCode("CUSTOM")).thenReturn(custom);
    }

    @Test
    public void acceptingCreatesAnUnpaidOrderAtTheQuotedPrice() {
        acceptSetup(quoted());
        Orders o = service.accept(7, 5, "PICKUP", "ignored address");

        ArgumentCaptor<Orders> oc = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insertOrder(oc.capture());
        assertEquals(0, new BigDecimal("180.00").compareTo(oc.getValue().getTotalPrice()));
        assertNull(oc.getValue().getDeliveryAddress()); // pickup keeps no address
        assertEquals(LocalDateTime.of(2026, 12, 20, 12, 0), oc.getValue().getPickupTime());
        assertTrue(oc.getValue().getRemark().contains("WEDDING"));
        assertTrue(oc.getValue().getRemark().contains("three tiers"));

        ArgumentCaptor<OrderItem> ic = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderMapper).insertItem(ic.capture());
        assertEquals(Integer.valueOf(99), ic.getValue().getCakeId());
        assertEquals(0, new BigDecimal("180.00").compareTo(ic.getValue().getSubtotal()));

        verify(paymentMapper).insertIfAbsent(any(), any());
        verify(cakeMapper, never()).decrementStock(anyInt(), anyInt()); // made to order: no shelf stock
        verify(requests).linkOrder(eq(5), any());
        verify(notifier).orderPlaced(o);
    }

    @Test
    public void onlyTheOwnerCanAccept() {
        acceptSetup(quoted());
        try {
            service.accept(8, 5, "PICKUP", "");
            fail("expected not found");
        } catch (BusinessException e) {
            assertEquals("err.custom.notFound", e.getMessage());
        }
        verify(orderMapper, never()).insertOrder(any());
    }

    @Test
    public void cannotAcceptWithoutAQuote() {
        CustomRequest r = quoted();
        r.setStatus(CustomRequest.REQUESTED);
        acceptSetup(r);
        try {
            service.accept(7, 5, "PICKUP", "");
            fail("expected notQuoted");
        } catch (BusinessException e) {
            assertEquals("err.custom.notQuoted", e.getMessage());
        }
        verify(orderMapper, never()).insertOrder(any());
    }

    @Test
    public void secondAcceptLosesTheRaceAndCreatesNoSecondOrder() {
        acceptSetup(quoted());
        when(requests.moveStatus(5, "QUOTED", "ACCEPTED")).thenReturn(0); // someone else already accepted
        try {
            service.accept(7, 5, "PICKUP", "");
            fail("expected notQuoted");
        } catch (BusinessException e) {
            assertEquals("err.custom.notQuoted", e.getMessage());
        }
        verify(orderMapper, never()).insertOrder(any());
    }

    @Test
    public void deliveryNeedsAnAddressAndBadMethodIsRefused() {
        acceptSetup(quoted());
        try {
            service.accept(7, 5, "DELIVERY", "x");
            fail();
        } catch (BusinessException e) {
            assertEquals("err.address.required", e.getMessage());
        }
        try {
            service.accept(7, 5, "DRONE", "");
            fail();
        } catch (BusinessException e) {
            assertEquals("err.method.choose", e.getMessage());
        }
        verify(requests, never()).moveStatus(anyInt(), anyString(), anyString());
        service.accept(7, 5, "DELIVERY", "12 Baker Street");
        ArgumentCaptor<Orders> oc = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insertOrder(oc.capture());
        assertEquals("12 Baker Street", oc.getValue().getDeliveryAddress());
    }

    @Test
    public void pastDateCannotBeAccepted() {
        CustomRequest r = quoted();
        r.setNeededTime(NOW.minusDays(1));
        acceptSetup(r);
        try {
            service.accept(7, 5, "PICKUP", "");
            fail();
        } catch (BusinessException e) {
            assertEquals("err.custom.expired", e.getMessage());
        }
        verify(requests, never()).moveStatus(anyInt(), anyString(), anyString());
    }

    @Test
    public void hiddenCustomCakeIsCreatedWhenMissingAndSurvivesARace() {
        when(cakeMapper.selectByCode("CUSTOM")).thenReturn(null);
        Cake c = service.customCake();
        assertEquals("CUSTOM", c.getCakeCode());
        assertEquals(Integer.valueOf(0), c.getStatus()); // unlisted

        Cake existing = new Cake();
        existing.setCakeId(3);
        when(cakeMapper.selectByCode("CUSTOM")).thenReturn(null, existing);
        when(cakeMapper.insert(any())).thenThrow(new DuplicateKeyException("dup"));
        assertEquals(Integer.valueOf(3), service.customCake().getCakeId());
    }

    // ---------- cancel / admin ----------

    @Test
    public void customerCancelOnlyOwnOpenRequests() {
        CustomRequest r = quoted();
        when(requests.selectById(5)).thenReturn(r);
        when(requests.closeOpen(5, "CANCELLED", null)).thenReturn(1);
        service.cancelByUser(7, 5);
        verify(requests).closeOpen(5, "CANCELLED", null);

        try {
            service.cancelByUser(8, 5);
            fail();
        } catch (BusinessException e) {
            assertEquals("err.custom.notFound", e.getMessage());
        }
        when(requests.closeOpen(5, "CANCELLED", null)).thenReturn(0);
        try {
            service.cancelByUser(7, 5);
            fail();
        } catch (BusinessException e) {
            assertEquals("err.custom.closed", e.getMessage());
        }
    }

    @Test
    public void quoteIsValidatedAndRounded() {
        when(requests.selectById(5)).thenReturn(quoted());
        when(requests.quote(anyInt(), any(), any())).thenReturn(1);
        service.quote(5, " 99.999 ", " lovely ");
        verify(requests).quote(5, new BigDecimal("100.00"), "lovely");
        for (String bad : new String[]{"", "abc", "4.99", "5000.01", "-10", "1e3x"}) {
            try {
                service.quote(5, bad, "");
                fail("price " + bad + " must be refused");
            } catch (BusinessException expected) {
                // fine
            }
        }
    }

    @Test
    public void quoteAfterRequestClosedIsReported() {
        when(requests.selectById(5)).thenReturn(quoted());
        when(requests.quote(anyInt(), any(), any())).thenReturn(0);
        try {
            service.quote(5, "50", "");
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("no longer open"));
        }
    }

    @Test
    public void declineNeedsAReason() {
        when(requests.selectById(5)).thenReturn(quoted());
        try {
            service.decline(5, "  ");
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("reason"));
        }
        when(requests.closeOpen(5, "DECLINED", "Too big for our oven")).thenReturn(1);
        service.decline(5, " Too big for our oven ");
        verify(requests).closeOpen(5, "DECLINED", "Too big for our oven");
    }

    @Test
    public void countsAlwaysContainEveryStatus() {
        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> m = new HashMap<>();
        m.put("status", "QUOTED");
        m.put("n", 4L);
        rows.add(m);
        when(requests.countsByStatus()).thenReturn(rows);
        Map<String, Long> counts = service.counts();
        assertEquals(Long.valueOf(4), counts.get("QUOTED"));
        assertEquals(Long.valueOf(0), counts.get("DECLINED"));
        assertEquals(Long.valueOf(4), counts.get("ALL"));
    }
}
