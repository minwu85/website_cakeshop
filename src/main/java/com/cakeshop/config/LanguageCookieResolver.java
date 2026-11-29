package com.cakeshop.config;

import java.util.Locale;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;

/** Remembers the chosen language for a year in an HttpOnly cookie named "lang". Default: English. */
public class LanguageCookieResolver extends CookieLocaleResolver {

    private static final int ONE_YEAR_SECONDS = 365 * 24 * 60 * 60;

    public LanguageCookieResolver() {
        setCookieName("lang");
        setCookieMaxAge(ONE_YEAR_SECONDS);
        setCookieHttpOnly(true);
        setCookiePath("/");
        setDefaultLocale(Locale.ENGLISH);
    }
}
