package com.cakeshop.controller;

import com.cakeshop.entity.Admin;
import com.cakeshop.entity.Comment;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.CommentService;
import com.cakeshop.util.Page;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Review moderation (1.8.0): filters, search, hide/show and shop replies.
 * Reviews are hidden, not deleted, so the author cannot post again. Managers and Super admins only (see AdminPermissions).
 */
@Controller
public class AdminCommentController {

    private final CommentService commentService;

    public AdminCommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/admin/comments")
    public String list(@RequestParam(required = false) String filter, @RequestParam(required = false) String rating,
                       @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page,
                       HttpServletRequest request, Model model) {
        Page<Comment> result = commentService.pageForAdmin(filter, rating, q, page);
        model.addAttribute("comments", result.getItems());
        result.addTo(model, request, "/admin/comments", "filter", filter, "rating", rating, "q", q);
        model.addAttribute("filter", CommentService.FILTERS.contains(filter) ? filter : "ALL");
        model.addAttribute("filters", CommentService.FILTERS);
        model.addAttribute("rating", rating == null ? "" : rating);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("counts", commentService.adminCounts());
        model.addAttribute("back", currentUrl(request));
        return "admin/comments";
    }

    @PostMapping("/admin/comments/{id}/hide")
    public String hide(@PathVariable Integer id, @RequestParam(defaultValue = "") String back, RedirectAttributes redirect) {
        return run(redirect, back, "Review hidden.", () -> commentService.setVisible(id, false));
    }

    @PostMapping("/admin/comments/{id}/show")
    public String show(@PathVariable Integer id, @RequestParam(defaultValue = "") String back, RedirectAttributes redirect) {
        return run(redirect, back, "Review visible again.", () -> commentService.setVisible(id, true));
    }

    @PostMapping("/admin/comments/{id}/reply")
    public String reply(@SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin me, @PathVariable Integer id,
                        @RequestParam(defaultValue = "") String text, @RequestParam(defaultValue = "") String back,
                        RedirectAttributes redirect) {
        return run(redirect, back, "Reply saved. Customers can see it under the review.",
                () -> commentService.reply(id, me.getAdminId(), text));
    }

    @PostMapping("/admin/comments/{id}/reply/delete")
    public String deleteReply(@PathVariable Integer id, @RequestParam(defaultValue = "") String back, RedirectAttributes redirect) {
        return run(redirect, back, "Reply removed.", () -> commentService.deleteReply(id));
    }

    private String run(RedirectAttributes redirect, String back, String okMessage, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", okMessage);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + safeBack(back);
    }

    /** The list address the admin came from (so filters survive an action). Only /admin/comments... is accepted. */
    static String safeBack(String back) {
        if (back == null || back.length() > 300 || !back.startsWith("/admin/comments") || back.startsWith("/admin/comments/")
                || back.startsWith("//") || back.contains("\\") || !back.chars().allMatch(ch -> ch > 32 && ch < 127)) {
            return "/admin/comments";
        }
        if (back.length() > "/admin/comments".length() && back.charAt("/admin/comments".length()) != '?') {
            return "/admin/comments"; // e.g. /admin/commentsX
        }
        return back;
    }

    private static String currentUrl(HttpServletRequest request) {
        String q = request.getQueryString();
        return "/admin/comments" + (q == null || q.isEmpty() ? "" : "?" + q);
    }
}
