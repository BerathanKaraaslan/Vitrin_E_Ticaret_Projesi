package com.ekip.eticaret.pattern.payment;

import java.math.BigDecimal;

public record PaymentRequest(BigDecimal amount, boolean simulateFailure) { }
