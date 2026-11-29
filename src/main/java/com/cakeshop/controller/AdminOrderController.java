package com.cakeshop.controller;

import com.cakeshop.entity.OrderStatus;
import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.service.OrderService;
import com.cakeshop.service.PaymentService;
import com.cakeshop.util.Page;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin order handling. Everything under /admin/** is protected by AdminAuthInterceptor. */
@Controller
public class AdminOrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    public AdminOrderController(OrderService orderService, PaymentService paymentService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    @GetMapping("/admin/orders")
    public String list(@RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "1") int page, HttpServletRequest request, Model model) {
        Page<Orders> result = orderService.pageForAdmin(status, page);
        model.addAttribute("orders", result.getItems());
        result.addTo(model, request, "/admin/orders", "status", status);
        model.addAttribute("statuses", OrderStatus.ALL);
        model.addAttribute("status", status);
        return "admin/orders";
    }

    @GetMapping("/admin/orders/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        Orders order = orderService.findForAdmin(id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        model.addAttribute("order", order);
        model.addAttribute("nextStatuses", OrderStatus.adminNext(order.getOrderStatus()));
        return "admin/order-detail";
    }

    @PostMapping("/admin/orders/{id}/paid")
    public String markPaid(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            paymentService.adminMarkPaid(id);
            redirect.addFlashAttribute("message", "Marked as paid (cash).");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/admin/orders/{id}/status")
    public String changeStatus(@PathVariable Integer id, @RequestParam String to, RedirectAttributes redirect) {
        try {
            orderService.adminChangeStatus(id, to);
            redirect.addFlashAttribute("message", "Order updated to " + to + ".");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }
}
