package com.cakeshop.controller;

import com.cakeshop.entity.Cake;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.service.CakeService;
import com.cakeshop.service.CakeTypeService;
import com.cakeshop.util.Page;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin cake management. Everything under /admin/** is protected by AdminAuthInterceptor. */
@Controller
public class AdminCakeController {

    private final CakeService cakeService;
    private final CakeTypeService typeService;

    public AdminCakeController(CakeService cakeService, CakeTypeService typeService) {
        this.cakeService = cakeService;
        this.typeService = typeService;
    }

    /** Only these form fields may be bound: stops tampering with cakeId/image/createTime. */
    @InitBinder("cake")
    public void allowedFields(WebDataBinder binder) {
        binder.setAllowedFields("cakeCode", "cakeName", "typeId", "price", "size", "ingredients", "allergens",
                "description", "makeHours", "storageDays", "storageTip", "stock", "stockSeen", "status", "tag");
    }

    @GetMapping("/admin/cakes")
    public String list(@RequestParam(required = false) String q, @RequestParam(required = false) Integer typeId,
                       @RequestParam(required = false) String state, @RequestParam(required = false) String sort,
                       @RequestParam(defaultValue = "1") int page, HttpServletRequest request, Model model) {
        Page<Cake> result = cakeService.pageForAdmin(typeId, q, state, sort, page);
        model.addAttribute("cakes", result.getItems());
        model.addAttribute("total", result.getTotal());
        model.addAttribute("pageNo", result.getPageNo());
        model.addAttribute("counts", cakeService.adminCounts());
        String uri = request.getRequestURI().substring(request.getContextPath().length());
        model.addAttribute("back", request.getQueryString() == null ? uri : uri + "?" + request.getQueryString());
        model.addAttribute("types", typeService.listForAdmin());
        model.addAttribute("q", q);
        model.addAttribute("typeId", typeId);
        model.addAttribute("state", CakeService.ADMIN_STATES.contains(state) ? state : "ALL");
        model.addAttribute("sort", CakeService.ADMIN_SORTS.contains(sort) ? sort : "new");
        result.addTo(model, request, "/admin/cakes", "q", q, "typeId", typeId == null ? null : String.valueOf(typeId),
                "state", state, "sort", sort);
        return "admin/cakes";
    }

    /** Quick stock edit from the table. Refuses to overwrite a stock that changed while the page was open. */
    @PostMapping("/admin/cakes/{id}/stock")
    public String quickStock(@PathVariable Integer id, @RequestParam Integer stock, @RequestParam Integer stockSeen,
                             @RequestParam(defaultValue = "") String back, RedirectAttributes redirect) {
        try {
            cakeService.setStockIfSeen(id, stock, stockSeen);
            redirect.addFlashAttribute("message", "Stock updated.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + safeBack(back);
    }

    /** One action for all ticked cakes (list, unlist, set a badge). */
    @PostMapping("/admin/cakes/bulk")
    public String bulk(@RequestParam(defaultValue = "") String action,
                       @RequestParam(value = "ids", required = false) List<Integer> ids,
                       @RequestParam(defaultValue = "") String back, RedirectAttributes redirect) {
        try {
            int n = cakeService.bulk(action, ids);
            redirect.addFlashAttribute("message", n + " cake(s) updated.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + safeBack(back);
    }

    /** The page to return to (with the filters the admin had). Only /admin/cakes addresses are accepted. */
    static String safeBack(String back) {
        if (back != null && back.startsWith("/admin/cakes") && !back.startsWith("/admin/cakes/") && !back.contains("\r")
                && !back.contains("\n") && !back.contains("//") && !back.contains("\\")) {
            return back;
        }
        return "/admin/cakes";
    }

    @GetMapping("/admin/cakes/new")
    public String newForm(Model model) {
        Cake c = new Cake();
        c.setMakeHours(24);
        c.setStorageDays(3);
        c.setStock(0);
        c.setStatus(1);
        return form(model, c);
    }

    @GetMapping("/admin/cakes/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Cake c = cakeService.findForAdmin(id);
        if (c == null) {
            redirect.addFlashAttribute("error", "That cake does not exist.");
            return "redirect:/admin/cakes";
        }
        return form(model, c);
    }

    @PostMapping("/admin/cakes")
    public String create(@ModelAttribute("cake") Cake cake,
                         @RequestParam(value = "picture", required = false) MultipartFile picture,
                         Model model, RedirectAttributes redirect) {
        cake.setCakeId(null);
        return saveAndRedirect(cake, picture, model, redirect);
    }

    @PostMapping("/admin/cakes/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute("cake") Cake cake,
                         @RequestParam(value = "picture", required = false) MultipartFile picture,
                         Model model, RedirectAttributes redirect) {
        cake.setCakeId(id);
        return saveAndRedirect(cake, picture, model, redirect);
    }

    /** "Delete" unlists the cake: old orders still reference it, so the row is kept. */
    @PostMapping("/admin/cakes/{id}/unlist")
    public String unlist(@PathVariable Integer id, RedirectAttributes redirect) {
        cakeService.setListed(id, false);
        redirect.addFlashAttribute("message", "Cake unlisted. Customers can no longer see it.");
        return "redirect:/admin/cakes";
    }

    @PostMapping("/admin/cakes/{id}/relist")
    public String relist(@PathVariable Integer id, RedirectAttributes redirect) {
        cakeService.setListed(id, true);
        redirect.addFlashAttribute("message", "Cake listed again.");
        return "redirect:/admin/cakes";
    }

    private String saveAndRedirect(Cake cake, MultipartFile picture, Model model, RedirectAttributes redirect) {
        try {
            cakeService.save(cake, picture);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return form(model, cake);
        }
        redirect.addFlashAttribute("message", "Cake saved.");
        return "redirect:/admin/cakes";
    }

    private String form(Model model, Cake cake) {
        model.addAttribute("cake", cake);
        model.addAttribute("types", typeService.listActive());
        return "admin/cake-form";
    }
}
