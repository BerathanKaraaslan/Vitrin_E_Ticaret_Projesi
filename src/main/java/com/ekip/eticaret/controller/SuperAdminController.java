package com.ekip.eticaret.controller;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.Role;
import com.ekip.eticaret.service.SuperAdminService;
import com.ekip.eticaret.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/superadmin/users")
public class SuperAdminController {
    private final SuperAdminService management;
    private final UserService users;
    public SuperAdminController(SuperAdminService management, UserService users) {
        this.management = management; this.users = users;
    }
    @GetMapping
    public String list(@RequestParam(defaultValue="") String query,
                       @RequestParam(required=false) Role role,
                       @RequestParam(required=false) Boolean active, Model model) {
        model.addAttribute("accounts", management.list(query, role, active));
        model.addAttribute("query", query); model.addAttribute("selectedRole", role);
        model.addAttribute("selectedActive", active);
        common(model);
        return "superadmin/users";
    }
    @GetMapping("/new")
    public String createForm(Model model) {
        users.requireSuperAdmin();
        model.addAttribute("form", Map.of("fullName", "", "email", "", "phone", "", "address", "",
                "role", Role.ADMIN, "active", true));
        common(model);
        return "superadmin/user-form";
    }
    @PostMapping("/create")
    public String create(@RequestParam(defaultValue="") String fullName,
                         @RequestParam(defaultValue="") String email,
                         @RequestParam(defaultValue="") String phone,
                         @RequestParam(defaultValue="") String address,
                         @RequestParam(defaultValue="") String password,
                         @RequestParam Role role, @RequestParam(defaultValue="false") boolean active,
                         Model model, RedirectAttributes flash) {
        try {
            long id = management.create(fullName, email, phone, address, password, role, active);
            flash.addFlashAttribute("success", "Kullanıcı hesabı oluşturuldu.");
            return "redirect:/superadmin/users/" + id;
        } catch (BusinessException e) {
            Map<String, Object> form = new LinkedHashMap<>();
            form.put("fullName", fullName); form.put("email", email); form.put("phone", phone);
            form.put("address", address); form.put("role", role); form.put("active", active);
            model.addAttribute("form", form); model.addAttribute("error", e.getMessage());
            common(model);
            return "superadmin/user-form";
        }
    }
    @GetMapping("/{id}")
    public String details(@PathVariable long id, Model model) {
        model.addAttribute("account", management.account(id));
        model.addAttribute("ownAccount", id == users.current().id());
        common(model);
        return "superadmin/user-detail";
    }
    @PostMapping("/{id}/role")
    public String role(@PathVariable long id, @RequestParam Role role, RedirectAttributes flash) {
        management.changeRole(id, role);
        flash.addFlashAttribute("success", "Kullanıcı rolü güncellendi. Kullanıcı yeniden giriş yapmalıdır.");
        return "redirect:/superadmin/users/" + id;
    }
    @PostMapping("/{id}/status")
    public String status(@PathVariable long id, @RequestParam boolean active, RedirectAttributes flash) {
        management.changeActive(id, active);
        flash.addFlashAttribute("success", active ? "Kullanıcı hesabı etkinleştirildi." : "Kullanıcı hesabı devre dışı bırakıldı.");
        return "redirect:/superadmin/users/" + id;
    }
    @PostMapping("/{id}/password")
    public String password(@PathVariable long id, @RequestParam String password,
                           HttpServletRequest request, HttpServletResponse response, RedirectAttributes flash) {
        boolean own = users.current().id() == id;
        management.resetPassword(id, password);
        if (own) {
            new SecurityContextLogoutHandler().logout(request, response,
                    SecurityContextHolder.getContext().getAuthentication());
            return "redirect:/login?passwordChanged";
        }
        flash.addFlashAttribute("success", "Şifre yenilendi. Önceki oturumlar kapatılır; kullanıcı yeni şifresiyle giriş yapabilir.");
        return "redirect:/superadmin/users/" + id;
    }
    private void common(Model model) {
        model.addAttribute("roles", Role.values());
        model.addAttribute("page", "superadmin-users");
    }
}
