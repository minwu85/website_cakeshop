package com.cakeshop.controller;

import com.cakeshop.entity.Admin;
import com.cakeshop.entity.User;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.mapper.CartMapper;
import com.cakeshop.mapper.FavouriteMapper;
import com.cakeshop.mapper.MessageMapper;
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
    private final MessageMapper messageMapper;
    private final FavouriteMapper favouriteMapper;

    public SiteModelAdvice(CartMapper cartMapper, MessageMapper messageMapper, FavouriteMapper favouriteMapper) {
        this.favouriteMapper = favouriteMapper;
        this.cartMapper = cartMapper;
        this.messageMapper = messageMapper;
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

    /** Ids of the signed-in customer's favourite cakes (which hearts are filled on the cards). */
    @ModelAttribute("favIds")
    public java.util.Set<Integer> favIds(@SessionAttribute(name = SessionKeys.LOGIN_USER, required = false) User user) {
        if (user == null) {
            return java.util.Collections.emptySet();
        }
        try {
            return new java.util.HashSet<>(favouriteMapper.selectIds(user.getUserId()));
        } catch (RuntimeException e) {
            log.warn("favourites unavailable: {}", e.toString());
            return java.util.Collections.emptySet();
        }
    }

    /** Conversations with a new shop reply (badge next to "Messages" for customers). */
    @ModelAttribute("messageUnread")
    public long messageUnread(@SessionAttribute(name = SessionKeys.LOGIN_USER, required = false) User user) {
        if (user == null) {
            return 0;
        }
        try {
            return messageMapper.countCustomerUnread(user.getUserId());
        } catch (RuntimeException e) {
            log.warn("message count unavailable: {}", e.toString());
            return 0;
        }
    }

    /** Conversations waiting for the shop (badge in the admin menu). */
    @ModelAttribute("shopUnread")
    public long shopUnread(@SessionAttribute(name = SessionKeys.LOGIN_ADMIN, required = false) Admin admin) {
        if (admin == null) {
            return 0;
        }
        try {
            return messageMapper.countShopUnread();
        } catch (RuntimeException e) {
            log.warn("shop message count unavailable: {}", e.toString());
            return 0;
        }
    }
}
