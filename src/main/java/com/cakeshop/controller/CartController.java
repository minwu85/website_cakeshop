package com.cakeshop.controller;

import com.cakeshop.entity.CartItem;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.CartService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** All /cart/** URLs are behind UserAuthInterceptor, so the session always holds a signed-in user. */
@Controller
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String view(@SessionAttribute(SessionKeys.LOGIN_USER) User user, Model model) {
        List<CartItem> items = cartService.items(user.getUserId());
        model.addAttribute("items", items);
        model.addAttribute("total", CartService.total(items));
        return "cart/cart";
    }

    @PostMapping("/cart/add")
    public String add(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                      @RequestParam Integer cakeId, @RequestParam(defaultValue = "1") int quantity,
                      RedirectAttributes redirect) {
        try {
            cartService.add(user.getUserId(), cakeId, quantity);
            redirect.addFlashAttribute("message", "Added to your cart.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String update(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                         @RequestParam Integer cakeId, @RequestParam int quantity, RedirectAttributes redirect) {
        try {
            cartService.setQuantity(user.getUserId(), cakeId, quantity);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @RequestParam Integer cakeId) {
        cartService.remove(user.getUserId(), cakeId);
        return "redirect:/cart";
    }
}
