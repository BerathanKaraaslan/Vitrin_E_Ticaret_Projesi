package com.ekip.eticaret.controller;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.Role;
import com.ekip.eticaret.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalViewAdvice {
    private final UserService users;
    public GlobalViewAdvice(UserService users) { this.users = users; }

    @ModelAttribute
    public void sharedAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean signedIn = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
        if (signedIn) {
            var account = users.current();
            model.addAttribute("currentUser", account);
            model.addAttribute("isAdmin", account.role().isManagement());
            model.addAttribute("isSuperAdmin", account.role() == Role.SUPER_ADMIN);
            model.addAttribute("isCustomer", account.role() == Role.CUSTOMER);
        } else {
            model.addAttribute("currentUser", null);
            model.addAttribute("isAdmin", false);
            model.addAttribute("isSuperAdmin", false);
            model.addAttribute("isCustomer", false);
        }
        model.addAttribute("page", "");
    }

    @ExceptionHandler(BusinessException.class)
    public String businessError(BusinessException exception, HttpServletRequest request,
                                HttpServletResponse response, Model model, RedirectAttributes flash) {
        if ("POST".equals(request.getMethod())) {
            flash.addFlashAttribute("error", exception.getMessage());
            String path = request.getRequestURI();
            if (path.startsWith("/superadmin/users")) return "redirect:/superadmin/users";
            if (path.startsWith("/admin/categories")) return "redirect:/admin/categories";
            if (path.startsWith("/admin/products")) return "redirect:/admin/products";
            if (path.startsWith("/admin/orders")) return "redirect:/admin/orders";
            if (path.startsWith("/cart")) return "redirect:/cart";
            if (path.startsWith("/checkout")) return "redirect:/checkout";
            if (path.startsWith("/orders")) return "redirect:/orders";
            if (path.startsWith("/profile")) return "redirect:/profile";
            if (path.startsWith("/register")) return "redirect:/register";
            return "redirect:/";
        }
        response.setStatus(400);
        model.addAttribute("errorTitle", "İşlem tamamlanamadı");
        model.addAttribute("errorMessage", exception.getMessage());
        return "error/general";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String forbidden(HttpServletResponse response, Model model) {
        response.setStatus(403);
        model.addAttribute("errorTitle", "Bu işlem için yetkiniz yok");
        model.addAttribute("errorMessage", "Yalnızca hesabınıza ait bilgilere ve rolünüzün izin verdiği işlemlere erişebilirsiniz.");
        return "error/general";
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public String badInput(HttpServletResponse response, Model model) {
        response.setStatus(400);
        model.addAttribute("errorTitle", "Bilgileri kontrol edin");
        model.addAttribute("errorMessage", "Bir alan eksik veya biçimi geçersiz. Sayısal alanlarda sayı, tarih alanlarında geçerli bir tarih kullanın.");
        return "error/general";
    }
}
