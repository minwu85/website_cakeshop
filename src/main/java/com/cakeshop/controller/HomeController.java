package com.cakeshop.controller;

import com.cakeshop.service.CakeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CakeService cakeService;

    public HomeController(CakeService cakeService) {
        this.cakeService = cakeService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("latest", cakeService.latest(4));
        return "home";
    }
}
