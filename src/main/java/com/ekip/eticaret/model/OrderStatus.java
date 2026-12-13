package com.ekip.eticaret.model;

public enum OrderStatus {
    CREATED("Oluşturuldu"), APPROVED("Onaylandı"), PREPARING("Hazırlanıyor"),
    SHIPPED("Kargoya Verildi"), DELIVERED("Teslim Edildi"), CANCELLED("İptal Edildi");
    private final String label;
    OrderStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
