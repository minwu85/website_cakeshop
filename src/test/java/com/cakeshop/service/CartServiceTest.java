package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.CartItem;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CartMapper;
import java.math.BigDecimal;
import java.util.Arrays;
import org.junit.Before;
import org.junit.Test;

public class CartServiceTest {

    private CartMapper cartMapper;
    private CakeMapper cakeMapper;
    private CartService service;

    @Before
    public void setUp() {
        cartMapper = mock(CartMapper.class);
        cakeMapper = mock(CakeMapper.class);
        service = new CartService(cartMapper, cakeMapper);
        when(cartMapper.selectCartId(7)).thenReturn(70);
    }

    private Cake cake(int status, int stock) {
        Cake c = new Cake();
        c.setCakeId(1);
        c.setCakeName("Choc");
        c.setStatus(status);
        c.setStock(stock);
        return c;
    }

    private void assertAddRejected(int qty) {
        try {
            service.add(7, 1, qty);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(cartMapper, never()).addItem(anyInt(), anyInt(), anyInt(), anyInt());
        }
    }

    @Test
    public void addsAvailableCake() {
        when(cakeMapper.selectById(1)).thenReturn(cake(1, 5));
        service.add(7, 1, 2);
        verify(cartMapper).createIfAbsent(7);
        verify(cartMapper).addItem(70, 1, 2, CartService.MAX_QTY);
    }

    @Test
    public void refusesUnlistedSoldOutUnknownAndBadQuantities() {
        when(cakeMapper.selectById(1)).thenReturn(cake(0, 5));
        assertAddRejected(1);                       // unlisted
        when(cakeMapper.selectById(1)).thenReturn(cake(1, 0));
        assertAddRejected(1);                       // sold out
        when(cakeMapper.selectById(1)).thenReturn(cake(1, 5));
        assertAddRejected(0);
        assertAddRejected(CartService.MAX_QTY + 1);
        when(cakeMapper.selectById(1)).thenReturn(null);
        assertAddRejected(1);                       // unknown cake
    }

    @Test
    public void quantityZeroRemovesTheLine() {
        service.setQuantity(7, 1, 0);
        verify(cartMapper).removeItem(70, 1);
        verify(cartMapper, never()).setQuantity(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void totalSumsSubtotals() {
        CartItem a = new CartItem();
        a.setPrice(new BigDecimal("45.00"));
        a.setQuantity(2);
        CartItem b = new CartItem();
        b.setPrice(new BigDecimal("38.50"));
        b.setQuantity(1);
        assertEquals(0, new BigDecimal("128.50").compareTo(CartService.total(Arrays.asList(a, b))));
    }
}
