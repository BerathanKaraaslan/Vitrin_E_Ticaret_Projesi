package com.ekip.eticaret.pattern.payment;

import com.ekip.eticaret.exception.BusinessException;

public class SimulatedCardPayment extends PaymentProcessor {
    @Override protected String executePayment(PaymentRequest request) {
        if(request.simulateFailure()) throw new BusinessException("Test ödemesi reddedildi. Sipariş oluşturulmadı; sepetiniz ve stoklar korunuyor.");
        return "Ödendi (simülasyon)";
    }
}
