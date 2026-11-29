package com.cakeshop.controller;

import com.cakeshop.exception.BusinessException;
import com.cakeshop.service.TeamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin team member management. Members are not referenced by other tables, so delete is a real delete. */
@Controller
public class AdminTeamController {

    private final TeamService teamService;

    public AdminTeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping("/admin/team")
    public String list(Model model) {
        model.addAttribute("members", teamService.list());
        return "admin/team";
    }

    @PostMapping("/admin/team")
    public String create(@RequestParam String name, @RequestParam(defaultValue = "") String role,
                         @RequestParam(defaultValue = "") String bio,
                         @RequestParam(required = false) Integer sortNo,
                         @RequestParam(value = "photo", required = false) MultipartFile photo,
                         RedirectAttributes redirect) {
        return run(redirect, "Team member added.", () -> teamService.save(null, name, role, bio, sortNo, photo));
    }

    @PostMapping("/admin/team/{id}")
    public String update(@PathVariable Integer id, @RequestParam String name,
                         @RequestParam(defaultValue = "") String role, @RequestParam(defaultValue = "") String bio,
                         @RequestParam(required = false) Integer sortNo,
                         @RequestParam(value = "photo", required = false) MultipartFile photo,
                         RedirectAttributes redirect) {
        return run(redirect, "Team member saved.", () -> teamService.save(id, name, role, bio, sortNo, photo));
    }

    @PostMapping("/admin/team/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        return run(redirect, "Team member removed.", () -> teamService.delete(id));
    }

    private String run(RedirectAttributes redirect, String okMessage, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", okMessage);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/team";
    }
}
