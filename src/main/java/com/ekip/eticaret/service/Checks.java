package com.ekip.eticaret.service;

import com.ekip.eticaret.config.ShopSettings;
import com.ekip.eticaret.exception.BusinessException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Form ve servis çağrıları aynı doğrulama kurallarını kullanır. */
final class Checks {
    private Checks() { }
    static String text(String value,int min,int max,String label) {
        String cleaned=value==null?"":value.strip();
        if(cleaned.length()<min||cleaned.length()>max)
            throw new BusinessException(label+" "+min+"–"+max+" karakter arasında olmalıdır.");
        return cleaned;
    }
    static String phone(String value) {
        String cleaned=text(value,0,32,"Telefon");
        if(!cleaned.isEmpty()&&(!cleaned.matches("[+0-9()\\-\\s]+")||cleaned.replaceAll("[^0-9]","").length()<7))
            throw new BusinessException("Geçerli bir telefon numarası giriniz.");
        return cleaned;
    }
    static BigDecimal price(BigDecimal value) {
        if(value==null||value.signum()<=0||value.compareTo(new BigDecimal("1000000.00"))>0)
            throw new BusinessException("Ürün fiyatı 0 TL'den büyük, en fazla 1.000.000 TL olmalıdır.");
        try { return value.setScale(2,RoundingMode.UNNECESSARY); }
        catch(ArithmeticException ex) { throw new BusinessException("Fiyat en fazla iki ondalık basamak içerebilir."); }
    }
    static void quantity(int quantity) {
        int maximum=ShopSettings.getInstance().maxCartQuantity();
        if(quantity<1||quantity>maximum) throw new BusinessException("Ürün adedi 1–"+maximum+" arasında olmalıdır.");
    }
}
