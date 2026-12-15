package com.cakeshop.service;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Orders;
import com.cakeshop.entity.User;
import com.cakeshop.mapper.UserMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class OrderNotifierTest {

    private MailService mail;
    private UserMapper users;
    private OrderNotifier notifier;

    @Before
    public void setUp() {
        mail = mock(MailService.class);
        users = mock(UserMapper.class);
        ReloadableResourceBundleMessageSource ms = new ReloadableResourceBundleMessageSource();
        ms.setBasename("classpath:i18n/messages");
        ms.setDefaultEncoding("UTF-8");
        ms.setFallbackToSystemLocale(false);
        notifier = new OrderNotifier(mail, users, ms);
    }

    @After
    public void cleanUp() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    private Orders order() {
        Orders o = new Orders();
        o.setOrderId(10);
        o.setUserId(7);
        o.setOrderNo("CK123");
        o.setTotalPrice(new BigDecimal("90"));
        o.setPickupTime(LocalDateTime.of(2026, 12, 20, 15, 30));
        return o;
    }

    private void userWithEmail(String email) {
        User u = new User();
        u.setUserId(7);
        u.setUserName("alice");
        u.setEmail(email);
        when(users.selectById(7)).thenReturn(u);
    }

    @Test
    public void mailIsBilingualAndContainsTheOrderFacts() {
        userWithEmail("alice@example.com");
        notifier.statusChanged(order(), "ACCEPTED");

        ArgumentCaptor<String> subject = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(mail).send(org.mockito.ArgumentMatchers.eq("alice@example.com"), subject.capture(), body.capture());
        assertTrue(subject.getValue(), subject.getValue().contains("Cake Shop order CK123: Accepted"));
        assertTrue(subject.getValue(), subject.getValue().contains("蛋糕店订单 CK123：已接单"));
        assertTrue(body.getValue().contains("Hello alice"));
        assertTrue(body.getValue().contains("你好 alice"));
        assertTrue(body.getValue().contains("$90.00"));
        assertTrue(body.getValue().contains("2026-12-20 15:30"));
    }

    @Test
    public void placedOrderMailsAsPending() {
        userWithEmail("alice@example.com");
        notifier.orderPlaced(order());
        ArgumentCaptor<String> subject = ArgumentCaptor.forClass(String.class);
        verify(mail).send(anyString(), subject.capture(), anyString());
        assertTrue(subject.getValue().contains("Pending"));
    }

    @Test
    public void noMailWithoutAnAddress() {
        userWithEmail(null);
        notifier.orderPlaced(order());
        userWithEmail("   ");
        notifier.orderPlaced(order());
        when(users.selectById(7)).thenReturn(null);
        notifier.orderPlaced(order());
        verify(mail, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    public void aMailProblemNeverReachesTheOrder() {
        userWithEmail("alice@example.com");
        doThrow(new IllegalStateException("smtp down")).when(mail).send(anyString(), anyString(), anyString());
        notifier.orderPlaced(order()); // must not throw
    }

    @Test
    public void insideATransactionTheMailWaitsForTheCommit() {
        userWithEmail("alice@example.com");
        TransactionSynchronizationManager.initSynchronization();

        notifier.orderPlaced(order());
        verify(mail, never()).send(anyString(), anyString(), anyString()); // not yet: still inside the transaction

        for (TransactionSynchronization s : TransactionSynchronizationManager.getSynchronizations()) {
            s.afterCommit();
        }
        verify(mail).send(anyString(), anyString(), anyString());
    }

    @Test
    public void aRolledBackTransactionSendsNothing() {
        userWithEmail("alice@example.com");
        TransactionSynchronizationManager.initSynchronization();
        notifier.orderPlaced(order());
        for (TransactionSynchronization s : TransactionSynchronizationManager.getSynchronizations()) {
            s.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK); // afterCommit is not called
        }
        verify(mail, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    public void moneyIsFormattedWithTwoDecimals() {
        assertTrue(OrderNotifier.money(new BigDecimal("5")).equals("$5.00"));
        assertTrue(OrderNotifier.money(null).equals("$0.00"));
    }
}
