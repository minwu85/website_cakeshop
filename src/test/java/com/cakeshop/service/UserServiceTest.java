package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.UserMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Pure unit tests: no database needed. */
public class UserServiceTest {

    private UserMapper mapper;
    private PasswordEncoder encoder;
    private UserService service;

    @Before
    public void setUp() {
        mapper = mock(UserMapper.class);
        encoder = new BCryptPasswordEncoder();
        service = new UserService(mapper, encoder);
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
    public void registerStoresHashedPassword() {
        service.register("alice_1", "secret12", "secret12", "a@b.com", "");
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(mapper).insert(saved.capture());
        assertNotEquals("secret12", saved.getValue().getPassword());
        assertTrue(encoder.matches("secret12", saved.getValue().getPassword()));
        assertNull(saved.getValue().getTelephone());
    }

    @Test
    public void registerRejectsBadInput() {
        assertRejected(() -> service.register("ab", "secret12", "secret12", "", ""));          // short name
        assertRejected(() -> service.register("bad name!", "secret12", "secret12", "", ""));   // characters
        assertRejected(() -> service.register("alice", "123", "123", "", ""));                 // short password
        assertRejected(() -> service.register("alice", "secret12", "different", "", ""));      // mismatch
        assertRejected(() -> service.register("alice", "secret12", "secret12", "nope", ""));   // email
        verify(mapper, never()).insert(any(User.class));
    }

    @Test
    public void registerRejectsDuplicateName() {
        when(mapper.selectByName("alice")).thenReturn(new User());
        assertRejected(() -> service.register("alice", "secret12", "secret12", "", ""));
        verify(mapper, never()).insert(any(User.class));
    }

    @Test
    public void loginSucceedsAndClearsHash() {
        User u = new User();
        u.setUserName("alice");
        u.setPassword(encoder.encode("secret12"));
        u.setStatus(1);
        when(mapper.selectByName("alice")).thenReturn(u);
        User result = service.login("alice", "secret12");
        assertEquals("alice", result.getUserName());
        assertNull(result.getPassword());
    }

    @Test
    public void loginRejectsWrongPasswordUnknownUserAndDisabled() {
        User u = new User();
        u.setPassword(encoder.encode("secret12"));
        u.setStatus(1);
        when(mapper.selectByName("alice")).thenReturn(u);
        assertRejected(() -> service.login("alice", "wrong"));
        assertRejected(() -> service.login("nobody", "secret12"));

        User disabled = new User();
        disabled.setPassword(encoder.encode("secret12"));
        disabled.setStatus(0);
        when(mapper.selectByName("bob")).thenReturn(disabled);
        assertRejected(() -> service.login("bob", "secret12"));
    }
}
