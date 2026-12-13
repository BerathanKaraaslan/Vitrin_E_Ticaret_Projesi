package com.ekip.eticaret.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderRecord(long id, long customerId, String customerName, String customerEmail,
                          OrderStatus status, LocalDateTime createdAt, String deliveryAddress,
                          BigDecimal subtotal, BigDecimal shippingFee, BigDecimal total,
                          PaymentMethod paymentMethod, String paymentStatus, String paymentReference,
                          ShippingMethod shippingMethod) { }
