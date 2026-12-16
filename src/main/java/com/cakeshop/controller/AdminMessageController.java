package com.cakeshop.controller;

import com.cakeshop.entity.Admin;
import com.cakeshop.entity.MessageThread;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.MessageService;
import com.cakeshop.util.Page;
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

/** The shop's inbox. Every role (Staff too) may answer; /admin/** is protected by the admin interceptors. */
@Controller
public class AdminMessageController {

    private final MessageService service;

    public AdminMessageController(MessageService service) {
        this.service = service;
    }

    @GetMapping("/admin/messages")
    public String inbox(@RequestParam(required = false) String filter, @RequestParam(defaultValue = "1") int page,
                        HttpServletRequest request, Model model) {
        Page<MessageThread> result = service.pageForAdmin(filter, page);
        model.addAttribute("threads", result.getItems());
        result.addTo(model, request, "/admin/messages", "filter", filter);
        model.addAttribute("filter", MessageService.FILTERS.contains(filter) ? filter : "ALL");
        model.addAttribute("filters", MessageService.FILTERS);
        model.addAttribute("counts", service.counts());
        return "admin/messages";
    }

    @GetMapping("/admin/messages/{id}")
    public String thread(@PathVariable Integer id, Model model) {
        MessageThread t = service.openForAdmin(id);
        if (t == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found");
        }
        model.addAttribute("thread", t);
        model.addAttribute("shopUnread", service.unreadForShop()); // recount: opening just marked it read
        return "admin/message-thread";
    }

    @PostMapping("/admin/messages/{id}/reply")
    public String reply(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, @PathVariable Integer id,
                        @RequestParam(defaultValue = "") String body, RedirectAttributes redirect) {
        try {
            service.replyAsShop(me.getAdminId(), id, body);
            redirect.addFlashAttribute("message", "Reply sent.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/messages/" + id;
    }

    @PostMapping("/admin/messages/{id}/close")
    public String close(@PathVariable Integer id, RedirectAttributes redirect) {
        return status(id, true, redirect);
    }

    @PostMapping("/admin/messages/{id}/reopen")
    public String reopen(@PathVariable Integer id, RedirectAttributes redirect) {
        return status(id, false, redirect);
    }

    private String status(Integer id, boolean close, RedirectAttributes redirect) {
        try {
            if (close) {
                service.close(id);
            } else {
                service.reopen(id);
            }
            redirect.addFlashAttribute("message", close ? "Conversation closed." : "Conversation reopened.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/messages/" + id;
    }
}
