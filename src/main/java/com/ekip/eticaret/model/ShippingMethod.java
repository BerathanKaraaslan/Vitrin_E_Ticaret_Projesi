package com.ekip.eticaret.model;

public enum ShippingMethod {
    STANDARD("Standart kargo"), EXPRESS("Ekspres kargo");
    private final String label;
    ShippingMethod(String label) { this.label = label; }
    public String getLabel() { return label; }
}
