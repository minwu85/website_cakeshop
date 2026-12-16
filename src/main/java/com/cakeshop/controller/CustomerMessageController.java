package com.cakeshop.controller;

import com.cakeshop.entity.MessageThread;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.MessageService;
import com.cakeshop.service.OrderService;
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

/** Messages to the shop. /order/** is behind UserAuthInterceptor, so a login is required. */
@Controller
public class CustomerMessageController {

    private final MessageService service;
    private final OrderService orderService;
    private final Texts texts;

    public CustomerMessageController(MessageService service, OrderService orderService, Texts texts) {
        this.service = service;
        this.orderService = orderService;
        this.texts = texts;
    }

    @GetMapping("/order/messages")
    public String list(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                       @RequestParam(required = false) String orderId, Model model) {
        fill(user, model);
        model.addAttribute("orderId", orderId == null ? "" : orderId);
        return "order/messages";
    }

    @PostMapping("/order/messages")
    public String start(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                        @RequestParam(defaultValue = "") String subject, @RequestParam(defaultValue = "") String body,
                        @RequestParam(defaultValue = "") String orderId, Model model, RedirectAttributes redirect) {
        try {
            MessageThread t = service.start(user.getUserId(), subject, body, orderId);
            redirect.addFlashAttribute("message", texts.get("msg.messageSent"));
            return "redirect:/order/messages/" + t.getThreadId();
        } catch (BusinessException e) {
            fill(user, model);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("subject", subject);
            model.addAttribute("body", body);
            model.addAttribute("orderId", orderId);
            return "order/messages";
        }
    }

    @GetMapping("/order/messages/{id}")
    public String thread(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id, Model model) {
        MessageThread t = service.openForCustomer(user.getUserId(), id);
        if (t == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found");
        }
        model.addAttribute("thread", t);
        model.addAttribute("messageUnread", service.unreadForCustomer(user.getUserId())); // recount: opening just marked it read
        return "order/message-thread";
    }

    @PostMapping("/order/messages/{id}/reply")
    public String reply(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                        @RequestParam(defaultValue = "") String body, RedirectAttributes redirect) {
        try {
            service.replyAsCustomer(user.getUserId(), id, body);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            redirect.addFlashAttribute("draft", body);
        }
        return "redirect:/order/messages/" + id;
    }

    private void fill(User user, Model model) {
        model.addAttribute("threads", service.listForUser(user.getUserId()));
        model.addAttribute("myOrders", orderService.pageForUser(user.getUserId(), 1).getItems());
    }
}
