package com.ekip.eticaret.model;

public enum PaymentMethod {
    CARD("Kart ile ödeme (simülasyon)"), CASH_ON_DELIVERY("Kapıda ödeme");
    private final String label;
    PaymentMethod(String label) { this.label = label; }
    public String getLabel() { return label; }
}
