package com.ekip.eticaret.pattern.payment;

public class CashOnDeliveryPayment extends PaymentProcessor {
    @Override protected String executePayment(PaymentRequest request) {
        return "Teslimatta ödenecek";
    }
}
