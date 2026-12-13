package com.ekip.eticaret.controller;

import com.ekip.eticaret.service.OrderService;
import com.ekip.eticaret.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {
    private final OrderService orders;
    private final NotificationService notifications;
    public OrderController(OrderService orders, NotificationService notifications) {
        this.orders = orders; this.notifications = notifications;
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orders.myOrders());
        model.addAttribute("page", "orders");
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable long id, Model model) {
        var order = orders.get(id);
        model.addAttribute("order", order);
        model.addAttribute("items", orders.items(id));
        model.addAttribute("history", orders.history(id));
        model.addAttribute("transitions", orders.allowedTransitions(order.status()));
        model.addAttribute("page", "orders");
        return "order-detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable long id, RedirectAttributes flash) {
        orders.cancel(id);
        flash.addFlashAttribute("success", "Sipariş iptal edildi. Ürünlerin stokları geri yüklendi.");
        return "redirect:/orders/" + id;
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        model.addAttribute("notifications", notifications.mine());
        model.addAttribute("page", "notifications");
        return "notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markRead(@PathVariable long id) {
        notifications.markRead(id);
        return "redirect:/notifications";
    }
}
