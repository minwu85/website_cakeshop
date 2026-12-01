package com.cakeshop.controller;

import com.cakeshop.entity.Orders;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.OrderService;
import com.cakeshop.service.PaymentService;
import com.cakeshop.service.Texts;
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

/** Demo payment page. /order/** is behind UserAuthInterceptor. */
@Controller
public class PaymentController {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final Texts texts;

    public PaymentController(OrderService orderService, PaymentService paymentService, Texts texts) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.texts = texts;
    }

    @GetMapping("/order/{id}/pay")
    public String payPage(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                          Model model, RedirectAttributes redirect) {
        Orders order = orderService.findForUser(user.getUserId(), id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        if (!order.isPayable()) {
            redirect.addFlashAttribute("error", texts.get("err.pay.closed"));
            return "redirect:/order/" + id;
        }
        model.addAttribute("order", order);
        return "order/pay";
    }

    @PostMapping("/order/{id}/pay")
    public String pay(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                      @RequestParam String method, RedirectAttributes redirect) {
        try {
            paymentService.pay(user.getUserId(), id, method);
            redirect.addFlashAttribute("message", texts.get(PaymentService.MOCK_CARD.equals(method)
                    ? "msg.payDemoDone" : "msg.payLater"));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/" + id;
    }
}
