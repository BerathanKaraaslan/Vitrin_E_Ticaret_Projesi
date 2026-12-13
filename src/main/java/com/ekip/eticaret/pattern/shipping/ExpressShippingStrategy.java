package com.ekip.eticaret.pattern.shipping;

import com.ekip.eticaret.config.ShopSettings;
import com.ekip.eticaret.model.ShippingMethod;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class ExpressShippingStrategy implements ShippingCostStrategy {
    @Override public ShippingMethod method() { return ShippingMethod.EXPRESS; }
    @Override public BigDecimal calculate(BigDecimal subtotal) {
        return ShopSettings.getInstance().expressShippingFee();
    }
}
