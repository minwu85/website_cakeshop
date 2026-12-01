package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.UserMapper;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** "My account": profile and password. */
public class UserAccountTest {

    private UserMapper mapper;
    private PasswordEncoder encoder;
    private UserService service;

    @Before
    public void setUp() {
        mapper = mock(UserMapper.class);
        encoder = new BCryptPasswordEncoder();
        service = new UserService(mapper, encoder);
        User u = new User();
        u.setUserId(7);
        u.setUserName("alice");
        u.setPassword(encoder.encode("oldpass1"));
        u.setAddress("kept as is");
        when(mapper.selectById(7)).thenReturn(u);
    }

    private void assertRejected(Runnable r) {
        try {
            r.run();
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }

    @Test
    public void savesProfileAndKeepsTheAddressColumn() {
        service.updateProfile(7, "F", "1990-05-17", " 12345678 ", " a@b.com ");
        ArgumentCaptor<User> c = ArgumentCaptor.forClass(User.class);
        verify(mapper).updateProfile(c.capture());
        assertEquals("F", c.getValue().getSex());
        assertEquals("12345678", c.getValue().getTelephone());
        assertEquals("a@b.com", c.getValue().getEmail());
        assertEquals("kept as is", c.getValue().getAddress());
        assertEquals(LocalDate.of(1990, 5, 17), new java.sql.Date(c.getValue().getBirthday().getTime()).toLocalDate());
    }

    @Test
    public void emptyOptionalFieldsBecomeNull() {
        service.updateProfile(7, "", "", "", "");
        ArgumentCaptor<User> c = ArgumentCaptor.forClass(User.class);
        verify(mapper).updateProfile(c.capture());
        assertNull(c.getValue().getSex());
        assertNull(c.getValue().getBirthday());
        assertNull(c.getValue().getTelephone());
        assertNull(c.getValue().getEmail());
    }

    @Test
    public void rejectsInvalidProfileValues() {
        assertRejected(() -> service.updateProfile(7, "X", "", "", ""));                          // unknown sex
        assertRejected(() -> service.updateProfile(7, "", "17/05/1990", "", ""));                 // wrong date format
        assertRejected(() -> service.updateProfile(7, "", LocalDate.now().plusDays(1).toString(), "", "")); // future
        assertRejected(() -> service.updateProfile(7, "", "1800-01-01", "", ""));                 // too old
        assertRejected(() -> service.updateProfile(7, "", "", "abc", ""));
        assertRejected(() -> service.updateProfile(7, "", "", "", "not-an-email"));
        assertRejected(() -> service.updateProfile(99, "", "", "", ""));                          // unknown user
        verify(mapper, never()).updateProfile(any(User.class));
    }

    @Test
    public void changesPasswordWhenCurrentOneIsRight() {
        service.changePassword(7, "oldpass1", "newpass22", "newpass22");
        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(mapper).updatePassword(org.mockito.ArgumentMatchers.eq(7), hash.capture());
        assertTrue(encoder.matches("newpass22", hash.getValue()));
    }

    @Test
    public void passwordChangeNeedsCurrentPasswordAndSensibleNewOne() {
        assertRejected(() -> service.changePassword(7, "wrong", "newpass22", "newpass22"));
        assertRejected(() -> service.changePassword(7, null, "newpass22", "newpass22"));
        assertRejected(() -> service.changePassword(7, "oldpass1", "short", "short"));
        assertRejected(() -> service.changePassword(7, "oldpass1", "newpass22", "different22"));
        assertRejected(() -> service.changePassword(99, "oldpass1", "newpass22", "newpass22"));
        verify(mapper, never()).updatePassword(anyInt(), anyString());
    }
}
