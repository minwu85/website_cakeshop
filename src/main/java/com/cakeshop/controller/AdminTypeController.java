package com.cakeshop.controller;

import com.cakeshop.exception.BusinessException;
import com.cakeshop.service.CakeTypeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminTypeController {

    private final CakeTypeService typeService;

    public AdminTypeController(CakeTypeService typeService) {
        this.typeService = typeService;
    }

    @GetMapping("/admin/types")
    public String list(Model model) {
        model.addAttribute("types", typeService.listForAdmin());
        return "admin/types";
    }

    @PostMapping("/admin/types")
    public String create(@RequestParam String typeName, @RequestParam(defaultValue = "") String description,
                         RedirectAttributes redirect) {
        return run(redirect, "Type added.", () -> typeService.create(typeName, description));
    }

    @PostMapping("/admin/types/{id}")
    public String rename(@PathVariable Integer id, @RequestParam String typeName,
                         @RequestParam(defaultValue = "") String description, RedirectAttributes redirect) {
        return run(redirect, "Type saved.", () -> typeService.rename(id, typeName, description));
    }

    @PostMapping("/admin/types/{id}/disable")
    public String disable(@PathVariable Integer id, RedirectAttributes redirect) {
        return run(redirect, "Type disabled.", () -> typeService.setActive(id, false));
    }

    @PostMapping("/admin/types/{id}/enable")
    public String enable(@PathVariable Integer id, RedirectAttributes redirect) {
        return run(redirect, "Type enabled.", () -> typeService.setActive(id, true));
    }

    private String run(RedirectAttributes redirect, String okMessage, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", okMessage);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/types";
    }
}
