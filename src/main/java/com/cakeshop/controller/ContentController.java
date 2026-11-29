package com.cakeshop.controller;

import com.cakeshop.entity.Blog;
import com.cakeshop.service.BlogService;
import com.cakeshop.service.TeamService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/** Public content pages: cake knowledge, team blog, team members. */
@Controller
public class ContentController {

    private final BlogService blogService;
    private final TeamService teamService;

    public ContentController(BlogService blogService, TeamService teamService) {
        this.blogService = blogService;
        this.teamService = teamService;
    }

    @GetMapping("/knowledge")
    public String knowledge(Model model) {
        model.addAttribute("posts", blogService.published(Blog.KNOWLEDGE));
        return "content/knowledge";
    }

    @GetMapping("/blog")
    public String blog(Model model) {
        model.addAttribute("posts", blogService.published(Blog.TEAM));
        model.addAttribute("members", teamService.list());
        return "content/blog";
    }

    @GetMapping("/blog/{id}")
    public String post(@PathVariable Integer id, Model model) {
        Blog post = blogService.findPublished(id);
        if (post == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found");
        }
        model.addAttribute("post", post);
        return "content/post";
    }
}
