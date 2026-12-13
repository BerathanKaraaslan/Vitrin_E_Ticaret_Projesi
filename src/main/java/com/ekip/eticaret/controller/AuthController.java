package com.ekip.eticaret.controller;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;

@Controller
public class AuthController {
    private final UserService users;
    public AuthController(UserService users) { this.users = users; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("form", Map.of());
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam(defaultValue="") String fullName,
                           @RequestParam(defaultValue="") String email,
                           @RequestParam(defaultValue="") String phone,
                           @RequestParam(defaultValue="") String address,
                           @RequestParam(defaultValue="") String password,
                           @RequestParam(defaultValue="") String confirmPassword,
                           Model model, RedirectAttributes flash) {
        try {
            if (!password.equals(confirmPassword)) throw new BusinessException("Şifreler birbiriyle eşleşmiyor.");
            users.register(fullName, email, phone, address, password);
            flash.addFlashAttribute("success", "Hesabınız oluşturuldu. E-posta ve şifrenizle giriş yapabilirsiniz.");
            return "redirect:/login";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("form", Map.of("fullName", fullName, "email", email, "phone", phone, "address", address));
            return "register";
        }
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        var user = users.current();
        model.addAttribute("form", Map.of("fullName", user.fullName(), "phone", user.phone(), "address", user.address()));
        model.addAttribute("page", "profile");
        return "profile";
    }

    @PostMapping("/profile")
    public String profile(@RequestParam(defaultValue="") String fullName,
                          @RequestParam(defaultValue="") String phone,
                          @RequestParam(defaultValue="") String address,
                          Model model, RedirectAttributes flash) {
        try {
            users.updateProfile(fullName, phone, address);
            flash.addFlashAttribute("success", "Profil bilgileriniz güncellendi.");
            return "redirect:/profile";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("form", Map.of("fullName", fullName, "phone", phone, "address", address));
            model.addAttribute("page", "profile");
            return "profile";
        }
    }
}
