package com.cakeshop.service;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.CartItem;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CartMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CartService {

    public static final int MAX_QTY = 20;

    private final CartMapper cartMapper;
    private final CakeMapper cakeMapper;

    public CartService(CartMapper cartMapper, CakeMapper cakeMapper) {
        this.cartMapper = cartMapper;
        this.cakeMapper = cakeMapper;
    }

    public List<CartItem> items(Integer userId) {
        return cartMapper.selectItems(userId);
    }

    public static BigDecimal total(List<CartItem> items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem i : items) {
            sum = sum.add(i.getSubtotal());
        }
        return sum;
    }

    public void add(Integer userId, Integer cakeId, int quantity) {
        checkQuantity(quantity);
        Cake cake = cakeId == null ? null : cakeMapper.selectById(cakeId);
        if (cake == null || cake.getStatus() == null || cake.getStatus() != 1) {
            throw new BusinessException("That cake is not available.");
        }
        if (cake.getStock() == null || cake.getStock() < 1) {
            throw new BusinessException("Sorry, " + cake.getCakeName() + " is sold out.");
        }
        cartMapper.createIfAbsent(userId);
        cartMapper.addItem(cartMapper.selectCartId(userId), cakeId, quantity, MAX_QTY);
    }

    /** quantity 0 removes the line. */
    public void setQuantity(Integer userId, Integer cakeId, int quantity) {
        Integer cartId = cartMapper.selectCartId(userId);
        if (cartId == null) {
            return;
        }
        if (quantity <= 0) {
            cartMapper.removeItem(cartId, cakeId);
            return;
        }
        checkQuantity(quantity);
        cartMapper.setQuantity(cartId, cakeId, quantity);
    }

    public void remove(Integer userId, Integer cakeId) {
        Integer cartId = cartMapper.selectCartId(userId);
        if (cartId != null) {
            cartMapper.removeItem(cartId, cakeId);
        }
    }

    private static void checkQuantity(int quantity) {
        if (quantity < 1 || quantity > MAX_QTY) {
            throw new BusinessException("Quantity must be between 1 and " + MAX_QTY + ".");
        }
    }
}
