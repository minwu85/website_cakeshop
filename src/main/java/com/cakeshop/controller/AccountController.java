package com.cakeshop.controller;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.AddressService;
import com.cakeshop.service.Texts;
import com.cakeshop.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** "My account": profile, password and address book. /account/** is behind UserAuthInterceptor. */
@Controller
public class AccountController {

    private final UserService userService;
    private final AddressService addressService;
    private final Texts texts;

    public AccountController(UserService userService, AddressService addressService, Texts texts) {
        this.userService = userService;
        this.addressService = addressService;
        this.texts = texts;
    }

    // ---------- profile ----------

    @GetMapping("/account/profile")
    public String profile() {
        return "account/profile"; // the page reads sessionScope.loginUser, refreshed from the database by the interceptor
    }

    @PostMapping("/account/profile")
    public String saveProfile(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                              @RequestParam(defaultValue = "") String sex,
                              @RequestParam(defaultValue = "") String birthday,
                              @RequestParam(defaultValue = "") String telephone,
                              @RequestParam(defaultValue = "") String email,
                              RedirectAttributes redirect) {
        return run(redirect, "account.saved", "redirect:/account/profile",
                () -> userService.updateProfile(user.getUserId(), sex, birthday, telephone, email));
    }

    // ---------- password ----------

    @GetMapping("/account/password")
    public String passwordForm() {
        return "account/password";
    }

    @PostMapping("/account/password")
    public String changePassword(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                                 @RequestParam String current, @RequestParam String newPassword,
                                 @RequestParam String confirm, RedirectAttributes redirect) {
        return run(redirect, "account.passwordChanged", "redirect:/account/password",
                () -> userService.changePassword(user.getUserId(), current, newPassword, confirm));
    }

    // ---------- address book ----------

    @GetMapping("/account/addresses")
    public String addresses(@SessionAttribute(SessionKeys.LOGIN_USER) User user, Model model) {
        model.addAttribute("addresses", addressService.list(user.getUserId()));
        model.addAttribute("maxAddresses", AddressService.MAX_ADDRESSES);
        return "account/addresses";
    }

    @PostMapping("/account/addresses")
    public String addAddress(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                             @RequestParam String receiver, @RequestParam String phone,
                             @RequestParam String detail,
                             @RequestParam(defaultValue = "false") boolean makeDefault,
                             RedirectAttributes redirect) {
        return run(redirect, "address.added", "redirect:/account/addresses",
                () -> addressService.add(user.getUserId(), receiver, phone, detail, makeDefault));
    }

    @PostMapping("/account/addresses/{id}")
    public String updateAddress(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                                @RequestParam String receiver, @RequestParam String phone,
                                @RequestParam String detail, RedirectAttributes redirect) {
        return run(redirect, "address.saved", "redirect:/account/addresses",
                () -> addressService.update(user.getUserId(), id, receiver, phone, detail));
    }

    @PostMapping("/account/addresses/{id}/default")
    public String makeDefault(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                              RedirectAttributes redirect) {
        return run(redirect, "address.defaultSet", "redirect:/account/addresses",
                () -> addressService.setDefault(user.getUserId(), id));
    }

    @PostMapping("/account/addresses/{id}/delete")
    public String deleteAddress(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                                RedirectAttributes redirect) {
        return run(redirect, "address.deleted", "redirect:/account/addresses",
                () -> addressService.delete(user.getUserId(), id));
    }

    /** Runs the action; shows the translated success text, or the (translated) BusinessException message. */
    private String run(RedirectAttributes redirect, String okKey, String target, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", texts.get(okKey));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return target;
    }
}
