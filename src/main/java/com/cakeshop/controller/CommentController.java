package com.cakeshop.controller;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** /comment/** is behind UserAuthInterceptor. */
@Controller
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/comment/add")
    public String add(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @RequestParam Integer cakeId,
                      @RequestParam int rating, @RequestParam(defaultValue = "") String content,
                      RedirectAttributes redirect) {
        try {
            commentService.add(user.getUserId(), cakeId, rating, content);
            redirect.addFlashAttribute("message", "Thank you for your review!");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cakes/" + cakeId;
    }
}
