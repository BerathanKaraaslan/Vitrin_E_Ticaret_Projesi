package com.ekip.eticaret.controller;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.PaymentMethod;
import com.ekip.eticaret.model.ShippingMethod;
import com.ekip.eticaret.service.CartService;
import com.ekip.eticaret.service.OrderService;
import com.ekip.eticaret.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

@Controller
public class CartController {
    private final CartService cart;
    private final OrderService orders;
    private final UserService users;
    public CartController(CartService cart, OrderService orders, UserService users) {
        this.cart = cart; this.orders = orders; this.users = users;
    }

    @GetMapping("/cart")
    public String cart(Model model) {
        model.addAttribute("items", cart.items());
        model.addAttribute("subtotal", cart.subtotal());
        model.addAttribute("page", "cart");
        return "cart";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam long productId, @RequestParam(defaultValue="1") int quantity, RedirectAttributes flash) {
        cart.add(productId, quantity);
        flash.addFlashAttribute("success", "Ürün sepetinize eklendi.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam long productId, @RequestParam int quantity, RedirectAttributes flash) {
        cart.update(productId, quantity);
        flash.addFlashAttribute("success", "Sepet adedi güncellendi.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam long productId, RedirectAttributes flash) {
        cart.remove(productId);
        flash.addFlashAttribute("success", "Ürün sepetten çıkarıldı.");
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(Model model, HttpSession session, RedirectAttributes flash) {
        if (cart.items().isEmpty()) {
            flash.addFlashAttribute("error", "Sipariş oluşturmak için sepetinize ürün ekleyin.");
            return "redirect:/cart";
        }
        if (session.getAttribute("checkoutToken") == null) session.setAttribute("checkoutToken", UUID.randomUUID().toString());
        model.addAttribute("address", users.current().address());
        model.addAttribute("selectedPayment", PaymentMethod.CARD);
        model.addAttribute("selectedShipping", ShippingMethod.STANDARD);
        fillCheckout(model, session);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam(defaultValue="") String address,
                           @RequestParam PaymentMethod payment,
                           @RequestParam ShippingMethod shipping,
                           @RequestParam(defaultValue="false") boolean simulateFailure,
                           @RequestParam String checkoutToken,
                           HttpSession session, Model model, RedirectAttributes flash) {
        try {
            long id = orders.checkout(address, payment, shipping, simulateFailure, checkoutToken);
            session.removeAttribute("checkoutToken");
            flash.addFlashAttribute("success", "Siparişiniz alındı. Süreci bu sayfadan takip edebilirsiniz.");
            return "redirect:/orders/" + id;
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("address", address);
            model.addAttribute("selectedPayment", payment);
            model.addAttribute("selectedShipping", shipping);
            if (session.getAttribute("checkoutToken") == null) session.setAttribute("checkoutToken", checkoutToken);
            fillCheckout(model, session);
            return "checkout";
        }
    }

    private void fillCheckout(Model model, HttpSession session) {
        var total = cart.subtotal();
        model.addAttribute("items", cart.items());
        model.addAttribute("subtotal", total);
        model.addAttribute("standardFee", orders.shippingCost(total, ShippingMethod.STANDARD));
        model.addAttribute("expressFee", orders.shippingCost(total, ShippingMethod.EXPRESS));
        model.addAttribute("checkoutToken", session.getAttribute("checkoutToken"));
        model.addAttribute("page", "cart");
    }
}
