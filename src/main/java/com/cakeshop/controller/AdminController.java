package com.cakeshop.controller;

import com.cakeshop.entity.Admin;
import com.cakeshop.entity.OrderStatus;
import com.cakeshop.service.OrderService;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.mapper.UserMapper;
import com.cakeshop.service.AdminService;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    private final AdminService adminService;
    private final UserMapper userMapper;
    private final OrderService orderService;

    public AdminController(AdminService adminService, UserMapper userMapper, OrderService orderService) {
        this.adminService = adminService;
        this.userMapper = userMapper;
        this.orderService = orderService;
    }

    @GetMapping("/admin/login")
    public String loginForm() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam String adminName, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        Admin admin;
        try {
            admin = adminService.login(adminName, password);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("adminName", adminName);
            return "admin/login";
        }
        request.changeSessionId();
        request.getSession().setAttribute(SessionKeys.LOGIN_ADMIN, admin);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.LOGIN_ADMIN);
        return "redirect:/admin/login";
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userMapper.countAll());
        model.addAttribute("pendingOrders", orderService.countByStatus(OrderStatus.PENDING));
        model.addAttribute("revenue", orderService.revenue());
        return "admin/dashboard";
    }
}
