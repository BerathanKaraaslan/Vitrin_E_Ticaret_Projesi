package com.ekip.eticaret.pattern.payment;

import com.ekip.eticaret.model.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class CardPaymentFactory extends PaymentFactory {
    @Override public PaymentMethod method() { return PaymentMethod.CARD; }
    @Override protected PaymentProcessor createProcessor() { return new SimulatedCardPayment(); }
}
