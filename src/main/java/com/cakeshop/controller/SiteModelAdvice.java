package com.cakeshop.controller;

import com.cakeshop.entity.User;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.mapper.CartMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

/** Values every page needs in its header. A failure here must never break a page, so errors give 0. */
@ControllerAdvice
public class SiteModelAdvice {

    private static final Logger log = LoggerFactory.getLogger(SiteModelAdvice.class);

    private final CartMapper cartMapper;

    public SiteModelAdvice(CartMapper cartMapper) {
        this.cartMapper = cartMapper;
    }

    /** Number of cakes in the signed-in customer's cart (the little badge next to "Cart"). */
    @ModelAttribute("cartCount")
    public long cartCount(@SessionAttribute(name = SessionKeys.LOGIN_USER, required = false) User user) {
        if (user == null) {
            return 0;
        }
        try {
            return cartMapper.countItems(user.getUserId());
        } catch (RuntimeException e) {
            log.warn("cart count unavailable: {}", e.toString());
            return 0;
        }
    }
}
