package com.cakeshop.controller;

import com.cakeshop.entity.Admin;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Administrator management (Super Admin only) and "change my own password" (any admin).
 * /admin/admins/** is guarded by SuperAdminInterceptor; AdminService checks the actor again in the database.
 */
@Controller
public class AdminAdminController {

    private final AdminService adminService;

    public AdminAdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin/admins")
    public String list(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, Model model) {
        model.addAttribute("admins", adminService.list(me.getAdminId()));
        return "admin/admins";
    }

    @PostMapping("/admin/admins")
    public String create(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me,
                         @RequestParam String adminName, @RequestParam String password,
                         @RequestParam(defaultValue = "") String realName,
                         @RequestParam(defaultValue = "") String email,
                         @RequestParam(defaultValue = Admin.ROLE_STAFF) String role,
                         RedirectAttributes redirect) {
        return run(redirect, "Administrator added.", "redirect:/admin/admins",
                () -> adminService.create(me.getAdminId(), adminName, password, realName, email, role));
    }

    @GetMapping("/admin/admins/{id}/edit")
    public String editForm(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, @PathVariable Integer id,
                           Model model, RedirectAttributes redirect) {
        Admin a = adminService.find(me.getAdminId(), id);
        if (a == null) {
            redirect.addFlashAttribute("error", "That administrator does not exist.");
            return "redirect:/admin/admins";
        }
        model.addAttribute("target", a);
        return "admin/admin-form";
    }

    @PostMapping("/admin/admins/{id}")
    public String update(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, @PathVariable Integer id,
                         @RequestParam(defaultValue = "") String realName,
                         @RequestParam(defaultValue = "") String telephone,
                         @RequestParam(defaultValue = "") String email,
                         @RequestParam(defaultValue = "") String remark,
                         @RequestParam String role, RedirectAttributes redirect) {
        return run(redirect, "Administrator saved.", "redirect:/admin/admins/" + id + "/edit",
                () -> adminService.update(me.getAdminId(), id, realName, telephone, email, remark, role));
    }

    @PostMapping("/admin/admins/{id}/disable")
    public String disable(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, @PathVariable Integer id,
                          RedirectAttributes redirect) {
        return run(redirect, "Administrator disabled.", "redirect:/admin/admins",
                () -> adminService.setActive(me.getAdminId(), id, false));
    }

    @PostMapping("/admin/admins/{id}/enable")
    public String enable(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, @PathVariable Integer id,
                         RedirectAttributes redirect) {
        return run(redirect, "Administrator enabled.", "redirect:/admin/admins",
                () -> adminService.setActive(me.getAdminId(), id, true));
    }

    @PostMapping("/admin/admins/{id}/password")
    public String resetPassword(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, @PathVariable Integer id,
                                @RequestParam String newPassword, RedirectAttributes redirect) {
        return run(redirect, "Password reset. Tell the administrator the new password in person.",
                "redirect:/admin/admins/" + id + "/edit",
                () -> adminService.resetPassword(me.getAdminId(), id, newPassword));
    }

    // ---------- any admin: own password ----------

    @GetMapping("/admin/password")
    public String passwordForm() {
        return "admin/password";
    }

    @PostMapping("/admin/password")
    public String changePassword(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me,
                                 @RequestParam String current, @RequestParam String newPassword,
                                 @RequestParam String confirm, RedirectAttributes redirect) {
        return run(redirect, "Password changed.", "redirect:/admin/password",
                () -> adminService.changeOwnPassword(me.getAdminId(), current, newPassword, confirm));
    }

    @GetMapping("/admin/profile")
    public String profileForm(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, Model model) {
        model.addAttribute("me", adminService.findSelf(me.getAdminId()));
        return "admin/profile";
    }

    @PostMapping("/admin/profile")
    public String saveProfile(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me,
                              @RequestParam(defaultValue = "") String realName, @RequestParam(defaultValue = "") String telephone,
                              @RequestParam(defaultValue = "") String email, RedirectAttributes redirect) {
        return run(redirect, "Profile saved.", "redirect:/admin/profile",
                () -> adminService.updateOwnProfile(me.getAdminId(), realName, telephone, email));
    }

    private String run(RedirectAttributes redirect, String okMessage, String target, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", okMessage);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return target;
    }
}
