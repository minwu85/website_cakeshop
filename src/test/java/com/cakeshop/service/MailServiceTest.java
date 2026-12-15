package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** No real SMTP server is contacted: the service is tested in its default "mail off" mode. */
public class MailServiceTest {

    @Test
    public void acceptsNormalAddressesAndRefusesDangerousOnes() {
        assertTrue(MailService.isValidAddress("alice@example.com"));
        assertTrue(MailService.isValidAddress("a.b+c@mail.example.co.uk"));
        assertFalse(MailService.isValidAddress(null));
        assertFalse(MailService.isValidAddress(""));
        assertFalse(MailService.isValidAddress("no-at-sign"));
        assertFalse(MailService.isValidAddress("a@b"));                              // no dot in the domain
        assertFalse(MailService.isValidAddress("a@example.com\nBcc: victim@x.com")); // header injection
        assertFalse(MailService.isValidAddress("a@example.com, b@example.com"));     // two recipients
        assertFalse(MailService.isValidAddress("<a@example.com>"));
        assertFalse(MailService.isValidAddress(new String(new char[120]).replace('\0', 'a') + "@x.com"));
    }

    @Test
    public void addressesAreHiddenInTheLog() {
        assertEquals("a***@example.com", MailService.mask("alice@example.com"));
        assertEquals("***@x.com", MailService.mask("a@x.com"));
    }

    @Test
    public void whenMailIsOffSendingJustReturns() {
        MailService off = new MailService(false, "", 587, "", "", "", true);
        off.send("alice@example.com", "subject", "body");
        off.send("bad address", "subject", "body");
        off.destroy();
    }

    @Test
    public void enabledButIncompleteSettingsFallBackToLoggingOnly() {
        MailService half = new MailService(true, "", 587, "", "", "not-an-address", true);
        half.send("alice@example.com", "subject", "body"); // no host/from: logged, nothing is sent
        half.destroy();
    }
}
