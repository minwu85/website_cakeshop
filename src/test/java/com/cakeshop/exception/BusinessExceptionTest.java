package com.cakeshop.exception;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Locale;
import org.junit.After;
import org.junit.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

public class BusinessExceptionTest {

    private final MessageHolder holder = new MessageHolder();

    @After
    public void reset() {
        holder.setMessageSource(null);
        LocaleContextHolder.resetLocaleContext();
    }

    private void useRealBundles() {
        ReloadableResourceBundleMessageSource ms = new ReloadableResourceBundleMessageSource();
        ms.setBasename("classpath:i18n/messages");
        ms.setDefaultEncoding("UTF-8");
        ms.setFallbackToSystemLocale(false);
        holder.setMessageSource(ms);
    }

    @Test
    public void plainMessagesAreShownAsWritten() {
        BusinessException e = new BusinessException("Some admin text.");
        assertEquals("Some admin text.", e.getMessage());
        assertFalse(e.isLockout());
    }

    @Test
    public void keyedMessageWithoutBundlesFallsBackToKeyAndArguments() {
        BusinessException e = BusinessException.of("err.qty.range", 20);
        assertEquals("err.qty.range [20]", e.getMessage());
        assertEquals("err.qty.range", e.getCode());
    }

    @Test
    public void textFollowsTheVisitorsLanguage() {
        useRealBundles();
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        assertEquals("Invalid username or password.", BusinessException.of("err.login.invalid").getMessage());

        LocaleContextHolder.setLocale(Locale.CHINESE);
        assertEquals("用户名或密码错误。", BusinessException.of("err.login.invalid").getMessage());
    }

    @Test
    public void argumentsAreFilledIn() {
        useRealBundles();
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        assertEquals("Quantity must be between 1 and 20.", BusinessException.of("err.qty.range", 20).getMessage());
        LocaleContextHolder.setLocale(Locale.CHINESE);
        assertTrue(BusinessException.of("err.cake.soldout", "巧克力蛋糕").getMessage().contains("巧克力蛋糕"));
    }

    @Test
    public void lockoutFlagIsKept() {
        assertTrue(BusinessException.lockout("err.locked", 15).isLockout());
        assertFalse(BusinessException.of("err.locked", 15).isLockout());
    }
}
