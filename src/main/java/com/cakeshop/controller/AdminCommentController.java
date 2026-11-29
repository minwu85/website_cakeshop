package com.cakeshop.controller;

import com.cakeshop.service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin comment moderation. Comments are hidden, not deleted, so the author cannot post again. */
@Controller
public class AdminCommentController {

    private final CommentService commentService;

    public AdminCommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/admin/comments")
    public String list(Model model) {
        model.addAttribute("comments", commentService.listForAdmin());
        return "admin/comments";
    }

    @PostMapping("/admin/comments/{id}/hide")
    public String hide(@PathVariable Integer id, RedirectAttributes redirect) {
        commentService.setVisible(id, false);
        redirect.addFlashAttribute("message", "Comment hidden.");
        return "redirect:/admin/comments";
    }

    @PostMapping("/admin/comments/{id}/show")
    public String show(@PathVariable Integer id, RedirectAttributes redirect) {
        commentService.setVisible(id, true);
        redirect.addFlashAttribute("message", "Comment visible again.");
        return "redirect:/admin/comments";
    }
}
