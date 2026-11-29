package com.cakeshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.TreeSet;
import org.junit.Test;

/** Stops a text from being added in English only (or the other way round). */
public class MessageBundleTest {

    private Properties load(String name) throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/i18n/" + name);
             Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(r);
            return p;
        }
    }

    @Test
    public void englishAndChineseHaveTheSameKeys() throws Exception {
        Properties en = load("messages.properties");
        Properties zh = load("messages_zh.properties");
        assertEquals(new TreeSet<Object>(en.keySet()), new TreeSet<Object>(zh.keySet()));
    }

    @Test
    public void noTextIsEmptyAndArgumentsMatch() throws Exception {
        Properties en = load("messages.properties");
        Properties zh = load("messages_zh.properties");
        for (String key : en.stringPropertyNames()) {
            assertFalse(key + " is empty in English", en.getProperty(key).trim().isEmpty());
            assertFalse(key + " is empty in Chinese", zh.getProperty(key).trim().isEmpty());
            assertEquals("different {n} arguments in " + key, args(en.getProperty(key)), args(zh.getProperty(key)));
        }
    }

    private static String args(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (text.contains("{" + i + "}")) {
                sb.append(i);
            }
        }
        return sb.toString();
    }
}
