package com.cakeshop.controller;

import com.cakeshop.entity.Admin;
import com.cakeshop.entity.Blog;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.BlogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin blog / knowledge article management (plain-text content). */
@Controller
public class AdminBlogController {

    private final BlogService blogService;

    public AdminBlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    @InitBinder("blog")
    public void allowedFields(WebDataBinder binder) {
        binder.setAllowedFields("title", "content", "category", "status");
    }

    @GetMapping("/admin/blogs")
    public String list(Model model) {
        model.addAttribute("posts", blogService.listForAdmin());
        return "admin/blogs";
    }

    @GetMapping("/admin/blogs/new")
    public String newForm(Model model) {
        if (!model.containsAttribute("blog")) { // a failed save sends the typed text back as a flash attribute
            Blog b = new Blog();
            b.setCategory(Blog.KNOWLEDGE);
            b.setStatus(1);
            model.addAttribute("blog", b);
        }
        return "admin/blog-form";
    }

    @GetMapping("/admin/blogs/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        if (model.containsAttribute("blog")) {
            return "admin/blog-form";
        }
        Blog b = blogService.findForAdmin(id);
        if (b == null) {
            redirect.addFlashAttribute("error", "That post does not exist.");
            return "redirect:/admin/blogs";
        }
        model.addAttribute("blog", b);
        return "admin/blog-form";
    }

    @PostMapping("/admin/blogs")
    public String create(@ModelAttribute("blog") Blog blog,
                         @SessionAttribute(SessionKeys.LOGIN_ADMIN) Admin admin, RedirectAttributes redirect) {
        blog.setBlogId(null);
        blog.setAdminId(admin.getAdminId());
        return save(blog, redirect);
    }

    @PostMapping("/admin/blogs/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute("blog") Blog blog, RedirectAttributes redirect) {
        blog.setBlogId(id);
        return save(blog, redirect);
    }

    @PostMapping("/admin/blogs/{id}/hide")
    public String hide(@PathVariable Integer id, RedirectAttributes redirect) {
        blogService.setPublished(id, false);
        redirect.addFlashAttribute("message", "Post hidden.");
        return "redirect:/admin/blogs";
    }

    @PostMapping("/admin/blogs/{id}/show")
    public String show(@PathVariable Integer id, RedirectAttributes redirect) {
        blogService.setPublished(id, true);
        redirect.addFlashAttribute("message", "Post published.");
        return "redirect:/admin/blogs";
    }

    /** On a validation error the form is shown again with what the admin typed. */
    private String save(Blog blog, RedirectAttributes redirect) {
        try {
            blogService.save(blog);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            redirect.addFlashAttribute("blog", blog);
            return blog.getBlogId() == null ? "redirect:/admin/blogs/new"
                    : "redirect:/admin/blogs/" + blog.getBlogId() + "/edit";
        }
        redirect.addFlashAttribute("message", "Post saved.");
        return "redirect:/admin/blogs";
    }
}
