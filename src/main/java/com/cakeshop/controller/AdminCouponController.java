package com.cakeshop.controller;

import com.cakeshop.exception.BusinessException;
import com.cakeshop.service.DiscountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Coupon management for Managers and Super admins (Staff are kept out by AdminPermissions). */
@Controller
public class AdminCouponController {

    private final DiscountService service;

    public AdminCouponController(DiscountService service) {
        this.service = service;
    }

    @GetMapping("/admin/coupons")
    public String list(Model model) {
        model.addAttribute("coupons", service.listCoupons());
        return "admin/coupons";
    }

    @PostMapping("/admin/coupons")
    public String create(@RequestParam(defaultValue = "") String code, @RequestParam(defaultValue = "") String kind,
                         @RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "") String minOrder,
                         @RequestParam(defaultValue = "") String maxUses, @RequestParam(defaultValue = "") String startsAt,
                         @RequestParam(defaultValue = "") String expiresAt, RedirectAttributes redirect) {
        try {
            service.create(code, kind, value, minOrder, maxUses, startsAt, expiresAt);
            redirect.addFlashAttribute("message", "Coupon created.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/coupons";
    }

    @PostMapping("/admin/coupons/{id}/on")
    public String on(@PathVariable Integer id, RedirectAttributes redirect) {
        return switchTo(id, true, redirect);
    }

    @PostMapping("/admin/coupons/{id}/off")
    public String off(@PathVariable Integer id, RedirectAttributes redirect) {
        return switchTo(id, false, redirect);
    }

    private String switchTo(Integer id, boolean active, RedirectAttributes redirect) {
        try {
            service.setActive(id, active);
            redirect.addFlashAttribute("message", active ? "Coupon switched on." : "Coupon switched off.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/coupons";
    }
}
