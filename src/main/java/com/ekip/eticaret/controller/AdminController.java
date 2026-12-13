package com.ekip.eticaret.controller;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.OrderStatus;
import com.ekip.eticaret.service.CatalogService;
import com.ekip.eticaret.service.OrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final CatalogService catalog;
    private final OrderService orders;
    public AdminController(CatalogService catalog, OrderService orders) {
        this.catalog = catalog; this.orders = orders;
    }

    @GetMapping
    public String dashboard(Model model) {
        var allProducts = catalog.products("", null, null, null, true);
        var allOrders = orders.adminOrders("", null, null, null);
        model.addAttribute("productCount", allProducts.size());
        model.addAttribute("orderCount", allOrders.size());
        model.addAttribute("pendingCount", allOrders.stream().filter(o -> o.status() == OrderStatus.CREATED || o.status() == OrderStatus.APPROVED).count());
        model.addAttribute("lowStock", allProducts.stream().filter(p -> p.stock() <= 5).toList());
        model.addAttribute("recentOrders", allOrders.stream().limit(6).toList());
        model.addAttribute("page", "admin");
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String products(@RequestParam(defaultValue="") String query,
                           @RequestParam(required=false) Long categoryId, Model model) {
        model.addAttribute("products", catalog.products(query, categoryId, null, null, true));
        model.addAttribute("categories", catalog.categories());
        model.addAttribute("query", query);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("page", "admin-products");
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("form", Map.of("name", "", "description", "", "price", "", "stock", 0, "active", true, "icon", "gift", "hasImage", false, "removePhoto", false));
        productForm(model);
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable long id, Model model) {
        var product = catalog.product(id);
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("id", product.id()); form.put("name", product.name());
        form.put("description", product.description()); form.put("categoryId", product.categoryId());
        form.put("price", product.price()); form.put("stock", product.stock());
        form.put("active", product.active()); form.put("icon", product.icon());
        form.put("hasImage", product.hasImage()); form.put("removePhoto", false);
        model.addAttribute("form", form);
        productForm(model);
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@RequestParam(required=false) Long id,
                              @RequestParam(defaultValue="") String name,
                              @RequestParam(defaultValue="") String description,
                              @RequestParam long categoryId,
                              @RequestParam BigDecimal price,
                              @RequestParam int stock,
                              @RequestParam(defaultValue="false") boolean active,
                              @RequestParam(defaultValue="gift") String icon,
                              @RequestParam(required=false) MultipartFile photo,
                              @RequestParam(defaultValue="false") boolean removePhoto,
                              Model model, RedirectAttributes flash) {
        try {
            catalog.saveProduct(id, name, description, categoryId, price, stock, active, icon, photo, removePhoto);
            flash.addFlashAttribute("success", id == null ? "Ürün eklendi." : "Ürün bilgileri güncellendi.");
            return "redirect:/admin/products";
        } catch (BusinessException e) {
            Map<String, Object> form = new LinkedHashMap<>();
            form.put("id", id); form.put("name", name); form.put("description", description);
            form.put("categoryId", categoryId); form.put("price", price); form.put("stock", stock);
            form.put("active", active); form.put("icon", icon);
            form.put("hasImage", existingPhoto(id)); form.put("removePhoto", removePhoto);
            model.addAttribute("form", form);
            model.addAttribute("error", e.getMessage() + (photo!=null&&!photo.isEmpty()
                    ? " Tarayıcı fotoğraf seçimini saklamaz; kaydetmeden önce dosyayı yeniden seçiniz." : ""));
            productForm(model);
            return "admin/product-form";
        }
    }

    private boolean existingPhoto(Long id) {
        if (id == null) return false;
        try { return catalog.product(id).hasImage(); }
        catch (BusinessException ignored) { return false; }
    }

    private void productForm(Model model) {
        model.addAttribute("categories", catalog.categories());
        model.addAttribute("icons", new String[]{"laptop", "headphones", "watch", "book", "bag", "keyboard", "mouse", "coffee", "speaker", "camera", "lamp", "bottle", "notebook", "phone", "shirt", "gift"});
        model.addAttribute("page", "admin-products");
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable long id, RedirectAttributes flash) {
        catalog.deleteProduct(id);
        flash.addFlashAttribute("success", "Ürün silindi.");
        return "redirect:/admin/products";
    }

    @GetMapping("/categories")
    public String categories(@RequestParam(required=false) Long edit, Model model) {
        var categories = catalog.categories();
        model.addAttribute("categories", categories);
        if (edit != null) {
            var category = categories.stream().filter(c -> c.id() == edit).findFirst()
                    .orElseThrow(() -> new BusinessException("Kategori bulunamadı."));
            model.addAttribute("form", Map.of("id", category.id(), "name", category.name(), "description", category.description()));
        } else model.addAttribute("form", Map.of("name", "", "description", ""));
        model.addAttribute("page", "admin-categories");
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam(required=false) Long id,
                               @RequestParam(defaultValue="") String name,
                               @RequestParam(defaultValue="") String description,
                               Model model, RedirectAttributes flash) {
        try {
            catalog.saveCategory(id, name, description);
            flash.addFlashAttribute("success", id == null ? "Kategori eklendi." : "Kategori güncellendi.");
            return "redirect:/admin/categories";
        } catch (BusinessException e) {
            Map<String, Object> form = new LinkedHashMap<>();
            form.put("id", id); form.put("name", name); form.put("description", description);
            model.addAttribute("form", form); model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", catalog.categories()); model.addAttribute("page", "admin-categories");
            return "admin/categories";
        }
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable long id, RedirectAttributes flash) {
        catalog.deleteCategory(id);
        flash.addFlashAttribute("success", "Kategori silindi.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/orders")
    public String orders(@RequestParam(defaultValue="") String customer,
                         @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
                         @RequestParam(required=false) OrderStatus status, Model model) {
        model.addAttribute("orders", orders.adminOrders(customer, from, to, status));
        model.addAttribute("customer", customer); model.addAttribute("from", from); model.addAttribute("to", to);
        model.addAttribute("selectedStatus", status); model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("page", "admin-orders");
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String status(@PathVariable long id, @RequestParam OrderStatus target, RedirectAttributes flash) {
        orders.changeStatus(id, target);
        flash.addFlashAttribute("success", "Sipariş durumu güncellendi ve müşteriye bildirim oluşturuldu.");
        return "redirect:/orders/" + id;
    }
}
