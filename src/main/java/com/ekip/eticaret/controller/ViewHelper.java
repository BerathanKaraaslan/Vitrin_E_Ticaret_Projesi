package com.ekip.eticaret.controller;

import com.ekip.eticaret.model.OrderStatus;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

/** Yalnızca ekranda gösterim; fiyat hesaplaması servis katmanında yapılır. */
@Component("view")
public class ViewHelper {
    public String money(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("tr-TR"))
                .format(value == null ? BigDecimal.ZERO : value);
    }
    public String date(LocalDateTime value) {
        return value == null ? "—" : value.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }
    public String status(String value) {
        if (value == null || value.isBlank()) return "Başlangıç";
        try { return OrderStatus.valueOf(value).getLabel(); }
        catch (IllegalArgumentException ignored) { return value; }
    }
    public String paymentStatus(String value) {
        if (value == null) return "—";
        return switch (value) {
            case "PAID", "SIMULATED_PAID", "SUCCESS" -> "Ödendi (simülasyon)";
            case "PENDING", "PENDING_COLLECTION", "CASH_ON_DELIVERY" -> "Teslimatta tahsil edilecek";
            case "REFUNDED", "SIMULATED_REFUND" -> "İade edildi (simülasyon)";
            case "CANCELLED" -> "İptal edildi";
            default -> value;
        };
    }
    public String icon(String name) {
        if (name == null || name.isBlank()) return "◈";
        if (name.startsWith("laptop-")) return "💻";
        return Map.ofEntries(
                Map.entry("laptop", "💻"), Map.entry("headphones", "🎧"),
                Map.entry("watch", "⌚"), Map.entry("book", "📚"),
                Map.entry("bag", "🎒"), Map.entry("keyboard", "⌨"),
                Map.entry("mouse", "🖱"), Map.entry("coffee", "☕"),
                Map.entry("speaker", "🔊"), Map.entry("camera", "📷"),
                Map.entry("lamp", "💡"), Map.entry("bottle", "🥤"),
                Map.entry("notebook", "📓"), Map.entry("phone", "📱"),
                Map.entry("shirt", "👕"), Map.entry("gift", "🎁"))
                .getOrDefault(name, name.length() <= 4 ? name : "◈");
    }
}
