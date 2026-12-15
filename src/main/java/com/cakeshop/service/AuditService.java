package com.cakeshop.service;

import com.cakeshop.entity.AuditLog;
import com.cakeshop.mapper.AuditMapper;
import com.cakeshop.util.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    public static final int PAGE_SIZE = 30;
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditMapper mapper;

    public AuditService(AuditMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Writes one audit line. A failure to write the log must never break the admin's action, so errors
     * are only logged to the server log. Over-long values are cut to fit the columns.
     */
    public void record(Integer adminId, String adminName, String action, String targetId, String detail,
                       String outcome, String ip) {
        try {
            AuditLog l = new AuditLog();
            l.setAdminId(adminId);
            l.setAdminName(cut(adminName, 50));
            l.setAction(cut(action, 60));
            l.setTargetId(cut(targetId, 20));
            l.setDetail(cut(detail, 255));
            l.setOutcome(cut(outcome, 10));
            l.setIp(cut(ip, 45));
            mapper.insert(l);
        } catch (RuntimeException e) {
            log.error("Could not write audit log for action {}", action, e);
        }
    }

    public Page<AuditLog> page(String action, int requestedPage) {
        String a = action == null || action.trim().isEmpty() ? null : action.trim();
        long total = mapper.count(a);
        int pageNo = Page.clamp(requestedPage, total, PAGE_SIZE);
        return new Page<>(mapper.selectPage(a, Page.offset(pageNo, PAGE_SIZE), PAGE_SIZE), pageNo, PAGE_SIZE, total);
    }

    static String cut(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
