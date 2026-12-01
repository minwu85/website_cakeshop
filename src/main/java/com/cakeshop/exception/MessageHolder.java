package com.cakeshop.exception;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceAware;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * Lets a BusinessException turn its key into text in the current visitor's language without every
 * controller having to do it. Spring hands in the MessageSource at start-up; the language comes from the
 * request being handled (LocaleContextHolder). Not set in plain unit tests: resolve() then returns null.
 */
@Component
public class MessageHolder implements MessageSourceAware {

    private static volatile MessageSource source;

    @Override
    public void setMessageSource(MessageSource messageSource) {
        source = messageSource;
    }

    static String resolve(String code, Object[] args) {
        MessageSource s = source;
        if (s == null) {
            return null;
        }
        Locale locale = LocaleContextHolder.getLocale();
        return s.getMessage(code, args, null, locale);
    }
}
