package com.cakeshop.controller;

import com.cakeshop.service.CakeService;
import com.cakeshop.service.CakeTypeService;
import com.cakeshop.service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CakeService cakeService;
    private final CakeTypeService typeService;
    private final CommentService commentService;

    public HomeController(CakeService cakeService, CakeTypeService typeService, CommentService commentService) {
        this.cakeService = cakeService;
        this.typeService = typeService;
        this.commentService = commentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("types", typeService.listActive());          // occasion tiles
        model.addAttribute("bestsellers", cakeService.withTag("BESTSELLER", 4));
        model.addAttribute("latest", cakeService.latest(4));
        model.addAttribute("seasonal", cakeService.withTag("SEASONAL", 4));
        model.addAttribute("reviews", commentService.latest(3));
        return "home";
    }
}
