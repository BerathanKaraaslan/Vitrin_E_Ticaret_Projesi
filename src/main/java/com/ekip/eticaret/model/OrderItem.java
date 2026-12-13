package com.ekip.eticaret.model;

import java.math.BigDecimal;

public record OrderItem(long id, long orderId, long productId, String productName,
                        BigDecimal unitPrice, int quantity) {
    public BigDecimal lineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
