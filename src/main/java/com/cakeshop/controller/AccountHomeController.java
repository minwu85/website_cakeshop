package com.cakeshop.controller;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.AccountOverviewService;
import com.cakeshop.service.AvatarService;
import com.cakeshop.service.DiscountService;
import com.cakeshop.service.FavouriteService;
import com.cakeshop.service.Texts;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The customer's overview page, profile picture and favourites. /account/** is behind UserAuthInterceptor. */
@Controller
public class AccountHomeController {

    private final AccountOverviewService overview;
    private final AvatarService avatars;
    private final FavouriteService favourites;
    private final Texts texts;
    private final DiscountService discounts;

    public AccountHomeController(AccountOverviewService overview, AvatarService avatars,
                                 FavouriteService favourites, Texts texts, DiscountService discounts) {
        this.discounts = discounts;
        this.overview = overview;
        this.avatars = avatars;
        this.favourites = favourites;
        this.texts = texts;
    }

    @GetMapping("/account")
    public String home(@SessionAttribute(SessionKeys.LOGIN_USER) User user, Model model) {
        model.addAttribute("ov", overview.overview(user.getUserId()));
        return "account/home";
    }

    @PostMapping("/account/avatar")
    public String changeAvatar(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                               @RequestParam(value = "avatar", required = false) MultipartFile avatar,
                               RedirectAttributes redirect) {
        try {
            avatars.change(user.getUserId(), avatar);
            redirect.addFlashAttribute("message", texts.get("account.avatarSaved"));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account";
    }

    @PostMapping("/account/avatar/remove")
    public String removeAvatar(@SessionAttribute(SessionKeys.LOGIN_USER) User user, RedirectAttributes redirect) {
        try {
            avatars.remove(user.getUserId());
            redirect.addFlashAttribute("message", texts.get("account.avatarRemoved"));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account";
    }

    @GetMapping("/account/points")
    public String points(@SessionAttribute(SessionKeys.LOGIN_USER) User user, Model model) {
        model.addAttribute("balance", discounts.balanceOf(user.getUserId()));
        model.addAttribute("history", discounts.historyOf(user.getUserId()));
        return "account/points";
    }

    @GetMapping("/account/favourites")
    public String favouritesPage(@SessionAttribute(SessionKeys.LOGIN_USER) User user, Model model) {
        model.addAttribute("cakes", favourites.cakesOf(user.getUserId()));
        return "account/favourites";
    }

    @PostMapping("/account/favourites/{cakeId}/toggle")
    public String toggle(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer cakeId,
                         @RequestParam(defaultValue = "") String back, RedirectAttributes redirect) {
        try {
            boolean now = favourites.toggle(user.getUserId(), cakeId);
            redirect.addFlashAttribute("message", texts.get(now ? "fav.added" : "fav.removed"));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + FavouriteService.safeBack(back);
    }
}
