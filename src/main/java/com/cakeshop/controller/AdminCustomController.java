package com.cakeshop.controller;

import com.cakeshop.entity.CustomRequest;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.service.CustomRequestService;
import com.cakeshop.util.Page;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Custom cake requests for staff: look, quote a price, or decline. /admin/** is protected by AdminAuthInterceptor. */
@Controller
public class AdminCustomController {

    private final CustomRequestService service;

    public AdminCustomController(CustomRequestService service) {
        this.service = service;
    }

    @GetMapping("/admin/custom")
    public String list(@RequestParam(required = false) String status, @RequestParam(defaultValue = "1") int page,
                       HttpServletRequest request, Model model) {
        Page<CustomRequest> result = service.pageForAdmin(status, page);
        model.addAttribute("requests", result.getItems());
        result.addTo(model, request, "/admin/custom", "status", status);
        model.addAttribute("status", CustomRequestService.STATUSES.contains(status) ? status : "");
        model.addAttribute("statuses", CustomRequestService.STATUSES);
        model.addAttribute("counts", service.counts());
        return "admin/custom";
    }

    @GetMapping("/admin/custom/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        CustomRequest r = service.findForAdmin(id);
        if (r == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found");
        }
        model.addAttribute("req", r);
        return "admin/custom-detail";
    }

    @PostMapping("/admin/custom/{id}/quote")
    public String quote(@PathVariable Integer id, @RequestParam(defaultValue = "") String price,
                        @RequestParam(defaultValue = "") String note, RedirectAttributes redirect) {
        try {
            service.quote(id, price, note);
            redirect.addFlashAttribute("message", "Quote sent. The customer can now accept it.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/custom/" + id;
    }

    @PostMapping("/admin/custom/{id}/decline")
    public String decline(@PathVariable Integer id, @RequestParam(defaultValue = "") String reason,
                          RedirectAttributes redirect) {
        try {
            service.decline(id, reason);
            redirect.addFlashAttribute("message", "Request declined.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/custom/" + id;
    }
}
