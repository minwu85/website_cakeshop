package com.cakeshop.controller;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.LoginGuard;
import com.cakeshop.service.Texts;
import com.cakeshop.service.UserService;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private final UserService userService;
    private final LoginGuard loginGuard;
    private final Texts texts;

    public UserController(UserService userService, LoginGuard loginGuard, Texts texts) {
        this.userService = userService;
        this.loginGuard = loginGuard;
        this.texts = texts;
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String userName,
                           @RequestParam String password,
                           @RequestParam String confirm,
                           @RequestParam(defaultValue = "") String email,
                           @RequestParam(defaultValue = "") String telephone,
                           Model model, RedirectAttributes redirect) {
        try {
            userService.register(userName, password, confirm, email, telephone);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("userName", userName); // keep what was typed, never the password
            model.addAttribute("email", email);
            model.addAttribute("telephone", telephone);
            return "register";
        }
        redirect.addFlashAttribute("message", texts.get("msg.accountCreated"));
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String userName, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        String key = LoginGuard.key("u", userName, request.getRemoteAddr());
        User user;
        try {
            loginGuard.check(key);                       // refuse while locked, before touching the password
            user = userService.login(userName, password);
        } catch (BusinessException e) {
            if (!e.isLockout()) {
                loginGuard.recordFailure(key);
            }
            model.addAttribute("error", e.getMessage());
            model.addAttribute("userName", userName);
            return "login";
        }
        loginGuard.recordSuccess(key);
        request.changeSessionId(); // new session id after login: stops session fixation
        HttpSession session = request.getSession();
        session.setAttribute(SessionKeys.LOGIN_USER, user);
        Object next = session.getAttribute(SessionKeys.NEXT_URL);
        session.removeAttribute(SessionKeys.NEXT_URL);
        if (next instanceof String && SessionKeys.isSafeLocalPath((String) next)) {
            return "redirect:" + next;
        }
        return "redirect:/";
    }

    /** POST (with CSRF token): a link on another site cannot sign people out. */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.LOGIN_USER);
        return "redirect:/";
    }
}
