package com.ekip.eticaret.pattern.shipping;

import com.ekip.eticaret.model.ShippingMethod;
import java.math.BigDecimal;

/** STRATEGY: sipariş servisi kargo hesaplama algoritmasına bağımlı değildir. */
public interface ShippingCostStrategy {
    ShippingMethod method();
    BigDecimal calculate(BigDecimal subtotal);
}
