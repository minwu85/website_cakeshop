package com.cakeshop.service;

import com.cakeshop.entity.Coupon;
import com.cakeshop.entity.Orders;
import com.cakeshop.entity.PointsEntry;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CouponMapper;
import com.cakeshop.mapper.PointsMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coupons and loyalty points (1.9.0). Rules in one place:
 * <ul>
 *   <li>A coupon takes a percent (1-90) or a fixed amount off the cakes; it may have a minimum order, a number of uses,
 *       a start and an end, and each customer may use it once.</li>
 *   <li>Points: 1 point per $1 of the final price when an order is COMPLETED; 10 points = $1 off at checkout, in steps of 10,
 *       at most half of the price after the coupon.</li>
 *   <li>The customer always pays at least $1.00. Nothing the browser sends is trusted: prices are recomputed here.</li>
 * </ul>
 */
@Service
public class DiscountService {

    public static final Pattern CODE = Pattern.compile("^[A-Z0-9_-]{3,20}$");
    public static final BigDecimal MIN_TOTAL = new BigDecimal("1.00");
    public static final int POINTS_PER_DOLLAR = 10;
    public static final String EARN = "EARN";
    public static final String REDEEM = "REDEEM";
    public static final String REFUND = "REFUND";

    /** What a checkout is worth after coupon and points. */
    public static final class Discount {
        public static final Discount NONE = new Discount(null, null, BigDecimal.ZERO, 0, BigDecimal.ZERO);

        private final Integer couponId;
        private final String couponCode;
        private final BigDecimal couponDiscount;
        private final int pointsUsed;
        private final BigDecimal pointsDiscount;

        Discount(Integer couponId, String couponCode, BigDecimal couponDiscount, int pointsUsed, BigDecimal pointsDiscount) {
            this.couponId = couponId;
            this.couponCode = couponCode;
            this.couponDiscount = couponDiscount;
            this.pointsUsed = pointsUsed;
            this.pointsDiscount = pointsDiscount;
        }

        public Integer getCouponId() { return couponId; }
        public String getCouponCode() { return couponCode; }
        public BigDecimal getCouponDiscount() { return couponDiscount; }
        public int getPointsUsed() { return pointsUsed; }
        public BigDecimal getPointsDiscount() { return pointsDiscount; }
        public BigDecimal getTotalDiscount() { return couponDiscount.add(pointsDiscount); }
        public boolean isNone() { return couponId == null && pointsUsed == 0; }
    }

    private final CouponMapper coupons;
    private final PointsMapper points;

    public DiscountService(CouponMapper coupons, PointsMapper points) {
        this.coupons = coupons;
        this.points = points;
    }

    /** Overridable so tests can fix the clock. */
    protected LocalDateTime now() {
        return LocalDateTime.now();
    }

    // ---------- customer: price check (reads only) ----------

    public Discount price(Integer userId, BigDecimal subtotal, String couponCode, int pointsRequested) {
        String code = normalize(couponCode);
        Integer couponId = null;
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (code != null) {
            if (!CODE.matcher(code).matches()) {
                throw BusinessException.of("err.coupon.invalid");
            }
            Coupon c = checkCoupon(userId, code, subtotal);
            couponId = c.getCouponId();
            couponDiscount = couponValue(c, subtotal);
        }
        BigDecimal afterCoupon = subtotal.subtract(couponDiscount);
        int pts = 0;
        BigDecimal ptsDiscount = BigDecimal.ZERO;
        if (pointsRequested < 0) {
            throw BusinessException.of("err.points.invalid");
        }
        if (pointsRequested > 0) {
            if (pointsRequested % POINTS_PER_DOLLAR != 0) {
                throw BusinessException.of("err.points.step", POINTS_PER_DOLLAR);
            }
            long balance = points.balance(userId);
            if (pointsRequested > balance) {
                throw BusinessException.of("err.points.balance", balance);
            }
            int max = maxPoints(afterCoupon);
            if (pointsRequested > max) {
                throw BusinessException.of("err.points.tooMany", max);
            }
            pts = pointsRequested;
            ptsDiscount = new BigDecimal(pts).movePointLeft(1).setScale(2, RoundingMode.UNNECESSARY);
        }
        return code == null && pts == 0 ? Discount.NONE : new Discount(couponId, code, couponDiscount, pts, ptsDiscount);
    }

    /** The most points that may be spent on a price: half of it, in steps of 10. */
    public static int maxPoints(BigDecimal price) {
        int raw = price.multiply(new BigDecimal(POINTS_PER_DOLLAR)).divide(new BigDecimal(2), 0, RoundingMode.DOWN).intValue();
        return raw - raw % POINTS_PER_DOLLAR;
    }

    public long balanceOf(Integer userId) {
        return points.balance(userId);
    }

    public List<PointsEntry> historyOf(Integer userId) {
        return points.selectRecent(userId, 50);
    }

    // ---------- checkout: the changes (call inside the order transaction) ----------

    /** Takes the coupon use and the points for a freshly inserted order. Throws if either was used up meanwhile. */
    public void commit(Integer userId, Integer orderId, Discount d) {
        if (d == null || d.isNone()) {
            return;
        }
        if (d.getCouponId() != null) {
            if (coupons.takeUse(d.getCouponId()) == 0) {
                throw BusinessException.of("err.coupon.usedUp");
            }
            try {
                coupons.insertUse(d.getCouponId(), userId, orderId, d.getCouponDiscount());
            } catch (DuplicateKeyException e) { // same customer, two tabs
                throw BusinessException.of("err.coupon.already");
            }
        }
        if (d.getPointsUsed() > 0) {
            points.lockUser(userId); // two checkouts at once cannot spend the same points
            long balance = points.balance(userId);
            if (d.getPointsUsed() > balance) {
                throw BusinessException.of("err.points.balance", balance);
            }
            points.insertIgnore(userId, orderId, REDEEM, -d.getPointsUsed());
        }
    }

    /** The order was cancelled or rejected: the coupon can be used again and the points come back. */
    public void refund(Orders order) {
        Integer couponId = coupons.selectUseCouponByOrder(order.getOrderId());
        if (couponId != null) {
            coupons.deleteUseByOrder(order.getOrderId());
            coupons.giveBackUse(couponId);
        }
        if (order.getPointsUsed() > 0 && points.countByOrderAndReason(order.getOrderId(), REDEEM) > 0) {
            points.insertIgnore(order.getUserId(), order.getOrderId(), REFUND, order.getPointsUsed()); // at most once per order
        }
    }

    /** The order is COMPLETED: 1 point per whole dollar of what the customer paid. At most once per order. */
    public void earn(Orders order) {
        if (order.getTotalPrice() == null) {
            return;
        }
        int pts = order.getTotalPrice().setScale(0, RoundingMode.DOWN).intValue();
        if (pts > 0) {
            points.insertIgnore(order.getUserId(), order.getOrderId(), EARN, pts);
        }
    }

    // ---------- admin (English-only messages) ----------

    public List<Coupon> listCoupons() {
        return coupons.selectAll();
    }

    @Transactional
    public Coupon create(String code, String kind, String value, String minOrder, String maxUses, String startsAt, String expiresAt) {
        String c = normalize(code);
        if (c == null || !CODE.matcher(c).matches()) {
            throw new BusinessException("The code must be 3-20 letters, digits, - or _.");
        }
        if (!Coupon.PERCENT.equals(kind) && !Coupon.AMOUNT.equals(kind)) {
            throw new BusinessException("Please choose percent or fixed amount.");
        }
        BigDecimal v = money(value, "The value must be a number.");
        if (Coupon.PERCENT.equals(kind)) {
            if (v.compareTo(BigDecimal.ONE) < 0 || v.compareTo(new BigDecimal("90")) > 0) {
                throw new BusinessException("A percent coupon must be between 1 and 90.");
            }
        } else if (v.compareTo(BigDecimal.ONE) < 0 || v.compareTo(new BigDecimal("500")) > 0) {
            throw new BusinessException("A fixed amount must be between $1 and $500.");
        }
        BigDecimal min = blank(minOrder) ? BigDecimal.ZERO : money(minOrder, "The minimum order must be a number.");
        if (min.signum() < 0 || min.compareTo(new BigDecimal("10000")) > 0) {
            throw new BusinessException("The minimum order must be between 0 and 10000.");
        }
        Integer uses = null;
        if (!blank(maxUses)) {
            try {
                uses = Integer.valueOf(maxUses.trim());
            } catch (NumberFormatException e) {
                throw new BusinessException("The number of uses must be a whole number.");
            }
            if (uses < 1 || uses > 100000) {
                throw new BusinessException("The number of uses must be between 1 and 100000.");
            }
        }
        LocalDateTime from = time(startsAt);
        LocalDateTime to = time(expiresAt);
        if (from != null && to != null && !to.isAfter(from)) {
            throw new BusinessException("The end must be after the start.");
        }
        Coupon n = new Coupon();
        n.setCode(c);
        n.setKind(kind);
        n.setValue(v);
        n.setMinOrder(min);
        n.setMaxUses(uses);
        n.setStartsAt(from);
        n.setExpiresAt(to);
        try {
            coupons.insert(n);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("That code already exists.");
        }
        return n;
    }

    @Transactional
    public void setActive(Integer couponId, boolean active) {
        if (couponId == null || coupons.selectById(couponId) == null) {
            throw new BusinessException("Coupon not found.");
        }
        coupons.setActive(couponId, active ? 1 : 0);
    }

    // ---------- helpers ----------

    private Coupon checkCoupon(Integer userId, String code, BigDecimal subtotal) {
        Coupon c = coupons.selectByCode(code);
        if (c == null || !c.isUsable()) {
            throw BusinessException.of("err.coupon.invalid");
        }
        LocalDateTime t = now();
        if (c.getStartsAt() != null && t.isBefore(c.getStartsAt())) {
            throw BusinessException.of("err.coupon.notStarted");
        }
        if (c.getExpiresAt() != null && t.isAfter(c.getExpiresAt())) {
            throw BusinessException.of("err.coupon.expired");
        }
        if (subtotal.compareTo(c.getMinOrder()) < 0) {
            throw BusinessException.of("err.coupon.minOrder", c.getMinOrder().setScale(2, RoundingMode.HALF_UP).toPlainString());
        }
        if (c.getMaxUses() != null && c.getUsedCount() >= c.getMaxUses()) {
            throw BusinessException.of("err.coupon.usedUp");
        }
        if (coupons.countUseByUser(c.getCouponId(), userId) > 0) {
            throw BusinessException.of("err.coupon.already");
        }
        return c;
    }

    /** The discount of a coupon on a price; never takes the price below the minimum total. */
    static BigDecimal couponValue(Coupon c, BigDecimal subtotal) {
        BigDecimal d = c.isPercent()
                ? subtotal.multiply(c.getValue()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP)
                : c.getValue().setScale(2, RoundingMode.HALF_UP);
        BigDecimal cap = subtotal.subtract(MIN_TOTAL);
        if (d.compareTo(cap) > 0) {
            d = cap;
        }
        return d.signum() < 0 ? BigDecimal.ZERO : d;
    }

    /** Trimmed, upper case; null when nothing was typed. The format is checked by the callers. */
    static String normalize(String code) {
        String c = code == null ? "" : code.trim().toUpperCase();
        return c.isEmpty() ? null : c;
    }

    private static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static BigDecimal money(String s, String error) {
        try {
            return new BigDecimal(s == null ? "" : s.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new BusinessException(error);
        }
    }

    private static LocalDateTime time(String s) {
        if (blank(s)) {
            return null;
        }
        try {
            return LocalDateTime.parse(s.trim(), OrderService.INPUT_FORMAT);
        } catch (DateTimeParseException e) {
            throw new BusinessException("Dates must look like 2026-12-31T23:59.");
        }
    }
}
