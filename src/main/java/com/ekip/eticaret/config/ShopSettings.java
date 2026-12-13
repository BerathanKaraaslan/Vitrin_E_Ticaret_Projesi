package com.ekip.eticaret.config;

import java.math.BigDecimal;

/**
 * Singleton: mağaza iş kuralları tek, değişmez nesnede tutulur.
 * Bu sınıf Spring'in varsayılan bean kapsamına güvenmeden deseni açıkça gösterir.
 * Holder sınıfı ilk erişimde yüklenir; Java sınıf yüklemesi thread-safe'dir.
 */
public final class ShopSettings {
    private ShopSettings() { }

    private static class Holder {
        private static final ShopSettings INSTANCE = new ShopSettings();
    }

    public static ShopSettings getInstance() { return Holder.INSTANCE; }
    public BigDecimal standardShippingFee() { return new BigDecimal("49.90"); }
    public BigDecimal freeShippingThreshold() { return new BigDecimal("50000.00"); }
    public BigDecimal expressShippingFee() { return new BigDecimal("99.90"); }
    public int maxCartQuantity() { return 99; }
}
