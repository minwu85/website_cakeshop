package com.cakeshop.service;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.UserMapper;
import com.cakeshop.util.Page;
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
            throw BusinessException.of("err.username.format");
        }
        if (password == null || password.length() < 6 || password.length() > 64) {
            throw BusinessException.of("err.password.length");
        }
        if (!password.equals(confirm)) {
            throw BusinessException.of("err.password.mismatch");
        }
        if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
            throw BusinessException.of("err.email.invalid");
        }
        if (!telephone.isEmpty() && !PHONE.matcher(telephone).matches()) {
            throw BusinessException.of("err.phone.invalid");
        }
        if (userMapper.selectByName(userName) != null) {
            throw BusinessException.of("err.username.taken");
        }

        User user = new User();
        user.setUserName(userName);
        user.setPassword(encoder.encode(password));
        user.setEmail(email.isEmpty() ? null : email);
        user.setTelephone(telephone.isEmpty() ? null : telephone);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) { // two people registering the same name at once
            throw BusinessException.of("err.username.taken");
        }
        return user;
    }

    /** Returns the user, or throws one generic error so attackers cannot tell which part was wrong. */
    public User login(String userName, String password) {
        User user = userMapper.selectByName(trim(userName));
        if (user == null || password == null || !encoder.matches(password, user.getPassword())) {
            throw BusinessException.of("err.login.invalid");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw BusinessException.of("err.account.disabled");
        }
        user.setPassword(null); // never keep the hash in the session
        return user;
    }

    // ---------- the customer's own account ----------

    private static final java.time.LocalDate OLDEST_BIRTHDAY = java.time.LocalDate.of(1900, 1, 1);

    /** sex: "M", "F", "O" or empty; birthday: yyyy-MM-dd or empty. Address book is separate (AddressService). */
    public void updateProfile(Integer userId, String sex, String birthday, String telephone, String email) {
        User current = userId == null ? null : userMapper.selectById(userId);
        if (current == null) {
            throw BusinessException.of("err.login.invalid");
        }
        String s = trim(sex);
        if (!s.isEmpty() && !"M".equals(s) && !"F".equals(s) && !"O".equals(s)) {
            throw BusinessException.of("err.sex.invalid");
        }
        String t = trim(telephone);
        String e = trim(email);
        if (!e.isEmpty() && (e.length() > 100 || !EMAIL.matcher(e).matches())) {
            throw BusinessException.of("err.email.invalid");
        }
        if (!t.isEmpty() && !PHONE.matcher(t).matches()) {
            throw BusinessException.of("err.phone.invalid");
        }
        java.util.Date birth = null;
        String b = trim(birthday);
        if (!b.isEmpty()) {
            try {
                java.time.LocalDate d = java.time.LocalDate.parse(b);
                if (d.isBefore(OLDEST_BIRTHDAY) || d.isAfter(java.time.LocalDate.now())) {
                    throw BusinessException.of("err.birthday.invalid");
                }
                birth = java.sql.Date.valueOf(d);
            } catch (java.time.format.DateTimeParseException ex) {
                throw BusinessException.of("err.birthday.invalid");
            }
        }
        User update = new User();
        update.setUserId(userId);
        update.setSex(s.isEmpty() ? null : s);
        update.setBirthday(birth);
        update.setTelephone(t.isEmpty() ? null : t);
        update.setEmail(e.isEmpty() ? null : e);
        update.setAddress(current.getAddress()); // unchanged here
        userMapper.updateProfile(update);
    }

    /** Needs the current password (so a stolen open session alone cannot take over the account). */
    public void changePassword(Integer userId, String current, String newPassword, String confirm) {
        User u = userId == null ? null : userMapper.selectById(userId);
        if (u == null || current == null || !encoder.matches(current, u.getPassword())) {
            throw BusinessException.of("err.password.current");
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 64) {
            throw BusinessException.of("err.password.length");
        }
        if (!newPassword.equals(confirm)) {
            throw BusinessException.of("err.password.mismatch");
        }
        userMapper.updatePassword(userId, encoder.encode(newPassword));
    }

    // ---------- admin: customer list ----------

    public static final int ADMIN_PAGE_SIZE = 15;

    public Page<User> pageForAdmin(String keyword, int requestedPage) {
        String kw = keyword == null || keyword.trim().isEmpty() ? null : keyword.trim();
        long total = userMapper.countSearch(kw);
        int pageNo = Page.clamp(requestedPage, total, ADMIN_PAGE_SIZE);
        return new Page<>(userMapper.selectPage(kw, Page.offset(pageNo, ADMIN_PAGE_SIZE), ADMIN_PAGE_SIZE),
                pageNo, ADMIN_PAGE_SIZE, total);
    }

    /** Disabling stops sign-in AND ends open sessions (UserAuthInterceptor re-checks the status on every request). */
    public void setActive(Integer userId, boolean active) {
        userMapper.updateStatus(userId, active ? 1 : 0);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
