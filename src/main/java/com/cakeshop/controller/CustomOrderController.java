package com.cakeshop.controller;

import com.cakeshop.entity.Address;
import com.cakeshop.entity.CustomRequest;
import com.cakeshop.entity.Orders;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.AddressService;
import com.cakeshop.service.CustomRequestService;
import com.cakeshop.service.OrderService;
import com.cakeshop.service.Texts;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Made-to-order cakes for customers. /order/** is behind UserAuthInterceptor, so everything here needs a login. */
@Controller
public class CustomOrderController {

    private final CustomRequestService service;
    private final AddressService addressService;
    private final Texts texts;

    public CustomOrderController(CustomRequestService service, AddressService addressService, Texts texts) {
        this.service = service;
        this.addressService = addressService;
        this.texts = texts;
    }

    @GetMapping("/order/custom")
    public String form(@SessionAttribute(SessionKeys.LOGIN_USER) User user, Model model) {
        fillForm(user, model);
        model.addAttribute("occasion", "BIRTHDAY");
        model.addAttribute("flavour", "VANILLA");
        model.addAttribute("servings", "8");
        return "order/custom";
    }

    @PostMapping("/order/custom")
    public String submit(@SessionAttribute(SessionKeys.LOGIN_USER) User user,
                         @RequestParam(defaultValue = "") String occasion,
                         @RequestParam(defaultValue = "") String servings,
                         @RequestParam(defaultValue = "") String flavour,
                         @RequestParam(defaultValue = "") String cakeMessage,
                         @RequestParam(defaultValue = "") String neededTime,
                         @RequestParam(defaultValue = "") String budget,
                         @RequestParam(defaultValue = "") String notes,
                         Model model, RedirectAttributes redirect) {
        try {
            CustomRequest r = service.submit(user.getUserId(), occasion, servings, flavour, cakeMessage, neededTime, budget, notes);
            redirect.addFlashAttribute("message", texts.get("msg.customSent", r.getRequestNo()));
            return "redirect:/order/custom/" + r.getRequestId();
        } catch (BusinessException e) {
            fillForm(user, model);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("occasion", occasion);
            model.addAttribute("servings", servings);
            model.addAttribute("flavour", flavour);
            model.addAttribute("cakeMessage", cakeMessage);
            model.addAttribute("neededTime", neededTime);
            model.addAttribute("budget", budget);
            model.addAttribute("notes", notes);
            return "order/custom";
        }
    }

    @GetMapping("/order/custom/{id}")
    public String detail(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id, Model model) {
        CustomRequest r = service.findForUser(user.getUserId(), id);
        if (r == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found");
        }
        model.addAttribute("req", r);
        model.addAttribute("addresses", addressService.list(user.getUserId()));
        Address preferred = addressService.preferred(user.getUserId());
        model.addAttribute("address", preferred == null ? "" : preferred.getOneLine());
        return "order/custom-detail";
    }

    @PostMapping("/order/custom/{id}/accept")
    public String accept(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                         @RequestParam(defaultValue = "PICKUP") String method,
                         @RequestParam(defaultValue = "") String address, RedirectAttributes redirect) {
        try {
            Orders order = service.accept(user.getUserId(), id, method, address);
            redirect.addFlashAttribute("message", texts.get("msg.orderPlaced", order.getOrderNo()));
            return "redirect:/order/" + order.getOrderId() + "/pay";
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/order/custom/" + id;
        }
    }

    @PostMapping("/order/custom/{id}/cancel")
    public String cancel(@SessionAttribute(SessionKeys.LOGIN_USER) User user, @PathVariable Integer id,
                         RedirectAttributes redirect) {
        try {
            service.cancelByUser(user.getUserId(), id);
            redirect.addFlashAttribute("message", texts.get("msg.customCancelled"));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/custom/" + id;
    }

    private void fillForm(User user, Model model) {
        model.addAttribute("occasions", CustomRequestService.OCCASIONS);
        model.addAttribute("flavours", CustomRequestService.FLAVOURS);
        model.addAttribute("earliest", service.earliestText());
        model.addAttribute("minNotice", CustomRequestService.MIN_NOTICE_HOURS);
        model.addAttribute("requests", service.listForUser(user.getUserId()));
    }
}
