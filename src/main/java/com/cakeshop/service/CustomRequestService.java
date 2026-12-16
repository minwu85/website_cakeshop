package com.cakeshop.service;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.CustomRequest;
import com.cakeshop.entity.OrderItem;
import com.cakeshop.entity.OrderStatus;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CustomRequestMapper;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.mapper.PaymentMapper;
import com.cakeshop.util.Page;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Made-to-order cakes (1.4.0): the customer describes a cake, the shop quotes a price, the customer accepts
 * and a normal order (with payment row) is created. Money is always taken from the stored quote, never from the browser.
 */
@Service
public class CustomRequestService {

    public static final List<String> OCCASIONS = Arrays.asList("BIRTHDAY", "WEDDING", "ANNIVERSARY", "BABY", "CORPORATE", "OTHER");
    public static final List<String> FLAVOURS = Arrays.asList("VANILLA", "CHOCOLATE", "STRAWBERRY", "MATCHA", "LEMON", "RED_VELVET");
    public static final List<String> STATUSES = Arrays.asList(
            CustomRequest.REQUESTED, CustomRequest.QUOTED, CustomRequest.ACCEPTED, CustomRequest.DECLINED, CustomRequest.CANCELLED);

    public static final int MIN_SERVINGS = 2;
    public static final int MAX_SERVINGS = 60;
    public static final int MIN_NOTICE_HOURS = 48;
    public static final int MAX_DAYS_AHEAD = 90;
    public static final int MAX_OPEN = 3;
    public static final int PAGE_SIZE = 15;
    public static final BigDecimal MIN_QUOTE = new BigDecimal("5");
    public static final BigDecimal MAX_QUOTE = new BigDecimal("5000");
    public static final String CUSTOM_CODE = "CUSTOM";

    private final CustomRequestMapper requests;
    private final OrderMapper orderMapper;
    private final PaymentMapper paymentMapper;
    private final CakeMapper cakeMapper;
    private final OrderNotifier notifier;

    public CustomRequestService(CustomRequestMapper requests, OrderMapper orderMapper, PaymentMapper paymentMapper,
                                CakeMapper cakeMapper, OrderNotifier notifier) {
        this.requests = requests;
        this.orderMapper = orderMapper;
        this.paymentMapper = paymentMapper;
        this.cakeMapper = cakeMapper;
        this.notifier = notifier;
    }

    /** Overridable so tests can fix the clock. */
    protected LocalDateTime now() {
        return LocalDateTime.now();
    }

    // ---------- customer ----------

    /** Earliest time a customer may ask for, as the text a datetime-local input expects. */
    public String earliestText() {
        return now().plusHours(MIN_NOTICE_HOURS).format(OrderService.INPUT_FORMAT);
    }

    @Transactional
    public CustomRequest submit(Integer userId, String occasion, String servings, String flavour, String message,
                                String neededTime, String budget, String notes) {
        if (!OCCASIONS.contains(occasion)) {
            throw BusinessException.of("err.custom.occasion");
        }
        int people = parseServings(servings);
        if (!FLAVOURS.contains(flavour)) {
            throw BusinessException.of("err.custom.flavour");
        }
        String msg = trimToNull(message);
        if (msg != null && msg.length() > 40) {
            throw BusinessException.of("err.custom.message");
        }
        LocalDateTime when = parseTime(neededTime);
        if (when.isBefore(now().plusHours(MIN_NOTICE_HOURS))) {
            throw BusinessException.of("err.custom.tooEarly", MIN_NOTICE_HOURS);
        }
        if (when.isAfter(now().plusDays(MAX_DAYS_AHEAD))) {
            throw BusinessException.of("err.time.tooFar", MAX_DAYS_AHEAD);
        }
        BigDecimal money = null;
        String budgetText = trimToNull(budget);
        if (budgetText != null) {
            money = parseMoney(budgetText, "err.custom.budget");
            if (money.compareTo(MIN_QUOTE) < 0 || money.compareTo(new BigDecimal("10000")) > 0) {
                throw BusinessException.of("err.custom.budget");
            }
        }
        String note = trimToNull(notes);
        if (note != null && note.length() > 500) {
            throw BusinessException.of("err.remark.long");
        }
        if (requests.countOpenByUser(userId) >= MAX_OPEN) {
            throw BusinessException.of("err.custom.tooMany", MAX_OPEN);
        }
        CustomRequest r = new CustomRequest();
        r.setRequestNo("CR" + now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        r.setUserId(userId);
        r.setOccasion(occasion);
        r.setServings(people);
        r.setFlavour(flavour);
        r.setCakeMessage(msg);
        r.setNeededTime(when);
        r.setBudget(money);
        r.setNotes(note);
        r.setStatus(CustomRequest.REQUESTED);
        requests.insert(r);
        return r;
    }

    public List<CustomRequest> listForUser(Integer userId) {
        return requests.selectByUser(userId);
    }

    /** The request, or null if missing OR owned by someone else (no information leak). */
    public CustomRequest findForUser(Integer userId, Integer requestId) {
        CustomRequest r = requestId == null ? null : requests.selectById(requestId);
        return r == null || !r.getUserId().equals(userId) ? null : r;
    }

    @Transactional
    public void cancelByUser(Integer userId, Integer requestId) {
        if (findForUser(userId, requestId) == null) {
            throw BusinessException.of("err.custom.notFound");
        }
        if (requests.closeOpen(requestId, CustomRequest.CANCELLED, null) == 0) {
            throw BusinessException.of("err.custom.closed");
        }
    }

    /** The customer accepts the quote: the request becomes an order (unpaid) in ONE transaction. */
    @Transactional
    public Orders accept(Integer userId, Integer requestId, String method, String address) {
        CustomRequest r = findForUser(userId, requestId);
        if (r == null) {
            throw BusinessException.of("err.custom.notFound");
        }
        if (!r.isQuoted() || r.getQuotePrice() == null) {
            throw BusinessException.of("err.custom.notQuoted");
        }
        if (!OrderService.DELIVERY.equals(method) && !OrderService.PICKUP.equals(method)) {
            throw BusinessException.of("err.method.choose");
        }
        String addr = trimToNull(address);
        if (OrderService.DELIVERY.equals(method)) {
            if (addr == null || addr.length() < 5 || addr.length() > 255) {
                throw BusinessException.of("err.address.required");
            }
        } else {
            addr = null;
        }
        if (r.getNeededTime().isBefore(now())) {
            throw BusinessException.of("err.custom.expired");
        }
        // only ONE accept can win: a double click or two tabs cannot create two orders
        if (requests.moveStatus(requestId, CustomRequest.QUOTED, CustomRequest.ACCEPTED) == 0) {
            throw BusinessException.of("err.custom.notQuoted");
        }
        Cake custom = customCake();
        BigDecimal total = r.getQuotePrice();

        Orders order = new Orders();
        order.setOrderNo("CK" + now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        order.setUserId(userId);
        order.setTotalPrice(total);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setDeliveryMethod(method);
        order.setDeliveryAddress(addr);
        order.setPickupTime(r.getNeededTime());
        order.setRemark(describe(r));
        orderMapper.insertOrder(order);
        paymentMapper.insertIfAbsent(order.getOrderId(), total);

        OrderItem line = new OrderItem();
        line.setOrderId(order.getOrderId());
        line.setCakeId(custom.getCakeId());
        line.setCakeName("Custom cake " + r.getRequestNo());
        line.setUnitPrice(total);
        line.setQuantity(1);
        line.setSubtotal(total);
        orderMapper.insertItem(line);

        requests.linkOrder(requestId, order.getOrderId());
        notifier.orderPlaced(order);
        return order;
    }

    // ---------- admin (English-only messages) ----------

    public Page<CustomRequest> pageForAdmin(String status, int requestedPage) {
        String s = status != null && STATUSES.contains(status) ? status : null;
        long total = requests.countAdmin(s);
        int pageNo = Page.clamp(requestedPage, total, PAGE_SIZE);
        return new Page<>(requests.selectAdminPage(s, Page.offset(pageNo, PAGE_SIZE), PAGE_SIZE), pageNo, PAGE_SIZE, total);
    }

    /** Count per status, plus ALL. Every status is present (0 when none). */
    public Map<String, Long> counts() {
        Map<String, Long> out = new HashMap<>();
        long all = 0;
        for (String s : STATUSES) {
            out.put(s, 0L);
        }
        for (Map<String, Object> row : requests.countsByStatus()) {
            long n = ((Number) row.get("n")).longValue();
            out.put(String.valueOf(row.get("status")), n);
            all += n;
        }
        out.put("ALL", all);
        return out;
    }

    public CustomRequest findForAdmin(Integer requestId) {
        return requestId == null ? null : requests.selectById(requestId);
    }

    @Transactional
    public void quote(Integer requestId, String price, String note) {
        CustomRequest r = findForAdmin(requestId);
        if (r == null) {
            throw new BusinessException("Request not found.");
        }
        BigDecimal money;
        try {
            money = new BigDecimal(price == null ? "" : price.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new BusinessException("Enter the price as a number, for example 85.50.");
        }
        if (money.compareTo(MIN_QUOTE) < 0 || money.compareTo(MAX_QUOTE) > 0) {
            throw new BusinessException("The price must be between $" + MIN_QUOTE + " and $" + MAX_QUOTE + ".");
        }
        String n = trimToNull(note);
        if (n != null && n.length() > 500) {
            throw new BusinessException("The note can be at most 500 characters.");
        }
        if (requests.quote(requestId, money, n) == 0) {
            throw new BusinessException("This request is no longer open (it was accepted, declined or cancelled).");
        }
    }

    @Transactional
    public void decline(Integer requestId, String reason) {
        if (findForAdmin(requestId) == null) {
            throw new BusinessException("Request not found.");
        }
        String why = trimToNull(reason);
        if (why == null) {
            throw new BusinessException("Please give the customer a short reason.");
        }
        if (why.length() > 500) {
            throw new BusinessException("The reason can be at most 500 characters.");
        }
        if (requests.closeOpen(requestId, CustomRequest.DECLINED, why) == 0) {
            throw new BusinessException("This request is no longer open (it was accepted, declined or cancelled).");
        }
    }

    // ---------- helpers ----------

    /** The hidden, never-listed cake that custom order lines point to (order_item needs a cake row). Created on first use. */
    Cake customCake() {
        Cake c = cakeMapper.selectByCode(CUSTOM_CODE);
        if (c != null) {
            return c;
        }
        Cake n = new Cake();
        n.setCakeCode(CUSTOM_CODE);
        n.setCakeName("Custom cake");
        n.setPrice(BigDecimal.ZERO);
        n.setStock(0);
        n.setStatus(0); // unlisted: never shown in the shop
        n.setMakeHours(MIN_NOTICE_HOURS);
        n.setStorageDays(3);
        try {
            cakeMapper.insert(n);
            return n;
        } catch (DuplicateKeyException e) {
            return cakeMapper.selectByCode(CUSTOM_CODE); // another request created it first
        }
    }

    /** Plain-English summary stored in the order remark so staff see the recipe on the order itself. */
    static String describe(CustomRequest r) {
        StringBuilder sb = new StringBuilder("Custom cake ").append(r.getRequestNo())
                .append(": ").append(r.getOccasion()).append(", ").append(r.getServings()).append(" servings, ")
                .append(r.getFlavour());
        if (r.getCakeMessage() != null) {
            sb.append(", writing \"").append(r.getCakeMessage()).append('"');
        }
        if (r.getNotes() != null) {
            sb.append(". Notes: ").append(r.getNotes());
        }
        if (r.getShopNote() != null) {
            sb.append(" | Shop: ").append(r.getShopNote());
        }
        return sb.length() > 1500 ? sb.substring(0, 1500) : sb.toString();
    }

    private int parseServings(String text) {
        try {
            int n = Integer.parseInt(text == null ? "" : text.trim());
            if (n >= MIN_SERVINGS && n <= MAX_SERVINGS) {
                return n;
            }
        } catch (NumberFormatException ignored) {
            // falls through to the error below
        }
        throw BusinessException.of("err.custom.servings", MIN_SERVINGS, MAX_SERVINGS);
    }

    private BigDecimal parseMoney(String text, String errorKey) {
        try {
            return new BigDecimal(text).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw BusinessException.of(errorKey);
        }
    }

    private LocalDateTime parseTime(String text) {
        try {
            return LocalDateTime.parse(text == null ? "" : text.trim(), OrderService.INPUT_FORMAT);
        } catch (DateTimeParseException e) {
            throw BusinessException.of("err.time.invalid");
        }
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
