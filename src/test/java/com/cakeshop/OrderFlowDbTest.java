package com.cakeshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.Orders;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CakeTypeMapper;
import com.cakeshop.service.CartService;
import com.cakeshop.service.OrderService;
import com.cakeshop.service.UserService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

/**
 * Real MySQL integration test (run with: mvn test -Pdb). Needs sql/schema.sql + sql/seed.sql loaded and
 * src/main/resources/jdbc.properties. @Transactional makes Spring roll everything back after each test,
 * so the database is left exactly as it was.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration("classpath:spring/applicationContext.xml")
@Transactional
public class OrderFlowDbTest {

    @Autowired private UserService userService;
    @Autowired private CartService cartService;
    @Autowired private OrderService orderService;
    @Autowired private CakeMapper cakeMapper;
    @Autowired private CakeTypeMapper typeMapper;

    private User newUser() {
        String name = "it" + (System.nanoTime() % 1_000_000_000L);
        return userService.register(name, "secret12", "secret12", "", "");
    }

    private Cake newCake(int stock) {
        Cake c = new Cake();
        c.setCakeCode("T" + (System.nanoTime() % 1_000_000_000L));
        c.setCakeName("Integration test cake");
        c.setTypeId(typeMapper.selectAll().get(0).getTypeId());
        c.setPrice(new BigDecimal("10.00"));
        c.setMakeHours(1);
        c.setStorageDays(1);
        c.setStock(stock);
        c.setStatus(1);
        cakeMapper.insert(c);
        return c;
    }

    private String inDays(int days) {
        return LocalDateTime.now().plusDays(days).format(OrderService.INPUT_FORMAT);
    }

    @Test
    public void placeThenCancelMovesStockAndKeepsPriceSnapshot() {
        User u = newUser();
        Cake c = newCake(5);

        cartService.add(u.getUserId(), c.getCakeId(), 2);
        Orders placed = orderService.placeOrder(u.getUserId(), "PICKUP", "", inDays(3), "");

        assertEquals(Integer.valueOf(3), cakeMapper.selectById(c.getCakeId()).getStock());
        assertTrue("cart is emptied", cartService.items(u.getUserId()).isEmpty());

        Orders loaded = orderService.findForUser(u.getUserId(), placed.getOrderId());
        assertEquals("PENDING", loaded.getOrderStatus());
        assertEquals("UNPAID", loaded.getPayStatus());
        assertEquals(0, new BigDecimal("20.00").compareTo(loaded.getTotalPrice()));
        assertEquals(1, loaded.getItems().size());
        assertEquals(0, new BigDecimal("10.00").compareTo(loaded.getItems().get(0).getUnitPrice()));

        // price changes later must not touch the old order
        c.setPrice(new BigDecimal("99.00"));
        c.setStockSeen(c.getStock()); // as the admin form sends it: stock field untouched
        cakeMapper.update(c);
        Orders again = orderService.findForUser(u.getUserId(), placed.getOrderId());
        assertEquals(0, new BigDecimal("10.00").compareTo(again.getItems().get(0).getUnitPrice()));

        orderService.cancelByUser(u.getUserId(), placed.getOrderId());
        assertEquals(Integer.valueOf(5), cakeMapper.selectById(c.getCakeId()).getStock());
        assertEquals("CANCELLED", orderService.findForUser(u.getUserId(), placed.getOrderId()).getOrderStatus());
    }

    @Test
    public void cannotOrderMoreThanStock() {
        User u = newUser();
        Cake c = newCake(1);
        cartService.add(u.getUserId(), c.getCakeId(), 1);
        cakeMapper.decrementStock(c.getCakeId(), 1); // somebody else bought the last one
        try {
            orderService.placeOrder(u.getUserId(), "PICKUP", "", inDays(3), "");
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            assertEquals(Integer.valueOf(0), cakeMapper.selectById(c.getCakeId()).getStock());
        }
    }

    @Test
    public void customersCannotReadEachOthersOrders() {
        User a = newUser();
        User b = newUser();
        Cake c = newCake(3);
        cartService.add(a.getUserId(), c.getCakeId(), 1);
        Orders o = orderService.placeOrder(a.getUserId(), "PICKUP", "", inDays(3), "");
        assertEquals(null, orderService.findForUser(b.getUserId(), o.getOrderId()));
    }
}
