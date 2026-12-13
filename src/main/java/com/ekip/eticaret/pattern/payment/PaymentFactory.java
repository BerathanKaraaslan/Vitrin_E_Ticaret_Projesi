package com.ekip.eticaret.pattern.payment;

import com.ekip.eticaret.model.PaymentMethod;

/** FACTORY METHOD: ödeme istemcisi somut işlemciyi new ile seçmez. */
public abstract class PaymentFactory {
    public final PaymentResult process(PaymentRequest request) {
        PaymentProcessor processor=createProcessor();
        return processor.pay(request);
    }
    public abstract PaymentMethod method();
    protected abstract PaymentProcessor createProcessor();
}
