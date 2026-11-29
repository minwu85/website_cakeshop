package com.cakeshop.service;

import com.cakeshop.entity.CartItem;
import com.cakeshop.entity.OrderItem;
import com.cakeshop.entity.OrderStatus;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CartMapper;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.mapper.PaymentMapper;
import com.cakeshop.util.Page;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    public static final String DELIVERY = "DELIVERY";
    public static final String PICKUP = "PICKUP";
    private static final int MAX_DAYS_AHEAD = 90;
    /** Format produced by <input type="datetime-local">. */
    public static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final OrderMapper orderMapper;
    private final CartMapper cartMapper;
    private final CakeMapper cakeMapper;
    private final PaymentMapper paymentMapper;

    public OrderService(OrderMapper orderMapper, CartMapper cartMapper, CakeMapper cakeMapper,
                        PaymentMapper paymentMapper) {
        this.orderMapper = orderMapper;
        this.cartMapper = cartMapper;
        this.cakeMapper = cakeMapper;
        this.paymentMapper = paymentMapper;
    }

    /** Overridable so tests can fix the clock. */
    protected LocalDateTime now() {
        return LocalDateTime.now();
    }

    /** Earliest time the whole cart can be ready: now + the longest making time in the cart. */
    public LocalDateTime earliestTime(List<CartItem> items) {
        int hours = 0;
        for (CartItem i : items) {
            if (i.getMakeHours() != null) {
                hours = Math.max(hours, i.getMakeHours());
            }
        }
        return now().plusHours(hours);
    }

    /**
     * Turns the user's cart into an order. Everything happens in ONE transaction: if any step fails
     * (not enough stock, bad input) nothing is saved and no stock is taken.
     * Prices are read from the database now; nothing sent by the browser is trusted for money.
     */
    @Transactional
    public Orders placeOrder(Integer userId, String method, String address, String requestedTime, String remark) {
        List<CartItem> items = cartMapper.selectItems(userId);
        if (items.isEmpty()) {
            throw new BusinessException("Your cart is empty.");
        }
        for (CartItem i : items) {
            if (!i.isBuyable()) {
                throw new BusinessException(i.getCakeName() + " is no longer available in the quantity you chose. "
                        + "Please update your cart.");
            }
        }

        if (!DELIVERY.equals(method) && !PICKUP.equals(method)) {
            throw new BusinessException("Please choose delivery or pickup.");
        }
        String addr = address == null ? "" : address.trim();
        if (DELIVERY.equals(method)) {
            if (addr.length() < 5 || addr.length() > 255) {
                throw new BusinessException("Please enter a delivery address (5-255 characters).");
            }
        } else {
            addr = null;
        }
        LocalDateTime when = parseTime(requestedTime);
        LocalDateTime earliest = earliestTime(items);
        if (when.isBefore(earliest)) {
            throw new BusinessException("Your cakes need time to make. The earliest time is "
                    + earliest.format(INPUT_FORMAT).replace('T', ' ') + ".");
        }
        if (when.isAfter(now().plusDays(MAX_DAYS_AHEAD))) {
            throw new BusinessException("Please choose a date within " + MAX_DAYS_AHEAD + " days.");
        }
        String note = remark == null ? null : remark.trim();
        if (note != null && note.length() > 500) {
            throw new BusinessException("Remark is too long (max 500 characters).");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem i : items) {
            total = total.add(i.getSubtotal());
        }

        Orders order = new Orders();
        order.setOrderNo(newOrderNo());
        order.setUserId(userId);
        order.setTotalPrice(total);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setDeliveryMethod(method);
        order.setDeliveryAddress(addr);
        order.setPickupTime(when);
        order.setRemark(note == null || note.isEmpty() ? null : note);
        orderMapper.insertOrder(order);
        paymentMapper.insertIfAbsent(order.getOrderId(), total); // UNPAID until the customer pays

        // items come sorted by cake_id, so concurrent orders lock rows in the same order (no deadlocks)
        for (CartItem i : items) {
            if (cakeMapper.decrementStock(i.getCakeId(), i.getQuantity()) == 0) {
                throw new BusinessException("Sorry, " + i.getCakeName() + " was just sold out. Please update your cart.");
            }
            OrderItem line = new OrderItem();
            line.setOrderId(order.getOrderId());
            line.setCakeId(i.getCakeId());
            line.setCakeName(i.getCakeName());       // snapshot
            line.setUnitPrice(i.getPrice());         // snapshot
            line.setQuantity(i.getQuantity());
            line.setSubtotal(i.getSubtotal());
            orderMapper.insertItem(line);
        }
        Integer cartId = cartMapper.selectCartId(userId);
        cartMapper.clear(cartId);
        return order;
    }

    public static final int PAGE_SIZE = 10;

    public Page<Orders> pageForUser(Integer userId, int requestedPage) {
        long total = orderMapper.countByUser(userId);
        int pageNo = Page.clamp(requestedPage, total, PAGE_SIZE);
        return new Page<>(orderMapper.selectByUser(userId, Page.offset(pageNo, PAGE_SIZE), PAGE_SIZE),
                pageNo, PAGE_SIZE, total);
    }

    /** Returns the order with its items, or null if it does not exist OR belongs to someone else. */
    public Orders findForUser(Integer userId, Integer orderId) {
        Orders o = orderId == null ? null : orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) {
            return null;
        }
        o.setItems(orderMapper.selectItems(orderId));
        return o;
    }

    @Transactional
    public void cancelByUser(Integer userId, Integer orderId) {
        Orders o = findForUser(userId, orderId);
        if (o == null) {
            throw new BusinessException("Order not found.");
        }
        if (orderMapper.updateStatus(orderId, OrderStatus.PENDING, OrderStatus.CANCELLED) == 0) {
            throw new BusinessException("This order has already been accepted and can no longer be cancelled.");
        }
        giveStockBack(o);
    }

    // ---------- admin ----------

    public Page<Orders> pageForAdmin(String status, int requestedPage) {
        String s = status != null && OrderStatus.ALL.contains(status) ? status : null;
        long total = orderMapper.countForAdmin(s);
        int pageNo = Page.clamp(requestedPage, total, PAGE_SIZE);
        return new Page<>(orderMapper.selectForAdmin(s, Page.offset(pageNo, PAGE_SIZE), PAGE_SIZE),
                pageNo, PAGE_SIZE, total);
    }

    public Orders findForAdmin(Integer orderId) {
        Orders o = orderId == null ? null : orderMapper.selectById(orderId);
        if (o != null) {
            o.setItems(orderMapper.selectItems(orderId));
        }
        return o;
    }

    @Transactional
    public void adminChangeStatus(Integer orderId, String to) {
        Orders o = orderId == null ? null : orderMapper.selectById(orderId);
        if (o == null) {
            throw new BusinessException("Order not found.");
        }
        if (!OrderStatus.adminMayMove(o.getOrderStatus(), to)) {
            throw new BusinessException("An order that is " + o.getOrderStatus() + " cannot become " + to + ".");
        }
        if (orderMapper.updateStatus(orderId, o.getOrderStatus(), to) == 0) {
            throw new BusinessException("The order was changed by someone else. Please reload.");
        }
        if (OrderStatus.releasesStock(to)) {
            o.setItems(orderMapper.selectItems(orderId));
            giveStockBack(o);
        }
    }

    public long countByStatus(String status) {
        return orderMapper.countByStatus(status);
    }

    public BigDecimal revenue() {
        return orderMapper.sumRevenue();
    }

    // ---------- helpers ----------

    /** Called when an order ends as CANCELLED or REJECTED: stock goes back and a paid order is refunded (mock). */
    private void giveStockBack(Orders o) {
        paymentMapper.refundIfPaid(o.getOrderId());
        List<OrderItem> items = o.getItems() != null ? o.getItems() : orderMapper.selectItems(o.getOrderId());
        for (OrderItem i : items) {
            cakeMapper.incrementStock(i.getCakeId(), i.getQuantity());
        }
    }

    private LocalDateTime parseTime(String text) {
        try {
            return LocalDateTime.parse(text == null ? "" : text.trim(), INPUT_FORMAT);
        } catch (DateTimeParseException e) {
            throw new BusinessException("Please choose a valid pickup / delivery date and time.");
        }
    }

    private String newOrderNo() {
        String stamp = now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "CK" + stamp + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
