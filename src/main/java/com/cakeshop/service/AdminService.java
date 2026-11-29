package com.cakeshop.service;

import com.cakeshop.entity.Admin;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.AdminMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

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
        if (name == null || name.trim().length() < 3 || password == null || password.length() < 8) {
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
}
