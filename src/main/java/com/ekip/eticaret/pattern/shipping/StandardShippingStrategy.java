package com.ekip.eticaret.pattern.shipping;

import com.ekip.eticaret.config.ShopSettings;
import com.ekip.eticaret.model.ShippingMethod;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class StandardShippingStrategy implements ShippingCostStrategy {
    @Override public ShippingMethod method() { return ShippingMethod.STANDARD; }
    @Override public BigDecimal calculate(BigDecimal subtotal) {
        ShopSettings settings=ShopSettings.getInstance();
        return subtotal.compareTo(settings.freeShippingThreshold())>=0
            ? new BigDecimal("0.00") : settings.standardShippingFee();
    }
}
