package com.cakeshop.controller;

import com.cakeshop.entity.Cake;
import com.cakeshop.service.CakeService;
import com.cakeshop.service.CakeTypeService;
import com.cakeshop.service.ImageStorageService;
import java.nio.file.Path;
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
import org.springframework.web.server.ResponseStatusException;

/** Public pages: cake list, cake detail and uploaded pictures. */
@Controller
public class CakeController {

    private final CakeService cakeService;
    private final CakeTypeService typeService;
    private final ImageStorageService images;

    public CakeController(CakeService cakeService, CakeTypeService typeService, ImageStorageService images) {
        this.cakeService = cakeService;
        this.typeService = typeService;
        this.images = images;
    }

    @GetMapping("/cakes")
    public String list(@RequestParam(required = false) Integer typeId,
                       @RequestParam(required = false) String q, Model model) {
        model.addAttribute("cakes", cakeService.listForCustomers(typeId, q));
        model.addAttribute("types", typeService.listActive());
        model.addAttribute("typeId", typeId);
        model.addAttribute("q", q);
        return "cakes/list";
    }

    @GetMapping("/cakes/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        Cake cake = cakeService.findListed(id);
        if (cake == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cake not found");
        }
        model.addAttribute("cake", cake);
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
