package com.cakeshop.controller;

import com.cakeshop.entity.Admin;
import com.cakeshop.entity.OrderStatus;
import com.cakeshop.service.DashboardService;
import com.cakeshop.service.LoginGuard;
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
    private final LoginGuard loginGuard;
    private final DashboardService dashboardService;

    public AdminController(AdminService adminService, UserMapper userMapper, OrderService orderService,
                           LoginGuard loginGuard, DashboardService dashboardService) {
        this.dashboardService = dashboardService;
        this.adminService = adminService;
        this.userMapper = userMapper;
        this.orderService = orderService;
        this.loginGuard = loginGuard;
    }

    @GetMapping("/admin/login")
    public String loginForm() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam String adminName, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        String key = LoginGuard.key("a", adminName, request.getRemoteAddr());
        Admin admin;
        try {
            loginGuard.check(key);
            admin = adminService.login(adminName, password);
        } catch (BusinessException e) {
            if (!e.isLockout()) {
                loginGuard.recordFailure(key);
            }
            model.addAttribute("error", e.getMessage());
            model.addAttribute("adminName", adminName);
            return "admin/login";
        }
        loginGuard.recordSuccess(key);
        request.changeSessionId();
        request.getSession().setAttribute(SessionKeys.LOGIN_ADMIN, admin);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.LOGIN_ADMIN);
        return "redirect:/admin/login";
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("kpi", dashboardService.kpis());
        model.addAttribute("days", dashboardService.lastSevenDays());
        model.addAttribute("statuses", dashboardService.orderStatuses());
        model.addAttribute("best", dashboardService.bestSellers(5));
        model.addAttribute("lowStock", dashboardService.lowStock(6));
        model.addAttribute("recent", orderService.pageForAdmin(null, 1).getItems());
        return "admin/dashboard";
    }
}
