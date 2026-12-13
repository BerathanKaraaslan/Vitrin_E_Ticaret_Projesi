package com.ekip.eticaret.model;

import java.math.BigDecimal;

public record CartItem(long productId, String productName, BigDecimal unitPrice,
                       int quantity, int stock, boolean active, String icon, boolean hasImage) {
    public CartItem(long productId, String productName, BigDecimal unitPrice,
                    int quantity, int stock, boolean active, String icon) {
        this(productId, productName, unitPrice, quantity, stock, active, icon, false);
    }
    public BigDecimal lineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
