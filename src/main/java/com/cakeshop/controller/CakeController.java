package com.cakeshop.controller;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.User;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.service.CakeService;
import com.cakeshop.service.CommentService;
import com.cakeshop.service.CakeTypeService;
import com.cakeshop.service.ImageStorageService;
import com.cakeshop.util.Page;
import java.nio.file.Path;
import javax.servlet.http.HttpServletRequest;
import java.util.concurrent.TimeUnit;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

/** Public pages: cake list, cake detail and uploaded pictures. */
@Controller
public class CakeController {

    private final CakeService cakeService;
    private final CakeTypeService typeService;
    private final ImageStorageService images;
    private final CommentService commentService;

    public CakeController(CakeService cakeService, CakeTypeService typeService, ImageStorageService images,
                          CommentService commentService) {
        this.cakeService = cakeService;
        this.typeService = typeService;
        this.images = images;
        this.commentService = commentService;
    }

    @GetMapping("/cakes")
    public String list(@RequestParam(required = false) Integer typeId,
                       @RequestParam(required = false) String q,
                       @RequestParam(required = false) String sort,
                       @RequestParam(defaultValue = "1") int page,
                       HttpServletRequest request, Model model) {
        Page<Cake> result = cakeService.pageForCustomers(typeId, q, sort, page);
        model.addAttribute("cakes", result.getItems());
        result.addTo(model, request, "/cakes", "typeId", typeId == null ? null : String.valueOf(typeId), "q", q, "sort", sort);
        model.addAttribute("types", typeService.listActive());
        model.addAttribute("typeId", typeId);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort == null ? "new" : sort);
        return "cakes/list";
    }

    @GetMapping("/cakes/{id}")
    public String detail(@PathVariable Integer id, Model model,
                         @SessionAttribute(name = SessionKeys.LOGIN_USER, required = false) User user) {
        Cake cake = cakeService.findListed(id);
        if (cake == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cake not found");
        }
        model.addAttribute("cake", cake);
        model.addAttribute("related", cakeService.related(cake, 4));
        model.addAttribute("comments", commentService.forCake(id));
        model.addAttribute("avgRating", commentService.average(id));
        model.addAttribute("commentCount", commentService.count(id));
        model.addAttribute("breakdown", commentService.breakdown(id));
        model.addAttribute("canComment", user != null && commentService.canComment(user.getUserId(), id));
        return "cakes/detail";
    }

    @GetMapping("/uploads/{name:.+}")
    public ResponseEntity<Resource> picture(@PathVariable String name) {
        Path file = images.resolve(name);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(ImageStorageService.contentTypeOf(name)))
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                .body(new FileSystemResource(file));
    }
}
