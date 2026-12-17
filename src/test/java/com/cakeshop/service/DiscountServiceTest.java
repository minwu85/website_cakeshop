package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Coupon;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CouponMapper;
import com.cakeshop.mapper.PointsMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import org.springframework.dao.DuplicateKeyException;

public class DiscountServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    private CouponMapper coupons;
    private PointsMapper points;
    private DiscountService service;

    @Before
    public void setUp() {
        coupons = mock(CouponMapper.class);
        points = mock(PointsMapper.class);
        service = new DiscountService(coupons, points) {
            @Override
            protected LocalDateTime now() {
                return NOW;
            }
        };
    }

    private static BigDecimal d(String s) {
        return new BigDecimal(s);
    }

    private Coupon coupon(String kind, String value) {
        Coupon c = new Coupon();
        c.setCouponId(4);
        c.setCode("SAVE");
        c.setKind(kind);
        c.setValue(d(value));
        c.setActive(1);
        when(coupons.selectByCode("SAVE")).thenReturn(c);
        return c;
    }

    private void assertRefused(String keyStart, Runnable r) {
        try {
            r.run();
            fail("expected " + keyStart);
        } catch (BusinessException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith(keyStart));
        }
    }

    // ---------- coupons ----------

    @Test
    public void percentCouponTakesThatPercentRoundedToCents() {
        coupon("PERCENT", "15");
        DiscountService.Discount x = service.price(7, d("45.50"), " save ", 0); // code is trimmed and upper-cased
        assertEquals(0, d("6.83").compareTo(x.getCouponDiscount())); // 6.825 -> 6.83
        assertEquals(Integer.valueOf(4), x.getCouponId());
    }

    @Test
    public void amountCouponTakesDollarsButNeverBelowOneDollarPayable() {
        coupon("AMOUNT", "20");
        assertEquals(0, d("20.00").compareTo(service.price(7, d("90"), "SAVE", 0).getCouponDiscount()));
        assertEquals(0, d("4.00").compareTo(service.price(7, d("5"), "SAVE", 0).getCouponDiscount())); // pays $1.00 at least
    }

    @Test
    public void noCouponAndNoPointsMeansNoDiscount() {
        assertTrue(service.price(7, d("90"), "  ", 0).isNone());
        assertTrue(service.price(7, d("90"), null, 0).isNone());
    }

    @Test
    public void invalidCouponsAreRefusedForEachReason() {
        Coupon c = coupon("PERCENT", "10");
        assertRefused("err.coupon.invalid", () -> service.price(7, d("50"), "NOPE", 0));
        assertRefused("err.coupon.invalid", () -> service.price(7, d("50"), "bad code!", 0));
        assertRefused("err.coupon.invalid", () -> service.price(7, d("50"), "'; DROP TABLE coupon;--", 0));
        c.setActive(0);
        assertRefused("err.coupon.invalid", () -> service.price(7, d("50"), "SAVE", 0));
        c.setActive(1);
        c.setStartsAt(NOW.plusDays(1));
        assertRefused("err.coupon.notStarted", () -> service.price(7, d("50"), "SAVE", 0));
        c.setStartsAt(null);
        c.setExpiresAt(NOW.minusMinutes(1));
        assertRefused("err.coupon.expired", () -> service.price(7, d("50"), "SAVE", 0));
        c.setExpiresAt(null);
        c.setMinOrder(d("60"));
        assertRefused("err.coupon.minOrder", () -> service.price(7, d("50"), "SAVE", 0));
        c.setMinOrder(null);
        c.setMaxUses(3);
        c.setUsedCount(3);
        assertRefused("err.coupon.usedUp", () -> service.price(7, d("50"), "SAVE", 0));
        c.setMaxUses(null);
        when(coupons.countUseByUser(4, 7)).thenReturn(1L);
        assertRefused("err.coupon.already", () -> service.price(7, d("50"), "SAVE", 0));
    }

    // ---------- points ----------

    @Test
    public void pointsAreWorthTenToTheDollarAndLimitedToHalf() {
        when(points.balance(7)).thenReturn(500L);
        DiscountService.Discount x = service.price(7, d("40"), null, 100);
        assertEquals(100, x.getPointsUsed());
        assertEquals(0, d("10.00").compareTo(x.getPointsDiscount()));
        assertEquals(200, DiscountService.maxPoints(d("40")));   // half of $40 = $20 = 200 points
        assertEquals(190, DiscountService.maxPoints(d("39.99"))); // rounded down to steps of 10
        assertRefused("err.points.tooMany", () -> service.price(7, d("40"), null, 210));
    }

    @Test
    public void pointsAreAppliedAfterTheCoupon() {
        coupon("PERCENT", "50");
        when(points.balance(7)).thenReturn(1000L);
        // $40 -> coupon $20 -> $20 left -> at most $10 = 100 points
        assertRefused("err.points.tooMany", () -> service.price(7, d("40"), "SAVE", 110));
        DiscountService.Discount x = service.price(7, d("40"), "SAVE", 100);
        assertEquals(0, d("30.00").compareTo(x.getTotalDiscount()));
    }

    @Test
    public void badPointsAreRefused() {
        when(points.balance(7)).thenReturn(50L);
        assertRefused("err.points.invalid", () -> service.price(7, d("40"), null, -10));
        assertRefused("err.points.step", () -> service.price(7, d("40"), null, 15));
        assertRefused("err.points.balance", () -> service.price(7, d("40"), null, 60));
    }

    // ---------- the changes ----------

    @Test
    public void commitTakesTheCouponUseAndTheLockedPoints() {
        coupon("PERCENT", "10");
        when(points.balance(7)).thenReturn(100L);
        when(coupons.takeUse(4)).thenReturn(1);
        DiscountService.Discount x = service.price(7, d("60"), "SAVE", 50);
        service.commit(7, 99, x);
        verify(coupons).insertUse(4, 7, 99, x.getCouponDiscount());
        verify(points).lockUser(7);
        verify(points).insertIgnore(7, 99, "REDEEM", -50);
    }

    @Test
    public void commitFailsWhenTheLastUseWasTakenMeanwhile() {
        coupon("PERCENT", "10");
        DiscountService.Discount x = service.price(7, d("60"), "SAVE", 0);
        when(coupons.takeUse(4)).thenReturn(0);
        assertRefused("err.coupon.usedUp", () -> service.commit(7, 99, x));
        verify(coupons, never()).insertUse(anyInt(), anyInt(), anyInt(), any());
    }

    @Test
    public void commitFailsWhenTheSameCustomerUsesItTwiceAtOnce() {
        coupon("PERCENT", "10");
        DiscountService.Discount x = service.price(7, d("60"), "SAVE", 0);
        when(coupons.takeUse(4)).thenReturn(1);
        when(coupons.insertUse(4, 7, 99, x.getCouponDiscount())).thenThrow(new DuplicateKeyException("dup"));
        assertRefused("err.coupon.already", () -> service.commit(7, 99, x));
    }

    @Test
    public void commitChecksTheBalanceAgainAfterLockingTheCustomer() {
        when(points.balance(7)).thenReturn(100L, 20L); // another checkout spent them between price() and commit()
        DiscountService.Discount x = service.price(7, d("60"), null, 50);
        assertRefused("err.points.balance", () -> service.commit(7, 99, x));
        verify(points, never()).insertIgnore(anyInt(), anyInt(), any(), anyInt());
    }

    @Test
    public void nothingToCommitDoesNothing() {
        service.commit(7, 99, DiscountService.Discount.NONE);
        service.commit(7, 99, null);
        verify(coupons, never()).takeUse(anyInt());
        verify(points, never()).lockUser(anyInt());
    }

    private Orders order(int pointsUsed, String total) {
        Orders o = new Orders();
        o.setOrderId(99);
        o.setUserId(7);
        o.setPointsUsed(pointsUsed);
        o.setTotalPrice(d(total));
        return o;
    }

    @Test
    public void cancelledOrderFreesTheCouponAndReturnsThePointsOnce() {
        when(coupons.selectUseCouponByOrder(99)).thenReturn(4);
        when(points.countByOrderAndReason(99, "REDEEM")).thenReturn(1);
        service.refund(order(50, "30"));
        verify(coupons).deleteUseByOrder(99);
        verify(coupons).giveBackUse(4);
        verify(points).insertIgnore(7, 99, "REFUND", 50); // the unique (order, reason) key stops a second refund
    }

    @Test
    public void refundOfAPlainOrderChangesNothing() {
        when(coupons.selectUseCouponByOrder(99)).thenReturn(null); // no coupon was used (Mockito would answer 0 for an Integer)
        service.refund(order(0, "30"));
        verify(coupons, never()).giveBackUse(anyInt());
        verify(points, never()).insertIgnore(anyInt(), anyInt(), any(), anyInt());
    }

    @Test
    public void completedOrderEarnsOnePointPerWholeDollarPaid() {
        service.earn(order(0, "45.99"));
        verify(points).insertIgnore(7, 99, "EARN", 45);
        service.earn(order(0, "0.80"));
        verify(points, never()).insertIgnore(7, 99, "EARN", 0);
    }

    // ---------- admin ----------

    @Test
    public void couponCreationIsValidated() {
        String[][] bad = {
                {"ab", "PERCENT", "10"}, {"WELCOME 10", "PERCENT", "10"}, {"OK10", "FREE", "10"}, {"OK10", "PERCENT", "0"},
                {"OK10", "PERCENT", "95"}, {"OK10", "PERCENT", "ten"}, {"OK10", "AMOUNT", "0.5"}, {"OK10", "AMOUNT", "501"}};
        for (String[] b : bad) {
            try {
                service.create(b[0], b[1], b[2], "", "", "", "");
                fail("must refuse " + String.join("/", b));
            } catch (BusinessException expected) {
                // fine
            }
        }
        verify(coupons, never()).insert(any());
        Coupon ok = service.create(" welcome10 ", "PERCENT", "10", "30", "100", "2026-12-01T00:00", "2026-12-31T23:59");
        assertEquals("WELCOME10", ok.getCode());
        assertEquals(Integer.valueOf(100), ok.getMaxUses());
    }

    @Test
    public void couponDatesMustBeInOrderAndDuplicatesAreReported() {
        try {
            service.create("OK10", "PERCENT", "10", "", "", "2026-12-31T00:00", "2026-12-01T00:00");
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("after the start"));
        }
        when(coupons.insert(any())).thenThrow(new DuplicateKeyException("dup"));
        try {
            service.create("OK10", "PERCENT", "10", "", "", "", "");
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("already exists"));
        }
    }
}
