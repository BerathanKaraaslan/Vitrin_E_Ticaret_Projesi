package com.ekip.eticaret.controller;

import com.ekip.eticaret.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@Controller
public class StoreController {
    private final CatalogService catalog;
    public StoreController(CatalogService catalog) { this.catalog = catalog; }

    @GetMapping("/")
    public String store(@RequestParam(defaultValue="") String query,
                        @RequestParam(required=false) Long categoryId,
                        @RequestParam(required=false) BigDecimal minPrice,
                        @RequestParam(required=false) BigDecimal maxPrice, Model model) {
        model.addAttribute("products", catalog.products(query, categoryId, minPrice, maxPrice, false));
        model.addAttribute("categories", catalog.storefrontCategories());
        model.addAttribute("query", query);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("page", "store");
        return "store";
    }

    @GetMapping("/products/{id}")
    public String product(@PathVariable long id, Model model) {
        model.addAttribute("product", catalog.product(id));
        model.addAttribute("page", "store");
        return "product";
    }
}
