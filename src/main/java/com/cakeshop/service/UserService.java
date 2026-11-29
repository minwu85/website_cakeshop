package com.cakeshop.service;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.UserMapper;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Pattern NAME = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\-\\s]{6,20}$");

    private final UserMapper userMapper;
    private final PasswordEncoder encoder;

    public UserService(UserMapper userMapper, PasswordEncoder encoder) {
        this.userMapper = userMapper;
        this.encoder = encoder;
    }

    /** Validates input on the server, hashes the password and stores a new customer. */
    public User register(String userName, String password, String confirm, String email, String telephone) {
        userName = trim(userName);
        email = trim(email);
        telephone = trim(telephone);

        if (!NAME.matcher(userName).matches()) {
            throw new BusinessException("Username must be 3-20 letters, digits or underscores.");
        }
        if (password == null || password.length() < 6 || password.length() > 64) {
            throw new BusinessException("Password must be 6-64 characters.");
        }
        if (!password.equals(confirm)) {
            throw new BusinessException("The two passwords do not match.");
        }
        if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
            throw new BusinessException("Email address is not valid.");
        }
        if (!telephone.isEmpty() && !PHONE.matcher(telephone).matches()) {
            throw new BusinessException("Telephone number is not valid.");
        }
        if (userMapper.selectByName(userName) != null) {
            throw new BusinessException("That username is already taken.");
        }

        User user = new User();
        user.setUserName(userName);
        user.setPassword(encoder.encode(password));
        user.setEmail(email.isEmpty() ? null : email);
        user.setTelephone(telephone.isEmpty() ? null : telephone);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) { // two people registering the same name at once
            throw new BusinessException("That username is already taken.");
        }
        return user;
    }

    /** Returns the user, or throws one generic error so attackers cannot tell which part was wrong. */
    public User login(String userName, String password) {
        User user = userMapper.selectByName(trim(userName));
        if (user == null || password == null || !encoder.matches(password, user.getPassword())) {
            throw new BusinessException("Invalid username or password.");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("This account has been disabled.");
        }
        user.setPassword(null); // never keep the hash in the session
        return user;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
