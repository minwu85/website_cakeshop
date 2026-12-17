package com.cakeshop.controller;

import com.cakeshop.entity.Address;
import com.cakeshop.entity.CartItem;
import com.cakeshop.entity.Orders;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.AddressService;
import com.cakeshop.service.CartService;
import com.cakeshop.service.DiscountService;
import com.cakeshop.service.OrderService;
import com.cakeshop.service.Texts;
import com.cakeshop.util.Page;
import java.math.BigDecimal;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Customer orders. All /order/** URLs are behind UserAuthInterceptor. */
@Controller
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final AddressService addressService;
    private final Texts texts;
    private final DiscountService discounts;

    public OrderController(OrderService orderService, CartService cartService, AddressService addressService,
                           Texts texts, DiscountService discounts) {
        this.discounts = discounts;
        this.orderService = orderService;
        this.cartService = cartService;
        this.addressService = addressService;
        this.texts = texts;
    }

    @GetMapping("/order/confirm")
    public String confirm(@SessionAttribute(SessionKeys.LOGIN_USER) User user, Model model,
                          @RequestParam(defaultValue = "") String coupon, @RequestParam(defaultValue = "") String points,
                          RedirectAttributes redirect) {
        if (!fillConfirmPage(user, model)) {
            redirect.addFlashAttribute("error", texts.get("err.cart.empty"));
            return "redirect:/cart";
        }
        preview(user, model, coupon, points);
        model.addAttribute("method", OrderService.PICKUP);
        Address preferred = addressService.preferred(user.getUserId()); // default address of the address book
        model.addAttribute("address", preferred == null ? "" : preferred.getOneLine());
        return "order/confirm";
    }

    @PostMapping("/order/submit")
    public String submit(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                         @RequestParam String method, @RequestParam(defaultValue = "") String address,
                         @RequestParam(defaultValue = "") String requestedTime,
                         @RequestParam(defaultValue = "") String remark,
                         @RequestParam(defaultValue = "") String coupon, @RequestParam(defaultValue = "") String points,
                         Model model, RedirectAttributes redirect) {
        try {
            Orders order = orderService.placeOrder(user.getUserId(), method, address, requestedTime, remark, coupon, parsePoints(points));
            redirect.addFlashAttribute("message", texts.get("msg.orderPlaced", order.getOrderNo()));
            return "redirect:/order/" + order.getOrderId() + "/pay";
        } catch (BusinessException e) {
            if (!fillConfirmPage(user, model)) {
                redirect.addFlashAttribute("error", e.getMessage());
                return "redirect:/cart";
            }
            model.addAttribute("error", e.getMessage());
            preview(user, model, coupon, points); // keeps what was typed; an error there is already shown above
            model.addAttribute("method", method);
            model.addAttribute("address", address);
            model.addAttribute("requestedTime", requestedTime);
            model.addAttribute("remark", remark);
            return "order/confirm";
        }
    }

    @GetMapping("/order/list")
    public String list(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                       @RequestParam(defaultValue = "1") int page, HttpServletRequest request, Model model) {
        Page<Orders> result = orderService.pageForUser(user.getUserId(), page);
        model.addAttribute("orders", result.getItems());
        result.addTo(model, request, "/order/list");
        return "order/list";
    }

    @GetMapping("/order/{id}")
    public String detail(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                         Model model) {
        Orders order = orderService.findForUser(user.getUserId(), id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        model.addAttribute("order", order);
        return "order/detail";
    }

    @PostMapping("/order/{id}/cancel")
    public String cancel(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                         RedirectAttributes redirect) {
        try {
            orderService.cancelByUser(user.getUserId(), id);
            redirect.addFlashAttribute("message", texts.get("msg.orderCancelled"));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/" + id;
    }

    /** Shows what coupon and points are worth right now (the real price is computed again when the order is placed). */
    private void preview(User user, Model model, String coupon, String points) {
        BigDecimal subtotal = (BigDecimal) model.asMap().get("total");
        if (subtotal == null) {
            return;
        }
        model.addAttribute("couponInput", coupon);
        model.addAttribute("pointsInput", points);
        model.addAttribute("pointsBalance", discounts.balanceOf(user.getUserId()));
        DiscountService.Discount d = DiscountService.Discount.NONE;
        try {
            d = discounts.price(user.getUserId(), subtotal, coupon, parsePoints(points));
        } catch (BusinessException e) {
            if (!model.containsAttribute("error")) {
                model.addAttribute("error", e.getMessage());
            }
            try { // keep a valid coupon even if the points were wrong
                d = discounts.price(user.getUserId(), subtotal, coupon, 0);
            } catch (BusinessException ignored) {
                d = DiscountService.Discount.NONE;
            }
        }
        model.addAttribute("discount", d);
        BigDecimal payable = subtotal.subtract(d.getTotalDiscount());
        model.addAttribute("payable", payable);
        // what the customer can really use now: the price rule, but never more than the points they own (in steps of 10)
        long own = (Long) model.asMap().get("pointsBalance");
        long usable = Math.min(own, DiscountService.maxPoints(subtotal.subtract(d.getCouponDiscount())));
        model.addAttribute("maxPoints", usable - usable % DiscountService.POINTS_PER_DOLLAR);
    }

    private static int parsePoints(String text) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw BusinessException.of("err.points.invalid");
        }
    }

    /** Fills the model for the confirm page; false when the cart is empty. */
    private boolean fillConfirmPage(User user, Model model) {
        List<CartItem> items = cartService.items(user.getUserId());
        if (items.isEmpty()) {
            return false;
        }
        model.addAttribute("items", items);
        model.addAttribute("addresses", addressService.list(user.getUserId()));
        model.addAttribute("total", CartService.total(items));
        model.addAttribute("earliest",
                orderService.earliestTime(items).format(OrderService.INPUT_FORMAT));
        return true;
    }
}
