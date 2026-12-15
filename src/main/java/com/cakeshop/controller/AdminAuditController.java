package com.cakeshop.controller;

import com.cakeshop.entity.AuditLog;
import com.cakeshop.service.AuditService;
import com.cakeshop.util.Page;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Read-only view of the audit trail. Super Admin only (SuperAdminInterceptor maps /admin/audit). */
@Controller
public class AdminAuditController {

    private final AuditService auditService;

    public AdminAuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/admin/audit")
    public String list(@RequestParam(required = false) String action, @RequestParam(defaultValue = "1") int page,
                       HttpServletRequest request, Model model) {
        Page<AuditLog> result = auditService.page(action, page);
        model.addAttribute("logs", result.getItems());
        model.addAttribute("action", action);
        result.addTo(model, request, "/admin/audit", "action", action);
        return "admin/audit";
    }
}
