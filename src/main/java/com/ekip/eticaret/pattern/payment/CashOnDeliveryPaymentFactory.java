package com.ekip.eticaret.pattern.payment;

import com.ekip.eticaret.model.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class CashOnDeliveryPaymentFactory extends PaymentFactory {
    @Override public PaymentMethod method() { return PaymentMethod.CASH_ON_DELIVERY; }
    @Override protected PaymentProcessor createProcessor() { return new CashOnDeliveryPayment(); }
}
