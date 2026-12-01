package com.cakeshop.controller;

import com.cakeshop.entity.User;
import com.cakeshop.service.UserService;
import com.cakeshop.util.Page;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Customer management for every admin: search, disable, enable. */
@Controller
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public String list(@RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page,
                       HttpServletRequest request, Model model) {
        Page<User> result = userService.pageForAdmin(q, page);
        model.addAttribute("users", result.getItems());
        model.addAttribute("q", q);
        result.addTo(model, request, "/admin/users", "q", q);
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/disable")
    public String disable(@PathVariable Integer id, RedirectAttributes redirect) {
        userService.setActive(id, false);
        redirect.addFlashAttribute("message", "Customer disabled. They are signed out and cannot sign in.");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/enable")
    public String enable(@PathVariable Integer id, RedirectAttributes redirect) {
        userService.setActive(id, true);
        redirect.addFlashAttribute("message", "Customer enabled.");
        return "redirect:/admin/users";
    }
}
