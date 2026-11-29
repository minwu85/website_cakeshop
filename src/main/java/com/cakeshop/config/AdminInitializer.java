package com.cakeshop.config;

import com.cakeshop.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Creates the first super admin from jdbc.properties when the admin table is empty. */
@Component
public class AdminInitializer implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AdminService adminService;
    private final String name;
    private final String password;

    public AdminInitializer(AdminService adminService,
                            @Value("${admin.init.name:superadmin}") String name,
                            @Value("${admin.init.password:}") String password) {
        this.adminService = adminService;
        this.name = name;
        this.password = password;
    }

    @Override
    public void afterPropertiesSet() {
        if (password == null || password.isEmpty()) {
            return;
        }
        if (adminService.createFirstSuperAdmin(name, password)) {
            log.info("Created first super admin '{}'. Remove admin.init.password from jdbc.properties now.", name);
        }
    }
}
