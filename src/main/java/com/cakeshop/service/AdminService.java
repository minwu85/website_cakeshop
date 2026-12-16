package com.cakeshop.service;

import com.cakeshop.entity.Admin;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.AdminMapper;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Administrator accounts. Every management method takes the id of the admin who is acting and checks in the
 * DATABASE (not in the session) that this admin is active and a SUPER admin, so a stale or forged session
 * cannot grant rights.
 */
@Service
public class AdminService {

    private static final Pattern NAME = Pattern.compile("^[A-Za-z0-9_]{3,50}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\-\\s]{6,20}$");
    private static final int MIN_PASSWORD = 8;

    private final AdminMapper adminMapper;
    private final PasswordEncoder encoder;

    public AdminService(AdminMapper adminMapper, PasswordEncoder encoder) {
        this.adminMapper = adminMapper;
        this.encoder = encoder;
    }

    public Admin login(String adminName, String password) {
        Admin admin = adminMapper.selectByName(adminName == null ? "" : adminName.trim());
        if (admin == null || password == null || !encoder.matches(password, admin.getAdminPwd())) {
            throw new BusinessException("Invalid username or password.");
        }
        if (admin.getStatus() == null || admin.getStatus() != 1) {
            throw new BusinessException("This administrator account has been disabled.");
        }
        admin.setAdminPwd(null);
        return admin;
    }

    /** Creates the first SUPER admin. Does nothing if any admin already exists. */
    public boolean createFirstSuperAdmin(String name, String password) {
        if (adminMapper.countAll() > 0) {
            return false;
        }
        if (name == null || name.trim().length() < 3 || password == null || password.length() < MIN_PASSWORD) {
            throw new IllegalArgumentException("admin.init.name needs 3+ chars and admin.init.password 8+ chars");
        }
        Admin admin = new Admin();
        admin.setAdminName(name.trim());
        admin.setAdminPwd(encoder.encode(password));
        admin.setRole(Admin.ROLE_SUPER);
        admin.setRemark("Created at first start");
        adminMapper.insert(admin);
        return true;
    }

    // ---------- Super Admin only ----------

    public List<Admin> list(Integer actorId) {
        requireSuper(actorId);
        return adminMapper.selectAll();
    }

    public Admin find(Integer actorId, Integer id) {
        requireSuper(actorId);
        Admin a = id == null ? null : adminMapper.selectById(id);
        if (a != null) {
            a.setAdminPwd(null);
        }
        return a;
    }

    @Transactional
    public Admin create(Integer actorId, String name, String password, String realName, String email, String role) {
        requireSuper(actorId);
        String n = name == null ? "" : name.trim();
        if (!NAME.matcher(n).matches()) {
            throw new BusinessException("Admin name must be 3-50 letters, digits or underscores.");
        }
        checkPassword(password);
        checkRole(role);
        Admin a = new Admin();
        a.setAdminName(n);
        a.setAdminPwd(encoder.encode(password));
        a.setRole(role);
        fillProfile(a, realName, null, email, null);
        try {
            adminMapper.insert(a);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("That admin name is already taken.");
        }
        a.setAdminPwd(null);
        return a;
    }

    @Transactional
    public void update(Integer actorId, Integer id, String realName, String telephone, String email,
                       String remark, String role) {
        requireSuper(actorId);
        Admin target = mustExist(id);
        checkRole(role);
        if (!target.getRole().equals(role)) {
            if (actorId.equals(id)) {
                throw new BusinessException("You cannot change your own role.");
            }
            if (target.isSuper() && target.getStatus() == 1) {
                requireAnotherActiveSuper(id);
            }
        }
        Admin a = new Admin();
        a.setAdminId(id);
        a.setRole(role);
        fillProfile(a, realName, telephone, email, remark);
        adminMapper.updateProfile(a);
    }

    @Transactional
    public void setActive(Integer actorId, Integer id, boolean active) {
        requireSuper(actorId);
        Admin target = mustExist(id);
        if (!active) {
            if (actorId.equals(id)) {
                throw new BusinessException("You cannot disable your own account.");
            }
            if (target.isSuper() && target.getStatus() == 1) {
                requireAnotherActiveSuper(id);
            }
        }
        adminMapper.updateStatus(id, active ? 1 : 0);
    }

    /** A Super Admin sets a new password for another admin (for example after it was forgotten). */
    @Transactional
    public void resetPassword(Integer actorId, Integer id, String newPassword) {
        requireSuper(actorId);
        mustExist(id);
        checkPassword(newPassword);
        adminMapper.updatePassword(id, encoder.encode(newPassword));
    }

    // ---------- any signed-in admin ----------

    @Transactional
    public void changeOwnPassword(Integer adminId, String current, String newPassword, String confirm) {
        Admin a = adminId == null ? null : adminMapper.selectById(adminId);
        if (a == null || a.getStatus() == null || a.getStatus() != 1) {
            throw new BusinessException("Please sign in again.");
        }
        if (current == null || !encoder.matches(current, a.getAdminPwd())) {
            throw new BusinessException("Your current password is not correct.");
        }
        if (newPassword == null || !newPassword.equals(confirm)) {
            throw new BusinessException("The two new passwords do not match.");
        }
        checkPassword(newPassword);
        adminMapper.updatePassword(adminId, encoder.encode(newPassword));
    }

    @Transactional
    public void updateOwnProfile(Integer adminId, String realName, String telephone, String email) {
        Admin me = mustExist(adminId);
        if (me.getStatus() == null || me.getStatus() != 1) {
            throw new BusinessException("Please sign in again.");
        }
        Admin a = new Admin();
        a.setAdminId(adminId);
        fillProfile(a, realName, telephone, email, null);
        adminMapper.updateOwnProfile(a);
    }

    public Admin findSelf(Integer adminId) {
        Admin a = mustExist(adminId);
        a.setAdminPwd(null);
        return a;
    }

    // ---------- helpers ----------

    private void requireSuper(Integer actorId) {
        Admin actor = actorId == null ? null : adminMapper.selectById(actorId);
        if (actor == null || actor.getStatus() == null || actor.getStatus() != 1 || !actor.isSuper()) {
            throw new BusinessException("You need Super Admin rights for this.");
        }
    }

    private Admin mustExist(Integer id) {
        Admin a = id == null ? null : adminMapper.selectById(id);
        if (a == null) {
            throw new BusinessException("That administrator does not exist.");
        }
        return a;
    }

    /** At least one OTHER active Super Admin must remain, otherwise nobody could manage admins any more. */
    private void requireAnotherActiveSuper(Integer exceptId) {
        List<Integer> supers = adminMapper.selectActiveSuperIdsForUpdate();
        boolean other = false;
        for (Integer s : supers) {
            if (!s.equals(exceptId)) {
                other = true;
            }
        }
        if (!other) {
            throw new BusinessException("There must always be at least one active Super Admin.");
        }
    }

    private static void checkRole(String role) {
        if (!Admin.ROLE_SUPER.equals(role) && !Admin.ROLE_MANAGER.equals(role) && !Admin.ROLE_STAFF.equals(role)
                && !Admin.ROLE_NORMAL.equals(role)) {
            throw new BusinessException("Please choose a role.");
        }
    }

    private static void checkPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD || password.length() > 64) {
            throw new BusinessException("Password must be " + MIN_PASSWORD + "-64 characters.");
        }
    }

    private static void fillProfile(Admin a, String realName, String telephone, String email, String remark) {
        a.setRealName(blankToNull(realName, 100, "Real name"));
        a.setTelephone(blankToNull(telephone, 20, "Telephone"));
        a.setEmail(blankToNull(email, 100, "Email"));
        a.setRemark(blankToNull(remark, 255, "Remark"));
        if (a.getEmail() != null && !EMAIL.matcher(a.getEmail()).matches()) {
            throw new BusinessException("Email address is not valid.");
        }
        if (a.getTelephone() != null && !PHONE.matcher(a.getTelephone()).matches()) {
            throw new BusinessException("Telephone number is not valid.");
        }
    }

    private static String blankToNull(String s, int max, String field) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty()) {
            return null;
        }
        if (t.length() > max) {
            throw new BusinessException(field + " is too long (max " + max + " characters).");
        }
        return t;
    }
}
