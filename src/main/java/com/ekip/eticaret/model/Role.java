package com.ekip.eticaret.model;

public enum Role {
    CUSTOMER("Müşteri"), ADMIN("Yönetici"), SUPER_ADMIN("Süper admin");
    private final String label;
    Role(String label) { this.label = label; }
    public String getLabel() { return label; }
    public boolean isManagement() { return this == ADMIN || this == SUPER_ADMIN; }
}
